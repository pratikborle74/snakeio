package com.example.nativesnake.snake

import com.example.nativesnake.core.GameConfig
import com.example.nativesnake.shared.models.Vector2
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Handles realistic slithering physics, angular steering, and trailing body constraint updates.
 */
class SnakeMovement {

    /**
     * Steers head angle towards target angle respecting max angular velocity.
     */
    fun updateHeadAngle(
        currentAngle: Float,
        targetAngle: Float,
        turnSpeed: Float,
        deltaTime: Float
    ): Float {
        var diff = (targetAngle - currentAngle) % (2f * PI.toFloat())
        if (diff < -PI.toFloat()) diff += 2f * PI.toFloat()
        if (diff > PI.toFloat()) diff -= 2f * PI.toFloat()

        val maxStep = turnSpeed * deltaTime
        val delta = diff.coerceIn(-maxStep, maxStep)
        return (currentAngle + delta) % (2f * PI.toFloat())
    }

    /**
     * Advances the head position based on current angle, speed, and delta time.
     */
    fun advanceHead(
        headPos: Vector2,
        angle: Float,
        speed: Float,
        deltaTime: Float
    ): Vector2 {
        val velocity = Vector2(
            cos(angle) * speed * deltaTime,
            sin(angle) * speed * deltaTime
        )
        return headPos + velocity
    }

    /**
     * Updates trailing segments to maintain smooth distance constraints behind previous segments.
     */
    fun updateTrailingSegments(
        segments: MutableList<SnakeSegment>,
        targetLength: Int,
        segmentDistance: Float,
        segmentRadius: Float
    ) {
        if (segments.isEmpty()) return

        // Adjust segment count to match target length
        while (segments.size < targetLength) {
            val last = segments.last()
            segments.add(SnakeSegment(last.position.copy(), segmentRadius, last.angle))
        }
        while (segments.size > targetLength && segments.size > 2) {
            segments.removeAt(segments.lastIndex)
        }

        // Apply distance constraint along the chain
        for (i in 1 until segments.size) {
            val leader = segments[i - 1]
            val follower = segments[i]

            val dir = leader.position - follower.position
            val dist = dir.length()

            if (dist > 0.001f) {
                val moveDist = dist - segmentDistance
                if (moveDist > 0f) {
                    val norm = dir / dist
                    follower.position.plusAssign(norm * moveDist)
                }
                follower.angle = atan2(dir.y, dir.x)
            }
            follower.radius = segmentRadius
        }
    }
}
