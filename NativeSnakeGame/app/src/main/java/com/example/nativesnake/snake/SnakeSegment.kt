package com.example.nativesnake.snake

import com.example.nativesnake.core.GameConfig
import com.example.nativesnake.shared.models.Vector2

/**
 * Individual body segment of a snake.
 */
data class SnakeSegment(
    var position: Vector2 = Vector2(),
    var radius: Float = GameConfig.BASE_SEGMENT_RADIUS,
    var angle: Float = 0f
) {
    fun copySegment(): SnakeSegment = SnakeSegment(position.copy(), radius, angle)
}
