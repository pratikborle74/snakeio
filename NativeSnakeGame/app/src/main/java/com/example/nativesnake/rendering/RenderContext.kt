package com.example.nativesnake.rendering

import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface

/**
 * Pre-allocated Android Paint objects and graphics configurations for zero-allocation rendering.
 */
class RenderContext {

    val backgroundPaint = Paint().apply {
        color = Color.rgb(11, 14, 20)
        style = Paint.Style.FILL
    }

    val gridPaint = Paint().apply {
        color = Color.argb(35, 255, 255, 255)
        strokeWidth = 1.5f
        style = Paint.Style.STROKE
        isAntiAlias = true
    }

    val arenaBorderPaint = Paint().apply {
        color = Color.rgb(255, 50, 75)
        strokeWidth = 8f
        style = Paint.Style.STROKE
        isAntiAlias = true
    }

    val arenaBorderGlowPaint = Paint().apply {
        color = Color.argb(60, 255, 50, 75)
        strokeWidth = 24f
        style = Paint.Style.STROKE
        isAntiAlias = true
    }

    val snakeFillPaint = Paint().apply {
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    val snakeGlowPaint = Paint().apply {
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    val eyeWhitePaint = Paint().apply {
        color = Color.WHITE
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    val eyePupilPaint = Paint().apply {
        color = Color.BLACK
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    val foodPaint = Paint().apply {
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    val foodGlowPaint = Paint().apply {
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    val hudTextPaint = Paint().apply {
        color = Color.WHITE
        textSize = 42f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }

    val hudSubTextPaint = Paint().apply {
        color = Color.rgb(180, 195, 210)
        textSize = 28f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        isAntiAlias = true
    }

    val leaderboardHeaderPaint = Paint().apply {
        color = Color.rgb(255, 215, 0)
        textSize = 32f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }

    val leaderboardRowPaint = Paint().apply {
        color = Color.WHITE
        textSize = 26f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        isAntiAlias = true
    }

    val leaderboardPlayerRowPaint = Paint().apply {
        color = Color.rgb(0, 255, 150)
        textSize = 26f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }

    val panelBackgroundPaint = Paint().apply {
        color = Color.argb(170, 15, 20, 30)
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    val minimapBackgroundPaint = Paint().apply {
        color = Color.argb(190, 10, 15, 25)
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    val minimapBorderPaint = Paint().apply {
        color = Color.argb(120, 255, 255, 255)
        strokeWidth = 2.5f
        style = Paint.Style.STROKE
        isAntiAlias = true
    }

    val minimapPlayerDotPaint = Paint().apply {
        color = Color.rgb(0, 255, 150)
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    val minimapBotDotPaint = Paint().apply {
        color = Color.rgb(255, 75, 75)
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    val joystickBasePaint = Paint().apply {
        color = Color.argb(70, 255, 255, 255)
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    val joystickKnobPaint = Paint().apply {
        color = Color.argb(150, 0, 230, 118)
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    val boostButtonPaint = Paint().apply {
        color = Color.argb(140, 255, 171, 0)
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    val boostButtonActivePaint = Paint().apply {
        color = Color.argb(220, 255, 215, 0)
        style = Paint.Style.FILL
        isAntiAlias = true
    }
}
