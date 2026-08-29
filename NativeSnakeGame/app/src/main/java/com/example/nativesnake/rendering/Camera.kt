package com.example.nativesnake.rendering

import com.example.nativesnake.shared.models.Vector2

/**
 * 2D Game Camera providing smooth tracking, dynamic zooming, and viewport coordinate transforms.
 */
class Camera {

    var position: Vector2 = Vector2()
        private set

    var zoom: Float = 1.0f
        private set

    var viewportWidth: Float = 1920f
    var viewportHeight: Float = 1080f

    private var targetPosition: Vector2 = Vector2()
    private var targetZoom: Float = 1.0f

    fun update(targetPos: Vector2, currentMass: Float, deltaTime: Float) {
        targetPosition = targetPos

        // Dynamic zoom based on snake mass (zooming out as snake gets bigger)
        val baseZoom = 1.0f
        val massFactor = (currentMass / 800f).coerceIn(0f, 0.45f)
        targetZoom = baseZoom - massFactor

        // Smooth camera follow (lerp)
        val lerpFactor = (deltaTime * 6f).coerceIn(0f, 1f)
        position = position.lerp(targetPosition, lerpFactor)
        zoom += (targetZoom - zoom) * lerpFactor
    }

    fun worldToScreen(worldPos: Vector2): Vector2 {
        val screenCenterX = viewportWidth * 0.5f
        val screenCenterY = viewportHeight * 0.5f

        val dx = (worldPos.x - position.x) * zoom
        val dy = (worldPos.y - position.y) * zoom

        return Vector2(screenCenterX + dx, screenCenterY + dy)
    }

    fun screenToWorld(screenPos: Vector2): Vector2 {
        val screenCenterX = viewportWidth * 0.5f
        val screenCenterY = viewportHeight * 0.5f

        val dx = (screenPos.x - screenCenterX) / zoom
        val dy = (screenPos.y - screenCenterY) / zoom

        return Vector2(position.x + dx, position.y + dy)
    }

    fun isVisible(worldPos: Vector2, radius: Float): Boolean {
        val screenPos = worldToScreen(worldPos)
        val screenRadius = radius * zoom
        return screenPos.x + screenRadius >= 0 &&
                screenPos.x - screenRadius <= viewportWidth &&
                screenPos.y + screenRadius >= 0 &&
                screenPos.y - screenRadius <= viewportHeight
    }
}
