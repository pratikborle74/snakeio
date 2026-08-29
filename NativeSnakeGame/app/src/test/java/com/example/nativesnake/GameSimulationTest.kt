package com.example.nativesnake

import com.example.nativesnake.core.GameConfig
import com.example.nativesnake.core.GameEngine
import com.example.nativesnake.core.GameState
import com.example.nativesnake.food.Food
import com.example.nativesnake.food.FoodManager
import com.example.nativesnake.food.FoodPool
import com.example.nativesnake.food.FoodSpawner
import com.example.nativesnake.gameplay.DeathSystem
import com.example.nativesnake.gameplay.GameRules
import com.example.nativesnake.gameplay.ScoreSystem
import com.example.nativesnake.shared.events.GameEvent
import com.example.nativesnake.shared.events.GameEventBus
import com.example.nativesnake.shared.interfaces.InputProvider
import com.example.nativesnake.shared.models.SnakeState
import com.example.nativesnake.shared.models.Vector2
import com.example.nativesnake.snake.Snake
import com.example.nativesnake.snake.SnakeMovement
import com.example.nativesnake.snake.SnakeSystem
import com.example.nativesnake.world.Arena
import com.example.nativesnake.world.GameWorld
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MockInputProvider(
    var currentDir: Vector2 = Vector2.RIGHT,
    var boostActive: Boolean = false
) : InputProvider {
    override fun getDirection(): Vector2 = currentDir
    override fun isBoostActive(): Boolean = boostActive
    override fun reset() {
        currentDir = Vector2.RIGHT
        boostActive = false
    }
}

class GameSimulationTest {

    @Test
    fun testWorldInitialization() {
        val input = MockInputProvider()
        val world = GameWorld()
        world.initialize(input, GameConfig.DEFAULT_BOT_COUNT)

        // Player must be present
        assertNotNull("Player snake should be initialized", world.playerSnake)
        assertTrue("Player should be marked as player", world.playerSnake!!.isPlayer)
        assertEquals("Initial player segments count", GameConfig.INITIAL_SNAKE_LENGTH, world.playerSnake!!.segments.size)

        // Bot snakes must be present
        assertEquals("Total snakes count", GameConfig.DEFAULT_BOT_COUNT + 1, world.snakes.size)

        // Ambient food must be spawned
        assertTrue("Ambient food count should be >= MIN_FOOD_COUNT", world.foodManager.activeFoods.size >= GameConfig.MIN_FOOD_COUNT)
        println("[PASS] testWorldInitialization: ${world.snakes.size} snakes & ${world.foodManager.activeFoods.size} foods initialized.")
    }

    @Test
    fun testFoodConsumptionAndGrowth() {
        val eventBus = GameEventBus()
        val foodManager = FoodManager()
        val snakeSystem = SnakeSystem(eventBus, foodManager)
        val input = MockInputProvider(currentDir = Vector2.RIGHT)

        val snake = Snake(name = "TestSnake", isPlayer = true, inputProvider = input)
        snake.initialize(Vector2(0f, 0f), 0f, initialSegments = 10)
        val initialMass = snake.stats.mass
        val initialLength = snake.segments.size

        // Add food right in front of the head
        val food = Food(position = Vector2(10f, 0f), massValue = 150f, active = true)
        foodManager.activeFoods.add(food)

        // Simulate eating food
        snake.stats.addMass(food.massValue)
        assertEquals("Mass after eating", initialMass + 150f, snake.stats.mass, 0.01f)

        // Update trailing segments kinematics
        snake.movement.updateTrailingSegments(
            segments = snake.segments,
            targetLength = snake.stats.currentLength,
            segmentDistance = GameConfig.SEGMENT_DISTANCE,
            segmentRadius = snake.stats.currentRadius
        )

        assertTrue("Snake segments should have grown", snake.segments.size > initialLength)
        println("[PASS] testFoodConsumptionAndGrowth: Mass grew from $initialMass to ${snake.stats.mass}, segments from $initialLength to ${snake.segments.size}")
    }

    @Test
    fun testBoostAndDropletSpawn() {
        val eventBus = GameEventBus()
        val foodManager = FoodManager()
        val snakeSystem = SnakeSystem(eventBus, foodManager)
        val input = MockInputProvider(currentDir = Vector2.RIGHT, boostActive = true)

        val snake = Snake(name = "BoostSnake", isPlayer = true, inputProvider = input)
        snake.initialize(Vector2(0f, 0f), 0f)
        snake.stats.mass = 120f

        // Update over multiple frames
        for (i in 0 until 10) {
            snakeSystem.update(listOf(snake), 0.05f)
        }

        assertTrue("Mass should be consumed during boost", snake.stats.mass < 120f)
        assertEquals("Snake state should be BOOSTING", SnakeState.BOOSTING, snake.state)
        println("[PASS] testBoostAndDropletSpawn: Boost active, mass reduced to ${snake.stats.mass}")
    }

    @Test
    fun testDeathAndMassExplosion() {
        val eventBus = GameEventBus()
        val arena = Arena()
        val foodManager = FoodManager()
        val world = GameWorld(arena, foodManager)
        val input = MockInputProvider()
        world.initialize(input, 2)

        val deathSystem = DeathSystem(world, foodManager, eventBus)

        val deadSnake = world.snakes[1]
        deadSnake.stats.mass = 200f

        // Publish death event
        eventBus.publish(GameEvent.SnakeDied(deadSnake, world.playerSnake, deadSnake.headPosition))

        // Check if death orbs were spawned
        val deathOrbs = foodManager.activeFoods.filter { it.isOrb }
        assertTrue("Death orbs should be spawned after snake death", deathOrbs.isNotEmpty())
        println("[PASS] testDeathAndMassExplosion: Spawned ${deathOrbs.size} glowing death orbs upon snake death.")
    }

    @Test
    fun testFullGameEngineLoop() {
        val input = MockInputProvider(currentDir = Vector2(1f, 0.5f).normalized())
        val engine = GameEngine(input)

        var eventCount = 0
        var gameOverCount = 0
        engine.eventBus.subscribe { event ->
            eventCount++
            if (event is GameEvent.GameOver) {
                gameOverCount++
            }
        }

        engine.start()
        assertEquals("Engine state after start", GameState.RUNNING, engine.gameState)

        // Simulate 300 frames (5 seconds of 60 FPS physics updates)
        val dt = 1f / 60f
        for (frame in 1..300) {
            // Steering variation
            if (frame % 60 == 0) {
                input.currentDir = Vector2.fromAngle((frame * 0.05f).toFloat())
                input.boostActive = (frame % 120 == 0)
            }
            engine.step(dt)
        }

        val finalSnapshot = engine.latestSnapshot
        assertNotNull("Latest snapshot should be generated", finalSnapshot)
        assertTrue("Leaderboard should be populated", finalSnapshot!!.leaderboard.isNotEmpty())
        assertTrue("Total alive snakes should be valid", finalSnapshot.totalAliveSnakes > 0)
        assertTrue("Arena radius should be positive", finalSnapshot.arenaRadius > 0f)

        println("[PASS] testFullGameEngineLoop: Simulated 300 frames (Score=${finalSnapshot.playerScore}, Mass=${finalSnapshot.playerMass.toInt()}, Length=${finalSnapshot.playerLength}, Leaderboard entries=${finalSnapshot.leaderboard.size}).")
        engine.stop()
    }
}
