package com.matvappstudio.brrrum.presentation.features.ai_agent

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.BottomSheetScaffold
import androidx.compose.material.BottomSheetScaffoldState
import androidx.compose.material.BottomSheetValue
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.FloatingActionButtonDefaults
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.rememberBottomSheetScaffoldState
import androidx.compose.material.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.action_no_phone_in_hand
import brrrum.composeapp.generated.resources.ai_agent_analysis_in_progress_msg
import brrrum.composeapp.generated.resources.ai_agent_analysis_interrupted
import brrrum.composeapp.generated.resources.ai_agent_analysis_stopped
import brrrum.composeapp.generated.resources.ai_agent_ask_add_dtc
import brrrum.composeapp.generated.resources.ai_agent_fetching_dtcs
import brrrum.composeapp.generated.resources.ai_agent_no_connection
import brrrum.composeapp.generated.resources.ai_agent_select_action
import brrrum.composeapp.generated.resources.ai_agent_select_dtcs
import brrrum.composeapp.generated.resources.ai_agent_select_duration
import brrrum.composeapp.generated.resources.ai_agent_select_pids
import brrrum.composeapp.generated.resources.analysis_completed_template
import brrrum.composeapp.generated.resources.analysis_dtc_completed_no_errors_with_car
import brrrum.composeapp.generated.resources.analysis_dtc_completed_with_errors_with_car
import brrrum.composeapp.generated.resources.analysis_duration_template
import brrrum.composeapp.generated.resources.analysis_for_params
import brrrum.composeapp.generated.resources.analysis_success_completed_template_with_car
import brrrum.composeapp.generated.resources.btn_analyze_history_data
import brrrum.composeapp.generated.resources.btn_confirm
import brrrum.composeapp.generated.resources.btn_connect
import brrrum.composeapp.generated.resources.btn_continue_analysis
import brrrum.composeapp.generated.resources.btn_no
import brrrum.composeapp.generated.resources.btn_start_over
import brrrum.composeapp.generated.resources.btn_try_again
import brrrum.composeapp.generated.resources.btn_view_analysis
import brrrum.composeapp.generated.resources.btn_yes
import brrrum.composeapp.generated.resources.car_day_lights
import brrrum.composeapp.generated.resources.car_label_default
import brrrum.composeapp.generated.resources.car_seat_belt
import brrrum.composeapp.generated.resources.duration_min_format
import brrrum.composeapp.generated.resources.duration_sec_format
import brrrum.composeapp.generated.resources.history_no_data
import brrrum.composeapp.generated.resources.ic_coolant_temp
import brrrum.composeapp.generated.resources.ic_dd_search
import brrrum.composeapp.generated.resources.ic_engine_base
import brrrum.composeapp.generated.resources.ic_scroll_to_bottom
import brrrum.composeapp.generated.resources.label_analysis
import brrrum.composeapp.generated.resources.label_analysis_summary
import brrrum.composeapp.generated.resources.no_data_available
import brrrum.composeapp.generated.resources.nothing_selected
import brrrum.composeapp.generated.resources.pre_sale_analysis
import brrrum.composeapp.generated.resources.presale_btn_lets_go
import brrrum.composeapp.generated.resources.presale_car_passport_title
import brrrum.composeapp.generated.resources.presale_coolant_icon_desc
import brrrum.composeapp.generated.resources.presale_current_temp_format
import brrrum.composeapp.generated.resources.presale_day_lights_subtitle
import brrrum.composeapp.generated.resources.presale_day_lights_title
import brrrum.composeapp.generated.resources.presale_engine_started
import brrrum.composeapp.generated.resources.presale_engine_warmed_up
import brrrum.composeapp.generated.resources.presale_engine_warming_up_format
import brrrum.composeapp.generated.resources.presale_new_analysis
import brrrum.composeapp.generated.resources.presale_no_phone_subtitle
import brrrum.composeapp.generated.resources.presale_no_phone_title
import brrrum.composeapp.generated.resources.presale_prepare_title
import brrrum.composeapp.generated.resources.presale_saved_diagnosis_subtitle
import brrrum.composeapp.generated.resources.presale_saved_diagnosis_title
import brrrum.composeapp.generated.resources.presale_seat_belt_subtitle
import brrrum.composeapp.generated.resources.presale_seat_belt_title
import brrrum.composeapp.generated.resources.presale_turn_on_engine
import brrrum.composeapp.generated.resources.presale_waiting_for_engine_start
import brrrum.composeapp.generated.resources.search_hint
import brrrum.composeapp.generated.resources.selected_prefix
import brrrum.composeapp.generated.resources.steering_wheel_ignition_key
import brrrum.composeapp.generated.resources.title_ai_agent
import brrrum.composeapp.generated.resources.waiting_status
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.model.ChatMessage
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
import com.matvappstudio.brrrum.domain.model.MessageSender
import com.matvappstudio.brrrum.domain.model.MessageStatus
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.components.AppButton
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.AppTextField
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.cards.StandaloneLocalAnalysisCard
import com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.model.isLocalAnalysis
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.AnalysisResultData
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.VinReportData
import com.matvappstudio.brrrum.presentation.features.presale.vin.VinCodeScreen
import com.matvappstudio.brrrum.presentation.features.presale.vin.VinCodeViewModel
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppGrayDark
import com.matvappstudio.brrrum.presentation.theme.AppGreen
import com.matvappstudio.brrrum.presentation.theme.AppGreenBrush
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppOrangeBrush
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppRedBrush
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppTealBrush
import com.matvappstudio.brrrum.presentation.theme.AppYellow
import com.matvappstudio.brrrum.presentation.theme.AppYellowBrush
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import com.matvappstudio.brrrum.utils.KmpBackHandler
import com.matvappstudio.brrrum.utils.ResourceMapper
import com.matvappstudio.brrrum.utils.ToastManager
import com.matvappstudio.brrrum.utils.ToastType
import com.matvappstudio.brrrum.utils.formatTimestamp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.math.abs

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun AiAgentScreen(
    viewModel: AiAgentViewModel,
    initialWorkflow: String? = null,
    initialSelectedIds: List<String>? = null,
    initialAutoStart: Boolean = false,
    initialGoToSummary: Boolean = false,
    initialSessionId: Long? = null,
    scrollMessageId: Long? = null,
    onBack: () -> Unit,
    onConnectClick: () -> Unit,
    onViewAnalysis: (Long) -> Unit,
    onPreSalePhoto: () -> Unit = {}
) {
    val messages by viewModel.chatMessages.collectAsState()

    var showVinScanScreen by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.openVinScanEvent.collect {
            showVinScanScreen = true
        }
    }

    if (showVinScanScreen) {
        VinCodeScreen(
            viewModel = koinViewModel<VinCodeViewModel>(
                parameters = {
                    parametersOf({ data: VinReportData, _: AnalysisResultData ->
                        viewModel.onVinScanned(data)
                    })
                }
            ),
            onContinue = { showVinScanScreen = false }
        )
        return
    }

    LaunchedEffect(Unit) {
        if (initialAutoStart || initialGoToSummary || initialSessionId != null) {
            viewModel.handleArguments(
                initialWorkflow,
                initialSelectedIds,
                initialAutoStart,
                initialGoToSummary,
                initialSessionId
            )
        }
    }
    val currentStep by viewModel.currentStep.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()
    val isBackVisible by viewModel.isBackVisible.collectAsState()

    val scope = rememberCoroutineScope()
    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberBottomSheetState(BottomSheetValue.Collapsed)
    )

    var scaffoldHeightPx by remember { mutableStateOf(0f) }
    var sheetTopPx by remember { mutableStateOf(0f) }
    var sheetContentHeightPx by remember { mutableStateOf(0) }

    val visibleSheetHeightPx by remember {
        derivedStateOf {
            if (scaffoldHeightPx > 0 && sheetTopPx > 0) {
                // Round to avoid sub-pixel jitter that triggers re-layouts
                ((scaffoldHeightPx - sheetTopPx).coerceAtLeast(0f) + 0.5f).toInt().toFloat()
            } else 0f
        }
    }

    val density = LocalDensity.current
    val sheetPeekHeight by remember {
        derivedStateOf {
            if (sheetContentHeightPx > 0) {
                with(density) { sheetContentHeightPx.toDp() }.coerceAtMost(250.dp)
            } else {
                80.dp
            }
        }
    }
    val visibleSheetHeightDp by remember {
        derivedStateOf {
            with(density) { visibleSheetHeightPx.toDp() }
        }
    }

    // Control bottom sheet expanded/collapsed state based on current step
    LaunchedEffect(currentStep) {
        val step = currentStep
        if (step == null ||
            step.id == ChatStepId.CONFIRM_ANALYSIS ||
            step.id == ChatStepId.START_ENGINE ||
            step.id == ChatStepId.WAIT_FOR_TEMP ||
            step.id == ChatStepId.PREPARE_TO_DRIVE ||
            step.id == ChatStepId.VIN_SCAN_PROMPT ||
            step.id == ChatStepId.DTC_FETCHING ||
            step.id == ChatStepId.ASK_ADD_DTC ||
            step.id == ChatStepId.ASK_ADD_FREEZE_FRAME ||
            step.id == ChatStepId.LIST_ANALYSIS
        ) {
            try {
                scaffoldState.bottomSheetState.collapse()
            } catch (_: Exception) {
            }
        } else {
            val isBigStep = step.uiType != ChatUiType.Buttons ||
                    step.options.size > 3 ||
                    step.id == ChatStepId.CAR_SELECTION ||
                    step.id == ChatStepId.SESSION_SELECTION ||
                    step.id == ChatStepId.INPUT_DATA_SELECTION ||
                    step.id == ChatStepId.DTC_SELECTION
            try {
                if (isBigStep) {
                    if (scaffoldState.bottomSheetState.isCollapsed) {
                        scaffoldState.bottomSheetState.expand()
                    }
                } else {
                    scaffoldState.bottomSheetState.collapse()
                }
            } catch (_: Exception) {
            }
        }
    }

    KmpBackHandler {
        if (scaffoldState.bottomSheetState.isExpanded) {
            scope.launch { scaffoldState.bottomSheetState.collapse() }
        } else if (isBackVisible) {
            viewModel.goBack()
        } else {
            onBack()
        }
    }

    BaseScreen(
        title = stringResource(Res.string.title_ai_agent),
        onBackClick = onBack,
        useTopPadding = false
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { scaffoldHeightPx = it.size.height.toFloat() }
        ) {
            BottomSheetScaffold(
                scaffoldState = scaffoldState,
                sheetContent = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned {
                                val top = it.positionInRoot().y
                                // Only update if changed by more than 0.5 pixel to reduce jitter
                                if (abs(sheetTopPx - top) > 0.5f) {
                                    sheetTopPx = top
                                }
                            }
                    ) {
                        AiAgentOptionsSheet(
                            currentStep = currentStep,
                            isConnected = isConnected,
                            isBackVisible = isBackVisible,
                            viewModel = viewModel,
                            actionsEnabled = !isLoading && !isSubmitting,
                            scaffoldState = scaffoldState,
                            scope = scope,
                            onConnectClick = onConnectClick,
                            onPreSalePhoto = onPreSalePhoto,
                            onContentHeightChanged = { sheetContentHeightPx = it }
                        )
                    }
                },
                sheetPeekHeight = sheetPeekHeight,
                sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                sheetBackgroundColor = AppGrayDark,
                backgroundColor = Color.Transparent,
                modifier = Modifier.fillMaxSize()
            ) { _ ->
                Box(modifier = Modifier.fillMaxSize()) {
                    val listState = rememberLazyListState()

                    // Auto-scroll to bottom (index 0) when messages change
                    LaunchedEffect(messages.size) {
                        if (messages.isNotEmpty()) {
                            listState.animateScrollToItem(0)
                        }
                    }

                    LaunchedEffect(messages, scrollMessageId) {
                        val targetId = scrollMessageId ?: return@LaunchedEffect
                        val messageIndex = messages.indexOfFirst { it.id == targetId }
                        if (messageIndex >= 0) {
                            listState.animateScrollToItem(messageIndex + 1)
                        }
                    }

                    // Show scroll to bottom button
                    val showScrollToBottom by remember {
                        derivedStateOf { listState.firstVisibleItemIndex > 0 }
                    }

                    val optionClick = remember(viewModel) {
                        { option: ChatOption ->
                            viewModel.onOptionSelected(option)
                        }
                    }
                    val stopClick =
                        remember(viewModel) { { id: Long -> viewModel.stopAnalysis(id) } }
                    val viewClick = remember { { id: Long -> onViewAnalysis(id) } }

                    val isEngineRunning by viewModel.isEngineRunning.collectAsState()
                    val liveCoolantTemp by viewModel.liveCoolantTemp.collectAsState()

                    MessagesLazyColumn(
                        messages = messages,
                        listState = listState,
                        bottomPadding = visibleSheetHeightDp,
                        isEngineRunning = isEngineRunning,
                        liveCoolantTemp = liveCoolantTemp,
                        onOptionClick = optionClick,
                        onStopClick = stopClick,
                        onViewAnalysisClick = viewClick,
                        onRetryClick = { id -> viewModel.retryAnalysis(id) }
                    )

                    // Scroll to bottom button
                    AnimatedVisibility(
                        visible = showScrollToBottom,
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut(),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = visibleSheetHeightDp + 8.dp, end = 16.dp)
                    ) {
                        FloatingActionButton(
                            onClick = { scope.launch { listState.animateScrollToItem(0) } },
                            backgroundColor = AppGrayDark,
                            contentColor = Color.White,
                            modifier = Modifier.size(44.dp),
                            elevation = FloatingActionButtonDefaults.elevation(8.dp)
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_scroll_to_bottom),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = AppTeal
                        )
                    }
                }
            }
        }
    }
}

private fun isAnalysisSessionMessage(message: ChatMessage?): Boolean {
    if (message == null) return false
    if (message.sender == MessageSender.SYSTEM) return false
    if (message.optionId == "btn_start_over" || message.optionId == "btn_analyze_history") return false
    // Active or completed analysis card is ALWAYS part of the timeline!
    if (message.status == MessageStatus.ANALYZING || message.analysisType != null) return true
    // Agent greeting prompt "Select analysis" for LIST_ANALYSIS is not part of the timeline
    if (message.sender == MessageSender.AGENT && message.stepId == ChatStepId.LIST_ANALYSIS) return false
    return true
}

private fun isAnalysisStartMessage(message: ChatMessage?): Boolean {
    if (message == null) return false
    return message.sender == MessageSender.USER && message.stepId == ChatStepId.LIST_ANALYSIS
}

private fun isAnalysisEndMessage(message: ChatMessage?): Boolean {
    if (message == null) return false
    return message.analysisType != null && message.stepId == null
}

private fun shouldConnectMessages(msg1: ChatMessage?, msg2: ChatMessage?): Boolean {
    if (!isAnalysisSessionMessage(msg1) || !isAnalysisSessionMessage(msg2)) return false
    return true
}

private fun isMessageInCompletedSession(
    message: ChatMessage,
    messages: List<ChatMessage>
): Boolean {
    val messageIndex = messages.indexOfFirst { it.id == message.id }
    if (messageIndex < 0) return false

    var startIndex = messageIndex
    while (startIndex > 0) {
        val prev = messages[startIndex - 1]
        if (prev.optionId == "btn_start_over" || (prev.sender == MessageSender.USER && prev.stepId == ChatStepId.LIST_ANALYSIS)) {
            break
        }
        startIndex--
    }

    var endIndex = messageIndex
    while (endIndex < messages.size - 1) {
        val curr = messages[endIndex]
        if (curr.optionId == "btn_start_over" || (curr.sender == MessageSender.USER && curr.stepId == ChatStepId.LIST_ANALYSIS)) {
            break
        }
        endIndex++
    }

    for (i in startIndex..endIndex) {
        val msg = messages.getOrNull(i)
        if (msg != null && msg.status == MessageStatus.COMPLETED && msg.analysisType != null) {
            return true
        }
    }
    return false
}

@Composable
fun MessagesLazyColumn(
    messages: List<ChatMessage>,
    listState: LazyListState,
    bottomPadding: Dp,
    isEngineRunning: Boolean = false,
    liveCoolantTemp: Float = 0f,
    onOptionClick: (ChatOption) -> Unit,
    onStopClick: (Long) -> Unit,
    onViewAnalysisClick: (Long) -> Unit,
    onRetryClick: (Long) -> Unit
) {
    val toolbarHeight = FullToolbarHeight

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        reverseLayout = true,
        contentPadding = PaddingValues(start = 8.dp, end = 16.dp, top = 16.dp, bottom = 16.dp)
    ) {
        item(key = "sheet_spacer") {
            Spacer(modifier = Modifier.height(bottomPadding))
        }

        itemsIndexed(
            items = messages,
            key = { _, item -> item.id }
        ) { index, message ->
            val isNewestMessage = (index == 0)
            val msgAbove = if (index < messages.size - 1) messages.getOrNull(index + 1) else null
            val msgBelow = if (index > 0) messages.getOrNull(index - 1) else null

            Box(
                modifier = Modifier.animateItem(
                    fadeInSpec = tween(400),
                    placementSpec = spring(
                        stiffness = Spring.StiffnessMediumLow,
                        visibilityThreshold = IntOffset.VisibilityThreshold
                    ),
                    fadeOutSpec = tween(300)
                )
            ) {
                ChatMessageItem(
                    message = message,
                    isNewestMessage = isNewestMessage,
                    msgAbove = msgAbove,
                    msgBelow = msgBelow,
                    messages = messages,
                    isEngineRunning = isEngineRunning,
                    liveCoolantTemp = liveCoolantTemp,
                    onOptionClick = onOptionClick,
                    onStopClick = onStopClick,
                    onViewAnalysisClick = onViewAnalysisClick,
                    onRetryClick = onRetryClick
                )
            }
        }

        item(key = "toolbar_spacer") {
            Spacer(modifier = Modifier.height(toolbarHeight))
        }
    }
}

@Composable
fun getQuestionTitleForStep(stepId: ChatStepId?): String? {
    return when (stepId) {
        ChatStepId.LIST_ANALYSIS -> "Select analysis"
        ChatStepId.CAR_SELECTION -> "Select car for analysis"
        ChatStepId.SESSION_SELECTION -> "Select session to analyze"
        ChatStepId.ANALYSIS_DURATION -> "Select analysis duration"
        ChatStepId.DTC_SELECTION -> "Select errors for detailed analysis"
        ChatStepId.INPUT_DATA_SELECTION -> "Select PIDs for analysis"
        ChatStepId.ASK_ADD_DTC -> "Would you like to add DTC?"
        ChatStepId.ASK_ADD_FREEZE_FRAME -> "Some selected faults have freeze frame data. Would you like to include it"
        ChatStepId.VIN_SCAN_PROMPT -> "Потрібно відсканувати VIN"
        ChatStepId.WAIT_FOR_TEMP -> "Прогрів двигуна"
        ChatStepId.PREPARE_TO_DRIVE -> "Підготовка до поїздки"
        else -> null
    }
}

@Composable
private fun getOptionText(message: ChatMessage): String {
    if (message.optionId != null) {
        val res = ResourceMapper.fromKey(message.optionId)
        if (res != null) return stringResource(res)
    }
    if (message.resId != null) return stringResource(message.resId)
    return message.text.ifBlank { "Selected" }
}

enum class AiRating {
    PERFECT,
    GOOD,
    WARNING,
    CRITICAL;

    fun getColor(): Color = when (this) {
        PERFECT -> AppGreen
        GOOD -> AppGreen
        WARNING -> AppOrange
        CRITICAL -> AppRed
    }

    fun getBrush(): Brush = when (this) {
        PERFECT -> AppGreenBrush
        GOOD -> AppGreenBrush
        WARNING -> AppOrangeBrush
        CRITICAL -> AppRedBrush
    }
}

fun getMessageRating(message: ChatMessage): AiRating {
    if (message.status == MessageStatus.FAILED) return AiRating.CRITICAL
    if (message.status == MessageStatus.ANALYZING) return AiRating.WARNING

    val text = message.text.uppercase()
    if (text.contains("[RATING: CRITICAL]") || text.contains("RATING: CRITICAL") || text.contains("CRITICAL") || text.contains(
            "КРИТИЧНО"
        ) || text.contains("КРИТИЧНИЙ") || text.contains("ПОМИЛКА") || text.contains("ПОМИЛКИ") || text.contains(
            "НЕСПРАВНІСТЬ"
        )
    ) {
        return AiRating.CRITICAL
    }
    if (text.contains("[RATING: WARNING]") || text.contains("RATING: WARNING") || text.contains("WARNING") || text.contains(
            "ПОПЕРЕДЖЕННЯ"
        ) || text.contains("ПОМІРНЕ") || text.contains("УВАГА") || text.contains("НЕВЕЛИКЕ")
    ) {
        return AiRating.WARNING
    }
    if (text.contains("[RATING: PERFECT]") || text.contains("RATING: PERFECT") || text.contains("PERFECT") || text.contains(
            "ІДЕАЛЬНО"
        ) || text.contains("ВІДМІННО")
    ) {
        return AiRating.PERFECT
    }
    if (text.contains("[RATING: GOOD]") || text.contains("RATING: GOOD") || text.contains("GOOD") || text.contains(
            "ДОБРЕ"
        ) || text.contains("В НОРМІ") || text.contains("СТАБІЛЬНО") || text.contains("УСПІШНО")
    ) {
        return AiRating.GOOD
    }

    return if (message.status == MessageStatus.COMPLETED) AiRating.GOOD else AiRating.PERFECT
}

fun getMessageNodeColor(message: ChatMessage, isSessionCompleted: Boolean): Color {
    val isOrangeNode =
        (message.status == MessageStatus.ANALYZING || (message.analysisType != null && message.sender == MessageSender.AGENT)) && message.stepId == null

    if (message.status == MessageStatus.ANALYZING) {
        return AppOrange
    }

    if (message.sender == MessageSender.AGENT && message.analysisType != null && (message.status == MessageStatus.COMPLETED || message.status == MessageStatus.FAILED)) {
        return getMessageRating(message).getColor()
    }

    if (isSessionCompleted) {
        if (isOrangeNode) return AppOrange
        return AppTeal
    }

    if (isOrangeNode) return AppOrange
    return AppTeal
}

@Composable
fun ChatMessageItem(
    message: ChatMessage,
    isNewestMessage: Boolean,
    msgAbove: ChatMessage? = null,
    msgBelow: ChatMessage? = null,
    messages: List<ChatMessage> = emptyList(),
    isEngineRunning: Boolean = false,
    liveCoolantTemp: Float = 0f,
    onOptionClick: (ChatOption) -> Unit,
    onStopClick: (Long) -> Unit,
    onViewAnalysisClick: (Long) -> Unit,
    onRetryClick: (Long) -> Unit
) {
    if (message.sender == MessageSender.SYSTEM) {
        SystemMessage(message)
        return
    }

    val isButtonsEnabled =
        isNewestMessage && message.status != MessageStatus.COMPLETED && message.status != MessageStatus.FAILED

    if (!isAnalysisSessionMessage(message)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            when {
                message.sender == MessageSender.USER -> UserMessage(message)
                message.sender == MessageSender.AGENT -> AgentMessage(
                    message = message,
                    enabled = isButtonsEnabled,
                    isEngineRunning = isEngineRunning,
                    liveCoolantTemp = liveCoolantTemp,
                    onOptionClick = onOptionClick,
                    onStopClick = onStopClick,
                    onViewAnalysisClick = onViewAnalysisClick,
                    onRetryClick = onRetryClick
                )

                else -> {}
            }
        }
        return
    }

    val isAnalyzing = message.status == MessageStatus.ANALYZING
    val isOrangeNode =
        (isAnalyzing || (message.analysisType != null && message.sender == MessageSender.AGENT)) && message.stepId == null

    val isSessionCompleted = remember(message.id, message.status, messages) {
        isMessageInCompletedSession(message, messages)
    }

    val isStartMessage = remember(message) { isAnalysisStartMessage(message) }
    val isEndMessage = remember(message) { isAnalysisEndMessage(message) }

    val hasLineAbove = remember(message, msgAbove, isStartMessage) {
        !isStartMessage && shouldConnectMessages(message, msgAbove)
    }
    val hasLineBelow = remember(message, msgBelow, isEndMessage) {
        !isEndMessage && shouldConnectMessages(message, msgBelow)
    }

    val colorCurrent = remember(message, isSessionCompleted) {
        getMessageNodeColor(message, isSessionCompleted)
    }
    val colorAbove = remember(msgAbove, isSessionCompleted) {
        msgAbove?.let { getMessageNodeColor(it, isSessionCompleted) } ?: colorCurrent
    }
    val colorBelow = remember(msgBelow, isSessionCompleted) {
        msgBelow?.let { getMessageNodeColor(it, isSessionCompleted) } ?: colorCurrent
    }

    val nodeFillColor = when {
        message.status == MessageStatus.COMPLETED && message.analysisType != null -> colorCurrent
        isSessionCompleted && isOrangeNode -> AppOrange
        isSessionCompleted -> AppTeal
        else -> Color.Transparent
    }

    val nodeBorderColor = colorCurrent

    val animatedFillColor by animateColorAsState(
        targetValue = nodeFillColor,
        animationSpec = tween(400)
    )
    val animatedBorderColor by animateColorAsState(
        targetValue = nodeBorderColor,
        animationSpec = tween(400)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.Top
    ) {
        // Gapless Timeline Column on the left (spans 100% height)
        Box(
            modifier = Modifier
                .width(28.dp)
                .fillMaxHeight()
                .clipToBounds(),
            contentAlignment = Alignment.TopCenter
        ) {
            val brushAbove = remember(colorCurrent, colorAbove) {
                if (colorAbove == colorCurrent) SolidColor(colorAbove)
                else Brush.verticalGradient(listOf(colorAbove, colorCurrent))
            }

            val brushBelow = remember(colorCurrent, colorBelow) {
                if (colorCurrent == colorBelow) SolidColor(colorCurrent)
                else Brush.verticalGradient(listOf(colorCurrent, colorBelow))
            }

            val lineAlphaAbove by animateFloatAsState(
                targetValue = if (hasLineAbove) 1f else 0f,
                animationSpec = tween(350)
            )
            val lineAlphaBelow by animateFloatAsState(
                targetValue = if (hasLineBelow) 1f else 0f,
                animationSpec = tween(350)
            )

            var nodeScale by remember { mutableStateOf(0f) }
            LaunchedEffect(Unit) {
                nodeScale = 1f
            }
            val animatedNodeScale by animateFloatAsState(
                targetValue = nodeScale,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )

            if (lineAlphaAbove > 0f) {
//                Box(
//                    modifier = Modifier
//                        .height(4.dp)
//                        .width(2.dp)
//                        .graphicsLayer { alpha = lineAlphaAbove }
//                        .background(brushAbove)
//                )
            }

            if (lineAlphaBelow > 0f) {
                Box(
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .width(2.dp)
                        .fillMaxHeight()
                        .graphicsLayer { alpha = lineAlphaBelow }
                        .background(brushBelow)
                )
            }

            Box(
                modifier = Modifier
                    .padding(top = 0.dp)
                    .graphicsLayer {
                        scaleX = animatedNodeScale
                        scaleY = animatedNodeScale
                        alpha = animatedNodeScale
                    }
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(animatedFillColor)
                    .border(
                        BorderStroke(2.dp, animatedBorderColor),
                        CircleShape
                    )
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Message Card on the right (with padding bottom = 12.dp)
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 12.dp)
        ) {
            when (message.stepId) {
                ChatStepId.CONFIRM_ANALYSIS -> {
                    ConfirmAnalysisCard(
                        summary = message.text
                    )
                }

                ChatStepId.START_ENGINE -> {
                    StartEngineCard(
                        isEngineRunning = isEngineRunning,
                        isCompleted = isSessionCompleted
                    )
                }

                ChatStepId.WAIT_FOR_TEMP -> {
                    WaitForTempCard(
                        currentTemp = liveCoolantTemp,
                        isCompleted = isSessionCompleted
                    )
                }

                ChatStepId.PREPARE_TO_DRIVE -> {
                    PrepareToDriveCard(
                        enabled = isButtonsEnabled && !isSessionCompleted,
                        isCompleted = isSessionCompleted,
                        onContinue = { onOptionClick(ChatOption("btn_lets_go")) }
                    )
                }

                ChatStepId.VIN_SCAN_PROMPT -> {
                    VinScanPromptCard(
                        enabled = isButtonsEnabled,
                        onScanClick = { onOptionClick(ChatOption("btn_scan_vin")) }
                    )
                }

                ChatStepId.LIST_ANALYSIS,
                ChatStepId.CAR_SELECTION,
                ChatStepId.SESSION_SELECTION,
                ChatStepId.ANALYSIS_DURATION,
                ChatStepId.DTC_FETCHING,
                ChatStepId.INPUT_DATA_SELECTION,
                ChatStepId.DTC_SELECTION,
                ChatStepId.INTERRUPTED_ANALYSIS,
                ChatStepId.ASK_ADD_DTC,
                ChatStepId.ASK_ADD_FREEZE_FRAME,
                null -> {
                    if (message.sender == MessageSender.USER) {
                        UserMessage(message)
                    } else if (message.sender == MessageSender.AGENT) {
                        AgentMessage(
                            message = message,
                            enabled = isButtonsEnabled,
                            isEngineRunning = isEngineRunning,
                            liveCoolantTemp = liveCoolantTemp,
                            onOptionClick = onOptionClick,
                            onStopClick = onStopClick,
                            onViewAnalysisClick = onViewAnalysisClick,
                            onRetryClick = onRetryClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StartEngineCard(
    isEngineRunning: Boolean = false,
    isCompleted: Boolean = false
) {
    val running = isEngineRunning || isCompleted
    val infiniteTransition = rememberInfiniteTransition()
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF222B29))
            .border(1.dp, Color(0xFF33403F), RoundedCornerShape(16.dp))
            .padding(vertical = 8.dp, horizontal = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(Res.drawable.steering_wheel_ignition_key),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(60.dp).alpha(0.35f)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.presale_turn_on_engine),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (running) stringResource(Res.string.presale_engine_started)
                    else stringResource(Res.string.presale_waiting_for_engine_start),
                    color = if (running) AppGreen else AppOrange,
                    fontSize = 13.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.alpha(if (running) 1f else alpha)
                )
            }
        }
    }
}


@Composable
fun WaitForTempCard(
    currentTemp: Float? = 75f,
    targetTemp: Float = 70f,
    isCompleted: Boolean = false
) {
    val tempVal = if (isCompleted) targetTemp else (currentTemp ?: 0f)
    val isWarmedUp = isCompleted || tempVal >= targetTemp
    val progressFraction = if (isCompleted) 1f else (tempVal / targetTemp).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF222B29))
            .border(1.dp, Color(0xFF33403F), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(Res.drawable.ic_coolant_temp),
                contentDescription = stringResource(Res.string.presale_coolant_icon_desc),
                modifier = Modifier.size(60.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                val currentTempStr =
                    if (isCompleted) "-" else (currentTemp?.toInt()?.toString() ?: "--")
                val targetTempStr = targetTemp.toInt().toString()

                Text(
                    text = stringResource(Res.string.presale_current_temp_format, currentTempStr),
                    color = if (isWarmedUp) AppGreen else Color.White,
                    fontSize = 16.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (isWarmedUp) stringResource(Res.string.presale_engine_warmed_up)
                    else stringResource(Res.string.presale_engine_warming_up_format, targetTempStr),
                    color = if (isWarmedUp) AppTeal else AppOrange,
                    fontSize = 13.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val tempGradientBrush = remember {
            Brush.horizontalGradient(
                colors = listOf(AppTeal, AppYellow, AppOrange, AppRed)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White.copy(alpha = 0.1f))
        ) {
            if (progressFraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction = progressFraction)
                        .clip(RoundedCornerShape(4.dp))
                        .background(tempGradientBrush)
                )
            }
        }
    }
}

@Composable
fun PrepareToDriveCard(
    enabled: Boolean = true,
    isCompleted: Boolean = false,
    onContinue: () -> Unit
) {
    var clicked by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF222B29))
            .border(1.dp, Color(0xFF33403F), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(Res.string.presale_prepare_title),
            color = Color.White,
            fontSize = 16.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Bold
        )

        PrepareToDriveRuleRow(
            icon = Res.drawable.car_seat_belt,
            title = stringResource(Res.string.presale_seat_belt_title),
            subtitle = stringResource(Res.string.presale_seat_belt_subtitle)
        )

        PrepareToDriveRuleRow(
            icon = Res.drawable.car_day_lights,
            title = stringResource(Res.string.presale_day_lights_title),
            subtitle = stringResource(Res.string.presale_day_lights_subtitle)
        )

        PrepareToDriveRuleRow(
            icon = Res.drawable.action_no_phone_in_hand,
            title = stringResource(Res.string.presale_no_phone_title),
            subtitle = stringResource(Res.string.presale_no_phone_subtitle)
        )

        if (!isCompleted) {
            Spacer(modifier = Modifier.height(4.dp))

            AppOrangeButton(
                text = stringResource(Res.string.presale_btn_lets_go),
                enabled = enabled && !clicked,
                onClick = {
                    if (!clicked) {
                        clicked = true
                        onContinue()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(40.dp)
            )
        }
    }
}

@Composable
private fun PrepareToDriveRuleRow(
    icon: DrawableResource,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1B2423), RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = title,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                color = AppGray,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun VinScanPromptCard(
    enabled: Boolean = true,
    onScanClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF222B29))
            .border(1.dp, Color(0xFF33403F), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Text(
            text = "Потрібно відсканувати VIN",
            color = Color.White,
            fontSize = 16.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Для проведення перевірки авто за паспортом (VIN) відскануйте VIN-код вашого автомобіля.",
            color = AppGray,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        AppTealButton(
            text = "Сканувати",
            enabled = enabled,
            onClick = onScanClick,
            modifier = Modifier.fillMaxWidth().height(40.dp)
        )
    }
}

@Composable
fun ConfirmAnalysisCard(
    summary: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF222B29))
            .border(1.dp, Color(0xFF33403F), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AnalysisSummaryContent(summary = summary)
    }
}

@Composable
fun AnalysisSummaryContent(summary: String) {
    val lines = summary.split("\n").filter { it.isNotBlank() }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Analysis summary",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 15.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(4.dp))

        lines.forEach { line ->
            val parts = line.split(":", limit = 2)
            if (parts.size == 2) {
                val key = parts[0].trim()
                val value = parts[1].trim()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = key,
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 13.sp,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Normal,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = value,
                        color = Color.White.copy(alpha = 1.0f),
                        fontSize = 13.sp,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else if (line.isNotBlank()) {
                Text(
                    text = line,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 13.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

@Composable
fun SystemMessage(message: ChatMessage) {
    val typography = MaterialTheme.typography
    val text = if (message.resId != null) {
        if (message.formatArgs != null) {
            stringResource(message.resId, *message.formatArgs.toTypedArray())
        } else {
            stringResource(message.resId)
        }
    } else {
        message.text
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = typography.caption.copy(fontSize = 11.sp),
            color = AppGray,
            modifier = Modifier
                .clip(RoundedCornerShape(19.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .padding(horizontal = 16.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun UserMessage(message: ChatMessage) {
    val timeText = remember(message.timestamp) { formatTimestamp(message.timestamp) }
    var isExpanded by remember { mutableStateOf(false) }
    val typography = MaterialTheme.typography
    val questionTitle =
        getQuestionTitleForStep(message.stepId) ?: message.title ?: "Option Selection"
    val answerText = getOptionText(message)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 32.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.End
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = 160.dp, max = 320.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, AppTeal.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
        ) {
            // Top banner: Question in regular/medium font (not super bold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppTeal.copy(alpha = 0.75f))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = questionTitle,
                    style = typography.caption.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = Color.White,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = timeText,
                    style = typography.caption.copy(fontSize = 10.sp),
                    color = Color.White.copy(alpha = 0.8f)
                )
            }

            // Dark body: User's selected answer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF152A28))
                    .clickable(enabled = message.selectedIds != null) { isExpanded = !isExpanded }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = answerText,
                    style = typography.body1.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
                    color = Color.White
                )
                if (message.text.isNotBlank() && message.text != answerText) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = message.text,
                        style = typography.caption.copy(fontSize = 12.sp),
                        color = AppGray,
                        maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun UserMessageText(message: ChatMessage, isExpanded: Boolean, modifier: Modifier = Modifier) {
    val typography = MaterialTheme.typography
    val messageStyle = remember(typography.body1) { typography.body1.copy(fontSize = 15.sp) }

    val text = when {
        message.selectedIds != null -> {
            val prefix = message.resId?.let { stringResource(it) }
                ?: stringResource(Res.string.selected_prefix)
            val selectedText = message.text.takeIf { it.isNotBlank() }
                ?: message.selectedIds.joinToString(", ")
            if (message.text.isNotBlank()) selectedText else "$prefix: $selectedText"
        }

        message.resId != null -> stringResource(message.resId)
        message.optionId != null -> {
            val res = ResourceMapper.fromKey(message.optionId)
            if (res != null) stringResource(res) else message.text
        }

        else -> message.text
    }

    Text(
        text = text,
        style = messageStyle,
        color = Color.White,
        maxLines = if (isExpanded || message.selectedIds == null) Int.MAX_VALUE else 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun TwoColumnRow(
    label: String,
    value: String,
    valueColor: Color = Color.White.copy(alpha = 1.0f)
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 13.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            color = valueColor,
            fontSize = 13.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun AgentMessage(
    message: ChatMessage,
    enabled: Boolean = true,
    isEngineRunning: Boolean = false,
    liveCoolantTemp: Float = 0f,
    onOptionClick: (ChatOption) -> Unit = {},
    onStopClick: (Long) -> Unit,
    onViewAnalysisClick: (Long) -> Unit,
    onRetryClick: (Long) -> Unit
) {
    if (message.analysisType != null && message.analysisType.isLocalAnalysis()) {
        StandaloneLocalAnalysisCard(
            workflow = message.analysisType,
            message = message,
            modifier = Modifier.fillMaxWidth().padding(end = 0.dp, bottom = 12.dp)
        )
        return
    }

    val typography = MaterialTheme.typography
    val isFaultAnalysis =
        remember(message.analysisType) { message.analysisType == AnalysisWorkflow.DTC }
    val displayTitle = if (message.analysisType != null) {
        stringResource(message.analysisType.titleRes)
    } else {
        message.title ?: if (message.status == MessageStatus.COMPLETED) "Results Ready" else ""
    }

    val timeText = remember(message.timestamp) { formatTimestamp(message.timestamp) }
    var isExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 32.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.Start
    ) {
        if (message.status == MessageStatus.ANALYZING) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, AppOrange.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppOrange.copy(alpha = 0.75f))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Analyzing...",
                        style = typography.body1.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = Color.White
                    )
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF222B29))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    AgentMessageText(
                        message = message,
                        isExpanded = isExpanded,
                        modifier = Modifier.fillMaxWidth()
                    )
                    AnalysisProgressView(
                        messageId = message.id,
                        progress = message.progress,
                        remainingTime = message.remainingTime,
                        duration = message.duration,
                        onStopClick = onStopClick
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = timeText,
                            style = typography.caption.copy(fontSize = 10.sp),
                            color = AppGray.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        } else if (message.status == MessageStatus.COMPLETED && message.analysisType != null) {
            val rating = getMessageRating(message)
            val ratingColor = rating.getColor()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, ratingColor.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            ) {
                // Header banner matching Analyzing style
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ratingColor.copy(alpha = 0.75f))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isFaultAnalysis) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_engine_base),
                                contentDescription = displayTitle,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp).padding(end = 6.dp)
                            )
                        }
                        if (displayTitle.isNotEmpty()) {
                            Text(
                                text = displayTitle,
                                style = typography.body1.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                ),
                                color = Color.White
                            )
                        }
                    }
                    Text(
                        text = timeText,
                        style = typography.caption.copy(fontSize = 10.sp),
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }

                // Body content: two-column data breakdown
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF222B29))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TwoColumnRow(label = "Статус / Оцінка", value = rating.name, valueColor = ratingColor)

                    val carNameStr = message.carName ?: stringResource(Res.string.car_label_default)
                    TwoColumnRow(label = "Автомобіль", value = carNameStr)

                    if (!message.selectedIds.isNullOrEmpty()) {
                        TwoColumnRow(
                            label = "Використані параметри (PIDs)",
                            value = message.selectedIds.joinToString(", ")
                        )
                    }

                    if (message.duration > 0 && message.analysisType != AnalysisWorkflow.DTC) {
                        val seconds = message.duration / 1000
                        val timeStr = if (seconds >= 60) {
                            stringResource(Res.string.duration_min_format, (seconds / 60).toInt())
                        } else {
                            stringResource(Res.string.duration_sec_format, seconds.toInt())
                        }
                        TwoColumnRow(label = "Тривалість", value = timeStr)
                    }

                    if (message.fullAnalysis != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        AppButton(
                            text = stringResource(Res.string.btn_view_analysis),
                            onClick = { onViewAnalysisClick(message.id) },
                            backgroundBrush = rating.getBrush(),
                            modifier = Modifier
                                .height(40.dp)
                                .fillMaxWidth()
                        )
                    }
                }
            }
        } else if (message.status == MessageStatus.FAILED) {
            val failColor = AppRed
            val errorText = when {
                message.resId != null -> stringResource(message.resId)
                message.text.isNotEmpty() -> message.text
                else -> "ШІ агент не зміг проаналізувати отримані дані"
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, failColor.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            ) {
                // Header banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(failColor.copy(alpha = 0.75f))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = displayTitle.ifEmpty { "Аналіз перервано" },
                        style = typography.body1.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = Color.White
                    )
                    Text(
                        text = timeText,
                        style = typography.caption.copy(fontSize = 10.sp),
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }

                // Body content: cancellation/error message ONLY, no pids/status breakdown!
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF222B29))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = errorText,
                        style = typography.body1.copy(fontSize = 14.sp),
                        color = Color.White.copy(alpha = 0.9f)
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    AppButton(
                        text = stringResource(Res.string.btn_try_again),
                        onClick = { onRetryClick(message.id) },
                        backgroundBrush = getMessageRating(message).getBrush(),
                        modifier = Modifier.height(40.dp).fillMaxWidth()
                    )
                }
            }
        } else {
            val strokeColor = Color(0xFF33403F)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF222B29))
                    .border(1.dp, strokeColor, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (displayTitle.isNotEmpty()) {
                            Text(
                                text = displayTitle,
                                style = typography.body1.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                ),
                                color = Color.White
                            )
                        }
                    }
                    Text(
                        text = timeText,
                        style = typography.caption.copy(fontSize = 10.sp),
                        color = AppGray.copy(alpha = 0.7f)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AgentMessageText(
                        message = message,
                        isExpanded = isExpanded,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (message.stepId == ChatStepId.ASK_ADD_DTC || message.stepId == ChatStepId.ASK_ADD_FREEZE_FRAME) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppTealButton(
                            text = stringResource(Res.string.btn_yes),
                            enabled = enabled,
                            onClick = { onOptionClick(ChatOption("btn_yes")) },
                            modifier = Modifier.weight(1f).height(38.dp)
                        )
                        AppOrangeButton(
                            text = stringResource(Res.string.btn_no),
                            enabled = enabled,
                            onClick = { onOptionClick(ChatOption("btn_no")) },
                            modifier = Modifier.weight(1f).height(38.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AgentMessageText(message: ChatMessage, isExpanded: Boolean, modifier: Modifier = Modifier) {
    val typography = MaterialTheme.typography
    val messageStyle = remember(typography.body1) { typography.body1.copy(fontSize = 15.sp) }

    val content = when {
        message.status == MessageStatus.ANALYZING -> {
            stringResource(Res.string.ai_agent_analysis_in_progress_msg)
        }

        message.status == MessageStatus.COMPLETED -> {
            val duration = message.duration
            val carName = message.carName
            val selectedIds = message.selectedIds

            val timeStr = if (duration > 0 && message.analysisType != AnalysisWorkflow.DTC) {
                val seconds = duration / 1000
                val time = if (seconds >= 60) {
                    stringResource(Res.string.duration_min_format, (seconds / 60).toInt())
                } else {
                    stringResource(Res.string.duration_sec_format, seconds.toInt())
                }
                stringResource(Res.string.analysis_duration_template, time)
            } else ""

            val carNameStr = carName ?: stringResource(Res.string.car_label_default)
            val currentTitleRes = message.analysisType?.titleRes
            val titleToUse =
                if (currentTitleRes != null) stringResource(currentTitleRes) else stringResource(Res.string.label_analysis)
            val titleWithCar =
                stringResource(Res.string.analysis_for_params, titleToUse, carNameStr)

            if (message.analysisType == AnalysisWorkflow.DTC) {
                if (selectedIds.isNullOrEmpty()) {
                    stringResource(Res.string.analysis_dtc_completed_no_errors_with_car, carNameStr)
                } else {
                    val sensorList = selectedIds.joinToString(", ")
                    stringResource(
                        Res.string.analysis_dtc_completed_with_errors_with_car,
                        carNameStr,
                        sensorList
                    )
                }
            } else {
                val sensorList = selectedIds?.joinToString(", ") ?: ""
                val defaultNoData = stringResource(Res.string.no_data_available)
                val finalSensorList = if (sensorList.isEmpty()) defaultNoData else sensorList
                stringResource(
                    Res.string.analysis_success_completed_template_with_car,
                    titleWithCar,
                    finalSensorList,
                    timeStr
                )
            }
        }

        message.status == MessageStatus.FAILED -> {
            val carName = message.carName
            val selectedIds = message.selectedIds
            val errorText = when {
                message.resId != null -> stringResource(message.resId)
                message.text.isNotEmpty() -> message.text
                else -> stringResource(Res.string.ai_agent_analysis_stopped)
            }
            val carNameStr = carName ?: stringResource(Res.string.car_label_default)
            val currentTitleRes = message.analysisType?.titleRes
            val titleToUse =
                if (currentTitleRes != null) stringResource(currentTitleRes) else stringResource(Res.string.label_analysis)
            val titleWithCar =
                stringResource(Res.string.analysis_for_params, titleToUse, carNameStr)
            val sensorList = selectedIds?.joinToString(", ") ?: ""
            stringResource(
                Res.string.analysis_completed_template,
                titleWithCar,
                sensorList,
                errorText
            )
        }

        message.resId != null -> stringResource(message.resId)
        message.text.isNotBlank() -> message.text
        message.stepId != null -> {
            val altRes = when (message.stepId) {
                ChatStepId.LIST_ANALYSIS -> null
                ChatStepId.ANALYSIS_DURATION -> Res.string.ai_agent_select_duration
                ChatStepId.DTC_FETCHING -> Res.string.ai_agent_fetching_dtcs
                ChatStepId.INPUT_DATA_SELECTION -> Res.string.ai_agent_select_pids
                ChatStepId.DTC_SELECTION -> Res.string.ai_agent_select_dtcs
                ChatStepId.INTERRUPTED_ANALYSIS -> Res.string.ai_agent_analysis_interrupted
                ChatStepId.ASK_ADD_DTC -> Res.string.ai_agent_ask_add_dtc
                ChatStepId.START_ENGINE -> Res.string.presale_turn_on_engine
                ChatStepId.WAIT_FOR_TEMP -> Res.string.presale_engine_warmed_up
                ChatStepId.PREPARE_TO_DRIVE -> Res.string.presale_prepare_title
                ChatStepId.VIN_SCAN_PROMPT -> Res.string.presale_car_passport_title
                ChatStepId.CAR_SELECTION,
                ChatStepId.SESSION_SELECTION,
                ChatStepId.ASK_ADD_FREEZE_FRAME,
                ChatStepId.CONFIRM_ANALYSIS -> null
            }
            if (altRes != null) stringResource(altRes) else message.text
        }

        else -> message.text
    }

    Text(
        text = content,
        style = messageStyle,
        color = Color.White,
        maxLines = if (isExpanded) Int.MAX_VALUE else 3,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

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
    val density = LocalDensity.current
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
//                        INTERRUPTED_ANALYSIS -> TODO()
//                        CAR_SELECTION -> TODO()
//                        SESSION_SELECTION -> TODO()
//                        ASK_ADD_FREEZE_FRAME -> TODO()
//                        START_ENGINE -> TODO()
//                        WAIT_FOR_TEMP -> TODO()
//                        PREPARE_TO_DRIVE -> TODO()
//                        VIN_SCAN_PROMPT -> TODO()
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

                if (isBackVisible) {
                    val isSummaryStep = currentStep?.id == ChatStepId.CONFIRM_ANALYSIS
                    val isListAnalysisStep = currentStep?.id == ChatStepId.LIST_ANALYSIS
                    if (!isListAnalysisStep) {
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
                    /*
                    // Temporarily hidden Back button (easy to restore):
                    Text(
                        text = stringResource(Res.string.btn_back).uppercase(),
                        style = typography.caption.copy(fontWeight = FontWeight.Medium, fontSize = 12.sp),
                        color = AppTeal,
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .clickable(enabled = actionsEnabled) {
                                viewModel.goBack()
                            }
                            .padding(4.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                    */
                } else if (currentStep?.id != ChatStepId.LIST_ANALYSIS) {
                    // Always allow starting over if not on the first screen
                    Text(
                        text = stringResource(Res.string.btn_start_over).uppercase(),
                        style = typography.caption.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ),
                        color = AppOrange,
                        modifier = Modifier
                            .clickable(enabled = actionsEnabled) {
                                viewModel.onOptionSelected(ChatOption("btn_start_over"))
                            }
                            .padding(start = 12.dp)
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

    val summary by viewModel.analysisSummary.collectAsState()
    val isHistoryMode by viewModel.isHistoryMode.collectAsState()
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
