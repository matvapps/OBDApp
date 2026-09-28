package com.matvappstudio.brrrum.presentation.features.ai_agent.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material.BottomSheetScaffoldState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ai_agent_ask_add_dtc
import brrrum.composeapp.generated.resources.ai_agent_fetching_dtcs
import brrrum.composeapp.generated.resources.ai_agent_no_connection
import brrrum.composeapp.generated.resources.ai_agent_select_action
import brrrum.composeapp.generated.resources.ai_agent_select_dtcs
import brrrum.composeapp.generated.resources.ai_agent_select_duration
import brrrum.composeapp.generated.resources.ai_agent_select_pids
import brrrum.composeapp.generated.resources.btn_analyze_history_data
import brrrum.composeapp.generated.resources.btn_confirm
import brrrum.composeapp.generated.resources.btn_connect
import brrrum.composeapp.generated.resources.btn_continue_analysis
import brrrum.composeapp.generated.resources.btn_start_over
import brrrum.composeapp.generated.resources.history_no_data
import brrrum.composeapp.generated.resources.ic_dd_search
import brrrum.composeapp.generated.resources.label_analysis_summary
import brrrum.composeapp.generated.resources.nothing_selected
import brrrum.composeapp.generated.resources.pre_sale_analysis
import brrrum.composeapp.generated.resources.presale_new_analysis
import brrrum.composeapp.generated.resources.presale_saved_diagnosis_subtitle
import brrrum.composeapp.generated.resources.presale_saved_diagnosis_title
import brrrum.composeapp.generated.resources.search_hint
import brrrum.composeapp.generated.resources.waiting_status
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.domain.model.ChatOption
import com.matvappstudio.brrrum.domain.model.ChatStep
import com.matvappstudio.brrrum.domain.model.ChatStepId
import com.matvappstudio.brrrum.domain.model.ChatStepId.ANALYSIS_DURATION
import com.matvappstudio.brrrum.domain.model.ChatStepId.ASK_ADD_DTC
import com.matvappstudio.brrrum.domain.model.ChatStepId.CONFIRM_ANALYSIS
import com.matvappstudio.brrrum.domain.model.ChatStepId.DTC_FETCHING
import com.matvappstudio.brrrum.domain.model.ChatStepId.DTC_SELECTION
import com.matvappstudio.brrrum.domain.model.ChatStepId.INPUT_DATA_SELECTION
import com.matvappstudio.brrrum.domain.model.ChatStepId.LIST_ANALYSIS
import com.matvappstudio.brrrum.domain.model.ChatUiType
import com.matvappstudio.brrrum.presentation.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.components.AppButton
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.AppTextField
import com.matvappstudio.brrrum.presentation.features.ai_agent.AiAgentViewModel
import com.matvappstudio.brrrum.presentation.features.ai_agent.ChatOptionButton
import com.matvappstudio.brrrum.presentation.features.ai_agent.SelectionItemRow
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppTealBrush
import com.matvappstudio.brrrum.presentation.theme.AppYellowBrush
import com.matvappstudio.brrrum.utils.ResourceMapper
import com.matvappstudio.brrrum.utils.ToastManager
import com.matvappstudio.brrrum.utils.ToastType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun AiAgentOptionsSheet(
    currentStep: ChatStep?,
    isConnected: Boolean,
    isBackVisible: Boolean,
    viewModel: AiAgentViewModel,
    actionsEnabled: Boolean,
    scaffoldState: BottomSheetScaffoldState,
    scope: CoroutineScope,
    onConnectClick: () -> Unit,
    onPreSalePhoto: () -> Unit,
    onContentHeightChanged: (Int) -> Unit
) {
    val typography = MaterialTheme.typography
    val isHistoryMode by viewModel.isHistoryMode.collectAsState()
    val prefs: PrefsRepo = koinInject()
    var showPresaleChoiceDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 500.dp)
            .onGloballyPositioned { onContentHeightChanged(it.size.height) }
    ) {
        // Draggable/Clickable Header for the Sheet
        val onHeaderClick = remember(scaffoldState, scope) {
            {
                scope.launch {
                    if (scaffoldState.bottomSheetState.isCollapsed) {
                        scaffoldState.bottomSheetState.expand()
                    } else {
                        scaffoldState.bottomSheetState.collapse()
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onHeaderClick() }
                .padding(top = 12.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Handle
            Box(
                modifier = Modifier
                    .size(40.dp, 4.dp)
                    .clip(CircleShape.copy(CornerSize(6.dp)))
                    .background(AppTealBrush)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Header Title & Back
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val titleText = when {
                    !isConnected && !isHistoryMode -> stringResource(Res.string.ai_agent_no_connection)
                    currentStep == null -> stringResource(Res.string.waiting_status)
                    else -> when (currentStep.id) {
                        LIST_ANALYSIS -> stringResource(Res.string.ai_agent_select_action)
                        CONFIRM_ANALYSIS -> stringResource(Res.string.label_analysis_summary)
                        ANALYSIS_DURATION -> stringResource(Res.string.ai_agent_select_duration)
                        INPUT_DATA_SELECTION -> stringResource(Res.string.ai_agent_select_pids)
                        DTC_SELECTION -> stringResource(Res.string.ai_agent_select_dtcs)
                        DTC_FETCHING -> stringResource(Res.string.ai_agent_fetching_dtcs)
                        ASK_ADD_DTC -> stringResource(Res.string.ai_agent_ask_add_dtc)
                        else -> stringResource(Res.string.ai_agent_select_action)
                    }
                }

                Text(
                    text = titleText,
                    modifier = Modifier.weight(1f),
                    style = typography.caption.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
                    color = if (!isConnected && !isHistoryMode) AppRed else Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (currentStep?.id != ChatStepId.LIST_ANALYSIS) {
                    Text(
                        text = stringResource(Res.string.btn_start_over),
                        style = typography.caption.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ),
                        color = AppTeal,
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .clickable(enabled = actionsEnabled) {
                                viewModel.startOver()
                            }
                            .padding(4.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
            if (!isConnected && currentStep?.id == ChatStepId.LIST_ANALYSIS && !isHistoryMode) {
                AppOrangeButton(
                    text = stringResource(Res.string.btn_connect),
                    onClick = onConnectClick,
                    enabled = actionsEnabled,
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                AppButton(
                    text = stringResource(Res.string.pre_sale_analysis),
                    onClick = {
                        if (prefs.hasPresaleSession) {
                            showPresaleChoiceDialog = true
                        } else {
                            onPreSalePhoto()
                        }
                    },
                    enabled = actionsEnabled,
                    backgroundBrush = AppYellowBrush,
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                )

                if (showPresaleChoiceDialog) {
                    AppAlertDialog(
                        title = stringResource(Res.string.presale_saved_diagnosis_title),
                        subtitle = stringResource(Res.string.presale_saved_diagnosis_subtitle),
                        onDismissRequest = { showPresaleChoiceDialog = false }
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            AppTealButton(
                                text = stringResource(Res.string.btn_continue_analysis),
                                onClick = {
                                    showPresaleChoiceDialog = false
                                    onPreSalePhoto()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            AppOrangeButton(
                                text = stringResource(Res.string.presale_new_analysis),
                                onClick = {
                                    showPresaleChoiceDialog = false
                                    prefs.clearPresaleSession()
                                    onPreSalePhoto()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val hasHistory by viewModel.hasHistory.collectAsState()
                val noHistoryText = stringResource(Res.string.history_no_data)

                AppTealButton(
                    text = stringResource(Res.string.btn_analyze_history_data),
                    onClick = {
                        if (hasHistory) {
                            viewModel.onOptionSelected(
                                ChatOption(
                                    id = "btn_analyze_history",
                                    textRes = Res.string.btn_analyze_history_data
                                )
                            )
                        } else {
                            ToastManager.show(noHistoryText, ToastType.INFO)
                        }
                    },
                    enabled = hasHistory && actionsEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .graphicsLayer {
                            alpha = if (hasHistory) 1f else 0.5f
                        }
                )
                Spacer(modifier = Modifier.height(24.dp))
            } else if (currentStep != null) {
                OptionsContent(currentStep, viewModel, actionsEnabled)
            }
        }
    }
}

@Composable
fun ColumnScope.OptionsContent(
    step: ChatStep,
    viewModel: AiAgentViewModel,
    actionsEnabled: Boolean
) {
    if (step.id == ChatStepId.START_ENGINE ||
        step.id == ChatStepId.WAIT_FOR_TEMP ||
        step.id == ChatStepId.PREPARE_TO_DRIVE ||
        step.id == ChatStepId.VIN_SCAN_PROMPT ||
        step.id == ChatStepId.DTC_FETCHING ||
        step.id == ChatStepId.ASK_ADD_DTC ||
        step.id == ChatStepId.ASK_ADD_FREEZE_FRAME ||
        step.id == ChatStepId.CONFIRM_ANALYSIS
    ) {
        return
    }

    val onOptionClick =
        remember(viewModel) { { option: ChatOption -> viewModel.onOptionSelected(option) } }
    val onSelectionConfirmed =
        remember(viewModel) { { selected: List<String> -> viewModel.onSelectionConfirmed(selected) } }

    val createScrollConnection = @Composable { state: LazyListState ->
        remember(state) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    val delta = available.y
                    if (delta > 0f && state.canScrollBackward) {
                        val rem = state.dispatchRawDelta(-delta)
                        return Offset(0f, delta + rem)
                    }
                    return Offset.Zero
                }
            }
        }
    }

    when (step.uiType) {
        ChatUiType.Buttons -> {
            val buttonsListState = rememberLazyListState()
            LazyColumn(
                state = buttonsListState,
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
            ) {
                items(step.options) { option ->
                    val text = when {
                        option.textRes != null -> stringResource(option.textRes)
                        option.text.isNotBlank() -> option.text
                        else -> ResourceMapper.fromKey(option.id)?.let { stringResource(it) } ?: ""
                    }
                    val onClick = remember(option, onOptionClick) { { onOptionClick(option) } }
                    ChatOptionButton(
                        text = text,
                        enabled = option.isSupported && actionsEnabled,
                        style = option.style,
                        onClick = onClick
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }

        ChatUiType.MultiSelect, ChatUiType.SearchableMultiSelect -> {
            var searchQuery by remember { mutableStateOf("") }
            val selectedIds = remember(step.id) {
                mutableStateListOf<String>().apply {
                    addAll(viewModel.selectedIdsForStep(step.id))
                }
            }

            AppTextField(
                value = searchQuery,
                onValueChange = { if (actionsEnabled) searchQuery = it },
                label = stringResource(Res.string.search_hint),
                leadingIcon = {
                    Icon(
                        painter = painterResource(Res.drawable.ic_dd_search),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = AppGray
                    )
                },
                modifier = Modifier.height(50.dp)
            )

            val filteredItems = remember(searchQuery, step.selectionItems) {
                step.selectionItems.filter {
                    it.text.contains(searchQuery, ignoreCase = true) || it.id.contains(
                        searchQuery,
                        ignoreCase = true
                    )
                }
            }

            val onToggleSelection = remember(selectedIds) {
                { id: String ->
                    if (selectedIds.contains(id)) selectedIds.remove(id) else selectedIds.add(id)
                    Unit
                }
            }

            val dtcsWithFreeze by viewModel.selectedDtcsWithFreeze.collectAsState()

            val multiSelectListState = rememberLazyListState()
            LazyColumn(
                state = multiSelectListState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .heightIn(max = 300.dp)
                    .nestedScroll(createScrollConnection(multiSelectListState)),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(
                    items = filteredItems,
                    key = { it.id }
                ) { item ->
                    val isSelected = selectedIds.contains(item.id)
                    val onClick = remember(item.id, onToggleSelection, actionsEnabled) {
                        { if (actionsEnabled) onToggleSelection(item.id) }
                    }
                    val hasFreeze = dtcsWithFreeze.contains(item.id.uppercase())
                    SelectionItemRow(
                        item = item,
                        isSelected = isSelected,
                        onClick = onClick,
                        hasFreezeFrame = hasFreeze
                    )
                }
            }

            AppTealButton(
                text = stringResource(Res.string.btn_confirm),
                enabled = selectedIds.isNotEmpty() && actionsEnabled,
                onClick = { onSelectionConfirmed(selectedIds.toList()) },
                modifier = Modifier.fillMaxWidth().height(44.dp)
            )
            if (selectedIds.isEmpty()) {
                Text(
                    text = stringResource(Res.string.nothing_selected),
                    style = MaterialTheme.typography.caption,
                    color = AppGray,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
