package com.example.nativesnake.food

import com.example.nativesnake.core.GameColor
import com.example.nativesnake.core.GameConfig
import com.example.nativesnake.shared.models.Vector2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Spawns ambient food pellets distributed uniformly across the arena.
 */
class FoodSpawner(
    private val pool: FoodPool
) {
    private val neonColors = intArrayOf(
        GameColor.PINK,
        GameColor.CYAN,
        GameColor.YELLOW,
        GameColor.MINT,
        GameColor.PURPLE,
        GameColor.ORANGE
    )

    fun spawnAmbientFood(count: Int, activeFoodList: MutableList<Food>) {
        val safeRadius = GameConfig.ARENA_RADIUS - 100f

        for (i in 0 until count) {
            val r = sqrt(Random.nextFloat()) * safeRadius
            val theta = Random.nextFloat() * 2f * Math.PI.toFloat()
            val pos = Vector2(r * cos(theta), r * sin(theta))

            val food = pool.obtain()
            val color = neonColors[Random.nextInt(neonColors.size)]
            val mass = 2f + Random.nextFloat() * 3f
            val radius = GameConfig.BASE_FOOD_RADIUS * (0.8f + mass * 0.1f)

            food.reset(pos, radius, mass, color, orb = false)
            activeFoodList.add(food)
        }
    }

    fun spawnDeathOrb(position: Vector2, color: Int, mass: Float): Food {
        val food = pool.obtain()
        val radius = GameConfig.ORB_FOOD_RADIUS * (0.9f + (mass / 20f).coerceAtMost(2f))
        food.reset(position, radius, mass, color, orb = true)
        return food
    }

    fun spawnBoostPellet(position: Vector2, color: Int): Food {
        val food = pool.obtain()
        food.reset(position, GameConfig.BASE_FOOD_RADIUS * 0.9f, 1.2f, color, orb = false)
        return food
    }
}
