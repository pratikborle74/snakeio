package com.example.nativesnake.food

import com.example.nativesnake.core.GameColor
import com.example.nativesnake.core.GameConfig
import com.example.nativesnake.shared.models.Vector2
import java.util.concurrent.atomic.AtomicLong

/**
 * Consumable food orb item scattered across the arena or dropped by snakes.
 */
data class Food(
    var id: Long = nextId.getAndIncrement(),
    var position: Vector2 = Vector2(),
    var radius: Float = GameConfig.BASE_FOOD_RADIUS,
    var massValue: Float = 2.5f,
    var color: Int = GameColor.rgb(255, 215, 0),
    var isOrb: Boolean = false,
    var active: Boolean = true,
    var pulsePhase: Float = 0f
) {
    fun reset(
        newPos: Vector2,
        newRadius: Float,
        newMass: Float,
        newColor: Int,
        orb: Boolean
    ) {
        position.set(newPos.x, newPos.y)
        radius = newRadius
        massValue = newMass
        color = newColor
        isOrb = orb
        active = true
        pulsePhase = (Math.random() * Math.PI * 2).toFloat()
    }

    companion object {
        private val nextId = AtomicLong(1L)
    }
}
