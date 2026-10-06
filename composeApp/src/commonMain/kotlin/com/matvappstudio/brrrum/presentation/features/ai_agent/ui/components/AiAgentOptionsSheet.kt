package com.matvappstudio.brrrum.presentation.features.ai_agent.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.BottomSheetScaffoldState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ai_agent_ask_add_dtc
import brrrum.composeapp.generated.resources.ai_agent_fetching_dtcs
import brrrum.composeapp.generated.resources.ai_agent_no_connection
import brrrum.composeapp.generated.resources.ai_agent_select_action
import brrrum.composeapp.generated.resources.ai_agent_select_dtcs
import brrrum.composeapp.generated.resources.ai_agent_select_duration
import brrrum.composeapp.generated.resources.ai_agent_select_pids
import brrrum.composeapp.generated.resources.ai_agent_whats_next
import brrrum.composeapp.generated.resources.ai_analysis
import brrrum.composeapp.generated.resources.ai_tests
import brrrum.composeapp.generated.resources.all_sensors
import brrrum.composeapp.generated.resources.any_sensors
import brrrum.composeapp.generated.resources.btn_analyze_history_data
import brrrum.composeapp.generated.resources.btn_confirm
import brrrum.composeapp.generated.resources.btn_connect
import brrrum.composeapp.generated.resources.btn_continue_analysis
import brrrum.composeapp.generated.resources.btn_start_over
import brrrum.composeapp.generated.resources.dtc_errors
import brrrum.composeapp.generated.resources.history_no_data
import brrrum.composeapp.generated.resources.ic_ai_agent
import brrrum.composeapp.generated.resources.ic_dd_search
import brrrum.composeapp.generated.resources.ic_history
import brrrum.composeapp.generated.resources.ic_shopping_with_car
import brrrum.composeapp.generated.resources.label_analysis_summary
import brrrum.composeapp.generated.resources.nothing_selected
import brrrum.composeapp.generated.resources.pre_sale_analysis
import brrrum.composeapp.generated.resources.presale_new_analysis
import brrrum.composeapp.generated.resources.presale_saved_diagnosis_subtitle
import brrrum.composeapp.generated.resources.presale_saved_diagnosis_title
import brrrum.composeapp.generated.resources.search_hint
import brrrum.composeapp.generated.resources.token
import brrrum.composeapp.generated.resources.waiting_status
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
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
import com.matvappstudio.brrrum.domain.repository.MonetizationRepository
import com.matvappstudio.brrrum.presentation.components.NotEnoughTokensDialog
import com.matvappstudio.brrrum.domain.repository.PidsRepository
import com.matvappstudio.brrrum.presentation.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.AppTextField
import com.matvappstudio.brrrum.presentation.components.FlowingDotsLoading
import com.matvappstudio.brrrum.presentation.features.ai_agent.AiAgentViewModel
import com.matvappstudio.brrrum.presentation.features.ai_agent.ChatOptionButton
import com.matvappstudio.brrrum.presentation.features.ai_agent.SelectionItemRow
import com.matvappstudio.brrrum.presentation.features.ai_agent.helpers.AiAgentSummaryFormatter
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppDisabled
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppGreen
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppTealBrush
import com.matvappstudio.brrrum.presentation.theme.AppYellow
import com.matvappstudio.brrrum.presentation.theme.getAppTypography
import com.matvappstudio.brrrum.utils.ResourceMapper
import com.matvappstudio.brrrum.utils.ToastManager
import com.matvappstudio.brrrum.utils.ToastType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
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
    val typography = getAppTypography()
    val isHistoryMode by viewModel.isHistoryMode.collectAsState()
    val prefs: PrefsRepo = koinInject()
    var showPresaleChoiceDialog by remember { mutableStateOf(false) }
    var showAnalysisList by remember { mutableStateOf(false) }

    LaunchedEffect(currentStep?.id) {
        if (currentStep?.id != ChatStepId.LIST_ANALYSIS) {
            showAnalysisList = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 500.dp)
            .onGloballyPositioned { onContentHeightChanged(it.size.height) }
    ) {
        // 1. Scrollable content behind the header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            if (currentStep == null) {
                Spacer(modifier = Modifier.height(72.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    FlowingDotsLoading()
                }
                Spacer(modifier = Modifier.height(24.dp))
            } else if (currentStep?.id == ChatStepId.LIST_ANALYSIS && !isHistoryMode && !showAnalysisList) {
                Spacer(modifier = Modifier.height(72.dp))
                val noConnectionText = stringResource(Res.string.ai_agent_no_connection)

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Row 1: Ai Analysis & Ai Tests
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AnalysisCardItem(
                            title = stringResource(Res.string.ai_analysis),
                            icon = Res.drawable.ic_ai_agent,
                            color = AppOrange,
                            enabled = isConnected,
                            actionsEnabled = actionsEnabled,
                            modifier = Modifier.weight(1f).height(70.dp),
                            onClick = {
                                if (isConnected) {
                                    viewModel.showAnalysisList(isTest = false)
                                    showAnalysisList = true
                                } else {
                                    ToastManager.show(noConnectionText, ToastType.INFO)
                                }
                            }
                        )

                        AnalysisCardItem(
                            title = stringResource(Res.string.ai_tests),
                            icon = Res.drawable.ic_ai_agent,
                            color = AppGreen,
                            enabled = isConnected,
                            actionsEnabled = actionsEnabled,
                            modifier = Modifier.weight(1f).height(70.dp),
                            onClick = {
                                if (isConnected) {
                                    viewModel.showAnalysisList(isTest = true)
                                    showAnalysisList = true
                                } else {
                                    ToastManager.show(noConnectionText, ToastType.INFO)
                                }
                            }
                        )
                    }

                    // Row 2: Pre-Sale Analysis & History Analysis
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AnalysisCardItem(
                            title = stringResource(Res.string.pre_sale_analysis),
                            icon = Res.drawable.ic_shopping_with_car,
                            color = AppYellow,
                            enabled = true,
                            actionsEnabled = actionsEnabled,
                            modifier = Modifier.weight(1f).height(70.dp),
                            onClick = {
                                viewModel.startPreSaleAnalysis()
                            }
                        )

                        val hasHistory by viewModel.hasHistory.collectAsState()
                        val noHistoryText = stringResource(Res.string.history_no_data)

                        AnalysisCardItem(
                            title = stringResource(Res.string.btn_analyze_history_data),
                            icon = Res.drawable.ic_history,
                            color = AppTeal,
                            enabled = hasHistory,
                            actionsEnabled = actionsEnabled,
                            modifier = Modifier.weight(1f).height(70.dp),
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
                            }
                        )
                    }
                }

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

                Spacer(modifier = Modifier.height(24.dp))
            } else if (currentStep != null) {
                OptionsContent(currentStep, viewModel, actionsEnabled, topPadding = 72.dp)
            }
        }

        // 2. Floating Header on top with gradient fade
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
                .background(
                    brush = Brush.verticalGradient(
                        listOf(
                            AppDisabled,
                            AppDisabled,
                            AppDisabled.copy(alpha = 0.92f),
                            Color.Transparent
                        )
                    )
                )
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onHeaderClick() }
                .padding(top = 12.dp, bottom = 16.dp)
                .zIndex(10f),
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
                    currentStep == null -> stringResource(Res.string.waiting_status)
                    currentStep.id == LIST_ANALYSIS -> {
                        if (showAnalysisList) stringResource(Res.string.ai_agent_select_action)
                        else stringResource(Res.string.ai_agent_whats_next)
                    }

                    currentStep.messageRes != null -> stringResource(currentStep.messageRes)
                    currentStep.message.isNotBlank() -> currentStep.message
                    else -> when (currentStep.id) {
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
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                val isStartingSelectionScreen =
                    currentStep?.id == ChatStepId.LIST_ANALYSIS && !isHistoryMode && !showAnalysisList

                if (!isConnected && isStartingSelectionScreen) {
                    Box(
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .border(1.dp, AppRed, RoundedCornerShape(6.dp))
                            .clickable(enabled = actionsEnabled) { onConnectClick() }
                            .padding(horizontal = 14.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(Res.string.btn_connect),
                            style = typography.caption.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            ),
                            color = AppRed,
                            maxLines = 1
                        )
                    }
                } else if (!isStartingSelectionScreen) {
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
                                if (showAnalysisList) {
                                    showAnalysisList = false
                                } else {
                                    viewModel.startOver()
                                }
                            }
                            .padding(4.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                }
            }
        }
    }
}

@Composable
fun AnalysisCardItem(
    title: String,
    icon: DrawableResource,
    color: Color,
    enabled: Boolean,
    actionsEnabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val monetizationRepository: MonetizationRepository = koinInject()
    val profile by monetizationRepository.userProfile.collectAsState()
    val preSaleTitle = stringResource(Res.string.pre_sale_analysis)
    val isPreSale = title == preSaleTitle
    val canAfford = if (isPreSale) profile.tokenBalance >= 60 else true
    val isItemEnabled = enabled
    val badgeColor = if (canAfford) AppTeal else AppRed

    var showNotEnoughTokensDialog by remember { mutableStateOf(false) }

    val alpha = if (isItemEnabled) 1f else 0.35f

    Box(
        modifier = modifier
            .graphicsLayer { this.alpha = alpha }
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.3f))
            .border(1.dp, if (isPreSale) badgeColor.copy(alpha = 0.7f) else color, RoundedCornerShape(12.dp))
            .clickable(enabled = actionsEnabled && isItemEnabled) {
                if (canAfford) {
                    onClick()
                } else {
                    showNotEnoughTokensDialog = true
                }
            }
            .padding(start = 12.dp, end = 1.dp, top = 2.dp, bottom = 2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = title,
                style = getAppTypography().caption.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                ),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }

        if (isPreSale) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
                modifier = Modifier
                    .padding(end = 4.dp)
                    .align(Alignment.TopEnd)
                    .clip(RoundedCornerShape(6.dp))
                    .background(badgeColor.copy(alpha = 0.2f))
                    .border(1.dp, badgeColor.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Image(
                    painter = painterResource(Res.drawable.token),
                    contentDescription = "Token",
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "60-100", // TODO: replace with real cost
                    style = getAppTypography().caption.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    color = badgeColor
                )
            }
        }
    }

    NotEnoughTokensDialog(
        show = showNotEnoughTokensDialog,
        onDismiss = { showNotEnoughTokensDialog = false }
    )
}

@Composable
fun AnalysisWorkflowCard(
    option: ChatOption,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val typography = getAppTypography()
    val workflow = AnalysisWorkflow.fromId(option.id.removePrefix("analysis_"))
    val allSensorsText = stringResource(Res.string.all_sensors)
    val dtcErrorsText = stringResource(Res.string.dtc_errors)
    val anySensorsText = stringResource(Res.string.any_sensors)
    val pidsRepo: PidsRepository = koinInject()
    val monetizationRepository: MonetizationRepository = koinInject()
    val profile by monetizationRepository.userProfile.collectAsState()

    val titleText = option.textRes?.let { stringResource(it) } ?: option.text
    val tokenCost = workflow?.tokenCost ?: 25
    val minCost = if (workflow == AnalysisWorkflow.PRE_SALE) 60 else tokenCost
    val canAfford = profile.tokenBalance >= minCost
    val isCardEnabled = enabled && canAfford
    val badgeColor = if (canAfford) AppTeal else AppRed

    val pidsTextState = produceState(initialValue = "", key1 = workflow) {
        if (workflow != null) {
            value = when (workflow) {
                AnalysisWorkflow.FULL -> allSensorsText
                AnalysisWorkflow.DTC -> dtcErrorsText
                AnalysisWorkflow.INPUT_DATA -> anySensorsText
                else -> {
                    if (workflow.requiredPids.isNotEmpty()) {
                        AiAgentSummaryFormatter.formatPidNames(workflow.requiredPids, pidsRepo)
                    } else ""
                }
            }
        }
    }

    val alpha = if (isCardEnabled) 1f else 0.4f
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(85.dp)
            .clip(shape)
            .graphicsLayer { this.alpha = alpha }
            .background(AppCardBg.copy(alpha = 0.8f))
            .border(2.dp, badgeColor.copy(alpha = 0.5f), shape)
            .pointerInput(isCardEnabled) {
                if (isCardEnabled) {
                    detectTapGestures(onTap = { onClick() })
                }
            }
            .padding(10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = titleText,
                    style = typography.body2.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(6.dp))

                // Token Cost Badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeColor.copy(alpha = 0.15f))
                        .border(1.dp, badgeColor.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Image(
                        painter = painterResource(Res.drawable.token),
                        contentDescription = "Token",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (workflow == AnalysisWorkflow.PRE_SALE) "60-100" else "$tokenCost",
                        style = typography.caption.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = badgeColor
                    )
                }
            }

            val pidsText = pidsTextState.value
            if (pidsText.isNotBlank()) {
                Text(
                    text = pidsText,
                    style = typography.caption.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = Color.White.copy(alpha = 0.5f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ColumnScope.OptionsContent(
    step: ChatStep,
    viewModel: AiAgentViewModel,
    actionsEnabled: Boolean,
    topPadding: Dp = 0.dp
) {
    if (step.id == ChatStepId.START_ENGINE ||
        step.id == ChatStepId.WAIT_FOR_TEMP ||
        step.id == ChatStepId.PREPARE_TO_DRIVE ||
        step.id == ChatStepId.VIN_SCAN_PROMPT ||
        step.id == ChatStepId.DTC_FETCHING ||
        step.id == ChatStepId.ASK_ADD_DTC ||
        step.id == ChatStepId.ASK_ADD_FREEZE_FRAME ||
        step.id == ChatStepId.CONFIRM_ANALYSIS ||
        (step.options.isEmpty() && step.selectionItems.isEmpty())
    ) {
        Spacer(modifier = Modifier.height(topPadding))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
            contentAlignment = Alignment.Center
        ) {
            FlowingDotsLoading()
        }
        Spacer(modifier = Modifier.height(24.dp))
        return
    }

    val onOptionClick =
        remember(viewModel) { { option: ChatOption -> viewModel.onOptionSelected(option) } }
    val onSelectionConfirmed =
        remember(viewModel) { { selected: List<String> -> viewModel.onSelectionConfirmed(selected) } }

    when (step.uiType) {
        ChatUiType.Buttons -> {
            val buttonsListState = rememberLazyListState()
            val isListAnalysis = step.id == ChatStepId.LIST_ANALYSIS

            if (isListAnalysis) {
                val rows = remember(step.options) { step.options.chunked(2) }
                LazyColumn(
                    state = buttonsListState,
                    contentPadding = PaddingValues(top = topPadding, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                ) {
                    items(rows) { rowOptions ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (option in rowOptions) {
                                val onClick =
                                    remember(option, onOptionClick) { { onOptionClick(option) } }
                                Box(modifier = Modifier.weight(1f)) {
                                    AnalysisWorkflowCard(
                                        option = option,
                                        enabled = option.isSupported && actionsEnabled,
                                        onClick = onClick
                                    )
                                }
                            }
                            if (rowOptions.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            } else {
                LazyColumn(
                    state = buttonsListState,
                    contentPadding = PaddingValues(top = topPadding, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                ) {
                    items(step.options) { option ->
                        val text = when {
                            option.textRes != null -> stringResource(option.textRes)
                            option.text.isNotBlank() -> option.text
                            else -> ResourceMapper.fromKey(option.id)?.let { stringResource(it) }
                                ?: ""
                        }
                        val onClick = remember(option, onOptionClick) { { onOptionClick(option) } }
                        ChatOptionButton(
                            text = text,
                            enabled = option.isSupported && actionsEnabled,
                            style = option.style,
                            car = option.car,
                            onClick = onClick
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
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

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
            ) {
                val multiSelectListState = rememberLazyListState()
                LazyColumn(
                    state = multiSelectListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(top = topPadding, bottom = 96.dp)
                ) {
                    item(key = "search_bar") {
                        Spacer(modifier = Modifier.height(8.dp))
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
                            modifier = Modifier.height(50.dp).fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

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

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                listOf<Color>(
                                    Color.Transparent,
                                    AppDisabled.copy(alpha = 0.95f),
                                    AppDisabled
                                )
                            )
                        )
                        .padding(horizontal = 0.dp, vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AppTealButton(
                            text = stringResource(Res.string.btn_confirm),
                            enabled = selectedIds.isNotEmpty() && actionsEnabled,
                            onClick = { onSelectionConfirmed(selectedIds.toList()) },
                            modifier = Modifier.fillMaxWidth().height(44.dp)
                        )
                        if (selectedIds.isEmpty()) {
                            Text(
                                text = stringResource(Res.string.nothing_selected),
                                style = getAppTypography().caption,
                                color = AppGray,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
