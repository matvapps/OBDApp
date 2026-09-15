package com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.obd.models.PidObj
import com.matvappstudio.brrrum.presentation.Contract
import com.matvappstudio.brrrum.presentation.components.AutoSizeText
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppPurple
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppRedBrush
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppTheme
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.pid_name_speed_default
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun DigitalDevice(
    title: String,
    getValue: () -> String,
    deviceUnit: String,
    isConnected: Boolean,
    modifier: Modifier = Modifier,
    pidObj: PidObj? = null
) {
    val valueStr = getValue()
    val valueNum = valueStr.replace(",", ".").toDoubleOrNull()

    val isCritical = isConnected && valueNum != null && pidObj?.isCritical(valueNum) == true
    val isWarning = !isCritical && isConnected && valueNum != null && pidObj?.isWarning(valueNum) == true
    
    // Debug
    // println("DEBUG: DigitalDevice $title value=$valueNum critical=$isCritical warning=$isWarning")

    val valueStyle = remember { TextStyle(fontFeatureSettings = "tnum") }
    val baseValueColor = AppWhite
    
    val transition = rememberInfiniteTransition()

    val blinkAnimDuration = if (isCritical) Contract.BLINK_ANIM_DURATION / 2 else Contract.BLINK_ANIM_DURATION
    val blinkPauseDuration = if (isCritical) Contract.BLINK_PAUSE_DURATION / 2 else Contract.BLINK_PAUSE_DURATION
    val totalDuration = blinkAnimDuration * 2 + blinkPauseDuration

    val alertColor = if (isCritical) AppRed else if (isWarning) AppOrange else AppRed
    
    val alpha by transition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = totalDuration
                0f at 0
                1f at blinkAnimDuration
                0f at blinkAnimDuration * 2
                0f at durationMillis
            }
        )
    )

    val valueColor = if (isCritical || isWarning) lerp(baseValueColor, alertColor, alpha) else AppWhite
    
    DashboardDeviceContainer(
        modifier = modifier.dashboardDeviceBackground(
            borderBrush = if ((isCritical || isWarning) && alpha > 0.5f) AppRedBrush else null
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Title
            AutoSizeText(
                text = title,
                color = AppPurple,
                fontWeight = FontWeight.Medium,
                fontFamily = Montserrat,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth(),
                fontSize = 16.sp
            )

            // Value
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                AutoSizeText(
                    text = valueStr,
                    color = valueColor,
                    fontWeight = FontWeight.Bold,
                    fontFamily = Montserrat,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 44.sp,
                    style = valueStyle
                )
            }

            // Unit
            AutoSizeText(
                text = deviceUnit,
                color = AppTeal,
                fontWeight = FontWeight.Medium,
                fontFamily = Montserrat,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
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
                title = stringResource(Res.string.pid_name_speed_default),
                getValue = { "120.5" },
                deviceUnit = "km/h",
                isConnected = true
            )
        }
    }
}
