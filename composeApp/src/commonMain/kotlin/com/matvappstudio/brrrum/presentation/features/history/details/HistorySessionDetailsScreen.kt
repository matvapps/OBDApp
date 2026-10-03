package com.matvappstudio.brrrum.presentation.features.history.details

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.btn_ai_analyze
import brrrum.composeapp.generated.resources.btn_show_as_chart
import brrrum.composeapp.generated.resources.ic_ai_agent_action
import brrrum.composeapp.generated.resources.ic_arrow_dropdown
import brrrum.composeapp.generated.resources.ic_cancel_action
import brrrum.composeapp.generated.resources.ic_chart_action
import brrrum.composeapp.generated.resources.label_faults_and_freeze_frames
import brrrum.composeapp.generated.resources.label_pid_prefix
import brrrum.composeapp.generated.resources.label_points
import brrrum.composeapp.generated.resources.label_self_tests
import brrrum.composeapp.generated.resources.label_sensor_data
import brrrum.composeapp.generated.resources.title_session_details
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.obd.models.Fault
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.components.ActionIconButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.components.TokenBadgeButton
import com.matvappstudio.brrrum.presentation.features.fault_list.FaultItem
import com.matvappstudio.brrrum.presentation.features.fault_list.detail.FaultActionDialog
import com.matvappstudio.brrrum.presentation.features.fault_list.detail.hasStoredDescription
import com.matvappstudio.brrrum.presentation.theme.AppBackground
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
    var faultWithoutDescription by remember {
        mutableStateOf<Fault?>(null)
    }

    var isFaultsExpanded by remember { mutableStateOf(true) }
    var isSelfTestsExpanded by remember { mutableStateOf(true) }
    var isSensorsExpanded by remember { mutableStateOf(true) }

    BaseScreen(
        title = stringResource(Res.string.title_session_details),
        onBackClick = onBack,
        useTopPadding = false,
        actions = {
            if (uiState.isSelectionMode) {
                ActionIconButton(painter = painterResource(Res.drawable.ic_cancel_action)) {
                    viewModel.clearSelectionMode()
                }
            } else {
                ActionIconButton(painter = painterResource(Res.drawable.ic_ai_agent_action)) {
                    viewModel.toggleSelectionMode(SelectionModeType.AI)
                }
                ActionIconButton(painter = painterResource(Res.drawable.ic_chart_action)) {
                    isFaultsExpanded = false
                    viewModel.toggleSelectionMode(SelectionModeType.CHART)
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
                        bottom = 130.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (uiState.faults.isNotEmpty()) {
                        item {
                            CollapsibleSectionHeader(
                                title = stringResource(Res.string.label_faults_and_freeze_frames),
                                isExpanded = isFaultsExpanded,
                                onToggle = { isFaultsExpanded = !isFaultsExpanded }
                            )
                        }
                        item {
                            AnimatedVisibility(
                                visible = isFaultsExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(
                                    modifier = Modifier.padding(top = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    uiState.faults.forEachIndexed { index, fault ->
                                        val sessionFault = uiState.sessionFaults.getOrNull(index)
                                        val isFaultSelected = uiState.selectedFaultCodes.contains(fault.code)
                                        val isAiSelectionMode = uiState.isSelectionMode && uiState.selectionModeType == SelectionModeType.AI

                                        FaultItem(
                                            fault = fault,
                                            isSelected = isFaultSelected,
                                            isMultiSelectMode = isAiSelectionMode,
                                            onClick = {
                                                if (uiState.isSelectionMode && isAiSelectionMode) {
                                                    viewModel.toggleFaultSelection(fault.code)
                                                } else if (fault.hasStoredDescription()) {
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
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }
                    }

                    if (uiState.selfTests.isNotEmpty()) {
                        item {
                            CollapsibleSectionHeader(
                                title = stringResource(Res.string.label_self_tests),
                                isExpanded = isSelfTestsExpanded,
                                onToggle = { isSelfTestsExpanded = !isSelfTestsExpanded }
                            )
                        }
                        item {
                            AnimatedVisibility(
                                visible = isSelfTestsExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(
                                    modifier = Modifier.padding(top = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    uiState.selfTests.forEach { test ->
                                        val testHex = test.testId.toString(16).uppercase().padStart(2, '0')
                                        val compHex = test.componentId.toString(16).uppercase().padStart(2, '0')
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                "T$testHex/C$compHex",
                                                color = AppTeal
                                            )
                                            Text(
                                                "${test.status}: ${test.measuredValue} " +
                                                    "(${test.minimumValue}..${test.maximumValue})"
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }
                    }

                    item {
                        CollapsibleSectionHeader(
                            title = stringResource(Res.string.label_sensor_data),
                            isExpanded = isSensorsExpanded,
                            onToggle = { isSensorsExpanded = !isSensorsExpanded }
                        )
                    }
                    item {
                        AnimatedVisibility(
                            visible = isSensorsExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(
                                modifier = Modifier.padding(top = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                uiState.pidCounts.forEach { info ->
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
                    }
                }
            }

            val hasSelectedFaults = uiState.selectedFaultCodes.isNotEmpty()
            val hasSelectedPids = uiState.selectedPids.isNotEmpty()
            val isAiMode = uiState.selectionModeType == SelectionModeType.AI

            if (uiState.isSelectionMode && (hasSelectedFaults || hasSelectedPids)) {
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
                    if (isAiMode) {
                        if (hasSelectedFaults && !hasSelectedPids) {
                            TokenBadgeButton(
                                text = "${stringResource(Res.string.btn_ai_analyze)} (${uiState.selectedFaultCodes.size})",
                                tokenCost = AnalysisWorkflow.INPUT_DATA.tokenCost,
                                onClick = {
                                    onAnalyzeAi(uiState.selectedFaultCodes.toList())
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else if (hasSelectedFaults && hasSelectedPids) {
                            TokenBadgeButton(
                                text = "${stringResource(Res.string.btn_ai_analyze)} (${uiState.selectedFaultCodes.size + uiState.selectedPids.size})",
                                tokenCost = AnalysisWorkflow.INPUT_DATA.tokenCost,
                                onClick = {
                                    onAnalyzeAi(uiState.selectedFaultCodes.toList() + uiState.selectedPids.toList())
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                AppTealButton(
                                    text = "${stringResource(Res.string.btn_show_as_chart)} (${uiState.selectedPids.size})",
                                    onClick = { onShowChart(uiState.selectedPids.toList()) },
                                    modifier = Modifier.weight(1.5f),
                                    enabled = uiState.selectedPids.size <= 3
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                TokenBadgeButton(
                                    text = "${stringResource(Res.string.btn_ai_analyze)} (${uiState.selectedPids.size})",
                                    tokenCost = 10,
                                    onClick = { onAnalyzeAi(uiState.selectedPids.toList()) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        AppTealButton(
                            text = "${stringResource(Res.string.btn_show_as_chart)} (${uiState.selectedPids.size})",
                            onClick = { onShowChart(uiState.selectedPids.toList()) },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = uiState.selectedPids.size in 1..3
                        )
                    }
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
fun CollapsibleSectionHeader(
    title: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotationState by animateFloatAsState(
        targetValue = if (isExpanded) 0f else -90f,
        label = "CollapsibleSectionHeaderArrow"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onToggle() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = AppTeal,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
        Icon(
            painter = painterResource(Res.drawable.ic_arrow_dropdown),
            contentDescription = null,
            tint = AppTeal,
            modifier = Modifier
                .size(20.dp)
                .rotate(rotationState)
        )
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
