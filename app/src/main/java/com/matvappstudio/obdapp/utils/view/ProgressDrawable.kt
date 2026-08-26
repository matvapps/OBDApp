package com.matvappstudio.obdapp.utils.view

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.drawable.Drawable
import androidx.core.graphics.toColorInt
import com.matvappstudio.obdapp.utils.toColorRgb
import com.matvappstudio.obdapp.utils.toColor
import com.matvappstudio.obdapp.utils.view.ProgressDrawable.ProgressType.JAGGED
import com.matvappstudio.obdapp.utils.view.ProgressDrawable.ProgressType.STAIRCASE

class ProgressDrawable : Drawable() {

    enum class ProgressType {
        STAIRCASE, JAGGED
    }

    var mPaint = Paint()
    private var colors: IntArray

    var columnsCount = NUM_RECTS
    var type: ProgressType = ProgressType.JAGGED
    var showTitles = true

    init {
        val lime = "#00FFD1".toColorInt().toColorRgb()
        val orange = "#FF4D00".toColorInt().toColorRgb()
        val red = "#FF0000".toColorInt().toColorRgb()

        val half = columnsCount / 2
        val part1 = (lime toColor orange).run {
            gradient { 0 upTo half }
        }
        val part2 = (orange toColor red).run {
            gradient { 0 upTo (columnsCount - half) }
        }
        colors = part1 + part2
    }

    override fun onLevelChange(level: Int): Boolean {
        invalidateSelf()
        return true
    }

    override fun draw(canvas: Canvas) {
        val level = level
        val b = bounds
        val width = b.width().toFloat()
        for (i in 1 until columnsCount) {
            val left = width * i / columnsCount
            val right = left + 0.75f * width / columnsCount

            val totalHeight = b.height().toFloat()
            val paddingTop = when (type) {
                STAIRCASE -> {
                    b.bottom.toFloat() - (totalHeight * i / columnsCount)
                }

                JAGGED -> {
                    var pt = b.top.toFloat() + 16
                    if (i % 2 != 0) {
                        pt += b.bottom.toFloat() / 4f
                    }
                    pt
                }
            }

            mPaint.color =
                if ((i) * 10000 / columnsCount <= level) colors[i] else "#2F3E3C".toColorInt()

            val textPaint = Paint()
            textPaint.color = Color.WHITE
            textPaint.textSize = 12f

            val corners = floatArrayOf(
                13f, 13f,  // Top left radius in px
                13f, 13f,  // Top right radius in px
                0f, 0f,  // Bottom right radius in px
                0f, 0f // Bottom left radius in px
            )

            val path = Path()
            val rect = RectF(left, paddingTop, right, b.bottom.toFloat())
            path.addRoundRect(rect, corners, Path.Direction.CCW)

            canvas.drawPath(path, mPaint)

            if (showTitles) {
                if (i % 2 == 0) {
                    val x = if (i >= 10) left - (textPaint.measureText("$i") / 3.5f)
                    else left
                    canvas.drawText("$i", x, b.top.toFloat() + textPaint.textSize, textPaint)
                }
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