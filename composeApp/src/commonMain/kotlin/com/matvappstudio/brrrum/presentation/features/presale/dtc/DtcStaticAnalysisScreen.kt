package com.matvappstudio.brrrum.presentation.features.presale.dtc

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ic_dvig
import brrrum.composeapp.generated.resources.ic_electro
import brrrum.composeapp.generated.resources.ic_kuzov
import brrrum.composeapp.generated.resources.ic_next
import brrrum.composeapp.generated.resources.ic_shasi
import brrrum.composeapp.generated.resources.ic_zaglush
import brrrum.composeapp.generated.resources.presale_analyzing_data
import brrrum.composeapp.generated.resources.presale_btn_continue_upper
import brrrum.composeapp.generated.resources.presale_dtc_title
import brrrum.composeapp.generated.resources.presale_no_faults_detected
import brrrum.composeapp.generated.resources.presale_scanning_dtcs
import brrrum.composeapp.generated.resources.presale_waiting_for_freeze_frame
import brrrum.composeapp.generated.resources.presale_with_freeze_frame_data
import com.matvappstudio.brrrum.obd.models.Fault
import com.matvappstudio.brrrum.obd.models.FaultStatus
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.features.fault_list.detail.hasStoredDescription
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppGreen
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun DtcStaticAnalysisScreen(
    viewModel: DtcStaticAnalysisViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    onOpenFaultDetail: (String) -> Unit,
    onOpenFreezeFrame: (String, Map<String, String>) -> Unit
) {
    val faults by viewModel.faults.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val pendingFF by viewModel.pendingFreezeFrames.collectAsState()
    val ffData by viewModel.freezeFrameData.collectAsState()
    val isComplete by viewModel.isComplete.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = FullToolbarHeight + 32.dp)
        ) {
            Text(
                text = stringResource(Res.string.presale_dtc_title),
                color = AppWhite,
                fontSize = 20.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )

            Box(modifier = Modifier.weight(1f)) {
                if (faults.isEmpty() && isScanning) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = AppTeal)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(stringResource(Res.string.presale_scanning_dtcs), fontFamily = Montserrat, color = AppGray)
                        }
                    }
                } else if (faults.isEmpty() && !isScanning) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(stringResource(Res.string.presale_no_faults_detected), color = AppGreen,fontFamily = Montserrat, fontWeight = FontWeight.Medium)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(faults) { fault ->
                            val codeUpper = fault.code.uppercase()
                            val isPendingFF = pendingFF.contains(codeUpper)
                            val hasFF = ffData.containsKey(codeUpper)

                            FaultCard(
                                fault = fault,
                                isWaitingForFF = isPendingFF,
                                hasFreezeFrameLoaded = hasFF,
                                onClick = {
                                    if (fault.hasStoredDescription()) {
                                        onOpenFaultDetail(fault.code)
                                    }
                                },
                                onFFClick = {
                                    ffData[codeUpper]?.let { data ->
                                        onOpenFreezeFrame(fault.code, data)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // Bottom Action
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            AppTealButton(
                text = if (isComplete) stringResource(Res.string.presale_btn_continue_upper) else stringResource(Res.string.presale_analyzing_data),
                onClick = onContinue,
                enabled = isComplete,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun FaultCard(
    fault: Fault,
    isWaitingForFF: Boolean,
    hasFreezeFrameLoaded: Boolean,
    onClick: () -> Unit,
    onFFClick: () -> Unit
) {
    val statusColor = when (fault.status) {
        FaultStatus.PENDING -> AppGray
        FaultStatus.CONFIRMED -> AppOrange
        FaultStatus.PERMANENT -> AppRed
        FaultStatus.HISTORY -> AppTeal
    }

    val iconRes = when (fault.code.getOrNull(0)?.toString()) {
        "P" -> Res.drawable.ic_dvig
        "B" -> Res.drawable.ic_kuzov
        "C" -> Res.drawable.ic_shasi
        "U" -> Res.drawable.ic_electro
        else -> Res.drawable.ic_zaglush
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppCardBg)
            .border(1.dp, statusColor.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                colorFilter = ColorFilter.tint(statusColor)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                if (fault.title.isBlank()) {
                    val infiniteTransition = rememberInfiniteTransition()
                    val alpha by infiniteTransition.animateFloat(
                        initialValue = 0.2f,
                        targetValue = 0.6f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(800, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        )
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(statusColor.copy(alpha = alpha))
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                } else {
                    Text(
                        text = fault.title,
                        color = statusColor,
                        fontFamily = Montserrat,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = fault.code,
                    fontFamily = Montserrat,
                    color = statusColor.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
            }
            
            Text(
                text = fault.status.name,
                color = AppGray,
                fontFamily = Montserrat,
                fontSize = 11.sp,
                modifier = Modifier.align(Alignment.Top)
            )
        }

        if (isWaitingForFF) {
            Spacer(modifier = Modifier.height(16.dp))
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(Res.string.presale_waiting_for_freeze_frame),
                    color = AppTeal,
                    fontSize = 12.sp,
                    fontFamily = Montserrat,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                    color = AppTeal,
                    trackColor = AppTeal.copy(alpha = 0.1f)
                )
            }
        } else if (hasFreezeFrameLoaded) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(AppTeal.copy(alpha = 0.1f))
                    .clickable { onFFClick() }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_next),
                    contentDescription = null,
                    tint = AppTeal,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(Res.string.presale_with_freeze_frame_data),
                    color = AppTeal,
                    fontFamily = Montserrat,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
