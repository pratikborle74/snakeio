package com.example.nativesnake.snake

import com.example.nativesnake.core.GameColor
import com.example.nativesnake.core.GameConfig
import com.example.nativesnake.shared.interfaces.InputProvider
import com.example.nativesnake.shared.models.SnakeState
import com.example.nativesnake.shared.models.Vector2
import java.util.concurrent.atomic.AtomicLong

/**
 * Snake entity representing either the human player or an AI bot.
 */
class Snake(
    val id: Long = nextId.getAndIncrement(),
    val name: String,
    val isPlayer: Boolean = false,
    inputProvider: InputProvider,
    val primaryColor: Int = GameColor.rgb(0, 230, 118),
    val secondaryColor: Int = GameColor.rgb(0, 180, 80),
    val glowColor: Int = GameColor.argb(120, 0, 255, 140)
) {
    val stats = SnakeStats()
    val controller = SnakeController(inputProvider)
    val movement = SnakeMovement()

    var state: SnakeState = SnakeState.ALIVE
    var headingAngle: Float = 0f
    val segments = ArrayList<SnakeSegment>()

    val headPosition: Vector2
        get() = if (segments.isNotEmpty()) segments[0].position else Vector2.ZERO

    val headSegment: SnakeSegment?
        get() = segments.firstOrNull()

    var lastBoostDropTimeMs: Long = 0L

    fun initialize(startPos: Vector2, startAngle: Float, initialSegments: Int = GameConfig.INITIAL_SNAKE_LENGTH) {
        segments.clear()
        headingAngle = startAngle
        val radius = stats.currentRadius

        for (i in 0 until initialSegments) {
            val offset = Vector2.fromAngle(startAngle + Math.PI.toFloat(), i * GameConfig.SEGMENT_DISTANCE)
            segments.add(SnakeSegment(startPos + offset, radius, startAngle))
        }
        state = SnakeState.ALIVE
    }

    companion object {
        private val nextId = AtomicLong(1L)
    }
}
