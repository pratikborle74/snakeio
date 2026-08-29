package com.example.nativesnake.shared.events

import com.example.nativesnake.food.Food
import com.example.nativesnake.shared.models.Vector2
import com.example.nativesnake.snake.Snake

/**
 * Game-wide event hierarchy for decoupled system communication.
 */
sealed class GameEvent {
    data class SnakeSpawned(val snake: Snake) : GameEvent()
    data class SnakeDied(val snake: Snake, val killer: Snake?, val deathPosition: Vector2) : GameEvent()
    data class FoodEaten(val snake: Snake, val food: Food) : GameEvent()
    data class ScoreUpdated(val snakeId: Long, val newScore: Int, val length: Int) : GameEvent()
    data class BoostStateChanged(val snakeId: Long, val isBoosting: Boolean) : GameEvent()
    object GameOver : GameEvent()
    object GameRestarted : GameEvent()
}
