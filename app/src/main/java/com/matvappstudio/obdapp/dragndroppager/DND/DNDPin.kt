package com.matvappstudio.obdapp.dragndroppager.DND

import android.annotation.SuppressLint
import android.content.Context
import android.view.MotionEvent
import android.view.View

/**
 * used for editing the size of buttons by dragging the pins, it is not applied yet.
 */
class DNDPin(direction: DRAG_DIRECTION, context: Context?) : View(context) {
    enum class DRAG_DIRECTION {
        DRAG_HORIZONAL, DRAG_VERTICAL
    }

    var dX = 0f
    var dY = 0f

    init {
        onDrag(direction)
    }

    @SuppressLint("ClickableViewAccessibility")
    fun onDrag(direction: DRAG_DIRECTION) {
        setOnTouchListener { view: View, event: MotionEvent ->
            var x_direction = 0f
            var y_direction = 0f
            if (direction == DRAG_DIRECTION.DRAG_HORIZONAL) {
                x_direction = event.rawX
            } else if (direction == DRAG_DIRECTION.DRAG_VERTICAL) {
                y_direction = event.rawY
            }
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    dX = view.x - x_direction
                    dY = view.y - y_direction
                }

                MotionEvent.ACTION_MOVE -> view.animate()
                    .x(x_direction + dX)
                    .y(y_direction + dY)
                    .setDuration(0)
                    .start()

                else -> return@setOnTouchListener false
            }
            true
        }
    }
}