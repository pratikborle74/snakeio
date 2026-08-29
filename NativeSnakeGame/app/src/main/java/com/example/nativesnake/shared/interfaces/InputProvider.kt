package com.example.nativesnake.shared.interfaces

import com.example.nativesnake.shared.models.Vector2

/**
 * Interface supplying steering direction and boost state to snake controllers.
 */
interface InputProvider {
    /**
     * Normalized desired movement direction.
     */
    fun getDirection(): Vector2

    /**
     * Whether speed boost acceleration is requested.
     */
    fun isBoostActive(): Boolean

    /**
     * Resets input state.
     */
    fun reset()
}
