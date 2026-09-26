package com.matvappstudio.brrrum.presentation.features.ai_agent

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ai_agent_analysis_in_progress_msg
import brrrum.composeapp.generated.resources.ai_agent_analysis_interrupted
import brrrum.composeapp.generated.resources.ai_agent_analysis_stopped
import brrrum.composeapp.generated.resources.ai_agent_ask_add_dtc
import brrrum.composeapp.generated.resources.ai_agent_fetching_dtcs
import brrrum.composeapp.generated.resources.ai_agent_greeting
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
import brrrum.composeapp.generated.resources.btn_back
import brrrum.composeapp.generated.resources.btn_confirm
import brrrum.composeapp.generated.resources.btn_connect
import brrrum.composeapp.generated.resources.btn_continue_analysis
import brrrum.composeapp.generated.resources.btn_start_analysis
import brrrum.composeapp.generated.resources.btn_start_over
import brrrum.composeapp.generated.resources.btn_try_again
import brrrum.composeapp.generated.resources.btn_view_analysis
import brrrum.composeapp.generated.resources.car_label_default
import brrrum.composeapp.generated.resources.duration_min_format
import brrrum.composeapp.generated.resources.duration_sec_format
import brrrum.composeapp.generated.resources.history_no_data
import brrrum.composeapp.generated.resources.ic_dd_search
import brrrum.composeapp.generated.resources.ic_engine_base
import brrrum.composeapp.generated.resources.ic_scroll_to_bottom
import brrrum.composeapp.generated.resources.label_analysis
import brrrum.composeapp.generated.resources.label_analysis_summary
import brrrum.composeapp.generated.resources.no_data_available
import brrrum.composeapp.generated.resources.nothing_selected
import brrrum.composeapp.generated.resources.pre_sale_analysis
import brrrum.composeapp.generated.resources.presale_new_analysis
import brrrum.composeapp.generated.resources.presale_saved_diagnosis_subtitle
import brrrum.composeapp.generated.resources.presale_saved_diagnosis_title
import brrrum.composeapp.generated.resources.search_hint
import brrrum.composeapp.generated.resources.selected_prefix
import brrrum.composeapp.generated.resources.title_ai_agent
import brrrum.composeapp.generated.resources.waiting_status
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.model.ChatMessage
import com.matvappstudio.brrrum.domain.model.ChatOption
import com.matvappstudio.brrrum.domain.model.ChatStep
import com.matvappstudio.brrrum.domain.model.ChatStepId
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
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppGrayDark
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppTealBrush
import com.matvappstudio.brrrum.presentation.theme.AppYellowBrush
import com.matvappstudio.brrrum.utils.KmpBackHandler
import com.matvappstudio.brrrum.utils.ResourceMapper
import com.matvappstudio.brrrum.utils.ToastManager
import com.matvappstudio.brrrum.utils.ToastType
import com.matvappstudio.brrrum.utils.formatTimestamp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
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
    
    LaunchedEffect(Unit) {
        if (initialAutoStart || initialGoToSummary || initialSessionId != null) {
            viewModel.handleArguments(initialWorkflow, initialSelectedIds, initialAutoStart, initialGoToSummary, initialSessionId)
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
                with(density) { sheetContentHeightPx.toDp() }.coerceAtMost(200.dp)
            } else {
                200.dp
            }
        }
    }
    val visibleSheetHeightDp by remember {
        derivedStateOf {
            with(density) { visibleSheetHeightPx.toDp() }
        }
    }

    // Collapse sheet when switching to a "Big" step (e.g. sensor selection)
    LaunchedEffect(currentStep) {
        val step = currentStep ?: return@LaunchedEffect
        val isBigStep = step.uiType != ChatUiType.Buttons || step.options.size > 4
        if (isBigStep) {
            scaffoldState.bottomSheetState.collapse()
        } else if (step.id == ChatStepId.CONFIRM_ANALYSIS) {
            // Expand for summary so the user sees it immediately
            scaffoldState.bottomSheetState.expand()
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
                            listState.scrollToItem(0)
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

                    val stopClick =
                        remember(viewModel) { { id: Long -> viewModel.stopAnalysis(id) } }
                    val viewClick = remember { { id: Long -> onViewAnalysis(id) } }

                    MessagesLazyColumn(
                        messages = messages,
                        listState = listState,
                        bottomPadding = visibleSheetHeightDp,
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

@Composable
fun MessagesLazyColumn(
    messages: List<ChatMessage>,
    listState: LazyListState,
    bottomPadding: Dp,
    onStopClick: (Long) -> Unit,
    onViewAnalysisClick: (Long) -> Unit,
    onRetryClick: (Long) -> Unit
) {
    val toolbarHeight = FullToolbarHeight
    
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        reverseLayout = true,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
    ) {
        item(key = "sheet_spacer") {
            Spacer(modifier = Modifier.height(bottomPadding))
        }

        items(
            items = messages,
            key = { it.id }
        ) { message ->
            ChatMessageItem(
                message = message,
                onStopClick = onStopClick,
                onViewAnalysisClick = onViewAnalysisClick,
                onRetryClick = onRetryClick
            )
        }

        item(key = "toolbar_spacer") {
            Spacer(modifier = Modifier.height(toolbarHeight))
        }
    }
}

@Composable
fun ChatMessageItem(
    message: ChatMessage,
    onStopClick: (Long) -> Unit,
    onViewAnalysisClick: (Long) -> Unit,
    onRetryClick: (Long) -> Unit
) {
    when (message.sender) {
        MessageSender.SYSTEM -> SystemMessage(message)
        MessageSender.USER -> UserMessage(message)
        MessageSender.AGENT -> AgentMessage(message, onStopClick, onViewAnalysisClick, onRetryClick)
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
    val bubbleShape = remember { RoundedCornerShape(16.dp).copy(bottomEnd = CornerSize(0.dp)) }
    val typography = MaterialTheme.typography

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 40.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.End
    ) {
        BoxWithConstraints {
            Column(
                modifier = Modifier
                    .widthIn(min = maxWidth * 0.3f, max = maxWidth)
                    .clip(bubbleShape)
                    .background(AppTealBrush)
                    .clickable(enabled = message.selectedIds != null) { isExpanded = !isExpanded }
                    .padding(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.End
                ) {
                    UserMessageText(
                        modifier = Modifier.weight(1f),
                        message = message,
                        isExpanded = isExpanded
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        modifier = Modifier.wrapContentWidth(),
                        text = timeText,
                        maxLines = 1,
                        style = typography.caption.copy(fontSize = 10.sp),
                        color = Color.White.copy(alpha = 0.7f),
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
fun AgentMessage(
    message: ChatMessage,
    onStopClick: (Long) -> Unit,
    onViewAnalysisClick: (Long) -> Unit,
    onRetryClick: (Long) -> Unit
) {
    val typography = MaterialTheme.typography
    val isFaultAnalysis = remember(message.analysisType) { message.analysisType == AnalysisWorkflow.DTC }
    
    val displayTitle = if (message.analysisType != null) {
        stringResource(message.analysisType.titleRes)
    } else {
        message.title ?: ""
    }

    val timeText = remember(message.timestamp) { formatTimestamp(message.timestamp) }
    var isExpanded by remember { mutableStateOf(false) }
    val bubbleShape = remember { RoundedCornerShape(16.dp).copy(topStart = CornerSize(0.dp)) }
    val titleStyle = remember(typography.body2) { typography.body2.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp) }
    val timeStyle = remember(typography.caption) { typography.caption.copy(fontSize = 10.sp) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 40.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        if (displayTitle.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isFaultAnalysis) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_engine_base),
                        contentDescription = displayTitle,
                        tint = AppRed,
                        modifier = Modifier.size(16.dp).padding(end = 4.dp)
                    )
                }
                Text(
                    text = displayTitle,
                    style = titleStyle,
                    color = if (message.status == MessageStatus.FAILED || isFaultAnalysis) AppRed else AppTeal,
                    modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .widthIn(min = 100.dp, max = 300.dp)
                .clip(bubbleShape)
                .background(Color(0xCC384543))
                .clickable(enabled = message.status == MessageStatus.COMPLETED || message.status == MessageStatus.FAILED) {
                    isExpanded = !isExpanded
                }
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Start
            ) {
                AgentMessageText(
                    message = message,
                    isExpanded = isExpanded,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = timeText,
                    style = timeStyle,
                    color = AppGray.copy(alpha = 0.7f),
                )
            }

            if (message.status == MessageStatus.ANALYZING) {
                AnalysisProgressView(
                    messageId = message.id,
                    progress = message.progress,
                    remainingTime = message.remainingTime,
                    duration = message.duration,
                    onStopClick = onStopClick
                )
            }

            if (message.status == MessageStatus.COMPLETED && message.fullAnalysis != null) {
                Spacer(modifier = Modifier.height(12.dp))
                AppOrangeButton(
                    text = stringResource(Res.string.btn_view_analysis),
                    onClick = { onViewAnalysisClick(message.id) },
                    modifier = Modifier
                        .height(44.dp)
                        .fillMaxWidth()
                )
            }

            if (message.status == MessageStatus.FAILED) {
                Spacer(modifier = Modifier.height(12.dp))
                AppTealButton(
                text = stringResource(Res.string.btn_try_again),
                onClick = { onRetryClick(message.id) },
                    modifier = Modifier.height(44.dp).fillMaxWidth()
                )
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
            val titleToUse = if (currentTitleRes != null) stringResource(currentTitleRes) else stringResource(Res.string.label_analysis)
            val titleWithCar = stringResource(Res.string.analysis_for_params, titleToUse, carNameStr)

            if (message.analysisType == AnalysisWorkflow.DTC) {
                if (selectedIds.isNullOrEmpty()) {
                    stringResource(Res.string.analysis_dtc_completed_no_errors_with_car, carNameStr)
                } else {
                    val sensorList = selectedIds.joinToString(", ")
                    stringResource(Res.string.analysis_dtc_completed_with_errors_with_car, carNameStr, sensorList)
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
            val titleToUse = if (currentTitleRes != null) stringResource(currentTitleRes) else stringResource(Res.string.label_analysis)
            val titleWithCar = stringResource(Res.string.analysis_for_params, titleToUse, carNameStr)
            val sensorList = selectedIds?.joinToString(", ") ?: ""
            stringResource(Res.string.analysis_completed_template, titleWithCar, sensorList, errorText)
        }
        message.resId != null -> stringResource(message.resId)
        message.stepId != null -> {
             val altRes = when(message.stepId) {
                 ChatStepId.LIST_ANALYSIS -> Res.string.ai_agent_greeting
                 ChatStepId.ANALYSIS_DURATION -> Res.string.ai_agent_select_duration
                 ChatStepId.DTC_FETCHING -> Res.string.ai_agent_fetching_dtcs
                 ChatStepId.INPUT_DATA_SELECTION -> Res.string.ai_agent_select_pids
                 ChatStepId.DTC_SELECTION -> Res.string.ai_agent_select_dtcs
                 ChatStepId.INTERRUPTED_ANALYSIS -> Res.string.ai_agent_analysis_interrupted
                 ChatStepId.ASK_ADD_DTC -> Res.string.ai_agent_ask_add_dtc
                 else -> null
             }
             if (altRes != null) stringResource(altRes) else {
                 message.text
             }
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
                        ChatStepId.LIST_ANALYSIS -> stringResource(Res.string.ai_agent_select_action)
                        ChatStepId.CONFIRM_ANALYSIS -> stringResource(Res.string.label_analysis_summary)
                        ChatStepId.ANALYSIS_DURATION -> stringResource(Res.string.ai_agent_select_duration)
                        ChatStepId.INPUT_DATA_SELECTION -> stringResource(Res.string.ai_agent_select_pids)
                        ChatStepId.DTC_SELECTION -> stringResource(Res.string.ai_agent_select_dtcs)
                        ChatStepId.DTC_FETCHING -> stringResource(Res.string.ai_agent_fetching_dtcs)
                        ChatStepId.ASK_ADD_DTC -> stringResource(Res.string.ai_agent_ask_add_dtc)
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
                    Text(
                        text = stringResource(if (isSummaryStep) Res.string.btn_start_over else Res.string.btn_back).uppercase(),
                        style = typography.caption.copy(fontWeight = FontWeight.Medium, fontSize = 12.sp),
                        color = AppTeal,
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .clickable(enabled = actionsEnabled) {
                                if (isSummaryStep) viewModel.startOver() else viewModel.goBack()
                            }
                            .padding(4.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                } else if (currentStep?.id != ChatStepId.LIST_ANALYSIS) {
                    // Always allow starting over if not on the first screen
                    Text(
                        text = stringResource(Res.string.btn_start_over).uppercase(),
                        style = typography.caption.copy(fontWeight = FontWeight.Medium, fontSize = 12.sp),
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
fun ColumnScope.OptionsContent(step: ChatStep, viewModel: AiAgentViewModel, actionsEnabled: Boolean) {
    val typography = MaterialTheme.typography
    val summary by viewModel.analysisSummary.collectAsState()
    val isHistoryMode by viewModel.isHistoryMode.collectAsState()
    var isSummaryExpanded by remember(step.id) { mutableStateOf(false) }
    val onOptionClick = remember(viewModel) { { option: ChatOption -> viewModel.onOptionSelected(option) } }
    val onSelectionConfirmed = remember(viewModel) { { selected: List<String> -> viewModel.onSelectionConfirmed(selected) } }
    val onStartAnalysis = remember(viewModel) { { viewModel.startConfirmedAnalysis() } }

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
            if (step.id == ChatStepId.CONFIRM_ANALYSIS) {
                Column {
                    Text(
                        text = summary,
                        style = typography.body2.copy(fontSize = 14.sp),
                        color = Color.White,
                        maxLines = if (isSummaryExpanded) Int.MAX_VALUE else 6,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clickable { isSummaryExpanded = !isSummaryExpanded }
                            .padding(bottom = 16.dp)
                    )
                    AppOrangeButton(
                        text = stringResource(Res.string.btn_start_analysis),
                        onClick = onStartAnalysis,
                        enabled = actionsEnabled,
                        modifier = Modifier.fillMaxWidth().height(44.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            } else {
                val buttonsListState = rememberLazyListState()
                LazyColumn(
                    state = buttonsListState,
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .heightIn(max = 350.dp)
                        .nestedScroll(createScrollConnection(buttonsListState))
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
                    it.text.contains(searchQuery, ignoreCase = true) || it.id.contains(searchQuery, ignoreCase = true)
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
