package com.example.nativesnake.android

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import com.example.nativesnake.android.input.TouchInputProvider
import com.example.nativesnake.core.GameEngine
import com.example.nativesnake.rendering.GameCanvasView

/**
 * Main Android game activity initializing fullscreen mode and the game engine lifecycle.
 */
class MainActivity : Activity() {

    private lateinit var gameView: GameCanvasView
    private lateinit var touchInputProvider: TouchInputProvider
    private lateinit var gameEngine: GameEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hideSystemUI()

        touchInputProvider = TouchInputProvider()
        gameEngine = GameEngine(touchInputProvider)

        gameView = GameCanvasView(this).apply {
            engine = gameEngine
            touchInputProvider = this@MainActivity.touchInputProvider
        }

        setContentView(gameView)
        gameEngine.start()
    }

    override fun onResume() {
        super.onResume()
        hideSystemUI()
        gameEngine.resume()
    }

    override fun onPause() {
        super.onPause()
        gameEngine.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        gameEngine.stop()
    }

    private fun hideSystemUI() {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            val controller = window.insetsController
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_FULLSCREEN
            )
        }
    }
}
