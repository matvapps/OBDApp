package com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.GaugeBase
import com.matvappstudio.brrrum.presentation.theme.AppTheme
import com.matvappstudio.brrrum.utils.toSafeFloat
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.pid_name_coolant_default
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun GaugeDevice(
    title: String,
    getValue: () -> String,
    deviceUnit: String,
    isConnected: Boolean,
    modifier: Modifier = Modifier,
    min: Float = 0f,
    max: Float = 100f
) {
    DashboardDeviceContainer(modifier = modifier.padding(2.dp)) {
        GaugeBase(
            getValue = { getValue().toSafeFloat() },
            min = min,
            max = max,
            title = title,
            unit = deviceUnit,
            startAngle = 95f,
            sweepAngle = 350f,
            useMultiColor = true,
            showNeedle = false,
            tickCount = 25,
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
                title = stringResource(Res.string.pid_name_coolant_default),
                getValue = { "0.0" },
                deviceUnit = "°C",
                isConnected = true
            )
        }
    }
}
