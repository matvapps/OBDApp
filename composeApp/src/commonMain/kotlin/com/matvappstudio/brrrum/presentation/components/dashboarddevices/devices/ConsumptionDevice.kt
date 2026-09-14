package com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.consumption
import com.matvappstudio.brrrum.presentation.Contract
import com.matvappstudio.brrrum.presentation.GreetingState
import com.matvappstudio.brrrum.presentation.components.AutoSizeText
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.LinearProgressBar
import com.matvappstudio.brrrum.presentation.theme.AppPurple
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import com.matvappstudio.brrrum.utils.PlatformUtils
import com.matvappstudio.brrrum.utils.sanitize
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun ConsumptionDevice(
    getMafValue: () -> Float,
    getSpeedValue: () -> Float,
    getFuelRateValue: () -> Float = { 0f },
    isMetric: Boolean = true,
    deviceUnit: String = "l/100km",
    modifier: Modifier = Modifier,
    greetingDuration: Int = Contract.GREETING_DURATION
) {
    val animatedProgress = remember { Animatable(0f) }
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

        // Sweep up
        animatedProgress.animateTo(1f, tween(greetingDuration, easing = accDecEasing))
        // Sweep down
        animatedProgress.animateTo(0f, tween(greetingDuration, easing = accDecEasing))
        
        GreetingState.hasPlayedGreeting = true
        isGreetingActive = false
    }

    val mafValue = getMafValue()
    val speedValue = getSpeedValue()
    val fuelRateValue = getFuelRateValue()

    val calculatedData = calculateConsumption(mafValue, speedValue, fuelRateValue, isMetric)
    
    LaunchedEffect(calculatedData.progress, isGreetingActive) {
        if (!isGreetingActive) {
            animatedProgress.animateTo(calculatedData.progress.sanitize(), tween(300))
        }
    }

    val valueStyle = remember { TextStyle(fontFeatureSettings = "tnum") }

    DashboardDeviceContainer(modifier = modifier.dashboardDeviceBackground()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AutoSizeText(
                text = stringResource(Res.string.consumption),
                color = AppPurple,
                fontSize = 12.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.2f)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .weight(1.75f)
            ) {
                LinearProgressBar(
                    progress = animatedProgress.value,
                    isStaircase = false,
                    showLabels = false, // Labels skipped for now
                    numRects = 21,
                    useAnimation = false
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .weight(1.2f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AutoSizeText(
                    text = PlatformUtils.formatDouble(calculatedData.value, 2),
                    color = AppWhite,
                    fontSize = 24.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp),
                    style = valueStyle
                )

                AutoSizeText(
                    text = if (calculatedData.isStationary) calculatedData.unit else deviceUnit,
                    color = AppTeal,
                    fontSize = 14.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp)
                )
            }
        }
    }
}

private data class ConsumptionData(
    val value: Double,
    val unit: String,
    val progress: Float,
    val isStationary: Boolean
)

private fun calculateConsumption(maf: Float, speed: Float, fuelRate: Float, isMetric: Boolean): ConsumptionData {
    val safeMaf = maf.sanitize()
    val safeSpeed = speed.sanitize()
    val safeFuelRate = fuelRate.sanitize()

    val airFuelRatio = 14.7
    val gasolineDensity = 750.0 // g/L
    
    // Пріоритет 1: Використовуємо прямий PID 015E (L/h), якщо він доступний (> 0)
    // Пріоритет 2: Розраховуємо через MAF (0110)
    val litresPerHour = if (safeFuelRate > 0f) {
        safeFuelRate.toDouble()
    } else {
        if (safeMaf <= 0f) return ConsumptionData(0.0, if (isMetric) "l/100km" else "mpg", 0f, false)
        val mMaf = if (isMetric) safeMaf.toDouble() else safeMaf.toDouble() / 0.132277
        (mMaf * 3600.0) / (airFuelRatio * gasolineDensity)
    }

    val mSpeed = if (isMetric) safeSpeed.toDouble() else safeSpeed.toDouble() / 0.621371

    return if (mSpeed < 1.0) {
        val displayValue = if (isMetric) litresPerHour else litresPerHour * 0.264172
        ConsumptionData(
            value = displayValue.sanitize(),
            unit = if (isMetric) "l/h" else "gal/h",
            progress = (displayValue / 5.0).toFloat().coerceIn(0f, 1f).sanitize(),
            isStationary = true
        )
    } else {
        val litresPer100km = (litresPerHour / mSpeed) * 100.0
        val displayValue = if (isMetric) litresPer100km else 235.215 / litresPer100km
        val progressVal = if (isMetric) litresPer100km else 235.215 / displayValue
        ConsumptionData(
            value = displayValue.sanitize(),
            unit = if (isMetric) "l/100km" else "mpg",
            progress = (progressVal / 20.0).toFloat().coerceIn(0f, 1f).sanitize(),
            isStationary = false
        )
    }
}
