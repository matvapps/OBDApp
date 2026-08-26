package com.matvappstudio.obdapp.utils

import android.graphics.Color

class StepGradientUtil(private var colorRgb1: ColorRgb?, private var colorRgb2: ColorRgb?) {

    private var mSteps: Int = 0

    infix fun StepGradientUtil.gradient(f: () -> IntRange): IntArray {
        val result = f.invoke().map {
            it.colorStep()
        }.toIntArray()
        recycler()
        return result
    }

    infix fun Int.upTo(steps: Int): IntRange {
        mSteps = steps
        return (this until steps)
    }

    private fun recycler() {
        mSteps = 0
        colorRgb1 = null
        colorRgb2 = null
    }

    private fun Int.colorStep() = Color.rgb(
        (colorRgb1!!.r * (mSteps - this) + colorRgb2!!.r * this) / mSteps,
        (colorRgb1!!.g * (mSteps - this) + colorRgb2!!.g * this) / mSteps,
        (colorRgb1!!.b * (mSteps - this) + colorRgb2!!.b * this) / mSteps
    )
}

data class ColorRgb(
    val r: Int,
    val g: Int,
    val b: Int
)

fun Int.toColorRgb() = ColorRgb(
    Color.red(this),
    Color.green(this),
    Color.blue(this)
)

infix fun ColorRgb.toColor(colorRgb: ColorRgb) = StepGradientUtil(colorRgb1 = this, colorRgb2 = colorRgb)