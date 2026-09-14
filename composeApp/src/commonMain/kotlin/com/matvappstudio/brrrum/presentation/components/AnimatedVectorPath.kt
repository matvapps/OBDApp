package com.matvappstudio.brrrum.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

private fun lerp(start: Float, stop: Float, fraction: Float): Float {
    return start + (stop - start) * fraction
}

@Composable
fun AnimatedEllipseHandle(
    play: Boolean,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(play) {
        if (play) {
            progress.animateTo(1f, tween(500))
        } else {
            progress.animateTo(0f, tween(300))
        }
    }

    Canvas(modifier = modifier.size(49.dp, 10.dp)) {
        val t = progress.value
        val w = size.width
        val h = size.height
        val scaleX = w / 49f
        val scaleY = h / 10f

        val path = Path().apply {
            moveTo(
                lerp(2.63f, 2.712f, t) * scaleX,
                lerp(7.265f, 2.057f, t) * scaleY
            )
            cubicTo(
                lerp(9.115f, 9.475f, t) * scaleX, lerp(3.863f, 2.02f, t) * scaleY,
                lerp(16.319f, 16.988f, t) * scaleX, lerp(2.058f, 2.001f, t) * scaleY,
                lerp(23.641f, 24.626f, t) * scaleX, lerp(2.001f, 2f, t) * scaleY
            )
            cubicTo(
                lerp(30.964f, 32.264f, t) * scaleX, lerp(1.944f, 1.999f, t) * scaleY,
                lerp(38.195f, 39.805f, t) * scaleX, lerp(3.636f, 2.018f, t) * scaleY,
                lerp(44.732f, 46.623f, t) * scaleX, lerp(6.937f, 2.054f, t) * scaleY
            )
        }

        drawPath(
            path = path,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF009C93), Color(0xFF00FFD1)),
                start = Offset(0f, size.height),
                end = Offset(size.width, 0f)
            ),
            style = Stroke(
                width = 4f * scaleY,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Composable
fun BottomSheetWave(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(412.dp, 94.dp)) {
        val w = size.width
        val h = size.height
        val scaleX = w / 412f
        val scaleY = h / 94f 

        val path = Path().apply {
            moveTo(241.29f * scaleX, 15.46f * scaleY)
            cubicTo(247.54f * scaleX, 22.24f * scaleY, 255.56f * scaleX, 28f * scaleY, 264.78f * scaleX, 28f * scaleY)
            lineTo(388f * scaleX, 28f * scaleY)
            cubicTo(401.26f * scaleX, 28f * scaleY, 412f * scaleX, 38.75f * scaleY, 412f * scaleX, 52f * scaleY)
            lineTo(412f * scaleX, 114f * scaleY)
            lineTo(0f * scaleX, 114f * scaleY)
            lineTo(0f * scaleX, 52f * scaleY)
            cubicTo(0f * scaleX, 38.75f * scaleY, 10.75f * scaleX, 28f * scaleY, 24f * scaleX, 28f * scaleY)
            lineTo(146.96f * scaleX, 28f * scaleY)
            cubicTo(156.34f * scaleX, 28f * scaleY, 164.49f * scaleX, 22.13f * scaleY, 170.89f * scaleX, 15.27f * scaleY)
            cubicTo(179.65f * scaleX, 5.87f * scaleY, 192.14f * scaleX, 0f * scaleY, 206f * scaleX, 0f * scaleY)
            cubicTo(219.95f * scaleX, 0f * scaleY, 232.52f * scaleX, 5.95f * scaleY, 241.29f * scaleX, 15.46f * scaleY)
            close()
        }

        drawPath(
            path = path,
            color = Color(0xFF2C3735)
        )
    }
}
