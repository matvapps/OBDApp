package com.matvappstudio.brrrum.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.presentation.theme.AppOrange

@Composable
fun FlowingDotsLoading(
    modifier: Modifier = Modifier,
    dotCount: Int = 5,
    dotSize: Dp = 8.dp,
    dotSpacing: Dp = 16.dp,
    animationDuration: Int = 600,
    color: Color = AppOrange
) {
    val infiniteTransition = rememberInfiniteTransition()

    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(animationDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    val spacingPx = with(LocalDensity.current) { dotSpacing.toPx() }
    val sizePx = with(LocalDensity.current) { dotSize.toPx() }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(dotSize * 3)
    ) {
        val width = size.width
        if (width <= 0f) return@Canvas

        // Позиції 5 точок посередині
        val totalMiddleWidth = (dotCount - 1) * spacingPx
        val startX = (width - totalMiddleWidth) / 2f
        val centerY = size.height / 2f
        val radius = sizePx / 2f

        // 1. Нова точка, що влітає з-за лівого краю екрана до першої позиції (Slot 0)
        val entryStartX = -sizePx * 2f
        val entryX = entryStartX + progress * (startX - entryStartX)
        val entryAlpha = progress.coerceIn(0f, 1f)

        if (entryAlpha > 0f) {
            drawCircle(
                color = color.copy(alpha = entryAlpha),
                radius = radius,
                center = Offset(entryX, centerY)
            )
        }

        // 2. Середні точки, що зсуваються на 1 крок праворуч (від Slot k до Slot k+1)
        for (k in 0 until (dotCount - 1)) {
            val fromX = startX + k * spacingPx
            val toX = startX + (k + 1) * spacingPx
            val x = fromX + progress * (toX - fromX)

            drawCircle(
                color = color,
                radius = radius,
                center = Offset(x, centerY)
            )
        }

        // 3. Остання точка, що вилітає з останньої позиції (Slot dotCount-1) за правий край екрана
        val exitStartX = startX + (dotCount - 1) * spacingPx
        val exitEndX = width + sizePx * 2f
        val exitX = exitStartX + progress * (exitEndX - exitStartX)
        val exitAlpha = (1f - progress).coerceIn(0f, 1f)

        if (exitAlpha > 0f) {
            drawCircle(
                color = color.copy(alpha = exitAlpha),
                radius = radius,
                center = Offset(exitX, centerY)
            )
        }
    }
}
