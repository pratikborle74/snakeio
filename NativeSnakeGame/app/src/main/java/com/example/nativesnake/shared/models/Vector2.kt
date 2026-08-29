package com.example.nativesnake.shared.models

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * High-performance 2D Vector representation for game mathematics and physics.
 */
data class Vector2(
    var x: Float = 0f,
    var y: Float = 0f
) {
    operator fun plus(other: Vector2): Vector2 = Vector2(x + other.x, y + other.y)

    operator fun minus(other: Vector2): Vector2 = Vector2(x - other.x, y - other.y)

    operator fun times(scalar: Float): Vector2 = Vector2(x * scalar, y * scalar)

    operator fun div(scalar: Float): Vector2 {
        if (scalar == 0f) return Vector2(0f, 0f)
        return Vector2(x / scalar, y / scalar)
    }

    operator fun unaryMinus(): Vector2 = Vector2(-x, -y)

    fun plusAssign(other: Vector2) {
        x += other.x
        y += other.y
    }

    fun minusAssign(other: Vector2) {
        x -= other.x
        y -= other.y
    }

    fun timesAssign(scalar: Float) {
        x *= scalar
        y *= scalar
    }

    fun lengthSquared(): Float = x * x + y * y

    fun length(): Float = sqrt(lengthSquared())

    fun distanceTo(other: Vector2): Float = (this - other).length()

    fun distanceSquaredTo(other: Vector2): Float = (this - other).lengthSquared()

    fun normalized(): Vector2 {
        val len = length()
        return if (len > 0.00001f) Vector2(x / len, y / len) else Vector2(0f, 0f)
    }

    fun normalize(): Vector2 {
        val len = length()
        if (len > 0.00001f) {
            x /= len
            y /= len
        } else {
            x = 0f
            y = 0f
        }
        return this
    }

    fun dot(other: Vector2): Float = x * other.x + y * other.y

    fun angle(): Float = atan2(y, x)

    fun angleDegrees(): Float = Math.toDegrees(angle().toDouble()).toFloat()

    fun rotated(radians: Float): Vector2 {
        val cosA = cos(radians)
        val sinA = sin(radians)
        return Vector2(
            x * cosA - y * sinA,
            x * sinA + y * cosA
        )
    }

    fun lerp(target: Vector2, t: Float): Vector2 {
        val clampedT = t.coerceIn(0f, 1f)
        return Vector2(
            x + (target.x - x) * clampedT,
            y + (target.y - y) * clampedT
        )
    }

    fun set(newX: Float, newY: Float): Vector2 {
        x = newX
        y = newY
        return this
    }

    fun copy(): Vector2 = Vector2(x, y)

    companion object {
        val ZERO: Vector2 get() = Vector2(0f, 0f)
        val UP: Vector2 get() = Vector2(0f, -1f)
        val DOWN: Vector2 get() = Vector2(0f, 1f)
        val LEFT: Vector2 get() = Vector2(-1f, 0f)
        val RIGHT: Vector2 get() = Vector2(1f, 0f)

        fun fromAngle(angleRadians: Float, length: Float = 1f): Vector2 {
            return Vector2(cos(angleRadians) * length, sin(angleRadians) * length)
        }

        fun distance(a: Vector2, b: Vector2): Float = a.distanceTo(b)
    }
}
