package com.example.nativesnake.collision

import com.example.nativesnake.core.GameConfig
import com.example.nativesnake.shared.models.Vector2
import kotlin.math.floor

/**
 * High performance 2D Spatial Hash Grid for broadphase collision detection and neighbor queries.
 */
class SpatialGrid<T>(
    private val cellSize: Float = GameConfig.GRID_CELL_SIZE
) {
    private val grid = HashMap<Long, ArrayList<T>>()

    private fun hash(cellX: Int, cellY: Int): Long {
        return (cellX.toLong() and 0xFFFFFFFFL) or ((cellY.toLong() and 0xFFFFFFFFL) shl 32)
    }

    private fun getCellCoord(coord: Float): Int = floor(coord / cellSize).toInt()

    fun clear() {
        grid.clear()
    }

    fun insert(position: Vector2, item: T) {
        val cx = getCellCoord(position.x)
        val cy = getCellCoord(position.y)
        val key = hash(cx, cy)
        grid.getOrPut(key) { ArrayList() }.add(item)
    }

    fun queryRange(position: Vector2, radius: Float, result: MutableList<T>) {
        val minX = getCellCoord(position.x - radius)
        val maxX = getCellCoord(position.x + radius)
        val minY = getCellCoord(position.y - radius)
        val maxY = getCellCoord(position.y + radius)

        for (cx in minX..maxX) {
            for (cy in minY..maxY) {
                val key = hash(cx, cy)
                val items = grid[key]
                if (items != null) {
                    result.addAll(items)
                }
            }
        }
    }
}
