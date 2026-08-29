package com.example.nativesnake.gameplay

import com.example.nativesnake.shared.events.GameEvent
import com.example.nativesnake.shared.events.GameEventBus
import com.example.nativesnake.snake.Snake

/**
 * Encapsulates leaderboard entry for HUD rendering.
 */
data class LeaderboardEntry(
    val name: String,
    val score: Int,
    val isPlayer: Boolean
)

/**
 * Tracks score statistics, high score, and leaderboard calculations.
 */
class ScoreSystem(
    private val eventBus: GameEventBus
) {
    var highestScore: Int = 0
        private set

    init {
        eventBus.subscribe { event ->
            if (event is GameEvent.ScoreUpdated) {
                if (event.newScore > highestScore) {
                    highestScore = event.newScore
                }
            }
        }
    }

    fun getLeaderboard(snakes: List<Snake>, limit: Int = 8): List<LeaderboardEntry> {
        return snakes
            .sortedByDescending { it.stats.score }
            .take(limit)
            .map { LeaderboardEntry(it.name, it.stats.score, it.isPlayer) }
    }
}
