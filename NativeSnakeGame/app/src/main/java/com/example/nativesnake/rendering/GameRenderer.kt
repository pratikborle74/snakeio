package com.example.nativesnake.rendering

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import com.example.nativesnake.core.GameState
import com.example.nativesnake.shared.models.Vector2
import kotlin.math.cos
import kotlin.math.sin

/**
 * High performance hardware-accelerated Canvas renderer for the game world, entities, HUD, and overlays.
 */
class GameRenderer(
    val camera: Camera = Camera(),
    private val context: RenderContext = RenderContext()
) {
    private val panelRect = RectF()

    fun render(canvas: Canvas, snapshot: RenderSnapshot, touchJoystickPos: Vector2?, touchKnobPos: Vector2?, isBoostPressed: Boolean) {
        // Update camera position from snapshot
        camera.update(snapshot.cameraTarget, snapshot.playerMass, 1f / 60f)

        // 1. Draw solid background
        canvas.drawRect(0f, 0f, camera.viewportWidth, camera.viewportHeight, context.backgroundPaint)

        // 2. Draw moving background grid lines
        drawGrid(canvas)

        // 3. Draw arena boundary
        drawArenaBorder(canvas, snapshot.arenaRadius)

        // 4. Draw food items
        drawFood(canvas, snapshot.foods)

        // 5. Draw snakes
        drawSnakes(canvas, snapshot.snakes)

        // 6. Draw HUD & Leaderboard
        drawHUD(canvas, snapshot)

        // 7. Draw Minimap
        drawMinimap(canvas, snapshot)

        // 8. Draw Touch Controls (Virtual Joystick & Boost)
        drawTouchControls(canvas, touchJoystickPos, touchKnobPos, isBoostPressed)

        // 9. Draw Game Over Overlay if dead
        if (snapshot.gameState == GameState.GAME_OVER || !snapshot.isPlayerAlive) {
            drawGameOverOverlay(canvas, snapshot)
        }
    }

    private fun drawGrid(canvas: Canvas) {
        val gridSize = 140f * camera.zoom
        val offsetX = ((-camera.position.x * camera.zoom) % gridSize + gridSize) % gridSize
        val offsetY = ((-camera.position.y * camera.zoom) % gridSize + gridSize) % gridSize

        var x = offsetX
        while (x < camera.viewportWidth) {
            canvas.drawLine(x, 0f, x, camera.viewportHeight, context.gridPaint)
            x += gridSize
        }

        var y = offsetY
        while (y < camera.viewportHeight) {
            canvas.drawLine(0f, y, camera.viewportWidth, y, context.gridPaint)
            y += gridSize
        }
    }

    private fun drawArenaBorder(canvas: Canvas, radius: Float) {
        val screenCenter = camera.worldToScreen(Vector2.ZERO)
        val screenRadius = radius * camera.zoom

        canvas.drawCircle(screenCenter.x, screenCenter.y, screenRadius, context.arenaBorderGlowPaint)
        canvas.drawCircle(screenCenter.x, screenCenter.y, screenRadius, context.arenaBorderPaint)
    }

    private fun drawFood(canvas: Canvas, foods: List<RenderFood>) {
        for (food in foods) {
            if (!camera.isVisible(food.position, food.radius * 2f)) continue

            val screenPos = camera.worldToScreen(food.position)
            val baseRadius = food.radius * camera.zoom
            val pulse = if (food.isOrb) (1f + sin(food.pulsePhase) * 0.25f) else 1f
            val drawRadius = baseRadius * pulse

            if (food.isOrb) {
                context.foodGlowPaint.color = Color.argb(90, Color.red(food.color), Color.green(food.color), Color.blue(food.color))
                canvas.drawCircle(screenPos.x, screenPos.y, drawRadius * 1.8f, context.foodGlowPaint)
            }

            context.foodPaint.color = food.color
            canvas.drawCircle(screenPos.x, screenPos.y, drawRadius, context.foodPaint)
        }
    }

    private fun drawSnakes(canvas: Canvas, snakes: List<RenderSnake>) {
        for (snake in snakes) {
            if (snake.segments.isEmpty()) continue

            // Boost glow aura
            if (snake.isBoosting) {
                context.snakeGlowPaint.color = snake.glowColor
                for (seg in snake.segments) {
                    if (!camera.isVisible(seg.position, seg.radius * 2.5f)) continue
                    val pos = camera.worldToScreen(seg.position)
                    canvas.drawCircle(pos.x, pos.y, seg.radius * camera.zoom * 1.6f, context.snakeGlowPaint)
                }
            }

            // Draw body segments in reverse order (tail to head)
            for (i in snake.segments.size - 1 downTo 1) {
                val seg = snake.segments[i]
                if (!camera.isVisible(seg.position, seg.radius)) continue
                val pos = camera.worldToScreen(seg.position)
                val rad = seg.radius * camera.zoom

                context.snakeFillPaint.color = if (i % 2 == 0) snake.primaryColor else snake.secondaryColor
                canvas.drawCircle(pos.x, pos.y, rad, context.snakeFillPaint)
            }

            // Draw Head
            val head = snake.segments[0]
            val headScreenPos = camera.worldToScreen(head.position)
            val headRad = head.radius * camera.zoom

            context.snakeFillPaint.color = snake.primaryColor
            canvas.drawCircle(headScreenPos.x, headScreenPos.y, headRad, context.snakeFillPaint)

            // Draw Eyes on Head
            drawEyes(canvas, headScreenPos, headRad, snake.headingAngle)
        }
    }

    private fun drawEyes(canvas: Canvas, headPos: Vector2, headRadius: Float, angle: Float) {
        val eyeDistance = headRadius * 0.55f
        val eyeRadius = headRadius * 0.32f
        val pupilRadius = eyeRadius * 0.55f

        val perpAngle = angle + (Math.PI / 2.0).toFloat()
        val eyeOffset1 = Vector2(cos(perpAngle) * eyeDistance, sin(perpAngle) * eyeDistance)
        val eyeOffset2 = Vector2(-cos(perpAngle) * eyeDistance, -sin(perpAngle) * eyeDistance)
        val forwardOffset = Vector2(cos(angle) * (headRadius * 0.35f), sin(angle) * (headRadius * 0.35f))

        val leftEye = headPos + eyeOffset1 + forwardOffset
        val rightEye = headPos + eyeOffset2 + forwardOffset

        // Sclera (White)
        canvas.drawCircle(leftEye.x, leftEye.y, eyeRadius, context.eyeWhitePaint)
        canvas.drawCircle(rightEye.x, rightEye.y, eyeRadius, context.eyeWhitePaint)

        // Pupil (Black)
        val pupilForward = Vector2(cos(angle) * (eyeRadius * 0.35f), sin(angle) * (eyeRadius * 0.35f))
        val leftPupil = leftEye + pupilForward
        val rightPupil = rightEye + pupilForward

        canvas.drawCircle(leftPupil.x, leftPupil.y, pupilRadius, context.eyePupilPaint)
        canvas.drawCircle(rightPupil.x, rightPupil.y, pupilRadius, context.eyePupilPaint)
    }

    private fun drawHUD(canvas: Canvas, snapshot: RenderSnapshot) {
        // Player Score & Length Panel (Top Left)
        panelRect.set(24f, 24f, 380f, 130f)
        canvas.drawRoundRect(panelRect, 16f, 16f, context.panelBackgroundPaint)

        canvas.drawText("Score: ${snapshot.playerScore}", 44f, 72f, context.hudTextPaint)
        canvas.drawText("Length: ${snapshot.playerLength} | Rank: #${snapshot.playerRank}", 44f, 114f, context.hudSubTextPaint)

        // Leaderboard Panel (Top Right)
        val lbWidth = 340f
        val lbHeight = 44f + (snapshot.leaderboard.size * 32f)
        val lbLeft = camera.viewportWidth - lbWidth - 24f
        panelRect.set(lbLeft, 24f, lbLeft + lbWidth, 24f + lbHeight)
        canvas.drawRoundRect(panelRect, 16f, 16f, context.panelBackgroundPaint)

        canvas.drawText("Leaderboard", lbLeft + 20f, 60f, context.leaderboardHeaderPaint)

        var y = 96f
        for ((idx, entry) in snapshot.leaderboard.withIndex()) {
            val paint = if (entry.isPlayer) context.leaderboardPlayerRowPaint else context.leaderboardRowPaint
            val text = "${idx + 1}. ${entry.name}"
            val scoreText = "${entry.score}"
            canvas.drawText(text, lbLeft + 20f, y, paint)
            val scoreWidth = paint.measureText(scoreText)
            canvas.drawText(scoreText, lbLeft + lbWidth - 20f - scoreWidth, y, paint)
            y += 32f
        }
    }

    private fun drawMinimap(canvas: Canvas, snapshot: RenderSnapshot) {
        val mapRadius = 80f
        val mapCenterX = camera.viewportWidth - mapRadius - 32f
        val mapCenterY = camera.viewportHeight - mapRadius - 32f

        canvas.drawCircle(mapCenterX, mapCenterY, mapRadius, context.minimapBackgroundPaint)
        canvas.drawCircle(mapCenterX, mapCenterY, mapRadius, context.minimapBorderPaint)

        val scale = mapRadius / snapshot.arenaRadius

        for (snake in snapshot.snakes) {
            val head = snake.segments.firstOrNull() ?: continue
            val dotX = mapCenterX + head.position.x * scale
            val dotY = mapCenterY + head.position.y * scale
            val paint = if (snake.isPlayer) context.minimapPlayerDotPaint else context.minimapBotDotPaint
            val dotRadius = if (snake.isPlayer) 4.5f else 3f
            canvas.drawCircle(dotX, dotY, dotRadius, paint)
        }
    }

    private fun drawTouchControls(canvas: Canvas, joystickBase: Vector2?, joystickKnob: Vector2?, isBoostPressed: Boolean) {
        if (joystickBase != null && joystickKnob != null) {
            canvas.drawCircle(joystickBase.x, joystickBase.y, 90f, context.joystickBasePaint)
            canvas.drawCircle(joystickKnob.x, joystickKnob.y, 45f, context.joystickKnobPaint)
        }

        // Boost button on bottom-right
        val boostBtnX = camera.viewportWidth - 140f
        val boostBtnY = camera.viewportHeight - 240f
        val boostPaint = if (isBoostPressed) context.boostButtonActivePaint else context.boostButtonPaint
        canvas.drawCircle(boostBtnX, boostBtnY, 55f, boostPaint)

        context.hudSubTextPaint.color = Color.WHITE
        canvas.drawText("BOOST", boostBtnX - 44f, boostBtnY + 10f, context.hudSubTextPaint)
    }

    private fun drawGameOverOverlay(canvas: Canvas, snapshot: RenderSnapshot) {
        panelRect.set(0f, 0f, camera.viewportWidth, camera.viewportHeight)
        val overlayPaint = Paint().apply {
            color = Color.argb(190, 5, 8, 15)
            style = Paint.Style.FILL
        }
        canvas.drawRect(panelRect, overlayPaint)

        val titlePaint = Paint().apply {
            color = Color.rgb(255, 50, 75)
            textSize = 72f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        val centerX = camera.viewportWidth * 0.5f
        val centerY = camera.viewportHeight * 0.45f

        canvas.drawText("GAME OVER", centerX, centerY, titlePaint)

        val scorePaint = Paint().apply {
            color = Color.WHITE
            textSize = 38f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Final Score: ${snapshot.playerScore} | Length: ${snapshot.playerLength}", centerX, centerY + 70f, scorePaint)

        val promptPaint = Paint().apply {
            color = Color.rgb(0, 255, 150)
            textSize = 34f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Tap anywhere to play again", centerX, centerY + 140f, promptPaint)
    }
}
