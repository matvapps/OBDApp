package com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices

import android.graphics.BlurMaskFilter
import android.graphics.Matrix
import android.graphics.SweepGradient
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AutoSizeText
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.DashboardCombinedState
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppOrange
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppPurple
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppRed
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTeal
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTheme
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppWhite
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Montserrat

@Composable
fun CombinedSpeedometer(
    state: DashboardCombinedState,
    modifier: Modifier = Modifier
) {
    var isRpmMode by remember { mutableStateOf(false) }
    
    val animatedSpeed = remember { Animatable(0f) }
    val animatedRpm = remember { Animatable(0f) }

    LaunchedEffect(state.speedValue) {
        animatedSpeed.animateTo(state.speedValue, tween(800))
    }
    LaunchedEffect(state.rpmValue) {
        animatedRpm.animateTo(state.rpmValue, tween(800))
    }

    val startAngle = 123f
    val sweepAngle = 295f
    
    val speedProgress = (animatedSpeed.value / 240f).coerceIn(0f, 1f)
    val rpmProgress = (animatedRpm.value / 8000f).coerceIn(0f, 1f)

    DashboardDeviceContainer(
        modifier = modifier
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { isRpmMode = !isRpmMode }
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val glowRadius = 16.dp.toPx()
                val outerStrokeWidth = size.width * 0.022f
                val innerStrokeWidth = size.width * 0.017f
                
                // Shrink the drawing area to fit the glow
                val availableWidth = size.width - (glowRadius * 2)
                val availableHeight = size.height - (glowRadius * 2)
                
                val outerRadius = (availableWidth - outerStrokeWidth) / 2
                val innerRadius = outerRadius - outerStrokeWidth - 28.dp.toPx()
                
                val outerArcSize = Size(outerRadius * 2, outerRadius * 2)
                val innerArcSize = Size(innerRadius * 2, innerRadius * 2)
                
                val outerTopLeft = Offset(
                    (size.width - outerArcSize.width) / 2,
                    (size.height - outerArcSize.height) / 2
                )
                val innerTopLeft = Offset(
                    (size.width - innerArcSize.width) / 2,
                    (size.height - innerArcSize.height) / 2
                )

                // 1. Outer Speed Arc (Background)
                drawArc(
                    color = Color(0xFF2F3E3C),
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = outerTopLeft,
                    size = outerArcSize,
                    style = Stroke(width = outerStrokeWidth, cap = StrokeCap.Round)
                )

                // 2. Outer Speed Progress (Teal with Glow)
                if (speedProgress > 0) {
                    drawIntoCanvas { canvas ->
                        val paint = Paint().asFrameworkPaint().apply {
                            isAntiAlias = true
                            style = android.graphics.Paint.Style.STROKE
                            strokeWidth = outerStrokeWidth
                            strokeCap = android.graphics.Paint.Cap.ROUND
                            color = AppTeal.toArgb()
                            setShadowLayer(15.dp.toPx(), 0f, 0f, AppTeal.toArgb())
                        }
                        canvas.nativeCanvas.drawArc(
                            outerTopLeft.x, outerTopLeft.y,
                            outerTopLeft.x + outerArcSize.width, outerTopLeft.y + outerArcSize.height,
                            startAngle, sweepAngle * speedProgress,
                            false, paint
                        )
                    }
                    
                    drawArc(
                        color = AppTeal,
                        startAngle = startAngle,
                        sweepAngle = sweepAngle * speedProgress,
                        useCenter = false,
                        topLeft = outerTopLeft,
                        size = outerArcSize,
                        style = Stroke(width = outerStrokeWidth, cap = StrokeCap.Round)
                    )
                }

                // 3. Ticks for Speed
                val tickCount = 26
                val tickStep = sweepAngle / (tickCount - 1)
                val tickBaseRadius = outerRadius - (outerStrokeWidth / 2)
                
                for (i in 0 until tickCount) {
                    val angle = startAngle + (i * tickStep)
                    val isMajor = i % 2 == 0
                    val tickLength = if (isMajor) size.width * 0.05f else size.width * 0.025f
                    val tickWidth = if (isMajor) 2.5.dp.toPx() else 2.dp.toPx()
                    
                    val tickColor = if (speedProgress > 0.005f && startAngle + (i * tickStep) <= startAngle + (sweepAngle * speedProgress) + 0.1f) {
                        AppTeal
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

                // 4. Inner RPM Arc (Background)
                drawArc(
                    color = Color(0xFF2F3E3C),
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = innerTopLeft,
                    size = innerArcSize,
                    style = Stroke(width = innerStrokeWidth, cap = StrokeCap.Round)
                )

                // 5. Inner RPM Progress (Gradient Glow with BlurMaskFilter)
                if (rpmProgress > 0) {
                    val rpmBrush = Brush.sweepGradient(
                        0.0f to AppOrange,
                        0.05f to AppOrange,
                        0.5f to AppOrange,
                        0.95f to AppRed,
                        1.0f to AppRed,
                        center = center
                    )

                    drawIntoCanvas { canvas ->
                        // Glow Layer with real Blur
                        val blurPaint = Paint().asFrameworkPaint().apply {
                            isAntiAlias = true
                            style = android.graphics.Paint.Style.STROKE
                            strokeWidth = innerStrokeWidth + 4.dp.toPx()
                            strokeCap = android.graphics.Paint.Cap.ROUND
                            maskFilter = BlurMaskFilter(12.dp.toPx(), BlurMaskFilter.Blur.NORMAL)
                            alpha = (255 * 0.45f).toInt() // Slightly higher alpha for visibility
                            
                            // Native Gradient for Glow
                            val matrix = Matrix()
                            matrix.postRotate(startAngle, center.x, center.y)
                            val nativeSweep = SweepGradient(
                                center.x, center.y,
                                intArrayOf(AppOrange.toArgb(), AppOrange.toArgb(), AppOrange.toArgb(), AppRed.toArgb(), AppRed.toArgb()),
                                floatArrayOf(0f, 0.05f, 0.5f, 0.95f, 1f)
                            )
                            nativeSweep.setLocalMatrix(matrix)
                            shader = nativeSweep
                        }
                        
                        canvas.nativeCanvas.drawArc(
                            innerTopLeft.x, innerTopLeft.y,
                            innerTopLeft.x + innerArcSize.width, innerTopLeft.y + innerArcSize.height,
                            startAngle, sweepAngle * rpmProgress,
                            false, blurPaint
                        )
                    }

                    // Main Arc
                    rotate(startAngle) {
                        drawArc(
                            brush = rpmBrush,
                            startAngle = 0f,
                            sweepAngle = sweepAngle * rpmProgress,
                            useCenter = false,
                            topLeft = innerTopLeft,
                            size = innerArcSize,
                            style = Stroke(width = innerStrokeWidth, cap = StrokeCap.Round)
                        )
                    }
                }
            }

            // 6. Center Texts
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize(0.6f)
            ) {
                // Title
                AutoSizeText(
                    text = if (isRpmMode) stringResource(R.string.gauge_rpm_title) 
                           else stringResource(R.string.gauge_speed_title),
                    color = AppPurple,
                    fontSize = 24.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium
                )
                
                // Value
                val valueStyle = remember { TextStyle(fontFeatureSettings = "tnum") }
                AutoSizeText(
                    text = if (isRpmMode) animatedRpm.value.toInt().toString() 
                           else animatedSpeed.value.toInt().toString(),
                    color = AppWhite,
                    fontSize = 72.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    style = valueStyle
                )
                
                // Unit
                AutoSizeText(
                    text = if (isRpmMode) stringResource(R.string.gauge_rpm_unit) 
                           else state.deviceUnit,
                    color = AppWhite,
                    fontSize = 24.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

@Preview
@Composable
fun CombinedSpeedometerPreview() {
    AppTheme {
        Box(modifier = Modifier.size(300.dp).padding(16.dp)) {
            CombinedSpeedometer(
                state = DashboardCombinedState(
                    deviceUnit = "km/h",
                    speedValue = 180f,
                    rpmValue = 5500f,
                    isConnected = true
                )
            )
        }
    }
}
