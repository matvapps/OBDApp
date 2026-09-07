package com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AutoSizeText
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.DashboardConsumptionState
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.LinearProgressBar
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppPurple
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTeal
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTheme
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppWhite
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Montserrat

@Composable
fun ConsumptionDevice(
    state: DashboardConsumptionState,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val locale = configuration.locales[0]

    val calculatedData = remember(state.mafValue, state.speedValue, state.isMetric) {
        calculateConsumption(state.mafValue, state.speedValue, state.isMetric)
    }
    val valueStyle = remember { TextStyle(fontFeatureSettings = "tnum") }

    DashboardDeviceContainer(modifier = modifier.dashboardDeviceBackground()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            AutoSizeText(
                text = stringResource(R.string.consumption),
                color = AppPurple,
                fontSize = 14.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.3f)
            )

            // Custom Progress Bar (Jagged)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .weight(1.75f)
            ) {
                LinearProgressBar(
                    progress = calculatedData.progress,
                    isStaircase = false,
                    showLabels = true,
                    numRects = 21
                )
            }

            // Values and Units
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .weight(1.2f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AutoSizeText(
                    text = String.format(locale, "%.2f", calculatedData.value),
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
                    text = if (calculatedData.isStationary) calculatedData.unit else state.deviceUnit,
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

private fun calculateConsumption(maf: Float, speed: Float, isMetric: Boolean): ConsumptionData {
    if (maf <= 0f) return ConsumptionData(0.0, if (isMetric) "l/100km" else "mpg", 0f, false)

    val mMaf = if (isMetric) maf.toDouble() else maf.toDouble() / 0.132277
    val mSpeed = if (isMetric) speed.toDouble() else speed.toDouble() / 0.621371

    val airFuelRatio = 14.7
    val gasolineDensity = 750.0 // g/L
    val litresPerHour = (mMaf * 3600.0) / (airFuelRatio * gasolineDensity)

    return if (mSpeed < 1.0) {
        val displayValue = if (isMetric) litresPerHour else litresPerHour * 0.264172
        ConsumptionData(
            value = displayValue,
            unit = if (isMetric) "l/h" else "gal/h",
            progress = (displayValue / 5.0).toFloat().coerceIn(0f, 1f),
            isStationary = true
        )
    } else {
        val litresPer100km = (litresPerHour / mSpeed) * 100.0
        val displayValue = if (isMetric) litresPer100km else 235.215 / litresPer100km
        val progressVal = if (isMetric) litresPer100km else 235.215 / displayValue
        ConsumptionData(
            value = displayValue,
            unit = if (isMetric) "l/100km" else "mpg",
            progress = (progressVal / 20.0).toFloat().coerceIn(0f, 1f),
            isStationary = false
        )
    }
}

@Preview
@Composable
fun ConsumptionDevicePreview() {
    AppTheme {
        Box(modifier = Modifier.size(width = 250.dp, height = 80.dp).padding(8.dp)) {
            ConsumptionDevice(
                state = DashboardConsumptionState(
                    mafValue = 15f,
                    speedValue = 80f,
                    isMetric = true,
                    isConnected = true
                )
            )
        }
    }
}
