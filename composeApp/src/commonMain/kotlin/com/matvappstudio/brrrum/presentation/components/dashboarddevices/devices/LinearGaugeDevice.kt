package com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.presentation.components.AutoSizeText
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.LinearProgressBar
import com.matvappstudio.brrrum.presentation.theme.AppPurple
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppTheme
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import com.matvappstudio.brrrum.utils.sanitize
import com.matvappstudio.brrrum.utils.toSafeFloat
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.pid_name_rpm_default
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun LinearGaugeDevice(
    title: String,
    getValue: () -> String,
    deviceUnit: String,
    isConnected: Boolean,
    modifier: Modifier = Modifier,
    min: Float = 0f,
    max: Float = 100f
) {
    val rawValue = getValue()
    val value = rawValue.toSafeFloat()
    val progress = if (max - min == 0f) 0f else ((value - min) / (max - min)).coerceIn(0f, 1f).sanitize()
    val valueStyle = remember { TextStyle(fontFeatureSettings = "tnum") }

    DashboardDeviceContainer(modifier = modifier.dashboardDeviceBackground()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            AutoSizeText(
                text = title,
                color = AppPurple,
                fontSize = 14.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .weight(1.1f)
            )

            // Staircase Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp)
                    .weight(5f)
            ) {
                LinearProgressBar(
                    progress = progress,
                    isStaircase = true,
                    numRects = 30
                )
            }

            // Value and Unit
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 1.dp)
                    .weight(1.15f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AutoSizeText(
                    text = rawValue,
                    color = AppWhite,
                    fontSize = 24.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp),
                    style = valueStyle
                )

                AutoSizeText(
                    text = deviceUnit,
                    color = AppTeal,
                    fontSize = 14.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp)
                )
            }
        }
    }
}

@Preview
@Composable
fun LinearGaugeDevicePreview() {
    AppTheme {
        Box(modifier = Modifier.width(250.dp).height(100.dp)) {
            LinearGaugeDevice(
                title = stringResource(Res.string.pid_name_rpm_default),
                getValue = { "3500.0" },
                deviceUnit = "rpm",
                isConnected = true,
                min = 0f,
                max = 8000f
            )
        }
    }
}
