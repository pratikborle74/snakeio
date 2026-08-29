package com.example.nativesnake.core

/**
 * Pure Kotlin ARGB color utility avoiding Android stub dependencies in unit tests.
 */
object GameColor {
    fun rgb(r: Int, g: Int, b: Int): Int =
        (0xFF shl 24) or ((r and 0xFF) shl 16) or ((g and 0xFF) shl 8) or (b and 0xFF)

    fun argb(a: Int, r: Int, g: Int, b: Int): Int =
        ((a and 0xFF) shl 24) or ((r and 0xFF) shl 16) or ((g and 0xFF) shl 8) or (b and 0xFF)

    fun red(color: Int): Int = (color shr 16) and 0xFF
    fun green(color: Int): Int = (color shr 8) and 0xFF
    fun blue(color: Int): Int = color and 0xFF

    val WHITE: Int = 0xFFFFFFFF.toInt()
    val BLACK: Int = 0xFF000000.toInt()
    val CYAN: Int = rgb(0, 229, 255)
    val PINK: Int = rgb(255, 64, 129)
    val YELLOW: Int = rgb(255, 234, 0)
    val MINT: Int = rgb(105, 240, 174)
    val PURPLE: Int = rgb(179, 136, 255)
    val ORANGE: Int = rgb(255, 110, 64)
}

/**
 * Global configuration parameters for the game engine, arena dimensions, and physics.
 */
object GameConfig {
    // Arena
    const val ARENA_RADIUS = 2800f
    const val ARENA_BORDER_HAZARD_THICKNESS = 60f

    // Snake Physics & Dimensions
    const val INITIAL_SNAKE_LENGTH = 15
    const val SEGMENT_DISTANCE = 16f
    const val BASE_SEGMENT_RADIUS = 18f
    const val MAX_SEGMENT_RADIUS = 42f
    const val HEAD_RADIUS_MULTIPLIER = 1.15f

    const val BASE_SPEED = 240f // pixels per second
    const val BOOST_SPEED = 480f // pixels per second
    const val BASE_TURN_SPEED = 4.5f // radians per second
    const val BOOST_TURN_SPEED = 3.8f // radians per second

    // Energy & Boost
    const val BOOST_ENERGY_DRAIN_PER_SEC = 25f
    const val BOOST_MASS_DROP_INTERVAL_MS = 140L
    const val MIN_MASS_TO_BOOST = 30f

    // Food
    const val MAX_FOOD_COUNT = 900
    const val MIN_FOOD_COUNT = 600
    const val AMBIENT_FOOD_SPAWN_PER_SEC = 35
    const val BASE_FOOD_RADIUS = 8f
    const val ORB_FOOD_RADIUS = 16f

    // AI Bots
    const val DEFAULT_BOT_COUNT = 12
    const val BOT_RESPAWN_DELAY_MS = 3000L

    // Spatial Grid
    const val GRID_CELL_SIZE = 120f

    // Scoring
    const val SCORE_PER_MASS = 10
    const val SCORE_PER_KILL = 500
}
