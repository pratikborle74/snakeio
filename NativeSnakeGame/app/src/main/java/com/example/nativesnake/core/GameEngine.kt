package com.example.nativesnake.core

import com.example.nativesnake.ai.AISystem
import com.example.nativesnake.collision.CollisionSystem
import com.example.nativesnake.gameplay.DeathSystem
import com.example.nativesnake.gameplay.GameRules
import com.example.nativesnake.gameplay.ScoreSystem
import com.example.nativesnake.rendering.RenderFood
import com.example.nativesnake.rendering.RenderSegment
import com.example.nativesnake.rendering.RenderSnapshot
import com.example.nativesnake.rendering.RenderSnake
import com.example.nativesnake.shared.events.GameEvent
import com.example.nativesnake.shared.events.GameEventBus
import com.example.nativesnake.shared.interfaces.InputProvider
import com.example.nativesnake.shared.models.SnakeState
import com.example.nativesnake.shared.models.Vector2
import com.example.nativesnake.snake.SnakeSystem
import com.example.nativesnake.world.GameWorld

/**
 * Central game engine orchestrating ECS subsystems, game loop, physics ticks, and snapshot creation.
 */
class GameEngine(
    private val playerInputProvider: InputProvider
) {
    val eventBus = GameEventBus()
    val world = GameWorld()
    val rules = GameRules()
    val scoreSystem = ScoreSystem(eventBus)

    private val snakeSystem = SnakeSystem(eventBus, world.foodManager)
    private val collisionSystem = CollisionSystem(world.arena, world.foodManager, eventBus)
    private val aiSystem = AISystem(world.arena, world.foodManager)
    private val deathSystem = DeathSystem(world, world.foodManager, eventBus)

    var gameState: GameState = GameState.READY
        private set

    @Volatile
    var latestSnapshot: RenderSnapshot? = null
        private set

    private var onFrameReadyListener: (() -> Unit)? = null

    private val gameLoop = GameLoop(
        targetFps = 60,
        onUpdate = { dt -> update(dt) },
        onRender = { generateSnapshot() }
    )

    init {
        eventBus.subscribe { event ->
            if (event is GameEvent.GameOver) {
                gameState = GameState.GAME_OVER
            }
        }
    }

    fun setOnFrameReadyListener(listener: () -> Unit) {
        onFrameReadyListener = listener
    }

    fun start() {
        world.initialize(playerInputProvider, GameConfig.DEFAULT_BOT_COUNT)
        gameState = GameState.RUNNING
        gameLoop.start()
    }

    fun pause() {
        if (gameState == GameState.RUNNING) {
            gameState = GameState.PAUSED
            gameLoop.pause()
        }
    }

    fun resume() {
        if (gameState == GameState.PAUSED) {
            gameState = GameState.RUNNING
            gameLoop.resume()
        }
    }

    fun restart() {
        world.initialize(playerInputProvider, GameConfig.DEFAULT_BOT_COUNT)
        gameState = GameState.RUNNING
        eventBus.publish(GameEvent.GameRestarted)
    }

    fun stop() {
        gameLoop.stop()
        world.clear()
        eventBus.clear()
    }

    fun step(deltaTime: Float) {
        update(deltaTime)
        generateSnapshot()
    }

    fun update(deltaTime: Float) {
        if (gameState != GameState.RUNNING) return

        // 1. AI Decision Cycle
        aiSystem.update(world.snakes, deltaTime)

        // 2. Snake Kinematics & Physics
        snakeSystem.update(world.snakes, deltaTime)

        // 3. Collision Resolution
        collisionSystem.checkCollisions(world.snakes)

        // 4. Ambient Food Lifecycle
        world.foodManager.update(deltaTime)

        // 5. Bot Respawn Schedules
        deathSystem.update()
    }

    fun generateSnapshot() {
        val player = world.playerSnake
        val aliveSnakes = world.snakes.filter { it.state != SnakeState.DEAD }

        val renderSnakes = aliveSnakes.map { snake ->
            RenderSnake(
                id = snake.id,
                name = snake.name,
                isPlayer = snake.isPlayer,
                isBoosting = snake.state == SnakeState.BOOSTING,
                primaryColor = snake.primaryColor,
                secondaryColor = snake.secondaryColor,
                glowColor = snake.glowColor,
                headingAngle = snake.headingAngle,
                segments = snake.segments.map { RenderSegment(it.position.copy(), it.radius, it.angle) }
            )
        }

        val renderFoods = world.foodManager.activeFoods.map { food ->
            RenderFood(
                position = food.position.copy(),
                radius = food.radius,
                color = food.color,
                isOrb = food.isOrb,
                pulsePhase = food.pulsePhase
            )
        }

        val leaderboard = scoreSystem.getLeaderboard(world.snakes)
        val rank = if (player != null) rules.calculateRank(player, world.snakes) else 0

        latestSnapshot = RenderSnapshot(
            gameState = gameState,
            arenaRadius = world.arena.radius,
            snakes = renderSnakes,
            foods = renderFoods,
            leaderboard = leaderboard,
            playerScore = player?.stats?.score ?: 0,
            playerMass = player?.stats?.mass ?: 100f,
            playerLength = player?.stats?.currentLength ?: 0,
            playerRank = rank,
            totalAliveSnakes = aliveSnakes.size,
            cameraTarget = player?.headPosition?.copy() ?: Vector2.ZERO,
            isPlayerAlive = player?.state != SnakeState.DEAD
        )

        onFrameReadyListener?.invoke()
    }
}
