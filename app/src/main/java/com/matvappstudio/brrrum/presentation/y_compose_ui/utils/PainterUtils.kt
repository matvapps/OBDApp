package com.matvappstudio.brrrum.presentation.y_compose_ui.utils

import android.graphics.drawable.Animatable
import android.graphics.drawable.AnimatedVectorDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.withSave
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.core.content.res.ResourcesCompat
import kotlin.math.roundToInt

@Composable
fun rememberAppPainter(@DrawableRes id: Int, play: Boolean = true): Painter {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    
    if (isPreview) {
        return remember { EmptyPainter() }
    }

    val drawable = remember(id) {
        try {
            ResourcesCompat.getDrawable(context.resources, id, context.theme)?.mutate()
        } catch (e: Exception) {
            null
        }
    } ?: return remember { EmptyPainter() }

    LaunchedEffect(drawable, play) {
        if (drawable is Animatable) {
            if (play) {
                drawable.start()
            } else {
                drawable.stop()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && drawable is AnimatedVectorDrawable) {
                    drawable.reset()
                }
            }
        }
    }

    DisposableEffect(drawable) {
        onDispose {
            drawable.callback = null
        }
    }

    return remember(drawable) {
        DrawablePainter(drawable)
    }
}

class DrawablePainter(val drawable: Drawable) : Painter() {
    private var drawInvalidationTick by mutableIntStateOf(0)
    private var drawableSize by mutableStateOf(Size.Unspecified)

    private val callback = object : Drawable.Callback {
        override fun invalidateDrawable(who: Drawable) {
            drawInvalidationTick++
        }
        override fun scheduleDrawable(who: Drawable, what: Runnable, `when`: Long) {
            handler.postAtTime(what, `when`)
        }
        override fun unscheduleDrawable(who: Drawable, what: Runnable) {
            handler.removeCallbacks(what)
        }
    }

    init {
        drawable.callback = callback
        drawableSize = Size(
            if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth.toFloat() else Size.Unspecified.width,
            if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight.toFloat() else Size.Unspecified.height
        )
    }

    override val intrinsicSize: Size get() = drawableSize

    override fun DrawScope.onDraw() {
        drawInvalidationTick
        
        drawIntoCanvas { canvas ->
            canvas.withSave {
                val width = size.width.roundToInt()
                val height = size.height.roundToInt()
                
                drawable.setBounds(0, 0, width, height)
                drawable.draw(canvas.nativeCanvas)
            }
        }
    }

    companion object {
        private val handler by lazy { Handler(Looper.getMainLooper()) }
    }
}

class EmptyPainter : Painter() {
    override val intrinsicSize: Size get() = Size.Unspecified
    override fun DrawScope.onDraw() {}
}
