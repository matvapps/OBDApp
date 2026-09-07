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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.DashboardMultiPidState
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.MultiPidItem
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppGray
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppGreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppOrange
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTheme
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Montserrat

@Composable
fun MultiPidDevice(
    state: DashboardMultiPidState,
    modifier: Modifier = Modifier
) {
    DashboardDeviceContainer(modifier = modifier.dashboardDeviceBackground()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            // Header: Title
            Text(
                text = state.title.ifEmpty { "Multi-PID Monitor" },
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = Montserrat,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            HorizontalDivider(
                modifier = Modifier.padding(bottom = 4.dp),
                thickness = 1.dp,
                color = Color.White.copy(alpha = 0.2f)
            )

            // PID List
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(state.items) { item ->
                    MultiPidItemRow(item)
                }
            }
        }
    }
}

@Composable
private fun MultiPidItemRow(item: MultiPidItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = item.name,
            color = Color.White,
            fontSize = 10.sp,
            fontFamily = Montserrat,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Row(verticalAlignment = Alignment.Bottom) {
            val valueColor = if (item.value == "-") AppOrange else AppGreen
            
            Text(
                text = item.value,
                color = valueColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = Montserrat
            )

            if (item.unit.isNotEmpty()) {
                Text(
                    text = item.unit,
                    color = AppGray,
                    fontSize = 8.sp,
                    fontFamily = Montserrat,
                    modifier = Modifier.padding(start = 2.dp)
                )
            }
        }
    }
}

@Preview
@Composable
fun MultiPidDevicePreview() {
    AppTheme {
        Box(modifier = Modifier.size(width = 200.dp, height = 150.dp).padding(8.dp)) {
            MultiPidDevice(
                state = DashboardMultiPidState(
                    deviceId = "multi",
                    title = "Engine Monitor",
                    items = listOf(
                        MultiPidItem("0105", "Coolant Temp", "90.0", "°C"),
                        MultiPidItem("010C", "Engine RPM", "2500", "rpm"),
                        MultiPidItem("010D", "Vehicle Speed", "120.5", "km/h"),
                        MultiPidItem("015C", "Oil Temp", "-", "°C")
                    )
                )
            )
        }
    }
}
