package com.example.nativesnake.gameplay

import com.example.nativesnake.core.GameConfig
import com.example.nativesnake.food.FoodManager
import com.example.nativesnake.shared.events.GameEvent
import com.example.nativesnake.shared.events.GameEventBus
import com.example.nativesnake.shared.models.SnakeState
import com.example.nativesnake.snake.Snake
import com.example.nativesnake.world.GameWorld

/**
 * Handles mortality effects, mass conversion to glowing orbs, and bot respawning schedules.
 */
class DeathSystem(
    private val world: GameWorld,
    private val foodManager: FoodManager,
    private val eventBus: GameEventBus
) {
    private data class RespawnSchedule(val bot: Snake, val respawnAtMs: Long, val index: Int)
    private val pendingRespawns = ArrayList<RespawnSchedule>()
    private var botCounter = 0

    init {
        eventBus.subscribe { event ->
            if (event is GameEvent.SnakeDied) {
                handleSnakeDeath(event.snake)
            }
        }
    }

    private fun handleSnakeDeath(snake: Snake) {
        val segmentPositions = snake.segments.map { it.position.copy() }
        foodManager.spawnDeathOrbs(segmentPositions, snake.primaryColor, snake.stats.mass)

        if (snake.isPlayer) {
            eventBus.publish(GameEvent.GameOver)
        } else {
            botCounter++
            pendingRespawns.add(
                RespawnSchedule(
                    bot = snake,
                    respawnAtMs = System.currentTimeMillis() + GameConfig.BOT_RESPAWN_DELAY_MS,
                    index = botCounter
                )
            )
        }
    }

    fun update() {
        val now = System.currentTimeMillis()
        val iterator = pendingRespawns.iterator()

        while (iterator.hasNext()) {
            val scheduled = iterator.next()
            if (now >= scheduled.respawnAtMs) {
                world.respawnBot(scheduled.bot, scheduled.index)
                scheduled.bot.state = SnakeState.ALIVE
                eventBus.publish(GameEvent.SnakeSpawned(scheduled.bot))
                iterator.remove()
            }
        }
    }
}
