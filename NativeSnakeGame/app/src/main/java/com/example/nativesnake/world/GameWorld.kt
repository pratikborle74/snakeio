package com.example.nativesnake.world

import com.example.nativesnake.food.FoodManager
import com.example.nativesnake.shared.interfaces.InputProvider
import com.example.nativesnake.snake.Snake
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Container representing the global game environment, entities, and arena.
 */
class GameWorld(
    val arena: Arena = Arena(),
    val foodManager: FoodManager = FoodManager()
) {
    val spawnSystem = SpawnSystem(arena)
    val snakes = CopyOnWriteArrayList<Snake>()
    var playerSnake: Snake? = null

    fun initialize(playerInputProvider: InputProvider, botCount: Int) {
        snakes.clear()
        foodManager.initialize()

        // Create player
        val player = spawnSystem.createPlayerSnake(playerInputProvider)
        playerSnake = player
        snakes.add(player)

        // Create AI bots
        for (i in 0 until botCount) {
            val bot = spawnSystem.createBotSnake(snakes, i)
            snakes.add(bot)
        }
    }

    fun respawnBot(bot: Snake, nameIndex: Int) {
        val pos = spawnSystem.findSafeSpawnPosition(snakes)
        val angle = (Math.random() * Math.PI * 2).toFloat()
        bot.stats.mass = 100f
        bot.initialize(pos, angle)
    }

    fun clear() {
        snakes.clear()
        foodManager.clear()
        playerSnake = null
    }
}
