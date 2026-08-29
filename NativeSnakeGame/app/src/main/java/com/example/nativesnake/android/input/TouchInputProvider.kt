package com.example.nativesnake.android.input

import android.view.MotionEvent
import com.example.nativesnake.shared.interfaces.InputProvider
import com.example.nativesnake.shared.models.Vector2

/**
 * Multitouch input provider translating touch gestures into steering vectors and boost signals.
 */
class TouchInputProvider : InputProvider {

    private var currentDirection = Vector2.RIGHT
    private var boostActive = false

    var joystickCenter: Vector2? = null
        private set
    var joystickKnob: Vector2? = null
        private set

    private var joystickPointerId = -1
    private var boostPointerId = -1
    private val maxJoystickRadius = 90f

    override fun getDirection(): Vector2 = currentDirection

    override fun isBoostActive(): Boolean = boostActive

    override fun reset() {
        currentDirection = Vector2.RIGHT
        boostActive = false
        joystickCenter = null
        joystickKnob = null
        joystickPointerId = -1
        boostPointerId = -1
    }

    fun handleTouchEvent(event: MotionEvent, viewWidth: Float, viewHeight: Float) {
        val action = event.actionMasked
        val actionIndex = event.actionIndex

        when (action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val pointerId = event.getPointerId(actionIndex)
                val x = event.getX(actionIndex)
                val y = event.getY(actionIndex)

                // Left half of screen: Virtual Joystick
                if (x < viewWidth * 0.6f && joystickPointerId == -1) {
                    joystickPointerId = pointerId
                    joystickCenter = Vector2(x, y)
                    joystickKnob = Vector2(x, y)
                }
                // Right half of screen: Boost Zone
                else if (x >= viewWidth * 0.6f && boostPointerId == -1) {
                    boostPointerId = pointerId
                    boostActive = true
                }
            }

            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    val pointerId = event.getPointerId(i)
                    val x = event.getX(i)
                    val y = event.getY(i)

                    if (pointerId == joystickPointerId && joystickCenter != null) {
                        val center = joystickCenter!!
                        val delta = Vector2(x - center.x, y - center.y)
                        val dist = delta.length()

                        if (dist > 0.01f) {
                            val norm = delta.normalized()
                            currentDirection = norm

                            val clampedDist = dist.coerceAtMost(maxJoystickRadius)
                            joystickKnob = center + (norm * clampedDist)
                        }
                    }
                }
            }

            MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                val pointerId = event.getPointerId(actionIndex)

                if (pointerId == joystickPointerId) {
                    joystickPointerId = -1
                    joystickCenter = null
                    joystickKnob = null
                }
                if (pointerId == boostPointerId) {
                    boostPointerId = -1
                    boostActive = false
                }
            }
        }
    }
}
