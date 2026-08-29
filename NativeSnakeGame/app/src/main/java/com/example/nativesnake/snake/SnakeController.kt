package com.example.nativesnake.snake

import com.example.nativesnake.shared.interfaces.InputProvider
import com.example.nativesnake.shared.models.Vector2

/**
 * Bridges an InputProvider (Touch or AI) with snake steering mechanics.
 */
class SnakeController(
    var inputProvider: InputProvider
) {
    var targetDirection: Vector2 = Vector2.RIGHT
        private set

    var isBoostRequested: Boolean = false
        private set

    fun pollInput() {
        val dir = inputProvider.getDirection()
        if (dir.lengthSquared() > 0.001f) {
            targetDirection = dir.normalized()
        }
        isBoostRequested = inputProvider.isBoostActive()
    }
}
