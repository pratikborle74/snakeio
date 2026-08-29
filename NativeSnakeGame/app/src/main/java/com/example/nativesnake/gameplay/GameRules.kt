package com.example.nativesnake.gameplay

import com.example.nativesnake.core.GameConfig
import com.example.nativesnake.snake.Snake

/**
 * Encapsulates game balancing rules, boost thresholds, and scoring multipliers.
 */
class GameRules {

    fun canBoost(snake: Snake): Boolean {
        return snake.stats.mass > GameConfig.MIN_MASS_TO_BOOST
    }

    fun calculateMassToLength(mass: Float): Int {
        return (GameConfig.INITIAL_SNAKE_LENGTH + (mass / 12f).toInt()).coerceAtLeast(GameConfig.INITIAL_SNAKE_LENGTH)
    }

    fun calculateRank(player: Snake, allSnakes: List<Snake>): Int {
        val sorted = allSnakes.sortedByDescending { it.stats.mass }
        val index = sorted.indexOfFirst { it.id == player.id }
        return if (index != -1) index + 1 else allSnakes.size
    }
}
