package com.example.nativesnake.snake

import com.example.nativesnake.core.GameConfig
import com.example.nativesnake.food.FoodManager
import com.example.nativesnake.shared.events.GameEvent
import com.example.nativesnake.shared.events.GameEventBus
import com.example.nativesnake.shared.models.SnakeState

/**
 * System responsible for updating physics, kinematics, boosting, and state transitions of all snakes.
 */
class SnakeSystem(
    private val eventBus: GameEventBus,
    private val foodManager: FoodManager
) {

    fun update(snakes: List<Snake>, deltaTime: Float) {
        val now = System.currentTimeMillis()

        for (snake in snakes) {
            if (snake.state == SnakeState.DEAD) continue

            // 1. Poll input
            snake.controller.pollInput()

            // 2. Determine boost state & speed
            val wantsBoost = snake.controller.isBoostRequested
            val canBoost = snake.stats.mass > GameConfig.MIN_MASS_TO_BOOST
            val isBoosting = wantsBoost && canBoost

            if (isBoosting) {
                snake.state = SnakeState.BOOSTING
                snake.stats.consumeBoostMass(GameConfig.BOOST_ENERGY_DRAIN_PER_SEC * deltaTime)

                // Eject mass pellet behind tail periodically
                if (now - snake.lastBoostDropTimeMs > GameConfig.BOOST_MASS_DROP_INTERVAL_MS) {
                    snake.lastBoostDropTimeMs = now
                    val tail = snake.segments.lastOrNull()
                    if (tail != null) {
                        foodManager.spawnBoostDroplet(tail.position, snake.primaryColor)
                    }
                }
            } else {
                snake.state = SnakeState.ALIVE
            }

            val currentSpeed = if (isBoosting) GameConfig.BOOST_SPEED else GameConfig.BASE_SPEED
            val currentTurnSpeed = if (isBoosting) GameConfig.BOOST_TURN_SPEED else GameConfig.BASE_TURN_SPEED

            // 3. Angular steering
            val targetAngle = snake.controller.targetDirection.angle()
            snake.headingAngle = snake.movement.updateHeadAngle(
                currentAngle = snake.headingAngle,
                targetAngle = targetAngle,
                turnSpeed = currentTurnSpeed,
                deltaTime = deltaTime
            )

            // 4. Advance head position
            if (snake.segments.isNotEmpty()) {
                val newHeadPos = snake.movement.advanceHead(
                    headPos = snake.segments[0].position,
                    angle = snake.headingAngle,
                    speed = currentSpeed,
                    deltaTime = deltaTime
                )
                snake.segments[0].position = newHeadPos
                snake.segments[0].angle = snake.headingAngle
                snake.segments[0].radius = snake.stats.headRadius

                // 5. Update trailing segments
                snake.movement.updateTrailingSegments(
                    segments = snake.segments,
                    targetLength = snake.stats.currentLength,
                    segmentDistance = GameConfig.SEGMENT_DISTANCE,
                    segmentRadius = snake.stats.currentRadius
                )
            }

            eventBus.publish(GameEvent.ScoreUpdated(snake.id, snake.stats.score, snake.stats.currentLength))
        }
    }
}
