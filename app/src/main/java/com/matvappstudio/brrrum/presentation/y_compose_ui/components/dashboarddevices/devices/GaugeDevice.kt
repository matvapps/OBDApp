package com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.ComposeDeviceSize
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.ComposeDeviceType
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.DashboardValueState
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.GaugeBase
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTheme

@Composable
fun GaugeDevice(
    state: DashboardValueState,
    modifier: Modifier = Modifier,
    min: Float = 0f,
    max: Float = 100f
) {
    DashboardDeviceContainer(modifier = modifier) {
        GaugeBase(
            value = state.value.toFloatOrNull() ?: 0f,
            min = min,
            max = max,
            title = state.title,
            unit = state.deviceUnit,
            startAngle = 95f,
            sweepAngle = 350f,
            useMultiColor = true,
            showNeedle = false,
            strokeWidthRatio = 0.035f // Thin arc
        )
    }
}

@Preview
@Composable
fun GaugeDevicePreview() {
    AppTheme {
        Box(modifier = Modifier.size(150.dp).padding(8.dp)) {
            GaugeDevice(
                state = DashboardValueState(
                    deviceId = "0105",
                    title = "Coolant",
                    deviceUnit = "°C",
                    deviceSize = ComposeDeviceSize.Small,
                    deviceType = ComposeDeviceType.GAUGE_DEVICE,
                    value = "0.0",
                    isConnected = true
                )
            )
        }
    }
}
