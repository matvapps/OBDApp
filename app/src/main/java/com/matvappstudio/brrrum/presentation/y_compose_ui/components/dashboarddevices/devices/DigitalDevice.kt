package com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppPurple
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTeal
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTheme
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppWhite
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Montserrat

@Composable
fun DigitalDevice(
    state: DashboardValueState,
    modifier: Modifier = Modifier
) {
    val valueStyle = remember { TextStyle(fontFeatureSettings = "tnum") }
    DashboardDeviceContainer(modifier = modifier.dashboardDeviceBackground()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            AutoSizeText(
                text = state.title,
                color = AppPurple,
                fontWeight = FontWeight.Medium,
                fontFamily = Montserrat,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.2f),
                fontSize = 16.sp
            )

            // Value
            AutoSizeText(
                text = state.value,
                color = AppWhite,
                fontWeight = FontWeight.Bold,
                fontFamily = Montserrat,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.75f),
                fontSize = 40.sp,
                style = valueStyle
            )

            // Unit
            AutoSizeText(
                text = state.deviceUnit,
                color = AppTeal,
                fontWeight = FontWeight.Medium,
                fontFamily = Montserrat,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp)
                    .weight(1.1f),
                fontSize = 16.sp
            )
        }
    }
}

@Preview
@Composable
fun DigitalDevicePreview() {
    AppTheme {
        Box(modifier = Modifier.size(120.dp).padding(8.dp)) {
            DigitalDevice(
                state = DashboardValueState(
                    deviceId = "010D",
                    title = "Vehicle Speed",
                    deviceUnit = "km/h",
                    deviceSize = ComposeDeviceSize.Small,
                    deviceType = ComposeDeviceType.DIGITAL_DEVICE,
                    value = "120.5"
                )
            )
        }
    }
}
