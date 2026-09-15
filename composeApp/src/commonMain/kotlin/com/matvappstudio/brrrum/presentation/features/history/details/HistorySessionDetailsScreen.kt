package com.matvappstudio.brrrum.presentation.features.history.details

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.btn_ai_analyze
import brrrum.composeapp.generated.resources.btn_show_as_chart
import brrrum.composeapp.generated.resources.ic_ai_agent_action
import brrrum.composeapp.generated.resources.ic_cancel_action
import brrrum.composeapp.generated.resources.ic_chart_action
import brrrum.composeapp.generated.resources.label_faults_and_freeze_frames
import brrrum.composeapp.generated.resources.label_pid_prefix
import brrrum.composeapp.generated.resources.label_points
import brrrum.composeapp.generated.resources.label_sensor_data
import brrrum.composeapp.generated.resources.label_self_tests
import brrrum.composeapp.generated.resources.title_session_details
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.components.ActionIconButton
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.features.fault_list.FaultItem
import com.matvappstudio.brrrum.presentation.features.fault_list.detail.FaultActionDialog
import com.matvappstudio.brrrum.presentation.features.fault_list.detail.hasStoredDescription
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppTealBrush
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun HistorySessionDetailsScreen(
    viewModel: HistorySessionDetailsViewModel,
    onPidClick: (String) -> Unit,
    onShowChart: (List<String>) -> Unit,
    onAnalyzeAi: (List<String>) -> Unit,
    onOpenFaultDetail: (String) -> Unit,
    onFreezeFrameClick: (String, Map<String, String>) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var faultWithoutDescription by androidx.compose.runtime.remember {
        mutableStateOf<com.matvappstudio.brrrum.obd.models.Fault?>(null)
    }

    BaseScreen(
        title = stringResource(Res.string.title_session_details),
        onBackClick = onBack,
        useTopPadding = false,
        actions = {
            if (uiState.isSelectionMode) {
                ActionIconButton(painter = painterResource(Res.drawable.ic_cancel_action)) {
                    viewModel.toggleSelectionMode()
                }
            } else {
                ActionIconButton(painter = painterResource(Res.drawable.ic_ai_agent_action)) {
                    viewModel.toggleSelectionMode()
                }
                ActionIconButton(painter = painterResource(Res.drawable.ic_chart_action)) {
                    viewModel.toggleSelectionMode()
                }
            }
        }
    ) {
        Box(Modifier.fillMaxSize()) {
            if (uiState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AppTeal)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = FullToolbarHeight + 16.dp,
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 100.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (uiState.faults.isNotEmpty()) {
                        item {
                            Text(
                                text = stringResource(Res.string.label_faults_and_freeze_frames),
                                color = AppTeal,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                        itemsIndexed(uiState.faults) { index, fault ->
                            val sessionFault = uiState.sessionFaults.getOrNull(index)

                            FaultItem(
                                fault = fault,
                                isSelected = false,
                                isMultiSelectMode = false,
                                onClick = {
                                    if (fault.hasStoredDescription()) {
                                        onOpenFaultDetail(fault.code)
                                    } else {
                                        faultWithoutDescription = fault
                                    }
                                },
                                onFreezeFrameClick = {
                                    sessionFault?.freezeFrameData?.let {
                                        onFreezeFrameClick(
                                            fault.code,
                                            it
                                        )
                                    }
                                }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }

                    if (uiState.selfTests.isNotEmpty()) {
                        item {
                            Text(
                                text = stringResource(Res.string.label_self_tests),
                                color = AppTeal,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                        items(uiState.selfTests) { test ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "T%02X/C%02X".format(test.testId, test.componentId),
                                    color = AppTeal
                                )
                                Text(
                                    "${test.status}: ${test.measuredValue} " +
                                        "(${test.minimumValue}..${test.maximumValue})"
                                )
                            }
                        }
                        item { Spacer(modifier = Modifier.height(8.dp)) }
                    }

                    item {
                        Text(
                            text = stringResource(Res.string.label_sensor_data),
                            color = AppTeal,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    items(uiState.pidCounts) { info ->
                        PidItem(
                            info = info,
                            isSelected = uiState.selectedPids.contains(info.pid),
                            isSelectionMode = uiState.isSelectionMode,
                            onClick = {
                                if (uiState.isSelectionMode) {
                                    viewModel.togglePidSelection(info.pid)
                                } else {
                                    onPidClick(info.pid)
                                }
                            }
                        )
                    }
                }
            }

            if (uiState.isSelectionMode && uiState.selectedPids.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 32.dp, start = 16.dp, end = 16.dp)
                        .fillMaxWidth()
                ) {
                    AppTealButton(
                        text = "${stringResource(Res.string.btn_show_as_chart)} (${uiState.selectedPids.size})",
                        onClick = { onShowChart(uiState.selectedPids.toList()) },
                        modifier = Modifier.weight(1.5f),
                        enabled = uiState.selectedPids.size <= 3
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    AppOrangeButton(
                        text = stringResource(Res.string.btn_ai_analyze),
                        onClick = { onAnalyzeAi(uiState.selectedPids.toList()) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            faultWithoutDescription?.let { fault ->
                FaultActionDialog(
                    faultCode = fault.code,
                    onAnalyze = {
                        faultWithoutDescription = null
                        onAnalyzeAi(listOf(fault.code))
                    },
                    onDismiss = { faultWithoutDescription = null }
                )
            }
        }
    }
}

@Composable
fun PidItem(
    info: PidCountInfo,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) AppTeal.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.05f))
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = info.name,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = stringResource(Res.string.label_pid_prefix, info.pid),
                    color = AppGray,
                    fontSize = 12.sp
                )
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = info.count.toString(),
                    color = AppTeal,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(Res.string.label_points),
                    color = AppGray,
                    fontSize = 10.sp
                )
            }

            if (isSelectionMode) {
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .then(
                            if (isSelected) Modifier.background(AppTealBrush)
                            else Modifier.background(Color.White.copy(alpha = 0.1f))
                        )
                )
            }
        }
    }
}
