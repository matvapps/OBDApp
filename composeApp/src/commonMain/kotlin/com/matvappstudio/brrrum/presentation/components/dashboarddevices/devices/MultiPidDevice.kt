package com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ic_arrow_dropdown
import com.matvappstudio.brrrum.obd.models.PidObj
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppGreen
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTheme
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import org.jetbrains.compose.resources.painterResource
import brrrum.composeapp.generated.resources.pid_name_engine_monitor_default
import brrrum.composeapp.generated.resources.title_pid_monitor
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

data class MultiPidItemInfo(
    val code: String,
    val name: String,
    val unit: String,
    val pidObj: PidObj? = null
)

@Composable
fun MultiPidDevice(
    title: String,
    items: List<MultiPidItemInfo>,
    getLiveValue: (String) -> String,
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
                text = title.ifEmpty { stringResource(Res.string.title_pid_monitor) },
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
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items.forEach { item ->
                    MultiPidItemRow(item, getLiveValue)
                }
            }
        }
    }
}

@Composable
private fun MultiPidItemRow(item: MultiPidItemInfo, getLiveValue: (String) -> String) {
    val valueStr = getLiveValue(item.code)
    val valueNum = valueStr.replace(",", ".").toDoubleOrNull()
    val pid = item.pidObj
    
    val lowOrHigh = if (valueNum != null && pid != null) {
        val isCrit = pid.isCritical(valueNum)
        val isWarn = pid.isWarning(valueNum)
        if (isCrit || isWarn) pid.isLowOrHigh(valueNum) else 0
    } else 0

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
            fontSize = 12.sp,
            fontFamily = Montserrat,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (lowOrHigh != 0) {
                Icon(
                    painter = painterResource(Res.drawable.ic_arrow_dropdown),
                    contentDescription = null,
                    tint = AppRed,
                    modifier = Modifier
                        .size(12.dp)
                        .rotate(if (lowOrHigh > 0) 180f else 0f)
                )
                Spacer(modifier = Modifier.width(2.dp))
            }

            val valueColor = when {
                valueNum == null -> AppOrange
                pid?.isCritical(valueNum) == true -> AppRed
                pid?.isWarning(valueNum) == true -> AppOrange
                else -> AppGreen
            }
            
            Text(
                text = valueStr,
                color = valueColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = Montserrat
            )

            if (item.unit.isNotEmpty()) {
                Text(
                    text = item.unit,
                    color = AppGray,
                    fontSize = 10.sp,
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
                title = stringResource(Res.string.pid_name_engine_monitor_default),
                items = listOf(
                    MultiPidItemInfo("0105", "Coolant Temp", "°C"),
                    MultiPidItemInfo("010C", "Engine RPM", "rpm"),
                    MultiPidItemInfo("010D", "Vehicle Speed", "km/h"),
                    MultiPidItemInfo("015C", "Oil Temp", "°C")
                ),
                getLiveValue = { "-" }
            )
        }
    }
}
