package com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.clock
import com.matvappstudio.brrrum.presentation.base.LocalLanguageCode
import com.matvappstudio.brrrum.presentation.components.AutoSizeText
import com.matvappstudio.brrrum.presentation.theme.AppPurple
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import com.matvappstudio.brrrum.utils.DateTimeUtils
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

@Composable
fun ClockDevice(
    modifier: Modifier = Modifier
) {
    var currentTime by remember { mutableStateOf(DateTimeUtils.getCurrentTimeMillis()) }
    var showSeconds by remember { mutableStateOf(false) }
    val languageCode = LocalLanguageCode.current

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = DateTimeUtils.getCurrentTimeMillis()
            delay(1000)
        }
    }

    val timeStyle = remember { TextStyle(fontFeatureSettings = "tnum") }

    DashboardDeviceContainer(
        modifier = modifier
            .dashboardDeviceBackground()
            .clickable { showSeconds = !showSeconds }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            AutoSizeText(
                text = stringResource(Res.string.clock),
                color = AppPurple,
                fontSize = 14.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().weight(1f)
            )

            AutoSizeText(
                text = DateTimeUtils.formatTime(currentTime, showSeconds, languageCode),
                color = AppWhite,
                fontSize = 38.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().weight(2f),
                style = timeStyle
            )

            AutoSizeText(
                text = DateTimeUtils.formatDate(currentTime, languageCode),
                color = AppTeal,
                fontSize = 14.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp).weight(1f)
            )
        }
    }
}

