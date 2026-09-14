package com.matvappstudio.brrrum.utils

import androidx.compose.ui.graphics.Path

expect class KmpPathMeasure(path: Path) {
    fun getSegment(start: Float, stop: Float, destination: Path, startWithMoveTo: Boolean): Boolean
    val length: Float
    fun nextContour(): Boolean
}
