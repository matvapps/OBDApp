package com.matvappstudio.brrrum.presentation.components.dashboarddevices

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.presentation.components.AutoSizeText
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppPurple
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import com.matvappstudio.brrrum.utils.sanitize

@Composable
fun GaugeBase(
    getValue: () -> Float,
    min: Float,
    max: Float,
    title: String,
    unit: String,
    modifier: Modifier = Modifier,
    startAngle: Float = 135f,
    sweepAngle: Float = 270f,
    useMultiColor: Boolean = true,
    showNeedle: Boolean = false,
    centerValueOverride: String? = null,
    strokeWidthRatio: Float = 0.05f,
    tickCount: Int = 17
) {
    val animatedValue = remember { Animatable(min) }
    val valueStyle = remember { TextStyle(fontFeatureSettings = "tnum") }
    
    LaunchedEffect(getValue) {
        snapshotFlow { getValue() }
            .collect { value ->
                animatedValue.animateTo(value.sanitize(), tween(800))
            }
    }

    val progress by remember {
        derivedStateOf {
            if (max - min == 0f) 0f
            else ((animatedValue.value - min) / (max - min)).coerceIn(0f, 1f).sanitize()
        }
    }
    val currentAngle by remember {
        derivedStateOf { startAngle + (sweepAngle * progress) }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = size.width * strokeWidthRatio
            val radius = (size.width - strokeWidth) / 2
            val arcSize = Size(radius * 2, radius * 2)
            val topLeft = Offset((size.width - arcSize.width) / 2, (size.height - arcSize.height) / 2)

            drawArc(
                color = Color(0xFF2F3E3C),
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            )

            val tickStep = (sweepAngle - 2) / (tickCount - 1)
            val tickBaseRadius = radius - (strokeWidth / 2)
            
            for (i in 0 until tickCount) {
                val angle = startAngle + 1 + (i * tickStep)
                val isMajor = i % 2 == 0
                val tickLength = if (isMajor) size.width * 0.06f else size.width * 0.03f
                val tickWidth = if (isMajor) 1.5.dp.toPx() else 1.dp.toPx()
                
                val tickColor = if (progress > 0.005f && startAngle + (i * tickStep) <= currentAngle + 0.1f) {
                    if (useMultiColor) getGaugeGradientColor(i.toFloat() / (tickCount - 1)) else AppTeal
                } else {
                    Color(0xFF2F3E3C)
                }

                rotate(angle) {
                    drawLine(
                        color = tickColor,
                        start = Offset(center.x + tickBaseRadius, center.y),
                        end = Offset(center.x + tickBaseRadius - tickLength, center.y),
                        strokeWidth = tickWidth,
                        cap = StrokeCap.Round
                    )
                }
            }

            if (progress > 0) {
                val brush = if (useMultiColor) {
                    Brush.sweepGradient(
                        0.0f to AppTeal,
                        0.05f to AppTeal,
                        0.5f to AppOrange,
                        0.95f to AppRed,
                        1.0f to AppRed,
                        center = center
                    )
                } else {
                    SolidColor(AppTeal)
                }

                rotate(startAngle) {
                    // Refined Glow: 12 thinner layers with quadratic alpha falloff
                    val glowLayers = 12
                    val maxGlowWidth = strokeWidth * 3f
                    for (i in 1..glowLayers) {
                        val ratio = i.toFloat() / glowLayers
                        val layerAlpha = 0.1f * (1f - ratio * ratio)
                        val layerWidth = strokeWidth + (maxGlowWidth - strokeWidth) * ratio

                        drawArc(
                            brush = brush,
                            alpha = layerAlpha,
                            startAngle = 0f,
                            sweepAngle = sweepAngle * progress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = layerWidth, cap = StrokeCap.Butt)
                        )
                    }

                    drawArc(
                        brush = brush,
                        startAngle = 0f,
                        sweepAngle = sweepAngle * progress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )
                }
            }

            if (showNeedle) {
                rotate(currentAngle) {
                    val needleWidth = 3.dp.toPx()
                    val needleLength = radius * 0.9f
                    
                    drawLine(
                        color = AppWhite,
                        start = center,
                        end = Offset(center.x + needleLength, center.y),
                        strokeWidth = needleWidth,
                        cap = StrokeCap.Round
                    )
                    
                    drawCircle(
                        color = AppWhite,
                        radius = 4.dp.toPx(),
                        center = center
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize(0.7f)
        ) {
            if (title.isNotEmpty()) {
                AutoSizeText(
                    text = title,
                    color = AppPurple,
                    fontSize = 12.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium
                )
            }
            AutoSizeText(
                text = centerValueOverride ?: animatedValue.value.toInt().toString(),
                color = AppWhite,
                fontSize = 40.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Bold,
                style = valueStyle
            )
            if (unit.isNotEmpty()) {
                AutoSizeText(
                    text = unit,
                    color = AppTeal,
                    fontSize = 14.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun LinearProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    isStaircase: Boolean = false,
    showLabels: Boolean = false,
    numRects: Int = 20,
    useAnimation: Boolean = true
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.sanitize(),
        animationSpec = if (useAnimation) tween(durationMillis = 800) else snap(),
        label = "LinearProgress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val labelHeight = if (showLabels) 8.dp.toPx() else 0f
        val topPadding = if (showLabels) labelHeight + 4.dp.toPx() else 0f
        
        val spacing = 1.dp.toPx()
        val rectWidth = (size.width - (numRects - 1) * spacing) / numRects
        val totalHeight = size.height - topPadding

        for (i in 0 until numRects) {
            val left = i * (rectWidth + spacing)
            
            val pt = if (isStaircase) {
                totalHeight - (totalHeight * (i + 1) / numRects)
            } else {
                if (i % 2 != 0) totalHeight / 4f else 0f
            }

            val isActive = (i.toFloat() / numRects) < animatedProgress
            val color = if (isActive) {
                getGaugeGradientColor(i.toFloat() / numRects)
            } else {
                Color(0xFF2F3E3C)
            }

            drawRoundRect(
                color = color,
                topLeft = Offset(left, topPadding + pt),
                size = Size(rectWidth, size.height - (topPadding + pt)),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
        }
    }
}

fun getGaugeGradientColor(fraction: Float): Color {
    return when {
        fraction <= 0.5f -> lerp(AppTeal, AppOrange, fraction * 2f)
        else -> lerp(AppOrange, AppRed, (fraction - 0.5f) * 2f)
    }
}
