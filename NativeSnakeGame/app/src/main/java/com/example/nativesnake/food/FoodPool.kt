package com.example.nativesnake.food

import java.util.ArrayDeque

/**
 * High-performance object pool for Food entities preventing heap allocations during gameplay.
 */
class FoodPool(initialCapacity: Int = 1200) {

    private val pool = ArrayDeque<Food>(initialCapacity)

    init {
        for (i in 0 until initialCapacity) {
            pool.add(Food(active = false))
        }
    }

    fun obtain(): Food {
        val food = if (pool.isNotEmpty()) pool.poll() else Food(active = false)
        food.active = true
        return food
    }

    fun recycle(food: Food) {
        food.active = false
        pool.offer(food)
    }

    fun clear() {
        pool.clear()
    }
}
