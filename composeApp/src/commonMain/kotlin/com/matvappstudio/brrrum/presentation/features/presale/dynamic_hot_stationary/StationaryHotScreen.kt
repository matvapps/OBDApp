package com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_stationary

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import brrrum.composeapp.generated.resources.presale_analyzing_ellipsis
import brrrum.composeapp.generated.resources.presale_btn_next
import brrrum.composeapp.generated.resources.presale_btn_repeat_analysis
import brrrum.composeapp.generated.resources.presale_btn_start_analysis
import brrrum.composeapp.generated.resources.presale_dpf_prompt
import brrrum.composeapp.generated.resources.presale_hold_more
import brrrum.composeapp.generated.resources.presale_knock_prompt
import brrrum.composeapp.generated.resources.presale_raise_rpm_above_2000
import brrrum.composeapp.generated.resources.presale_stationary_hot_tests_title
import brrrum.composeapp.generated.resources.presale_step_load_prompt
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices.LinearGaugeDevice
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisStatus
import com.matvappstudio.brrrum.presentation.theme.AppBackground
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import org.jetbrains.compose.resources.stringResource

@Composable
fun StationaryHotScreen(
    viewModel: StationaryHotViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val items by viewModel.items.collectAsState()
    val isAnyRunning by viewModel.isAnyRunning.collectAsState()
    val isAllComplete by viewModel.isAllComplete.collectAsState()
    val liveRpm by viewModel.liveRpm.collectAsState()
    val rpmMax by viewModel.rpmMax.collectAsState()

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
                    text = stringResource(Res.string.presale_stationary_hot_tests_title),
                    color = AppWhite,
                    fontSize = 20.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )
            }

            items(items) { item ->
                StationaryHotAnalysisCard(
                    item = item,
                    liveRpm = liveRpm,
                    rpmMax = rpmMax,
                    onRetry = { viewModel.retryAnalysis(it) }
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
fun StationaryHotAnalysisCard(
    item: StationaryHotAnalysisItem,
    liveRpm: Float,
    rpmMax: Float,
    onRetry: (StationaryHotAnalysisType) -> Unit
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

        val needsRetry = item.status == AnalysisStatus.COMPLETED_ERROR || item.status == AnalysisStatus.COMPLETED_WARNING
        if (needsRetry && !isRunning) {
            Spacer(modifier = Modifier.height(12.dp))
            AppOrangeButton(
                text = stringResource(Res.string.presale_btn_repeat_analysis),
                onClick = { onRetry(item.type) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Additional UI for user actions (shown when expanded & running)
        if (item.isExpanded && isRunning) {
            Spacer(modifier = Modifier.height(16.dp))

            when (item.type) {
                StationaryHotAnalysisType.KNOCK_SENSOR -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(Res.string.presale_knock_prompt),
                            color = AppWhite,
                            fontSize = 13.sp,
                            fontFamily = Montserrat,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                        ) {
                            LinearGaugeDevice(
                                title = "RPM",
                                getValue = { liveRpm.toInt().toString() },
                                deviceUnit = "rpm",
                                isConnected = true,
                                min = 0f,
                                max = rpmMax
                            )
                        }
                    }
                }

                StationaryHotAnalysisType.STEP_LOAD,
                StationaryHotAnalysisType.DPF_DIFFERENTIAL -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val promptText = if (item.type == StationaryHotAnalysisType.STEP_LOAD) {
                            stringResource(Res.string.presale_step_load_prompt)
                        } else {
                            stringResource(Res.string.presale_dpf_prompt)
                        }

                        Text(
                            text = promptText,
                            color = AppWhite,
                            fontSize = 13.sp,
                            fontFamily = Montserrat,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth().height(110.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LinearGaugeDevice(
                                title = "RPM",
                                getValue = { liveRpm.toInt().toString() },
                                deviceUnit = "rpm",
                                isConnected = true,
                                min = 0f,
                                max = rpmMax,
                                modifier = Modifier.weight(1f)
                            )

                            if (item.isRpmTargetReached) {
                                Box(
                                    modifier = Modifier
                                        .weight(0.8f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(AppTeal.copy(alpha = 0.15f))
                                        .border(1.dp, AppTeal, RoundedCornerShape(12.dp))
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = stringResource(Res.string.presale_hold_more),
                                            color = AppGray,
                                            fontSize = 11.sp,
                                            fontFamily = Montserrat,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${item.holdSecondsLeft} sec",
                                            color = AppTeal,
                                            fontSize = 18.sp,
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .weight(0.8f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(AppCardBg)
                                        .border(1.dp, AppGray.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stringResource(Res.string.presale_raise_rpm_above_2000),
                                        color = AppOrange,
                                        fontSize = 12.sp,
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {}
            }
        }
    }
}
