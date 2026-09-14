package com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.gauge_rpm_title
import brrrum.composeapp.generated.resources.gauge_rpm_unit
import brrrum.composeapp.generated.resources.gauge_speed_title
import com.matvappstudio.brrrum.presentation.Contract
import com.matvappstudio.brrrum.presentation.GreetingState
import com.matvappstudio.brrrum.presentation.components.AutoSizeText
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppPurple
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import com.matvappstudio.brrrum.utils.PlatformUtils
import com.matvappstudio.brrrum.utils.sanitize
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun CombinedSpeedometer(
    getSpeedValue: () -> Float,
    getRpmValue: () -> Float,
    deviceUnit: String,
    isConnected: Boolean,
    modifier: Modifier = Modifier,
    maxSpeed: Float = 240f,
    maxRpm: Float = 8000f,
    greetingDuration: Int = Contract.GREETING_DURATION
) {
    var isRpmMode by remember { mutableStateOf(false) }
    
    val animatedSpeed = remember { Animatable(0f) }
    val animatedRpm = remember { Animatable(0f) }

    var isGreetingActive by remember { mutableStateOf(!GreetingState.hasPlayedGreeting) }
    val accDecEasing = remember { CubicBezierEasing(0.42f, 0f, 0.58f, 1f) }

    LaunchedEffect(GreetingState.startTime) {
        if (GreetingState.hasPlayedGreeting || GreetingState.startTime == 0L) {
            isGreetingActive = false
            return@LaunchedEffect
        }
        
        val now = PlatformUtils.currentTimeMillis()
        val initialDelay = (GreetingState.startTime - now).coerceAtLeast(0L)
        delay(initialDelay.milliseconds)
        
        // 1. Sweep to Max
        val sweepUpSpeed = launch {
            animatedSpeed.animateTo(260f, tween(greetingDuration, easing = accDecEasing))
        }
        val sweepUpRpm = launch {
            animatedRpm.animateTo(maxRpm, tween(greetingDuration, easing = accDecEasing))
        }
        
        sweepUpSpeed.join()
        sweepUpRpm.join()
        
        // 2. Sweep back to 0
        val sweepDownSpeed = launch {
            animatedSpeed.animateTo(0f, tween(greetingDuration, easing = accDecEasing))
        }
        val sweepDownRpm = launch {
            animatedRpm.animateTo(0f, tween(greetingDuration, easing = accDecEasing))
        }
        
        sweepDownSpeed.join()
        sweepDownRpm.join()
        
        GreetingState.hasPlayedGreeting = true
        isGreetingActive = false
    }

    LaunchedEffect(getSpeedValue, isGreetingActive) {
        if (isGreetingActive) return@LaunchedEffect
        snapshotFlow { getSpeedValue() }
            .distinctUntilChanged()
            .collect { value ->
                animatedSpeed.animateTo(value.sanitize(), tween(500))
            }
    }
    
    LaunchedEffect(getRpmValue, isGreetingActive) {
        if (isGreetingActive) return@LaunchedEffect
        snapshotFlow { getRpmValue() }
            .distinctUntilChanged()
            .collect { value ->
                animatedRpm.animateTo(value.sanitize(), tween(500))
            }
    }

    val startAngle = 123f
    val sweepAngle = 295f
    
    val speedProgress = if (maxSpeed == 0f) 0f else (animatedSpeed.value / maxSpeed).coerceIn(0f, 1f).sanitize()
    val rpmProgress = if (maxRpm == 0f) 0f else (animatedRpm.value / maxRpm).coerceIn(0f, 1f).sanitize()

    DashboardDeviceContainer(
        modifier = modifier
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { isRpmMode = !isRpmMode }
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val outerStrokeWidth = size.width * 0.022f
                val innerStrokeWidth = size.width * 0.017f
                
                val outerRadius = (size.width - outerStrokeWidth) / 2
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

                // 2. Outer Speed Progress
                if (speedProgress > 0) {
                    // Refined Glow: More layers, thinner increments, smoother falloff
                    val glowLayers = 16
                    val maxGlowWidth = outerStrokeWidth * 3.5f
                    for (i in 1..glowLayers) {
                        val ratio = i.toFloat() / glowLayers
                        val layerAlpha = 0.07f * (1f - ratio * ratio)
                        val strokeWidth = outerStrokeWidth + (maxGlowWidth - outerStrokeWidth) * ratio
                        
                        drawArc(
                            color = AppTeal.copy(alpha = layerAlpha),
                            startAngle = startAngle,
                            sweepAngle = sweepAngle * speedProgress,
                            useCenter = false,
                            topLeft = outerTopLeft,
                            size = outerArcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }

                    // Main Arc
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
                val tickCount = 27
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

                // Не чіпати кольори, alpha, glow settings
                // 5. Inner RPM Progress
                if (rpmProgress > 0) {
                    val rpmBrush = Brush.sweepGradient(
                        0.0f to AppOrange,
                        0.05f to AppOrange,
                        0.5f to AppOrange,
                        0.95f to AppOrange,
                        1.0f to AppOrange,
                        center = center
                    )
                    
                    val glowBrush = Brush.sweepGradient(
                        0.0f to AppOrange.copy(alpha = 1f),
                        0.05f to AppOrange.copy(alpha = 1f),
                        0.5f to AppOrange.copy(alpha = 1f),
                        0.95f to AppOrange.copy(alpha = 1f),
                        1.0f to AppOrange.copy(alpha = 1f),
                        center = center
                    )

                    rotate(startAngle) {
                        // Refined Glow for RPM: 12 thinner layers
                        val glowLayers = 12
                        val maxGlowWidth = innerStrokeWidth * 3.5f
                        for (i in 1..glowLayers) {
                            val ratio = i.toFloat() / glowLayers
                            val layerAlpha = 0.15f * (1f - ratio * ratio)
                            val strokeWidth = innerStrokeWidth + (maxGlowWidth - innerStrokeWidth) * ratio

                            drawArc(
                                brush = glowBrush,
                                alpha = layerAlpha,
                                startAngle = 0f,
                                sweepAngle = sweepAngle * rpmProgress,
                                useCenter = false,
                                topLeft = innerTopLeft,
                                size = innerArcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                        
                        // Main Arc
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

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize(0.6f)
            ) {
                AutoSizeText(
                    text = if (isRpmMode) stringResource(Res.string.gauge_rpm_title)
                    else stringResource(Res.string.gauge_speed_title),
                    color = AppPurple,
                    fontSize = 24.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium
                )
                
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

                AutoSizeText(
                    text = if (isRpmMode) stringResource(Res.string.gauge_rpm_unit)
                    else deviceUnit,
                    color = AppWhite,
                    fontSize = 24.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}
