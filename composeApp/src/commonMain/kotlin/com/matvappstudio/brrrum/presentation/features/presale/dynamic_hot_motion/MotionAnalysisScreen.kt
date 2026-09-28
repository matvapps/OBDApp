package com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_motion

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.presale_accelerate_prompt_format
import brrrum.composeapp.generated.resources.presale_analyzing_ellipsis
import brrrum.composeapp.generated.resources.presale_btn_next
import brrrum.composeapp.generated.resources.presale_btn_skip_test
import brrrum.composeapp.generated.resources.presale_btn_start_analysis
import brrrum.composeapp.generated.resources.presale_conditions_met_format
import brrrum.composeapp.generated.resources.presale_driving_hot_tests_title
import brrrum.composeapp.generated.resources.presale_speed_label
import brrrum.composeapp.generated.resources.presale_throttle_label
import brrrum.composeapp.generated.resources.presale_waiting_conditions_format
import brrrum.composeapp.generated.resources.units_km_h
import com.matvappstudio.brrrum.presentation.components.AppStrokeButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices.DigitalDevice
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisStatus
import com.matvappstudio.brrrum.presentation.theme.AppBackground
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppOrangeBrush
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import org.jetbrains.compose.resources.stringResource

@Composable
fun MotionAnalysisScreen(
    viewModel: MotionAnalysisViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val items by viewModel.items.collectAsState()
    val isAnyRunning by viewModel.isAnyRunning.collectAsState()
    val isAllComplete by viewModel.isAllComplete.collectAsState()
    val liveSpeed by viewModel.liveSpeed.collectAsState()
    val liveThrottle by viewModel.liveThrottle.collectAsState()

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = FullToolbarHeight + 32.dp,
                bottom = 120.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = stringResource(Res.string.presale_driving_hot_tests_title),
                    color = AppWhite,
                    fontSize = 20.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )
            }

            items(items) { item ->
                MotionAnalysisCard(
                    item = item,
                    liveSpeed = liveSpeed,
                    liveThrottle = liveThrottle,
                    onSkip = { viewModel.skipAnalysis(item.type) }
                )
            }
        }

        // Bottom Action with Gradient
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(130.dp)
                .background(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, AppBackground.copy(alpha = 0.95f), AppBackground)
                    )
                )
                .padding(horizontal = 24.dp, vertical = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            val buttonText = when {
                isAllComplete -> stringResource(Res.string.presale_btn_next)
                isAnyRunning -> stringResource(Res.string.presale_analyzing_ellipsis)
                else -> stringResource(Res.string.presale_btn_start_analysis)
            }

            AppTealButton(
                text = buttonText,
                onClick = {
                    if (isAllComplete) onContinue() else viewModel.startSequence()
                },
                enabled = !isAnyRunning,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun MotionAnalysisCard(
    item: MotionAnalysisItem,
    liveSpeed: Float,
    liveThrottle: Float,
    onSkip: (() -> Unit)? = null
) {
    val progressColor = item.status.getProgressColor()
    val isRunning = item.status == AnalysisStatus.RUNNING

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppCardBg)
            .border(
                width = 1.dp,
                color = when {
                    isRunning -> AppTeal.copy(alpha = 0.5f)
                    item.status != AnalysisStatus.IDLE -> progressColor
                    else -> Color.Transparent
                },
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(item.type.titleRes),
            color = AppWhite,
            fontSize = 16.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(item.type.descriptionRes),
            color = AppGray,
            fontSize = 13.sp,
            fontFamily = Montserrat,
            lineHeight = 18.sp
        )

        item.resultMessage?.let { msg ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = msg,
                color = progressColor,
                fontSize = 12.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isRunning) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                color = AppTeal,
                trackColor = AppTeal.copy(alpha = 0.1f)
            )
        } else {
            val progress = if (item.status == AnalysisStatus.IDLE) 0f else 1f
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                color = progressColor,
                trackColor = AppGray.copy(alpha = 0.1f)
            )
        }

        // Embedded UI during active test
        if (item.isExpanded && isRunning) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(
                    Res.string.presale_accelerate_prompt_format,
                    item.type.targetSpeedMin.toInt(),
                    item.type.targetThrottleMin.toInt()
                ),
                color = AppWhite,
                fontSize = 13.sp,
                fontFamily = Montserrat,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )

            // Two Digital Devices: Speed and Throttle (square aspect ratio)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DigitalDevice(
                    title = stringResource(Res.string.presale_speed_label),
                    getValue = { liveSpeed.toInt().toString() },
                    deviceUnit = stringResource(Res.string.units_km_h),
                    isConnected = true,
                    modifier = Modifier.weight(1f).aspectRatio(1f)
                )

                DigitalDevice(
                    title = stringResource(Res.string.presale_throttle_label),
                    getValue = { liveThrottle.toInt().toString() },
                    deviceUnit = "%",
                    isConnected = true,
                    modifier = Modifier.weight(1f).aspectRatio(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Status Badge (Waiting vs Active Countdown)
            if (item.isWaitingConditions) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppCardBg)
                        .border(1.dp, AppOrange.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(
                            Res.string.presale_waiting_conditions_format,
                            item.type.targetSpeedMin.toInt(),
                            item.type.targetThrottleMin.toInt()
                        ),
                        color = AppOrange,
                        fontSize = 12.sp,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppTeal.copy(alpha = 0.15f))
                        .border(1.dp, AppTeal, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(
                            Res.string.presale_conditions_met_format,
                            item.holdSecondsLeft
                        ),
                        color = AppTeal,
                        fontSize = 14.sp,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Skip Button

            if (onSkip != null)
                AppStrokeButton(
                    brush = AppOrangeBrush,
                    text = stringResource(Res.string.presale_btn_skip_test),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .padding(vertical = 10.dp),
                    onClick = { onSkip() }
                )
        }
    }
}
