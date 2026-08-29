package com.example.nativesnake.shared.models

/**
 * Represents the lifecycle and physics state of a snake entity.
 */
enum class SnakeState {
    SPAWNING,
    ALIVE,
    BOOSTING,
    INVULNERABLE,
    DEAD
}
