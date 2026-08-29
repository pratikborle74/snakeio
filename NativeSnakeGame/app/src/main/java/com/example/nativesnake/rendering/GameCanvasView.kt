package com.example.nativesnake.rendering

import android.content.Context
import android.graphics.PixelFormat
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import com.example.nativesnake.android.input.TouchInputProvider
import com.example.nativesnake.core.GameEngine
import com.example.nativesnake.core.GameState

/**
 * SurfaceView rendering surface that locks and draws game frames at high refresh rates.
 */
class GameCanvasView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : SurfaceView(context, attrs), SurfaceHolder.Callback {

    private val renderer = GameRenderer()
    var engine: GameEngine? = null
    var touchInputProvider: TouchInputProvider? = null

    init {
        holder.addCallback(this)
        holder.setFormat(PixelFormat.RGBA_8888)
        isFocusable = true
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        updateDimensions()
        engine?.setOnFrameReadyListener {
            drawFrame()
        }
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        updateDimensions()
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        engine?.setOnFrameReadyListener { }
    }

    private fun updateDimensions() {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w > 0 && h > 0) {
            renderer.camera.viewportWidth = w
            renderer.camera.viewportHeight = h
        }
    }

    private fun drawFrame() {
        val eng = engine ?: return
        val snapshot = eng.latestSnapshot ?: return
        val holder = holder ?: return

        var canvas: android.graphics.Canvas? = null
        try {
            canvas = holder.lockCanvas()
            if (canvas != null) {
                val input = touchInputProvider
                renderer.render(
                    canvas = canvas,
                    snapshot = snapshot,
                    touchJoystickPos = input?.joystickCenter,
                    touchKnobPos = input?.joystickKnob,
                    isBoostPressed = input?.isBoostActive() == true
                )
            }
        } finally {
            if (canvas != null) {
                holder.unlockCanvasAndPost(canvas)
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val eng = engine ?: return super.onTouchEvent(event)
        val snapshot = eng.latestSnapshot

        // If game is over, any tap restarts the match
        if (snapshot != null && (snapshot.gameState == GameState.GAME_OVER || !snapshot.isPlayerAlive)) {
            if (event.action == MotionEvent.ACTION_DOWN) {
                touchInputProvider?.reset()
                eng.restart()
                return true
            }
        }

        touchInputProvider?.handleTouchEvent(event, width.toFloat(), height.toFloat())
        return true
    }
}
