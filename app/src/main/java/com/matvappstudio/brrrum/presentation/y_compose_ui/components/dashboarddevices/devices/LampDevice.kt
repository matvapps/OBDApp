package com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AutoSizeText
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.ComposeDeviceSize
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.ComposeDeviceType
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.DashboardValueState
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTheme
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Montserrat

@Composable
fun LampDevice(
    state: DashboardValueState,
    modifier: Modifier = Modifier
) {
    val isActive = state.value != "0.0" && state.value != "---"
    
    val activeBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF30D14B), Color(0xFF178110))
    )
    val inactiveBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFFF4D00), Color(0xFFFF0000))
    )

    DashboardDeviceContainer(
        modifier = modifier.dashboardDeviceBackground(
            innerBrush = if (isActive) activeBrush else inactiveBrush
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            AutoSizeText(
                text = state.title,
                color = Color.White,
                fontWeight = FontWeight.Medium,
                fontFamily = Montserrat,
                textAlign = TextAlign.Center,
                fontSize = 14.sp,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Preview
@Composable
fun LampDevicePreview() {
    AppTheme {
        Box(modifier = Modifier.size(100.dp).padding(8.dp)) {
            LampDevice(
                state = DashboardValueState(
                    deviceId = "0101",
                    title = "MIL",
                    deviceUnit = "",
                    deviceSize = ComposeDeviceSize.Mini,
                    deviceType = ComposeDeviceType.LAMP_DEVICE,
                    value = "1.0",
                    isConnected = true
                )
            )
        }
    }
}
