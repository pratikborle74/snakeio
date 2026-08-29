package com.example.nativesnake.snake

import com.example.nativesnake.core.GameConfig
import kotlin.math.min

/**
 * Tracks mass, length, boost stamina, score, and dynamic speeds for a snake.
 */
class SnakeStats(
    var mass: Float = 100f,
    var kills: Int = 0,
    var score: Int = 0
) {
    val currentLength: Int
        get() = (GameConfig.INITIAL_SNAKE_LENGTH + (mass / 12f).toInt()).coerceAtLeast(GameConfig.INITIAL_SNAKE_LENGTH)

    val currentRadius: Float
        get() = min(
            GameConfig.BASE_SEGMENT_RADIUS + (mass * 0.008f),
            GameConfig.MAX_SEGMENT_RADIUS
        )

    val headRadius: Float
        get() = currentRadius * GameConfig.HEAD_RADIUS_MULTIPLIER

    fun addMass(amount: Float) {
        mass += amount
        score += (amount * GameConfig.SCORE_PER_MASS).toInt()
    }

    fun consumeBoostMass(amount: Float): Boolean {
        if (mass > GameConfig.MIN_MASS_TO_BOOST) {
            mass = (mass - amount).coerceAtLeast(GameConfig.MIN_MASS_TO_BOOST)
            return true
        }
        return false
    }

    fun recordKill() {
        kills++
        score += GameConfig.SCORE_PER_KILL
    }
}
