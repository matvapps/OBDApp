package com.matvappstudio.obdapp.utils.view

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.drawable.Drawable
import com.matvappstudio.obdapp.utils.toColar
import com.matvappstudio.obdapp.utils.toColor
import timber.log.Timber

class ProgressDrawable : Drawable() {
    var mPaint = Paint()
    private var colors: IntArray
    private val numberCount = NUM_RECTS / 2

    init {

        val lime = Color.parseColor("#00FFD1").toColar()
        val orange = Color.parseColor("#FF4D00").toColar()

        colors = (lime toColor orange).run {
            gradient { 15 upTo (NUM_RECTS + 15) }
        }

    }

    override fun onLevelChange(level: Int): Boolean {
        invalidateSelf()
        return true
    }

    override fun draw(canvas: Canvas) {
        val level = level
        val b = bounds
        val width = b.width().toFloat()
        for (i in 1 until NUM_RECTS) {
            val left = width * i / NUM_RECTS
            val right = left + 0.75f * width / NUM_RECTS
            Timber.d("draw() -> level = $level")

            var paddingTop = b.top.toFloat() + 16
            if (i % 2 != 0) {
                paddingTop += b.bottom.toFloat() / 4f
            }

            mPaint.color =
                if ((i) * 10000 / NUM_RECTS <= level) colors[i] else Color.parseColor(
                    "#2F3E3C"
                )

            val textPaint = Paint()
            textPaint.color = Color.WHITE
            textPaint.textSize = 12f

            val corners = floatArrayOf(
                0f, 0f,  // Top left radius in px
                0f, 0f,  // Top right radius in px
                0f, 0f,  // Bottom right radius in px
                0f, 0f // Bottom left radius in px
            )

            val path = Path()
            val rect = RectF(left, paddingTop, right, b.bottom.toFloat())
            path.addRoundRect(rect, corners, Path.Direction.CCW)

            canvas.drawPath(path, mPaint)
            if (i % 2 == 0) {
                val x = if (i >= 10) left - (textPaint.measureText("$i") / 3.5f )
                else left
                canvas.drawText("$i", x, b.top.toFloat() + textPaint.textSize, textPaint)
            }


//            canvas.drawRect(left, paddingTop, right, b.bottom.toFloat(), mPaint)
        }
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(cf: ColorFilter?) {

    }
    override fun getOpacity(): Int {
        return PixelFormat.TRANSLUCENT
    }

    companion object {
        private const val NUM_RECTS = 20 + 1
    }
}