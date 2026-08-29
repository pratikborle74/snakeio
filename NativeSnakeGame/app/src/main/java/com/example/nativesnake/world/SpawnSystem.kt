package com.example.nativesnake.world

import com.example.nativesnake.ai.AIController
import com.example.nativesnake.core.GameColor
import com.example.nativesnake.core.GameConfig
import com.example.nativesnake.shared.interfaces.InputProvider
import com.example.nativesnake.shared.models.Vector2
import com.example.nativesnake.snake.Snake
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Handles safe spawning, respawning, and palette generation for player and AI snakes.
 */
class SpawnSystem(
    private val arena: Arena
) {
    private val botNames = listOf(
        "Viper", "Cobretti", "SlitherX", "NeonDrifter",
        "PythonKing", "ShadowFang", "GigaWorm", "Hydra",
        "ApexCobra", "Venomous", "TitanBoa", "Echo"
    )

    private val colorPalettes = listOf(
        Triple(GameColor.rgb(0, 229, 255), GameColor.rgb(0, 150, 200), GameColor.argb(130, 0, 229, 255)), // Cyan
        Triple(GameColor.rgb(255, 64, 129), GameColor.rgb(200, 30, 90), GameColor.argb(130, 255, 64, 129)), // Pink
        Triple(GameColor.rgb(255, 234, 0), GameColor.rgb(210, 180, 0), GameColor.argb(130, 255, 234, 0)), // Yellow
        Triple(GameColor.rgb(179, 136, 255), GameColor.rgb(130, 90, 200), GameColor.argb(130, 179, 136, 255)), // Purple
        Triple(GameColor.rgb(255, 110, 64), GameColor.rgb(200, 70, 30), GameColor.argb(130, 255, 110, 64)), // Orange
        Triple(GameColor.rgb(105, 240, 174), GameColor.rgb(50, 190, 120), GameColor.argb(130, 105, 240, 174)) // Mint
    )

    fun createPlayerSnake(inputProvider: InputProvider): Snake {
        val snake = Snake(
            name = "Player",
            isPlayer = true,
            inputProvider = inputProvider,
            primaryColor = GameColor.rgb(0, 255, 150),
            secondaryColor = GameColor.rgb(0, 180, 100),
            glowColor = GameColor.argb(160, 0, 255, 150)
        )
        val pos = findSafeSpawnPosition(emptyList())
        val angle = Random.nextFloat() * Math.PI.toFloat() * 2f
        snake.initialize(pos, angle, GameConfig.INITIAL_SNAKE_LENGTH)
        return snake
    }

    fun createBotSnake(existingSnakes: List<Snake>, nameIndex: Int): Snake {
        val name = botNames[nameIndex % botNames.size]
        val palette = colorPalettes[nameIndex % colorPalettes.size]
        val aiProvider = AIController()

        val bot = Snake(
            name = name,
            isPlayer = false,
            inputProvider = aiProvider,
            primaryColor = palette.first,
            secondaryColor = palette.second,
            glowColor = palette.third
        )

        val pos = findSafeSpawnPosition(existingSnakes)
        val angle = Random.nextFloat() * Math.PI.toFloat() * 2f
        bot.initialize(pos, angle, GameConfig.INITIAL_SNAKE_LENGTH)
        return bot
    }

    fun findSafeSpawnPosition(existingSnakes: List<Snake>): Vector2 {
        val maxSpawnRadius = arena.radius * 0.75f

        for (attempt in 0 until 10) {
            val r = sqrt(Random.nextFloat()) * maxSpawnRadius
            val theta = Random.nextFloat() * 2f * Math.PI.toFloat()
            val candidate = Vector2(r * cos(theta), r * sin(theta))

            var safe = true
            for (snake in existingSnakes) {
                if (snake.headPosition.distanceTo(candidate) < 350f) {
                    safe = false
                    break
                }
            }
            if (safe) return candidate
        }

        return Vector2.ZERO
    }
}
