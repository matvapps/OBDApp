package com.matvappstudio.brrrum.utils.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Path
import android.util.AttributeSet

class CircleImageView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : androidx.appcompat.widget.AppCompatImageView(context, attrs) {

    private val path = Path()

    override fun onDraw(canvas: Canvas) {
        val radius = width.coerceAtMost(height) / 2f
        path.reset()
        path.addCircle(width / 2f, height / 2f, radius, Path.Direction.CW)
        canvas.clipPath(path)
        super.onDraw(canvas)
    }
}