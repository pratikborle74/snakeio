package com.example.nativesnake.food

import com.example.nativesnake.core.GameConfig
import com.example.nativesnake.shared.models.Vector2
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Manages active food entities in the arena, food replenishing, and recycling.
 */
class FoodManager {

    private val pool = FoodPool()
    private val spawner = FoodSpawner(pool)
    val activeFoods = CopyOnWriteArrayList<Food>()

    private var spawnAccumulator: Float = 0f

    fun initialize() {
        activeFoods.clear()
        val initialList = mutableListOf<Food>()
        spawner.spawnAmbientFood(GameConfig.MIN_FOOD_COUNT, initialList)
        activeFoods.addAll(initialList)
    }

    fun update(deltaTime: Float) {
        // Animate food pulse
        for (food in activeFoods) {
            food.pulsePhase = (food.pulsePhase + deltaTime * 3f) % (Math.PI.toFloat() * 2f)
        }

        // Replenish food if under max limit
        if (activeFoods.size < GameConfig.MAX_FOOD_COUNT) {
            spawnAccumulator += deltaTime * GameConfig.AMBIENT_FOOD_SPAWN_PER_SEC
            val toSpawn = spawnAccumulator.toInt()
            if (toSpawn > 0) {
                spawnAccumulator -= toSpawn
                val newFoods = mutableListOf<Food>()
                spawner.spawnAmbientFood(toSpawn, newFoods)
                activeFoods.addAll(newFoods)
            }
        }
    }

    fun spawnBoostDroplet(position: Vector2, color: Int) {
        val droplet = spawner.spawnBoostPellet(position, color)
        activeFoods.add(droplet)
    }

    fun spawnDeathOrbs(positions: List<Vector2>, color: Int, totalMass: Float) {
        if (positions.isEmpty()) return
        val massPerOrb = (totalMass * 0.8f / positions.size).coerceAtLeast(3f)

        for (pos in positions) {
            val orb = spawner.spawnDeathOrb(pos, color, massPerOrb)
            activeFoods.add(orb)
        }
    }

    fun consumeFood(food: Food) {
        if (activeFoods.remove(food)) {
            pool.recycle(food)
        }
    }

    fun clear() {
        for (food in activeFoods) {
            pool.recycle(food)
        }
        activeFoods.clear()
        pool.clear()
    }
}
