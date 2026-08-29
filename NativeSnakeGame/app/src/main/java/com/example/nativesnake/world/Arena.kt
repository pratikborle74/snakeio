package com.example.nativesnake.world

import com.example.nativesnake.core.GameConfig
import com.example.nativesnake.shared.models.Vector2

/**
 * Defines the circular arena geometry, center, radius, and boundary hazard calculations.
 */
class Arena(
    val radius: Float = GameConfig.ARENA_RADIUS
) {
    val center: Vector2 = Vector2.ZERO

    fun isOutOfBounds(position: Vector2, entityRadius: Float = 0f): Boolean {
        val distSq = position.lengthSquared()
        val limit = radius - entityRadius
        return distSq > limit * limit
    }

    fun getDistanceToBoundary(position: Vector2): Float {
        return radius - position.length()
    }
}
