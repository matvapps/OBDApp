package com.matvappstudio.brrrum.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun AnimatedHistoryIcon(
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    size: Dp = 24.dp,
    isRunning: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition()
    
    val minuteRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearInterpolator()),
            repeatMode = RepeatMode.Restart
        )
    )

    val hourRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(24000, easing = LinearInterpolator()),
            repeatMode = RepeatMode.Restart
        )
    )

    Canvas(modifier = modifier.size(size)) {
        val strokeWidth = 1.5.dp.toPx()
        val radius = (size.toPx() - strokeWidth) / 2
        val center = Offset(size.toPx() / 2, size.toPx() / 2)

        // 1. Clock Circle (partial as in ic_history)
        // PathData: M7.328,4.414L3.666,4.107C8.025,-0.496 15.29,-0.693 19.893,3.666C24.496,8.025 24.693,15.29 20.334,19.893C15.975,24.496 8.71,24.693 4.107,20.334C0.69,17.097 -0.299,12.259 1.202,8.097
        // Let's just draw an arc for simplicity or a full circle if preferred.
        // The original is an open circle with an arrow.
        
        drawArc(
            color = color,
            startAngle = 135f,
            sweepAngle = 315f,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
        
        // Arrow head at the end of the arc (approximate)
        // M7.328,4.414L3.666,4.107
        // Simplified:
        // rotate(135f) { ... }

        // 2. Hour Hand
        rotate(if (isRunning) hourRotation else 0f, center) {
            drawLine(
                color = color,
                start = center,
                end = Offset(center.x, center.y - radius * 0.5f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }

        // 3. Minute Hand
        rotate(if (isRunning) minuteRotation else 0f, center) {
            drawLine(
                color = color,
                start = center,
                end = Offset(center.x + radius * 0.7f, center.y),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

private class LinearInterpolator : Easing {
    override fun transform(fraction: Float): Float = fraction
}
