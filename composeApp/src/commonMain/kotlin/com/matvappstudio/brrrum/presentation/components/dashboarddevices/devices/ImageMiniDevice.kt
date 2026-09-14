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
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.obd.models.PidObj
import com.matvappstudio.brrrum.presentation.Contract
import com.matvappstudio.brrrum.presentation.components.AutoSizeText
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppTheme
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import com.matvappstudio.brrrum.utils.PidUtility
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun DeviceImageMini(
    deviceId: String,
    getValue: () -> String,
    deviceUnit: String,
    isConnected: Boolean,
    modifier: Modifier = Modifier,
    pidObj: PidObj? = null
) {
    val valueStr = getValue()
    val valueNum = valueStr.replace(",", ".").toDoubleOrNull()
    val iconResource = PidUtility.getDeviceIconBy(deviceId)
    
    val isCritical = isConnected && valueNum != null && pidObj?.isCritical(valueNum) == true
    val isWarning = !isCritical && isConnected && valueNum != null && pidObj?.isWarning(valueNum) == true

    val baseValueColor = if (isConnected && valueStr != "0.0" && valueStr != "---") AppTeal else AppGray
    val baseContentColor = AppWhite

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

    val valueColor = if (isCritical || isWarning) lerp(baseValueColor, alertColor, alpha) else if (isConnected && valueStr != "0.0" && valueStr != "---") AppTeal else AppGray
    val contentColor = if (isCritical || isWarning) lerp(baseContentColor, alertColor, alpha) else AppWhite

    DashboardDeviceContainer(modifier = modifier) {
    Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icon
            if (iconResource != null)
                Icon(
                    painter = painterResource(iconResource),
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(24.dp)
                )

            // Value
            AutoSizeText(
                text = valueStr,
                color = valueColor,
                fontWeight = FontWeight.Bold,
                fontFamily = Montserrat,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                fontSize = 20.sp
            )

            // Unit
            Text(
                text = deviceUnit,
                color = contentColor,
                fontWeight = FontWeight.Medium,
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
                deviceId = "0105",
                getValue = { "90.0" },
                deviceUnit = "°C",
                isConnected = true
            )
        }
    }
}