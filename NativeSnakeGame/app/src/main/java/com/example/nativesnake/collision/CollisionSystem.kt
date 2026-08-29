package com.example.nativesnake.collision

import com.example.nativesnake.core.GameConfig
import com.example.nativesnake.food.Food
import com.example.nativesnake.food.FoodManager
import com.example.nativesnake.shared.events.GameEvent
import com.example.nativesnake.shared.events.GameEventBus
import com.example.nativesnake.shared.models.SnakeState
import com.example.nativesnake.shared.models.Vector2
import com.example.nativesnake.snake.Snake
import com.example.nativesnake.snake.SnakeSegment
import com.example.nativesnake.world.Arena

/**
 * Encapsulates segment information for collision resolution.
 */
data class SegmentCollisionEntry(
    val snake: Snake,
    val segmentIndex: Int,
    val segment: SnakeSegment
)

/**
 * Handles fast broadphase and narrowphase collision checks for snakes, food, and boundary hazards.
 */
class CollisionSystem(
    private val arena: Arena,
    private val foodManager: FoodManager,
    private val eventBus: GameEventBus
) {
    private val segmentGrid = SpatialGrid<SegmentCollisionEntry>(GameConfig.GRID_CELL_SIZE)
    private val foodGrid = SpatialGrid<Food>(GameConfig.GRID_CELL_SIZE)

    private val querySegmentBuffer = ArrayList<SegmentCollisionEntry>(64)
    private val queryFoodBuffer = ArrayList<Food>(64)

    @Synchronized
    fun checkCollisions(snakes: List<Snake>) {
        // 1. Rebuild spatial grids
        segmentGrid.clear()
        foodGrid.clear()

        for (snake in snakes) {
            if (snake.state == SnakeState.DEAD) continue
            for (i in 0 until snake.segments.size) {
                val seg = snake.segments[i]
                segmentGrid.insert(seg.position, SegmentCollisionEntry(snake, i, seg))
            }
        }

        for (food in foodManager.activeFoods) {
            foodGrid.insert(food.position, food)
        }

        // 2. Resolve collisions per alive snake
        for (snake in snakes) {
            if (snake.state == SnakeState.DEAD || snake.segments.isEmpty()) continue

            val head = snake.segments[0]
            val headRadius = snake.stats.headRadius

            // A. Boundary collision check
            if (arena.isOutOfBounds(head.position, headRadius)) {
                killSnake(snake, null, head.position)
                continue
            }

            // B. Food collection check
            queryFoodBuffer.clear()
            foodGrid.queryRange(head.position, headRadius + GameConfig.ORB_FOOD_RADIUS, queryFoodBuffer)

            for (food in queryFoodBuffer) {
                if (!food.active) continue
                val minDist = headRadius + food.radius
                if (head.position.distanceSquaredTo(food.position) <= minDist * minDist) {
                    snake.stats.addMass(food.massValue)
                    foodManager.consumeFood(food)
                    eventBus.publish(GameEvent.FoodEaten(snake, food))
                }
            }

            // C. Head-to-body collision check
            querySegmentBuffer.clear()
            segmentGrid.queryRange(head.position, headRadius + GameConfig.MAX_SEGMENT_RADIUS, querySegmentBuffer)

            for (entry in querySegmentBuffer) {
                // Ignore collision with own head or immediate neck segments
                if (entry.snake.id == snake.id && entry.segmentIndex < 4) {
                    continue
                }

                // If colliding with another snake's head
                if (entry.snake.id != snake.id && entry.segmentIndex == 0) {
                    // Head-on collision: larger mass wins, or both die if equal
                    val distSq = head.position.distanceSquaredTo(entry.segment.position)
                    val combinedRadius = headRadius + entry.segment.radius
                    if (distSq <= combinedRadius * combinedRadius * 0.8f) {
                        if (snake.stats.mass < entry.snake.stats.mass) {
                            killSnake(snake, entry.snake, head.position)
                            break
                        }
                    }
                    continue
                }

                // Colliding with body segment
                val distSq = head.position.distanceSquaredTo(entry.segment.position)
                val combinedRadius = headRadius + entry.segment.radius
                // Slightly forgiving threshold for smoother gameplay
                val hitDistance = combinedRadius * 0.85f

                if (distSq <= hitDistance * hitDistance) {
                    val killer = if (entry.snake.id != snake.id) entry.snake else null
                    killSnake(snake, killer, head.position)
                    break
                }
            }
        }
    }

    private fun killSnake(snake: Snake, killer: Snake?, deathPos: Vector2) {
        snake.state = SnakeState.DEAD
        killer?.stats?.recordKill()
        eventBus.publish(GameEvent.SnakeDied(snake, killer, deathPos))
    }
}
