package com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.devices

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.domain.model.MonitorStatus
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.DashboardMonitorStatusState
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppGray
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppGreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppOrange
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppRed
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTheme
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Montserrat

@Composable
fun MonitorStatusDevice(
    state: DashboardMonitorStatusState,
    modifier: Modifier = Modifier
) {
    DashboardDeviceContainer(modifier = modifier.dashboardDeviceBackground()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            // Header: MIL Status and DTC Count
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val milText = if (state.status?.isMilOn == true) 
                    stringResource(R.string.monitor_mil_on) 
                else 
                    stringResource(R.string.monitor_mil_off)
                
                val milColor = if (state.status?.isMilOn == true) AppRed else AppGreen

                Text(
                    text = milText,
                    color = milColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = Montserrat
                )

                Text(
                    text = stringResource(R.string.monitor_dtc_count, state.status?.dtcCount ?: 0),
                    color = AppGray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = Montserrat
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                thickness = 1.dp,
                color = Color.White.copy(alpha = 0.2f)
            )

            // Monitor List
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                state.status?.monitors?.let { monitors ->
                    items(monitors) { monitor ->
                        MonitorItemRow(monitor)
                    }
                }
            }
        }
    }
}

@Composable
private fun MonitorItemRow(monitor: MonitorStatus.Monitor) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = monitor.name,
            color = Color.White,
            fontSize = 10.sp,
            fontFamily = Montserrat,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        val resultText = if (monitor.isComplete) 
            stringResource(R.string.monitor_ok) 
        else 
            stringResource(R.string.monitor_inc)
        
        val resultColor = if (monitor.isComplete) AppGreen else AppOrange

        Text(
            text = resultText,
            color = resultColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = Montserrat
        )
    }
}

@Preview
@Composable
fun MonitorStatusDevicePreview() {
    AppTheme {
        Box(modifier = Modifier.size(width = 200.dp, height = 150.dp).padding(8.dp)) {
            MonitorStatusDevice(
                state = DashboardMonitorStatusState(
                    status = MonitorStatus(
                        isMilOn = false,
                        dtcCount = 0,
                        monitors = listOf(
                            MonitorStatus.Monitor("Catalyst", true, true),
                            MonitorStatus.Monitor("Oxygen Sensor", true, false),
                            MonitorStatus.Monitor("EGR System", true, true),
                            MonitorStatus.Monitor("Misfire", true, true)
                        )
                    )
                )
            )
        }
    }
}
