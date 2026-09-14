package com.matvappstudio.brrrum.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ic_ai_agent
import brrrum.composeapp.generated.resources.ic_chart
import brrrum.composeapp.generated.resources.ic_engine_base
import brrrum.composeapp.generated.resources.ic_garage
import brrrum.composeapp.generated.resources.ic_settings
import com.matvappstudio.brrrum.presentation.navigation.Screen
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppGrayDark
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppOrangeBrush
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

sealed class BottomNavItem(val screen: Screen, val icon: DrawableResource) {
    object Statistics : BottomNavItem(Screen.ChartsLive, Res.drawable.ic_chart)
    object Diagnostics : BottomNavItem(Screen.Diagnostics, Res.drawable.ic_engine_base)
    object AiAgent : BottomNavItem(Screen.AiAgent, Res.drawable.ic_ai_agent)
    object Garage : BottomNavItem(Screen.Garage, Res.drawable.ic_garage)
    object Settings : BottomNavItem(Screen.Settings, Res.drawable.ic_settings)
}

@Composable
fun CustomBottomBar(
    currentRoute: String?,
    hasFaults: Boolean = false,
    isMilOn: Boolean = false,
    analysisProgresses: List<Float> = emptyList(),
    maxSegments: Int = 4,
    onNavItemClick: (BottomNavItem) -> Unit
) {
    val items = listOf(
        BottomNavItem.Statistics,
        BottomNavItem.Diagnostics,
        BottomNavItem.AiAgent,
        BottomNavItem.Garage,
        BottomNavItem.Settings
    )

    val barHeight = 76.dp
    val humpHeight = 32.dp
    val humpWidth = 150.dp
    val cornerRadius = 20.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(barHeight + humpHeight)
            .drawBehind {
                val cr = cornerRadius.toPx()
                val hw = humpWidth.toPx()
                val hh = humpHeight.toPx()
                val bh = barHeight.toPx()

                val barTopY = size.height - bh
                val humpTopY = barTopY - hh
                val middle = size.width / 2

                val path = Path().apply {
                    moveTo(0f, size.height)
                    lineTo(size.width, size.height)
                    lineTo(size.width, barTopY + cr)

                    arcTo(
                        rect = Rect(size.width - cr * 2, barTopY, size.width, barTopY + cr * 2),
                        startAngleDegrees = 0f,
                        sweepAngleDegrees = -90f,
                        forceMoveTo = false
                    )

                    lineTo(middle + hw / 2, barTopY)

                    cubicTo(
                        x1 = middle + hw / 3.5f, y1 = barTopY,
                        x2 = middle + hw / 4, y2 = humpTopY,
                        x3 = middle, y3 = humpTopY
                    )
                    cubicTo(
                        x1 = middle - hw / 4, y1 = humpTopY,
                        x2 = middle - hw / 3.5f, y2 = barTopY,
                        x3 = middle - hw / 2, y3 = barTopY
                    )

                    lineTo(cr, barTopY)

                    arcTo(
                        rect = Rect(0f, barTopY, cr * 2, barTopY + cr * 2),
                        startAngleDegrees = 270f,
                        sweepAngleDegrees = -90f,
                        forceMoveTo = false
                    )

                    close()
                }

                // Generic shadow (KMP compatible)
                // For a more complex glow/shadow, we would need expect/actual or a KMP library.
                // For now, just the main background.

                drawPath(path, color = AppGrayDark)
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        // Navigation Content
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                if (index == 2) {
                    Spacer(modifier = Modifier.width(120.dp))
                } else {
                    val isSelected = currentRoute?.contains(item.screen.route) == true
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onNavItemClick(item) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(item.icon),
                                contentDescription = null,
                                tint = if (item == BottomNavItem.Diagnostics && (hasFaults || isMilOn)) AppOrange else AppGray,
                                modifier = Modifier.size(30.dp)
                            )

                            // TODO: is this neccessary?
//                            if (item == BottomNavItem.Diagnostics && (hasFaults || isMilOn)) {
//                                Box(
//                                    modifier = Modifier
//                                        .align(Alignment.TopEnd)
//                                        .padding(top = 15.dp, end = 15.dp)
//                                        .size(10.dp)
//                                        .background(
//                                            color = if (isMilOn) AppRed else AppOrange,
//                                            shape = CircleShape
//                                        )
//                                )
//                            }
                        }
                    }
                }
            }
        }

        // AI Agent Button with Progress
        Box(
            modifier = Modifier
                .padding(bottom = barHeight - 48.dp)
                .size(72.dp)
                .zIndex(1f),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    AppOrange.copy(alpha = .4f),
                                    AppOrange.copy(alpha = .15f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = size.width * 0.9f
                            ),
                            radius = size.width * 0.9f,
                            center = center
                        )
                    }
                    .clip(CircleShape)
                    .background(AppOrangeBrush)
                    .clickable { onNavItemClick(BottomNavItem.AiAgent) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_ai_agent),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }

            SegmentedCircularProgressBar(
                progresses = analysisProgresses,
                maxSegments = maxSegments,
                modifier = Modifier.size(64.6.dp),
                strokeWidth = 4.dp
            )
        }
    }
}

@Composable
private fun SegmentedCircularProgressBar(
    progresses: List<Float>,
    maxSegments: Int,
    modifier: Modifier = Modifier,
    color: Brush = AppOrangeBrush,
    trackColor: Color = AppGray.copy(alpha = 0.15f),
    strokeWidth: Dp = 4.dp,
    gapDegree: Float = 10f
) {
    val activeProgresses = progresses.take(maxSegments)
    if (activeProgresses.isEmpty()) return

    val infiniteTransition = rememberInfiniteTransition()
    val indeterminateOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val numSegments = activeProgresses.size
    val totalGap = gapDegree * numSegments
    val sweepAngle = (360f - totalGap) / numSegments

    Canvas(modifier = modifier) {
        val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
        
        activeProgresses.forEachIndexed { index, progress ->
            val startAngle = -90f + index * (sweepAngle + gapDegree) + gapDegree / 2f
            val isIndeterminate = progress < 0f || progress >= 1f

            // Draw track
            drawArc(
                color = trackColor,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = stroke
            )

            // Draw progress
            if (isIndeterminate) {
                val subSweep = sweepAngle * 0.3f
                val currentStart = startAngle + (sweepAngle - subSweep) * indeterminateOffset
                drawArc(
                    brush = color,
                    startAngle = currentStart,
                    sweepAngle = subSweep,
                    useCenter = false,
                    style = stroke
                )
            } else {
                drawArc(
                    brush = color,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle * progress.coerceIn(0f, 1f),
                    useCenter = false,
                    style = stroke
                )
            }
        }
    }
}

