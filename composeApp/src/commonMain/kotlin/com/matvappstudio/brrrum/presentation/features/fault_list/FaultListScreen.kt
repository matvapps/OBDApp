package com.matvappstudio.brrrum.presentation.features.fault_list

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ai_agent_dtc_none_found
import brrrum.composeapp.generated.resources.ai_agent_no_connection
import brrrum.composeapp.generated.resources.btn_ai_analyze
import brrrum.composeapp.generated.resources.btn_clear_faults
import brrrum.composeapp.generated.resources.btn_connect
import brrrum.composeapp.generated.resources.btn_scan
import brrrum.composeapp.generated.resources.btn_select_all
import brrrum.composeapp.generated.resources.btn_start_scan_dtc
import brrrum.composeapp.generated.resources.btn_unselect_all
import brrrum.composeapp.generated.resources.cancel
import brrrum.composeapp.generated.resources.dialog_subtitle_clearing_faults
import brrrum.composeapp.generated.resources.dialog_tiitle_clearing_faults
import brrrum.composeapp.generated.resources.dialog_title_filter
import brrrum.composeapp.generated.resources.ic_adapter_disconnected
import brrrum.composeapp.generated.resources.ic_ai_agent_action
import brrrum.composeapp.generated.resources.ic_cancel_action
import brrrum.composeapp.generated.resources.ic_dvig
import brrrum.composeapp.generated.resources.ic_electro
import brrrum.composeapp.generated.resources.ic_engine_base
import brrrum.composeapp.generated.resources.ic_filter
import brrrum.composeapp.generated.resources.ic_kuzov
import brrrum.composeapp.generated.resources.ic_next
import brrrum.composeapp.generated.resources.ic_shasi
import brrrum.composeapp.generated.resources.ic_zaglush
import brrrum.composeapp.generated.resources.label_click_to_see_freezeframe
import brrrum.composeapp.generated.resources.label_no_errors_found
import brrrum.composeapp.generated.resources.title_faults
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.obd.models.Fault
import com.matvappstudio.brrrum.obd.models.FaultStatus
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.base.LocalDialogController
import com.matvappstudio.brrrum.presentation.components.ActionIconButton
import com.matvappstudio.brrrum.presentation.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppStrokeButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.components.SelectionDialog
import com.matvappstudio.brrrum.presentation.components.SelectionItem
import com.matvappstudio.brrrum.presentation.components.TokenBadgeButton
import com.matvappstudio.brrrum.presentation.features.fault_list.detail.FaultActionDialog
import com.matvappstudio.brrrum.presentation.features.fault_list.detail.hasStoredDescription
import com.matvappstudio.brrrum.presentation.theme.AppBackground
import com.matvappstudio.brrrum.presentation.theme.AppBlue
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppOrangeBrush
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.getAppTypography
import com.matvappstudio.brrrum.utils.KmpBackHandler
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource


@Composable
fun FaultListScreen(
    viewModel: FaultListViewModel,
    onBack: () -> Unit,
    onConnectClick: () -> Unit,
    onAnalyzeAi: (List<String>) -> Unit,
    onOpenFaultDetail: (String) -> Unit,
    onFreezeFrameClick: (String) -> Unit
) {
    val faults by viewModel.faults.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()
    val hasAnyFaults by viewModel.hasAnyFaults.collectAsState()
    val activeFilter by viewModel.activeFilter.collectAsState()
    val isScanPerformed by viewModel.isScanPerformed.collectAsState()

    var isMultiSelectMode by remember { mutableStateOf(false) }
    val selectedFaults = remember { mutableStateListOf<Fault>() }

    var showFilterDialog by remember { mutableStateOf(false) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }
    var faultWithoutDescription by remember { mutableStateOf<Fault?>(null) }

    val toggleMultiSelect = {
        isMultiSelectMode = !isMultiSelectMode
        selectedFaults.clear()
    }

    KmpBackHandler {
        if (isMultiSelectMode) toggleMultiSelect() else onBack()
    }

    BaseScreen(
        title = stringResource(Res.string.title_faults),
        useTopPadding = false,
        onBackClick = {
            if (isMultiSelectMode) toggleMultiSelect() else onBack()
        },
        actions = {
            if (hasAnyFaults && isConnected) {
                ActionIconButton(
                    painter = painterResource(
                        if (isMultiSelectMode) Res.drawable.ic_cancel_action else Res.drawable.ic_ai_agent_action
                    )
                ) {
                    toggleMultiSelect()
                }

                if (!isMultiSelectMode) {
                    ActionIconButton(painter = painterResource(Res.drawable.ic_filter)) {
                        showFilterDialog = true
                    }
                }
            }
        }
    ) {
        FaultListContent(
            faults = faults,
            isLoading = isLoading,
            isConnected = isConnected,
            hasAnyFaults = hasAnyFaults,
            isScanPerformed = isScanPerformed,
            activeFilter = activeFilter,
            isMultiSelectMode = isMultiSelectMode,
            selectedFaults = selectedFaults,
            onFaultClick = { fault ->
                if (isMultiSelectMode) {
                    if (selectedFaults.contains(fault)) {
                        selectedFaults.remove(fault)
                    } else {
                        selectedFaults.add(fault)
                    }
                } else if (fault.hasStoredDescription()) {
                    onOpenFaultDetail(fault.code)
                } else {
                    faultWithoutDescription = fault
                }
            },
            onScanClick = { viewModel.getFaults() },
            onClearClick = { showClearConfirmDialog = true },
            onConnectClick = onConnectClick,
            onSelectAllClick = {
                if (selectedFaults.size == faults.size) {
                    selectedFaults.clear()
                } else {
                    selectedFaults.clear()
                    selectedFaults.addAll(faults)
                }
            },
            onAnalyzeAiClick = {
                onAnalyzeAi(selectedFaults.map { it.code })
            },
            onFreezeFrameClick = onFreezeFrameClick
        )

        if (showFilterDialog) {
            val filters = FaultListViewModel.Filter.entries
            SelectionDialog(
                title = stringResource(Res.string.dialog_title_filter),
                items = filters.map { SelectionItem(it.id.toString(), stringResource(it.titleRes)) },
                selectedId = viewModel.getFilter().id.toString(),
                onSelected = { item ->
                    val filter = FaultListViewModel.Filter.fromInt(item.id.toInt())
                    viewModel.setFilter(filter)
                    showFilterDialog = false
                },
                onDismissRequest = { showFilterDialog = false }
            )
        }

        if (showClearConfirmDialog) {
            AppAlertDialog(
                title = stringResource(Res.string.dialog_tiitle_clearing_faults),
                subtitle = stringResource(Res.string.dialog_subtitle_clearing_faults),
                onDismissRequest = { showClearConfirmDialog = false }
            ) {
                val controller = LocalDialogController.current
                AppOrangeButton(
                    text = stringResource(Res.string.btn_clear_faults),
                    onClick = {
                        viewModel.clearSavedFaults()
                        showClearConfirmDialog = false
                        controller.dismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                AppStrokeButton(
                    text = stringResource(Res.string.cancel),
                    onClick = {
                        showClearConfirmDialog = false
                        controller.dismiss()
                    },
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

@Composable
fun FaultListContent(
    faults: List<Fault>,
    isLoading: Boolean,
    isConnected: Boolean,
    hasAnyFaults: Boolean,
    isScanPerformed: Boolean,
    activeFilter: FaultListViewModel.Filter,
    isMultiSelectMode: Boolean,
    selectedFaults: List<Fault>,
    onFaultClick: (Fault) -> Unit,
    onScanClick: () -> Unit,
    onClearClick: () -> Unit,
    onConnectClick: () -> Unit,
    onSelectAllClick: () -> Unit,
    onAnalyzeAiClick: () -> Unit,
    onFreezeFrameClick: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        if (!isConnected) {
            NoConnectionView(modifier = Modifier.align(Alignment.Center))
        } else if (faults.isEmpty() && !isLoading) {
            if (!isScanPerformed) {
                InitialFaultsView(modifier = Modifier.align(Alignment.Center))
            } else if (hasAnyFaults) {
                EmptyFilteredFaultsView(
                    filterTitle = stringResource(activeFilter.titleRes),
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                EmptyFaultsView(modifier = Modifier.align(Alignment.Center))
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = FullToolbarHeight + 16.dp, end = 16.dp, bottom = 130.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(faults) { fault ->
                    FaultItem(
                        fault = fault,
                        isSelected = selectedFaults.contains(fault),
                        isMultiSelectMode = isMultiSelectMode,
                        onClick = { onFaultClick(fault) },
                        onFreezeFrameClick = { onFreezeFrameClick(fault.code) }
                    )
                }
            }
        }

        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = AppTeal
            )
        }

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
            if (isConnected) {
                if (isMultiSelectMode) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        AppTealButton(
                            text = if (selectedFaults.size == faults.size && faults.isNotEmpty())
                                stringResource(Res.string.btn_unselect_all)
                            else stringResource(Res.string.btn_select_all),
                            onClick = onSelectAllClick,
                            modifier = Modifier.weight(3f).padding(top = 8.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        TokenBadgeButton(
                            text = stringResource(Res.string.btn_ai_analyze),
                            tokenCost = AnalysisWorkflow.DTC.tokenCost,
                            onClick = onAnalyzeAiClick,
                            modifier = Modifier.weight(2f),
                            enabled = selectedFaults.isNotEmpty()
                        )
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                        AppOrangeButton(
                            text = stringResource(Res.string.btn_clear_faults),
                            onClick = onClearClick,
                            modifier = Modifier.weight(1f),
                            enabled = !isLoading && faults.isNotEmpty()
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        AppTealButton(
                            text = stringResource(Res.string.btn_scan),
                            onClick = onScanClick,
                            modifier = Modifier.weight(1f),
                            enabled = !isLoading
                        )
                    }
                }
            } else {
                AppOrangeButton(
                    text = stringResource(Res.string.btn_connect),
                    onClick = onConnectClick
                )
            }
        }
    }
}

@Composable
fun FaultItem(
    fault: Fault,
    isSelected: Boolean,
    isMultiSelectMode: Boolean,
    onClick: () -> Unit,
    onFreezeFrameClick: () -> Unit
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

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) AppOrange.copy(alpha = 0.15f) else AppCardBg)
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(30.dp),
            colorFilter = ColorFilter.tint(statusColor)
        )

        Spacer(modifier = Modifier.width(24.dp))

        Column(modifier = Modifier.weight(1f)) {
            val typography = getAppTypography()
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
                        .height(18.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(statusColor.copy(alpha = alpha))
                )
                Spacer(modifier = Modifier.height(4.dp))
            } else {
                Text(
                    text = fault.title,
                    style = typography.body1.copy(fontWeight = FontWeight.Bold),
                    color = statusColor
                )
            }
            Text(
                text = fault.code,
                style = typography.body1,
                color = statusColor
            )

            if (fault.hasFreezeFrame) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(Res.string.label_click_to_see_freezeframe),
                    style = typography.body2.copy(fontWeight = FontWeight.Medium),
                    color = AppBlue,
                    modifier = Modifier.clickable { onFreezeFrameClick() }
                )
            }
        }

        if (isMultiSelectMode) {
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .then(
                        if (isSelected) Modifier.background(AppOrangeBrush)
                        else Modifier.background(Color.White.copy(alpha = 0.1f))
                    )
            )
        } else {
            Image(
                painter = painterResource(Res.drawable.ic_next),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                colorFilter = ColorFilter.tint(AppGray)
            )
        }
    }
}

@Composable
fun EmptyFilteredFaultsView(filterTitle: String, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(Res.string.label_no_errors_found, filterTitle),
        style = getAppTypography().subtitle1,
        color = AppGray,
        textAlign = TextAlign.Center,
        modifier = modifier.padding(horizontal = 24.dp)
    )
}

@Composable
fun NoConnectionView(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(bottom = 50.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(Res.drawable.ic_adapter_disconnected),
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            colorFilter = ColorFilter.tint(AppGray)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(Res.string.ai_agent_no_connection),
            style = getAppTypography().subtitle1,
            color = AppGray
        )
    }
}

@Composable
fun InitialFaultsView(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(Res.drawable.ic_dvig),
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            colorFilter = ColorFilter.tint(AppGray)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(Res.string.btn_start_scan_dtc),
            style = getAppTypography().subtitle1,
            color = AppGray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}

@Composable
fun EmptyFaultsView(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(Res.drawable.ic_engine_base),
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            colorFilter = ColorFilter.tint(Color(0xFF00E6A8))
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(Res.string.ai_agent_dtc_none_found),
            style = getAppTypography().subtitle1,
            color = Color(0xFF00E6A8),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}
