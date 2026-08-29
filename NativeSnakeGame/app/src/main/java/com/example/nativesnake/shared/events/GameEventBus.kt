package com.example.nativesnake.shared.events

import java.util.concurrent.CopyOnWriteArrayList

/**
 * Thread-safe EventBus providing decoupled publish-subscribe capabilities.
 */
class GameEventBus {

    private val listeners = CopyOnWriteArrayList<(GameEvent) -> Unit>()

    fun subscribe(listener: (GameEvent) -> Unit): () -> Unit {
        listeners.add(listener)
        return { listeners.remove(listener) }
    }

    fun publish(event: GameEvent) {
        for (listener in listeners) {
            listener(event)
        }
    }

    fun clear() {
        listeners.clear()
    }
}
