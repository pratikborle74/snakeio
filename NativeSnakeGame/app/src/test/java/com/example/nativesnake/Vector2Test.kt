package com.example.nativesnake

import com.example.nativesnake.shared.models.Vector2
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sqrt

class Vector2Test {

    private val epsilon = 0.0001f

    @Test
    fun testVectorAddition() {
        val v1 = Vector2(3f, 4f)
        val v2 = Vector2(1f, 2f)
        val result = v1 + v2
        assertEquals(4f, result.x, epsilon)
        assertEquals(6f, result.y, epsilon)
    }

    @Test
    fun testVectorSubtraction() {
        val v1 = Vector2(5f, 7f)
        val v2 = Vector2(2f, 3f)
        val result = v1 - v2
        assertEquals(3f, result.x, epsilon)
        assertEquals(4f, result.y, epsilon)
    }

    @Test
    fun testVectorScalarMultiplication() {
        val v = Vector2(2f, -3f)
        val result = v * 3f
        assertEquals(6f, result.x, epsilon)
        assertEquals(-9f, result.y, epsilon)
    }

    @Test
    fun testVectorLengthAndNormalization() {
        val v = Vector2(3f, 4f)
        assertEquals(5f, v.length(), epsilon)
        assertEquals(25f, v.lengthSquared(), epsilon)

        val normalized = v.normalized()
        assertEquals(1f, normalized.length(), epsilon)
        assertEquals(0.6f, normalized.x, epsilon)
        assertEquals(0.8f, normalized.y, epsilon)
    }

    @Test
    fun testVectorDistance() {
        val a = Vector2(0f, 0f)
        val b = Vector2(3f, 4f)
        assertEquals(5f, a.distanceTo(b), epsilon)
        assertEquals(25f, a.distanceSquaredTo(b), epsilon)
    }

    @Test
    fun testVectorDotProduct() {
        val a = Vector2(1f, 0f)
        val b = Vector2(0f, 1f)
        assertEquals(0f, a.dot(b), epsilon)

        val c = Vector2(2f, 3f)
        val d = Vector2(4f, 5f)
        assertEquals(23f, c.dot(d), epsilon) // 2*4 + 3*5 = 8 + 15 = 23
    }

    @Test
    fun testVectorLerp() {
        val start = Vector2(0f, 0f)
        val end = Vector2(10f, 20f)
        val mid = start.lerp(end, 0.5f)
        assertEquals(5f, mid.x, epsilon)
        assertEquals(10f, mid.y, epsilon)
    }

    @Test
    fun testFromAngle() {
        val right = Vector2.fromAngle(0f)
        assertEquals(1f, right.x, epsilon)
        assertEquals(0f, right.y, epsilon)

        val up = Vector2.fromAngle((PI / 2).toFloat())
        assertEquals(0f, up.x, epsilon)
        assertEquals(1f, up.y, epsilon)
    }
}
