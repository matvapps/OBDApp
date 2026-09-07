package com.matvappstudio.brrrum.presentation.y_compose_ui.features.test

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.entities.CarEntity
import com.matvappstudio.brrrum.presentation.y_compose_ui.Contract.Companion.CELL_COUNT
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.ComposeDeviceSize
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.ComposeDeviceType
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.DashboardCombinedState
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.DashboardConsumptionState
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.DashboardValueState
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices.ClockDevice
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices.CombinedSpeedometer
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices.ConsumptionDevice
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices.DeviceImageMini
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppBlue
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppDisabled
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppOrange
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppRed
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTeal
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppWhite
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Montserrat
import com.matvappstudio.brrrum.utils.PidUtility

@Composable
fun HomeScreen(
    selectedCar: CarEntity? = null,
    isConnected: Boolean = false,
    isHistoryEnabled: Boolean = false,
    isMetric: Boolean = true,
    liveValues: Map<String, String> = emptyMap(),
    onCarProfileClick: (CarEntity) -> Unit = {},
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier
        .fillMaxSize()
        .padding(top = 24.dp)) {
        val width = maxWidth

        val xWidth = width / CELL_COUNT
        val xHeight = (width - 16.dp) / CELL_COUNT

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Combined Speedometer
            val speed = liveValues["010D"]?.replace(",", ".")?.toFloatOrNull() ?: 0f
            val rpm = liveValues["010C"]?.replace(",", ".")?.toFloatOrNull() ?: 0f
            CombinedSpeedometer(
                state = DashboardCombinedState(
                    speedValue = speed,
                    rpmValue = rpm,
                    deviceUnit = "km/h",
                    isConnected = isConnected
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(xWidth * 15)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Car Profile Section
            CarProfileSection(
                selectedCar = selectedCar,
                isConnected = isConnected,
                isHistoryEnabled = isHistoryEnabled,
                onClick = { 
                    selectedCar?.let { onCarProfileClick(it) }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Long Devices (Clock & Consumption)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ClockDevice(
                    modifier = Modifier
                        .weight(1f)
                        .height(xHeight * 4.2f)
                )
                val maf = liveValues["0110"]?.replace(",", ".")?.toFloatOrNull() ?: 0f
                val speedC = liveValues["010D"]?.replace(",", ".")?.toFloatOrNull() ?: 0f
                ConsumptionDevice(
                    state = DashboardConsumptionState(
                        mafValue = maf,
                        speedValue = speedC,
                        isConnected = isConnected
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(xHeight * 4.2f)
                )
            }

            Spacer(modifier = Modifier.height(xWidth * 0.25f))

            // 4. Short Devices (Mini Widgets)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val pids = listOf("ATRV", "015C", "0105", "010F")
                val titles = listOf("Voltage", "Oil Temp", "Coolant", "Intake")
                val units = pids.map { PidUtility.getDeviceDimenBy(it, isMetric) }
                val weights = listOf(4.2f, 4.2f, 4.2f, 3.5f)

                pids.forEachIndexed { index, pid ->
                    DeviceImageMini(
                        state = DashboardValueState(
                            deviceId = pid,
                            title = titles[index],
                            deviceUnit = units[index],
                            value = liveValues[pid] ?: "0.0",
                            deviceSize = ComposeDeviceSize.Mini,
                            deviceType = ComposeDeviceType.DEVICE_IMAGE_MINI,
                            isConnected = isConnected
                        ),
                        modifier = Modifier
                            .weight(weights[index])
                            .height(xHeight * 4.2f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun CarProfileSection(
    selectedCar: CarEntity?,
    isConnected: Boolean,
    isHistoryEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(280.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 140.dp)
            ) { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_mustang_stroke),
            contentDescription = null,
            modifier = Modifier.size(40.dp),
            colorFilter = ColorFilter.tint(if (isConnected) AppTeal else AppRed)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 4.dp)
        ) {
            val carName = selectedCar?.name ?: stringResource(R.string.car_label_default)
            Text(
                text = stringResource(R.string.home_car_profile_titile, carName),
                color = AppWhite,
                fontSize = 13.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                modifier = Modifier.widthIn(max = 160.dp)
            )

            if (selectedCar?.isProfessionalMode == true) {
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .background(if (isConnected) AppOrange else AppDisabled, RoundedCornerShape(8.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.label_pro),
                        color = AppWhite,
                        fontSize = 10.sp,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (isConnected && isHistoryEnabled) {
                Spacer(modifier = Modifier.width(4.dp))
                Image(
                    painter = painterResource(id = R.drawable.avd_history),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    colorFilter = ColorFilter.tint(AppBlue)
                )
            }
        }
    }
}
