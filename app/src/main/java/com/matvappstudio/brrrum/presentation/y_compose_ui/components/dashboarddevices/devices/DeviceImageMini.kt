package com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AutoSizeText
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.ComposeDeviceSize
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.ComposeDeviceType
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.DashboardValueState
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppGray
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTeal
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTheme
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppWhite
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Montserrat
import com.matvappstudio.brrrum.utils.PidUtility

@Composable
fun DeviceImageMini(
    state: DashboardValueState,
    modifier: Modifier = Modifier
) {
    val iconResId = PidUtility.getDeviceIconIdBy(state.deviceId)
    val valueColor = if (state.isConnected && state.value != "0.0" && state.value != "---") AppTeal else AppGray

    DashboardDeviceContainer(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icon
            if (iconResId != 0) {
                Icon(
                    painter = painterResource(id = iconResId),
                    contentDescription = null,
                    tint = AppWhite,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Value
            AutoSizeText(
                text = state.value,
                color = valueColor,
                fontWeight = FontWeight.Bold,
                fontFamily = Montserrat,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                fontSize = 22.sp
            )

            // Unit
            Text(
                text = state.deviceUnit,
                color = AppWhite,
                fontWeight = FontWeight.Normal,
                fontFamily = Montserrat,
                textAlign = TextAlign.Center,
                fontSize = 14.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview
@Composable
fun DeviceImageMiniPreview() {
    AppTheme {
        Box(modifier = Modifier.size(100.dp).padding(8.dp)) {
            DeviceImageMini(
                state = DashboardValueState(
                    deviceId = "0105",
                    title = "Coolant",
                    deviceUnit = "°C",
                    deviceSize = ComposeDeviceSize.Mini,
                    deviceType = ComposeDeviceType.DEVICE_IMAGE_MINI,
                    value = "90.0",
                    isConnected = true
                )
            )
        }
    }
}
