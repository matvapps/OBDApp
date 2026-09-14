package com.matvappstudio.brrrum.utils

import android.graphics.PathMeasure
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asComposePath

actual class KmpPathMeasure actual constructor(path: Path) {
    private val androidPathMeasure = PathMeasure(path.asAndroidPath(), false)

    actual fun getSegment(start: Float, stop: Float, destination: Path, startWithMoveTo: Boolean): Boolean {
        return androidPathMeasure.getSegment(start, stop, destination.asAndroidPath(), startWithMoveTo)
    }

    actual val length: Float
        get() = androidPathMeasure.length

    actual fun nextContour(): Boolean {
        return androidPathMeasure.nextContour()
    }
}
