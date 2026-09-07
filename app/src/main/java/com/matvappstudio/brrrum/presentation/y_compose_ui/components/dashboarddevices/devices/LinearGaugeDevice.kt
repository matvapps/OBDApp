package com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AutoSizeText
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.ComposeDeviceSize
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.ComposeDeviceType
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.DashboardValueState
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.LinearProgressBar
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppPurple
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTeal
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTheme
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppWhite
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Montserrat

@Composable
fun LinearGaugeDevice(
    state: DashboardValueState,
    modifier: Modifier = Modifier,
    min: Float = 0f,
    max: Float = 100f
) {
    val value = state.value.toFloatOrNull() ?: 0f
    val progress = ((value - min) / (max - min)).coerceIn(0f, 1f)
    val valueStyle = remember { TextStyle(fontFeatureSettings = "tnum") }

    DashboardDeviceContainer(modifier = modifier.dashboardDeviceBackground()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            AutoSizeText(
                text = state.title,
                color = AppPurple,
                fontSize = 14.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .weight(1.1f)
            )

            // Staircase Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp)
                    .weight(5f)
            ) {
                LinearProgressBar(
                    progress = progress,
                    isStaircase = true,
                    numRects = 30
                )
            }

            // Value and Unit
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 1.dp)
                    .weight(1.15f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AutoSizeText(
                    text = String.format("%.1f", value),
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
                    text = state.deviceUnit,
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

@Preview
@Composable
fun LinearGaugeDevicePreview() {
    AppTheme {
        Box(modifier = Modifier.width(250.dp).height(100.dp)) {
            LinearGaugeDevice(
                state = DashboardValueState(
                    deviceId = "010C",
                    title = "RPM",
                    deviceUnit = "rpm",
                    deviceSize = ComposeDeviceSize.Small,
                    deviceType = ComposeDeviceType.LINEAR_GAUGE_DEVICE,
                    value = "3500.0",
                    isConnected = true
                ),
                min = 0f,
                max = 8000f
            )
        }
    }
}
