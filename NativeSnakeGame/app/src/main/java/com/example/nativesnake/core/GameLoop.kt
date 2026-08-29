package com.example.nativesnake.core

/**
 * High precision game loop running on a dedicated thread, delivering consistent delta time updates.
 */
class GameLoop(
    private val targetFps: Int = 60,
    private val onUpdate: (deltaTime: Float) -> Unit,
    private val onRender: () -> Unit
) : Runnable {

    @Volatile
    private var isRunning = false

    @Volatile
    private var isPaused = false

    private var gameThread: Thread? = null
    private val targetFrameTimeMs = (1000.0 / targetFps).toLong()

    @Synchronized
    fun start() {
        if (isRunning) return
        isRunning = true
        isPaused = false
        gameThread = Thread(this, "NativeSnake-GameLoop").apply {
            isDaemon = true
            priority = Thread.MAX_PRIORITY
            start()
        }
    }

    @Synchronized
    fun stop() {
        isRunning = false
        isPaused = false
        try {
            gameThread?.join(500)
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        }
        gameThread = null
    }

    fun pause() {
        isPaused = true
    }

    fun resume() {
        isPaused = false
    }

    override fun run() {
        var lastTime = System.currentTimeMillis()

        while (isRunning) {
            val currentTime = System.currentTimeMillis()
            var elapsedMs = currentTime - lastTime
            lastTime = currentTime

            // Cap elapsed time to avoid spiral of death on large pauses
            if (elapsedMs > 100) {
                elapsedMs = 100
            }

            val deltaTime = elapsedMs / 1000f

            if (!isPaused && deltaTime > 0f) {
                onUpdate(deltaTime)
            }

            onRender()

            val frameDuration = System.currentTimeMillis() - currentTime
            val sleepTime = targetFrameTimeMs - frameDuration
            if (sleepTime > 0) {
                try {
                    Thread.sleep(sleepTime)
                } catch (_: InterruptedException) {
                    break
                }
            }
        }
    }
}
