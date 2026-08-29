package com.example.nativesnake.ai

import com.example.nativesnake.core.GameConfig
import com.example.nativesnake.food.Food
import com.example.nativesnake.shared.interfaces.InputProvider
import com.example.nativesnake.shared.models.Vector2
import com.example.nativesnake.snake.Snake
import com.example.nativesnake.world.Arena
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Autonomous AI input provider utilizing sensor rays and spatial perception.
 */
class AIController : InputProvider {

    private var currentDirection: Vector2 = Vector2.RIGHT
    private var boostActive: Boolean = false
    private var wanderAngle: Float = Random.nextFloat() * Math.PI.toFloat() * 2f
    private var changeTimer: Float = 0f

    override fun getDirection(): Vector2 = currentDirection

    override fun isBoostActive(): Boolean = boostActive

    override fun reset() {
        wanderAngle = Random.nextFloat() * Math.PI.toFloat() * 2f
        currentDirection = Vector2.fromAngle(wanderAngle)
        boostActive = false
    }

    fun computeNextAction(
        self: Snake,
        arena: Arena,
        nearbySnakes: List<Snake>,
        nearbyFood: List<Food>,
        deltaTime: Float
    ) {
        val headPos = self.headPosition
        changeTimer += deltaTime

        // 1. Check arena boundary danger (highest priority)
        val distFromCenter = headPos.length()
        val boundaryDangerDistance = GameConfig.ARENA_RADIUS - 300f
        if (distFromCenter > boundaryDangerDistance) {
            // Steer back towards center
            val toCenter = (-headPos).normalized()
            currentDirection = toCenter
            boostActive = false
            return
        }

        // 2. Obstacle avoidance (other snake bodies)
        var avoidanceVector = Vector2.ZERO
        var threatCount = 0

        for (other in nearbySnakes) {
            for (i in 0 until other.segments.size step 2) {
                val seg = other.segments[i]
                if (other.id == self.id && i < 6) continue

                val dist = headPos.distanceTo(seg.position)
                val safeDist = self.stats.headRadius + seg.radius + 70f
                if (dist < safeDist && dist > 0.001f) {
                    val push = (headPos - seg.position).normalized() / dist
                    avoidanceVector.plusAssign(push)
                    threatCount++
                }
            }
        }

        if (threatCount > 0) {
            currentDirection = avoidanceVector.normalized()
            boostActive = self.stats.mass > 50f && Random.nextFloat() < 0.3f
            return
        }

        // 3. Food seeking behavior
        var nearestFood: Food? = null
        var bestScore = -1f

        for (food in nearbyFood) {
            if (!food.active) continue
            val dist = headPos.distanceTo(food.position)
            if (dist < 400f) {
                // Score depends on mass and proximity
                val score = (food.massValue * 100f) / (dist + 10f)
                if (score > bestScore) {
                    bestScore = score
                    nearestFood = food
                }
            }
        }

        if (nearestFood != null) {
            val toFood = (nearestFood.position - headPos).normalized()
            currentDirection = toFood
            boostActive = nearestFood.isOrb && bestScore > 5f && self.stats.mass > 60f
            return
        }

        // 4. Ambient Wander behavior
        if (changeTimer > 1.5f + Random.nextFloat()) {
            changeTimer = 0f
            wanderAngle += (Random.nextFloat() - 0.5f) * 1.5f
            currentDirection = Vector2(cos(wanderAngle), sin(wanderAngle))
            boostActive = false
        }
    }
}
