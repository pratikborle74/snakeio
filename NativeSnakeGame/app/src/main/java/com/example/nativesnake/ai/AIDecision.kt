package com.example.nativesnake.ai

import com.example.nativesnake.shared.models.Vector2

/**
 * AI state model representing strategic goals.
 */
sealed class AIDecision {
    object Wander : AIDecision()
    data class SeekFood(val targetPosition: Vector2, val priority: Float) : AIDecision()
    data class AvoidObstacle(val steerDirection: Vector2, val urgency: Float) : AIDecision()
    data class Attack(val targetPosition: Vector2) : AIDecision()
}
