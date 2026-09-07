package com.matvappstudio.brrrum.presentation.y_compose_ui.features.fault_list

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.obd.models.Fault
import com.matvappstudio.brrrum.obd.models.FaultStatus
import com.matvappstudio.brrrum.presentation.aiagent.AiAgentFragment
import com.matvappstudio.brrrum.presentation.base.BaseContainerActivity
import com.matvappstudio.brrrum.presentation.connect.startConnectActivity
import com.matvappstudio.brrrum.presentation.diagnostic.fault_list.FaultListViewModel
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.BaseScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.LocalDialogController
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.ActionIconButton
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppStrokeButton
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppTealButton
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.SelectionBottomSheet
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.SelectionItem
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppGray
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppOrange
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppRed
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTeal
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTheme
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Typography
import com.matvappstudio.brrrum.presentation.y_compose_ui.utils.rememberAppPainter
import org.koin.androidx.compose.koinViewModel

@Preview(showBackground = true)
@Composable
fun FaultListContentPreview() {
    AppTheme {
        FaultListContent(
            faults = FaultListViewModel.mockFaults,
            isLoading = false,
            isConnected = true,
            isMultiSelectMode = false,
            selectedFaults = emptyList(),
            onFaultClick = {},
            onScanClick = {},
            onClearClick = {},
            onConnectClick = {},
            onSelectAllClick = {},
            onAnalyzeAiClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FaultListContentMultiSelectPreview() {
    AppTheme {
        FaultListContent(
            faults = FaultListViewModel.mockFaults,
            isLoading = false,
            isConnected = true,
            isMultiSelectMode = true,
            selectedFaults = listOf(FaultListViewModel.mockFaults[0], FaultListViewModel.mockFaults[2]),
            onFaultClick = {},
            onScanClick = {},
            onClearClick = {},
            onConnectClick = {},
            onSelectAllClick = {},
            onAnalyzeAiClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FaultListEmptyPreview() {
    AppTheme {
        FaultListContent(
            faults = emptyList(),
            isLoading = false,
            isConnected = true,
            isMultiSelectMode = false,
            selectedFaults = emptyList(),
            onFaultClick = {},
            onScanClick = {},
            onClearClick = {},
            onConnectClick = {},
            onSelectAllClick = {},
            onAnalyzeAiClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FaultListNoConnectionPreview() {
    AppTheme {
        FaultListContent(
            faults = emptyList(),
            isLoading = false,
            isConnected = false,
            isMultiSelectMode = false,
            selectedFaults = emptyList(),
            onFaultClick = {},
            onScanClick = {},
            onClearClick = {},
            onConnectClick = {},
            onSelectAllClick = {},
            onAnalyzeAiClick = {}
        )
    }
}

@Composable
fun FaultListScreen(
    viewModel: FaultListViewModel = koinViewModel(),
    onBack: () -> Unit
) {
    val faults by viewModel.faults.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()

    var isMultiSelectMode by remember { mutableStateOf(false) }
    val selectedFaults = remember { mutableStateListOf<Fault>() }

    var showFilterDialog by remember { mutableStateOf(false) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val aiAgentTitle = stringResource(id = R.string.title_ai_agent)

    val toggleMultiSelect = {
        isMultiSelectMode = !isMultiSelectMode
        selectedFaults.clear()
    }

    val analyzeWithAi = {
        val codes = selectedFaults.map { it.code }
        val bundle = AiAgentFragment.createDtcAnalysisBundle(codes)
        BaseContainerActivity.start(
            context,
            AiAgentFragment::class.java,
            aiAgentTitle,
            bundle
        )
    }

    BackHandler {
        if (isMultiSelectMode) {
            toggleMultiSelect()
        } else {
            onBack()
        }
    }

    BaseScreen(
        title = stringResource(id = R.string.title_faults),
        onBackClick = {
            if (isMultiSelectMode) toggleMultiSelect() else onBack()
        },
        actions = {
            if (faults.isNotEmpty() && isConnected) {
                ActionIconButton(
                    painter = rememberAppPainter(
                        id = if (isMultiSelectMode) R.drawable.ic_cancel_action else R.drawable.ic_ai_agent_action
                    )
                ) {
                    toggleMultiSelect()
                }

                if (!isMultiSelectMode) {
                    ActionIconButton(painter = rememberAppPainter(id = R.drawable.ic_filter)) {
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
            isMultiSelectMode = isMultiSelectMode,
            selectedFaults = selectedFaults,
            onFaultClick = { fault ->
                if (isMultiSelectMode) {
                    if (selectedFaults.contains(fault)) {
                        selectedFaults.remove(fault)
                    } else {
                        selectedFaults.add(fault)
                    }
                } else {
                    // Logic for single click (optional info)
                }
            },
            onScanClick = { viewModel.getFaults() },
            onClearClick = { showClearConfirmDialog = true },
            onConnectClick = { context.startConnectActivity() },
            onSelectAllClick = {
                if (selectedFaults.size == faults.size) {
                    selectedFaults.clear()
                } else {
                    selectedFaults.clear()
                    selectedFaults.addAll(faults)
                }
            },
            onAnalyzeAiClick = { analyzeWithAi() }
        )

        if (showFilterDialog) {
            val filters = FaultListViewModel.Filter.values()
            SelectionBottomSheet(
                title = stringResource(id = R.string.dialog_title_filter),
                items = filters.map { SelectionItem(it.id.toString(), stringResource(id = it.titleRes)) },
                initialSelectedIds = listOf(viewModel.getFilter().id.toString()),
                onSelected = { items ->
                    val filter = FaultListViewModel.Filter.fromInt(items.first().id.toInt())
                    viewModel.setFilter(filter)
                    showFilterDialog = false
                },
                onDismissRequest = { showFilterDialog = false }
            )
        }

        if (showClearConfirmDialog) {
            AppAlertDialog(
                title = stringResource(id = R.string.dialog_tiitle_clearing_faults),
                subtitle = stringResource(id = R.string.dialog_subtitle_clearing_faults),
                onDismissRequest = { showClearConfirmDialog = false }
            ) {
                val controller = LocalDialogController.current
                AppOrangeButton(
                    text = stringResource(id = R.string.btn_clear_faults),
                    onClick = {
                        viewModel.clearSavedFaults()
                        showClearConfirmDialog = false
                        controller.dismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                AppStrokeButton(
                    text = stringResource(id = R.string.cancel),
                    onClick = {
                        showClearConfirmDialog = false
                        controller.dismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun FaultListContent(
    faults: List<Fault>,
    isLoading: Boolean,
    isConnected: Boolean,
    isMultiSelectMode: Boolean,
    selectedFaults: List<Fault>,
    onFaultClick: (Fault) -> Unit,
    onScanClick: () -> Unit,
    onClearClick: () -> Unit,
    onConnectClick: () -> Unit,
    onSelectAllClick: () -> Unit,
    onAnalyzeAiClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        if (!isConnected) {
            NoConnectionView(
                modifier = Modifier.align(Alignment.Center)
            )
        } else if (faults.isEmpty() && !isLoading) {
            EmptyFaultsView(modifier = Modifier.align(Alignment.Center))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 120.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(faults) { fault ->
                    FaultItem(
                        fault = fault,
                        isSelected = selectedFaults.contains(fault),
                        isMultiSelectMode = isMultiSelectMode,
                        onClick = { onFaultClick(fault) }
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

        // Bottom Buttons
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp, start = 16.dp, end = 16.dp)
        ) {
            if (isConnected) {
                if (isMultiSelectMode) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        AppTealButton(
                            text = if (selectedFaults.size == faults.size && faults.isNotEmpty())
                                stringResource(R.string.btn_unselect_all)
                            else stringResource(R.string.btn_select_all),
                            onClick = onSelectAllClick,
                            modifier = Modifier.weight(3f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        AppOrangeButton(
                            text = stringResource(R.string.btn_ai_analyze),
                            onClick = onAnalyzeAiClick,
                            modifier = Modifier.weight(2f),
                            enabled = selectedFaults.isNotEmpty()
                        )
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        AppOrangeButton(
                            text = stringResource(R.string.btn_clear_faults),
                            onClick = onClearClick,
                            modifier = Modifier.weight(1f),
                            enabled = !isLoading
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        AppTealButton(
                            text = stringResource(R.string.btn_scan),
                            onClick = onScanClick,
                            modifier = Modifier.weight(1f),
                            enabled = !isLoading
                        )
                    }
                }
            } else {
                AppOrangeButton(
                    text = stringResource(R.string.btn_connect),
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
    onClick: () -> Unit
) {
    val statusColor = when (fault.status) {
        FaultStatus.PENDING -> AppGray
        FaultStatus.CONFIRMED -> AppOrange
        FaultStatus.PERMANENT -> AppRed
        FaultStatus.HISTORY -> AppTeal
    }

    val iconRes = when (fault.code.getOrNull(0)?.toString()) {
        "P" -> R.drawable.ic_dvig
        "B" -> R.drawable.ic_kuzov
        "C" -> R.drawable.ic_shasi
        "U" -> R.drawable.ic_electro
        else -> R.drawable.ic_zaglush
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            modifier = Modifier.size(30.dp),
            colorFilter = ColorFilter.tint(statusColor)
        )

        Spacer(modifier = Modifier.width(24.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = fault.title,
                style = Typography.body1.copy(fontWeight = FontWeight.Bold),
                color = statusColor
            )
            Text(
                text = fault.code,
                style = Typography.body1,
                color = statusColor
            )
        }

        if (isMultiSelectMode) {
            Icon(
                painter = rememberAppPainter(
                    id = if (isSelected) R.drawable.chbx_on else R.drawable.chbx_off
                ),
                contentDescription = null,
                tint = if (isSelected) AppTeal else Color.White.copy(alpha = 0.6f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun NoConnectionView(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_adapter_disconnected),
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            colorFilter = ColorFilter.tint(AppGray)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(id = R.string.ai_agent_no_connection),
            style = Typography.h2,
            color = AppGray
        )
    }
}

@Composable
fun EmptyFaultsView(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_engine_base),
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            colorFilter = ColorFilter.tint(Color(0xFF00E6A8)) // colorGreen2
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(id = R.string.ai_agent_dtc_none_found),
            style = Typography.h2,
            color = Color(0xFF00E6A8),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}
