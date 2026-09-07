package com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices

import android.graphics.Paint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AutoSizeText
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppOrange
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppPurple
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppRed
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTeal
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppWhite
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Montserrat

/**
 * Shared drawing logic for Gauge-style devices.
 */
@Composable
fun GaugeBase(
    value: Float,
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
    strokeWidthRatio: Float = 0.05f // Thinner progress
) {
    val animatedValue = remember { Animatable(min) }
    val valueStyle = remember { TextStyle(fontFeatureSettings = "tnum") }
    
    LaunchedEffect(value) {
        animatedValue.animateTo(value, tween(800))
    }

    val progress = ((animatedValue.value - min) / (max - min)).coerceIn(0f, 1f)
    val currentAngle = startAngle + (sweepAngle * progress)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = size.width * strokeWidthRatio
            val radius = (size.width - strokeWidth) / 2
            val arcSize = Size(radius * 2, radius * 2)
            val topLeft = Offset((size.width - arcSize.width) / 2, (size.height - arcSize.height) / 2)

            // 1. Background Arc
            drawArc(
                color = Color(0xFF2F3E3C),
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            )

            // 2. Ticks (Attached to the arc, pointing inwards)
            val tickCount = 17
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
                        // Start from the inner edge of the arc
                        start = Offset(center.x + tickBaseRadius, center.y),
                        end = Offset(center.x + tickBaseRadius - tickLength, center.y),
                        strokeWidth = tickWidth,
                        cap = StrokeCap.Round
                    )
                }
            }

            // 3. Active Progress Arc
            if (progress > 0) {
                val brush = if (useMultiColor) {
                    Brush.sweepGradient(
                        0.0f to AppTeal,
                        0.05f to AppTeal, // Larger dead zone to hide bleed
                        0.5f to AppOrange,
                        0.95f to AppRed,
                        1.0f to AppRed,
                        center = center
                    )
                } else {
                    SolidColor(AppTeal)
                }

                rotate(startAngle) {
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

            // 4. Needle (Indicator)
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

        // 5. Center Texts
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
    numRects: Int = 20
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 800),
        label = "LinearProgress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val labelHeight = if (showLabels) 8.dp.toPx() else 0f
        val topPadding = if (showLabels) labelHeight + 4.dp.toPx() else 0f
        
        val spacing = 1.dp.toPx()
        val rectWidth = (size.width - (numRects - 1) * spacing) / numRects
        val totalHeight = size.height - topPadding

        // Text paint for labels
        val textPaint = Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 6.dp.toPx()
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }

        for (i in 0 until numRects) {
            val left = i * (rectWidth + spacing)
            
            val pt = if (isStaircase) {
                // Staircase: height increases with index
                totalHeight - (totalHeight * (i + 1) / numRects)
            } else {
                // Jagged: alternating heights
                if (i % 2 != 0) totalHeight / 4f else 0f
            }

            val isActive = (i.toFloat() / numRects) < animatedProgress
            val color = if (isActive) {
                getGaugeGradientColor(i.toFloat() / numRects)
            } else {
                Color(0xFF2F3E3C)
            }

            val path = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(
                            left = left,
                            top = topPadding + pt,
                            right = left + rectWidth,
                            bottom = size.height
                        ),
                        topLeft = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                        topRight = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                )
            }
            drawPath(path = path, color = color)
            
            // Draw labels if needed
            if (showLabels && i % 2 == 0) {
                drawIntoCanvas { canvas ->
                    canvas.nativeCanvas.drawText(
                        "$i",
                        left + rectWidth / 2,
                        labelHeight,
                        textPaint
                    )
                }
            }
        }
        
        // Optionally draw the last label (e.g. 20)
        if (showLabels) {
            drawIntoCanvas { canvas ->
                canvas.nativeCanvas.drawText(
                    "$numRects",
                    size.width - rectWidth / 2,
                    labelHeight,
                    textPaint
                )
            }
        }
    }
}

fun getGaugeGradientColor(fraction: Float): Color {
    return when {
        fraction <= 0.5f -> lerpColor(AppTeal, AppOrange, fraction * 2f)
        else -> lerpColor(AppOrange, AppRed, (fraction - 0.5f) * 2f)
    }
}

fun lerpColor(start: Color, end: Color, fraction: Float): Color {
    return Color(
        red = start.red + (end.red - start.red) * fraction,
        green = start.green + (end.green - start.green) * fraction,
        blue = start.blue + (end.blue - start.blue) * fraction,
        alpha = start.alpha + (end.alpha - start.alpha) * fraction
    )
}
