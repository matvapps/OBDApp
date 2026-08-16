package com.matvappstudio.obdapp.utils

import android.content.res.Resources
import android.view.View
import android.view.ViewGroup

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
