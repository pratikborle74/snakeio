package com.example.nativesnake.rendering

import com.example.nativesnake.core.GameState
import com.example.nativesnake.gameplay.LeaderboardEntry
import com.example.nativesnake.shared.models.Vector2

data class RenderSegment(
    val position: Vector2,
    val radius: Float,
    val angle: Float
)

data class RenderSnake(
    val id: Long,
    val name: String,
    val isPlayer: Boolean,
    val isBoosting: Boolean,
    val primaryColor: Int,
    val secondaryColor: Int,
    val glowColor: Int,
    val headingAngle: Float,
    val segments: List<RenderSegment>
)

data class RenderFood(
    val position: Vector2,
    val radius: Float,
    val color: Int,
    val isOrb: Boolean,
    val pulsePhase: Float
)

/**
 * Immutable thread-safe snapshot of the game state for rendering.
 */
data class RenderSnapshot(
    val gameState: GameState,
    val arenaRadius: Float,
    val snakes: List<RenderSnake>,
    val foods: List<RenderFood>,
    val leaderboard: List<LeaderboardEntry>,
    val playerScore: Int,
    val playerMass: Float,
    val playerLength: Int,
    val playerRank: Int,
    val totalAliveSnakes: Int,
    val cameraTarget: Vector2,
    val isPlayerAlive: Boolean
)
