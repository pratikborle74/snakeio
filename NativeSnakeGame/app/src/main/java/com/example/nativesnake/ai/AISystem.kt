package com.example.nativesnake.ai

import com.example.nativesnake.food.FoodManager
import com.example.nativesnake.shared.models.SnakeState
import com.example.nativesnake.snake.Snake
import com.example.nativesnake.world.Arena

/**
 * System coordinating decision cycles and sensory queries for all non-player bot snakes.
 */
class AISystem(
    private val arena: Arena,
    private val foodManager: FoodManager
) {

    fun update(snakes: List<Snake>, deltaTime: Float) {
        val aliveSnakes = snakes.filter { it.state != SnakeState.DEAD }

        for (snake in aliveSnakes) {
            if (snake.isPlayer) continue

            val aiProvider = snake.controller.inputProvider as? AIController ?: continue

            aiProvider.computeNextAction(
                self = snake,
                arena = arena,
                nearbySnakes = aliveSnakes,
                nearbyFood = foodManager.activeFoods,
                deltaTime = deltaTime
            )
        }
    }
}
