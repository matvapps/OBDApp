package com.matvappstudio.obdapp.utils

import android.content.res.Resources
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.ShapeDrawable
import android.graphics.drawable.shapes.OvalShape
import android.graphics.drawable.shapes.RoundRectShape
import android.view.View
import android.view.View.LAYER_TYPE_SOFTWARE
import android.view.ViewGroup
import java.util.Arrays

val Int.pxToDp: Int
    get() = (this / Resources.getSystem().displayMetrics.density).toInt()
val Int.dpToPx: Int
    get() = (this * Resources.getSystem().displayMetrics.density).toInt()


val Float.pxToDp: Float
    get() = (this / Resources.getSystem().displayMetrics.density)
val Float.dpToPx: Float
    get() = (this * Resources.getSystem().displayMetrics.density)

fun View.makeVisibleOrInvisible(visible: Boolean) {
    this.visibility = if (visible) View.VISIBLE else View.INVISIBLE
}

fun View.isVisible() = (this.visibility == View.VISIBLE)

fun View.makeVisibleOrGone(visible: Boolean) {
    this.visibility = if (visible) View.VISIBLE else View.GONE
}

fun View.makeVisible() {
    this.visibility = View.VISIBLE
}

fun View.makeInvisible() {
    this.visibility = View.INVISIBLE
}

fun View.makeGone() {
    this.visibility = View.GONE
}

fun View.setHorizontalMargin(margin: Int) {
    val menuLayoutParams = this.layoutParams as ViewGroup.MarginLayoutParams
    menuLayoutParams.setMargins(margin, 0, margin, 0)
    this.layoutParams = menuLayoutParams

}

fun View.removeMargins() {
    val menuLayoutParams = this.layoutParams as ViewGroup.MarginLayoutParams
    menuLayoutParams.setMargins(0, 0, 0, 0)
    this.layoutParams = menuLayoutParams
}

inline fun View.preventMultiTap(
    delay: Long = 600L,
    action: () -> Unit
) {
    this.isEnabled = false
    action()
    this.postDelayed({ this.isEnabled = true }, delay)
}

fun getBackgroundWithGlow(
    view: View,
    backgroundColor: Int,
    glowColor: Int,
    cornerRadius: Int,
    unPressedGlowSize: Int,
    pressedGlowSize: Int
): Drawable {
    val outerRadius = FloatArray(8)
    Arrays.fill(outerRadius, cornerRadius.toFloat())
    val shapeDrawablePadding = Rect()
    val shapeDrawable = ShapeDrawable()
    shapeDrawable.setPadding(shapeDrawablePadding)
    shapeDrawable.paint.color = backgroundColor
    shapeDrawable.paint.setShadowLayer(pressedGlowSize.toFloat(), 0f, 0f, glowColor)
    view.setLayerType(LAYER_TYPE_SOFTWARE, shapeDrawable.paint)
    shapeDrawable.shape = RoundRectShape(outerRadius, null, null)
    val drawable = LayerDrawable(arrayOf<Drawable>(shapeDrawable))
    drawable.setLayerInset(
        0,
        unPressedGlowSize,
        unPressedGlowSize,
        unPressedGlowSize,
        unPressedGlowSize
    )
    return drawable
}

fun getRoundBackgroundWithGlow(
    view: View,
    backgroundColor: Int,
    glowColor: Int,
    unPressedGlowSize: Int,
    pressedGlowSize: Int
): Drawable {
    val shapeDrawablePadding = Rect(10, 10, 10, 10)
    val shapeDrawable = ShapeDrawable()
    shapeDrawable.setPadding(shapeDrawablePadding)
    shapeDrawable.paint.color = backgroundColor
    shapeDrawable.paint.setShadowLayer(pressedGlowSize.toFloat(), 0f, 0f, glowColor)
    view.setLayerType(LAYER_TYPE_SOFTWARE, shapeDrawable.paint)
    shapeDrawable.shape = OvalShape()
//    shapeDrawable.shape = RoundRectShape(outerRadius, null, null)
    val drawable = LayerDrawable(arrayOf<Drawable>(shapeDrawable))
    drawable.setLayerInset(
        0,
        unPressedGlowSize,
        unPressedGlowSize,
        unPressedGlowSize,
        unPressedGlowSize
    )
    return drawable
}
