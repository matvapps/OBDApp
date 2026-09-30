package com.matvappstudio.brrrum.presentation.features.home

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.car_label_default
import brrrum.composeapp.generated.resources.home_car_profile_titile
import brrrum.composeapp.generated.resources.ic_mustang_stroke
import brrrum.composeapp.generated.resources.label_pro
import brrrum.composeapp.generated.resources.units_km_h
import brrrum.composeapp.generated.resources.units_l_100km
import brrrum.composeapp.generated.resources.units_mph
import com.matvappstudio.brrrum.domain.model.CarEntity
import com.matvappstudio.brrrum.obd.models.PidObj
import com.matvappstudio.brrrum.presentation.Contract
import com.matvappstudio.brrrum.presentation.components.AnimatedHistoryIcon
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices.ClockDevice
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices.CombinedSpeedometer
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices.ConsumptionDevice
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices.DeviceImageMini
import com.matvappstudio.brrrum.presentation.theme.AppBlue
import com.matvappstudio.brrrum.presentation.theme.AppGrayBrush2
import com.matvappstudio.brrrum.presentation.theme.AppOrangeBrush
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import com.matvappstudio.brrrum.utils.PidUtility
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource


@Composable
fun HomeScreen(
    selectedCar: CarEntity? = null,
    isConnected: Boolean = false,
    isHistoryEnabled: Boolean = false,
    isMetric: Boolean = true,
    speed: String = "0.0",
    rpm: String = "0.0",
    voltage: String = "0.0",
    getLiveValue: (String) -> String = { "0.0" },
    allPidsMap: Map<String, PidObj> = emptyMap(),
    onCarProfileClick: (CarEntity) -> Unit = {},
    maxSpeed: Float = 240f,
    maxRpm: Float = 8000f,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 24.dp)
    ) {
        val width = maxWidth

        val xWidth = width / Contract.CELL_COUNT
        val xHeight = (width - 16.dp) / Contract.CELL_COUNT
        
        val speedometerHeight = (xWidth * 15).coerceAtMost(maxHeight * Contract.MAX_SPEEDOMETER_HEIGHT_FRACTION)

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Combined Speedometer
            CombinedSpeedometer(
                getSpeedValue = { speed.replace(",", ".").toFloatOrNull() ?: 0f },
                getRpmValue = { rpm.replace(",", ".").toFloatOrNull() ?: 0f },
                deviceUnit = if (isMetric) stringResource(Res.string.units_km_h) else stringResource(
                    Res.string.units_mph
                ),
                isConnected = isConnected,
                maxSpeed = maxSpeed,
                maxRpm = maxRpm,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(speedometerHeight)
                    .padding(start = 16.dp, end = 16.dp, top = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Car Profile Section
            CarProfileSection(
                selectedCar = selectedCar,
                isConnected = isConnected,
                isHistoryEnabled = isHistoryEnabled,
                onClick = {
                    selectedCar?.let { onCarProfileClick(it) }
                },
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Long Devices (Clock & Consumption)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ClockDevice(
                    modifier = Modifier
                        .weight(1f)
                        .height(xHeight * 4.2f)
                )
                ConsumptionDevice(
                    getMafValue = { getLiveValue("0110").replace(",", ".").toFloatOrNull() ?: 0f },
                    getSpeedValue = {
                        getLiveValue("010D").replace(",", ".").toFloatOrNull() ?: 0f
                    },
                    getFuelRateValue = {
                        getLiveValue("015E").replace(",", ".").toFloatOrNull() ?: 0f
                    },
                    isMetric = isMetric,
                    deviceUnit = stringResource(Res.string.units_l_100km),
                    modifier = Modifier
                        .weight(1f)
                        .height(xHeight * 4.2f)
                )
            }

            Spacer(modifier = Modifier.height(xWidth * 0.25f))

            // 4. Short Devices (Mini Widgets)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val pids = remember { listOf("ATRV", "015C", "0105", "010F") }
                val units =
                    remember(isMetric) { pids.map { PidUtility.getDeviceDimenBy(it, isMetric) } }
                val weights = remember { listOf(4.2f, 4.2f, 4.2f, 3.5f) }

                pids.forEachIndexed { index, pid ->
                    val pidObj = allPidsMap[pid]
                    DeviceImageMini(
                        deviceId = pid,
                        getValue = { 
                            when(pid) {
                                "010D" -> speed
                                "010C" -> rpm
                                "ATRV" -> voltage
                                else -> getLiveValue(pid)
                            }
                        },
                        deviceUnit = units[index],
                        isConnected = isConnected,
                        pidObj = pidObj,
                        modifier = Modifier
                            .weight(weights[index])
                            .height(xHeight * 4.5f)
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
            painter = painterResource(Res.drawable.ic_mustang_stroke),
            contentDescription = null,
            modifier = Modifier.size(40.dp),
            colorFilter = ColorFilter.tint(if (isConnected) AppTeal else AppRed)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 4.dp)
        ) {
            val carName = selectedCar?.name?.takeIf { it.isNotBlank() } ?: stringResource(Res.string.car_label_default)
            Text(
                text = stringResource(Res.string.home_car_profile_titile, carName),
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
                        .background(
                            brush = if (isConnected) AppOrangeBrush else AppGrayBrush2,
                            RoundedCornerShape(8.dp)
                        )
//                        .alpha(if (isConnected) 1f else 0.3f)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.label_pro),
                        color = AppWhite,
                        fontSize = 10.sp,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (isConnected && isHistoryEnabled) {
                Spacer(modifier = Modifier.width(4.dp))
                AnimatedHistoryIcon(
                    color = AppBlue,
                    size = 16.dp,
                    isRunning = true
                )
            }
        }
    }
}
