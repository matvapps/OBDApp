package com.matvappstudio.brrrum.presentation.y_compose_ui.features.ai_agent

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.BottomSheetScaffold
import androidx.compose.material.BottomSheetValue
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.FloatingActionButtonDefaults
import androidx.compose.material.Icon
import androidx.compose.material.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.entities.ChatMessage
import com.matvappstudio.brrrum.data.db.app.entities.MessageSender
import com.matvappstudio.brrrum.data.db.app.entities.MessageStatus
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.model.ChatStep
import com.matvappstudio.brrrum.domain.model.ChatStepId
import com.matvappstudio.brrrum.domain.model.ChatUiType
import com.matvappstudio.brrrum.domain.model.SelectionItem
import com.matvappstudio.brrrum.presentation.aiagent.AiAgentViewModel
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.BaseScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppTealButton
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppTextField
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppGray
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppGrayDark
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppRed
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTeal
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTealBrush
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Typography
import com.matvappstudio.brrrum.presentation.y_compose_ui.utils.rememberAppPainter
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun AiAgentScreen(
    viewModel: AiAgentViewModel = koinViewModel(),
    onBack: () -> Unit,
    onConnectClick: () -> Unit,
    onViewAnalysis: (Long) -> Unit
) {
    val messages by viewModel.chatMessages.collectAsState()
    val currentStep by viewModel.currentStep.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isBackVisible by viewModel.isBackVisible.collectAsState()
    
    val scope = rememberCoroutineScope()
    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberBottomSheetState(BottomSheetValue.Collapsed)
    )
    
    var scaffoldHeightPx by remember { mutableStateOf(0f) }
    var sheetTopPx by remember { mutableStateOf(0f) }

    val visibleSheetHeightPx = remember(sheetTopPx, scaffoldHeightPx) {
        if (scaffoldHeightPx > 0 && sheetTopPx > 0) {
            (scaffoldHeightPx - sheetTopPx).coerceAtLeast(0f)
        } else 0f
    }
    
    val visibleSheetHeightDp = with(LocalDensity.current) { visibleSheetHeightPx.toDp() }

    // Auto-expand sheet when step changes
    LaunchedEffect(currentStep, isConnected) {
        if (currentStep != null || !isConnected) {
            scaffoldState.bottomSheetState.expand()
        }
    }

    BackHandler {
        if (scaffoldState.bottomSheetState.isExpanded) {
            scope.launch { scaffoldState.bottomSheetState.collapse() }
        } else {
            onBack()
        }
    }

    BaseScreen(
        title = stringResource(id = R.string.title_ai_agent),
        onBackClick = onBack,
        useTopPadding = false
    ) {
        Box(modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { scaffoldHeightPx = it.size.height.toFloat() }
        ) {
            BottomSheetScaffold(
                scaffoldState = scaffoldState,
                sheetContent = {
                    Box(modifier = Modifier
                        .onGloballyPositioned { sheetTopPx = it.positionInRoot().y }
                    ) {
                        AiAgentOptionsSheet(
                            currentStep = currentStep,
                            isConnected = isConnected,
                            isBackVisible = isBackVisible,
                            viewModel = viewModel,
                            onConnectClick = onConnectClick,
                            onHeightChanged = { }
                        )
                    }
                },
                sheetPeekHeight = 80.dp,
                sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                sheetBackgroundColor = AppGrayDark,
                backgroundColor = Color.Transparent,
                modifier = Modifier.fillMaxSize()
            ) { _ ->
                Box(modifier = Modifier.fillMaxSize()) {
                    val listState = rememberLazyListState()
                    
                    // Show scroll to bottom button
                    val showScrollToBottom by remember {
                        derivedStateOf { listState.firstVisibleItemIndex > 0 }
                    }

                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        reverseLayout = true,
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = FullToolbarHeight + 16.dp,
                            bottom = visibleSheetHeightDp + 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = messages,
                            key = { it.id },
                            contentType = { it.sender }
                        ) { message ->
                            ChatMessageItem(
                                message = message,
                                onStopClick = { viewModel.stopAnalysis(it) },
                                onViewAnalysisClick = { onViewAnalysis(it) }
                            )
                        }
                    }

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
                                painter = painterResource(id = R.drawable.ic_scroll_to_bottom),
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
fun ChatMessageItem(
    message: ChatMessage,
    onStopClick: (Long) -> Unit,
    onViewAnalysisClick: (Long) -> Unit
) {
    when (message.sender) {
        MessageSender.SYSTEM -> SystemMessage(message)
        MessageSender.USER -> UserMessage(message)
        MessageSender.AGENT -> AgentMessage(message, onStopClick, onViewAnalysisClick)
    }
}

@Composable
fun SystemMessage(message: ChatMessage) {
    val text = if (message.resId != null && message.resId != 0) {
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
            style = Typography.caption.copy(fontSize = 11.sp),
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
    val text = when {
        message.optionId != null -> {
            val resId = getMessageResId(message.optionId!!)
            if (resId != 0) stringResource(resId) else message.text
        }
        message.selectedIds != null -> {
            stringResource(R.string.selected_prefix) + message.selectedIds!!.joinToString(", ")
        }
        else -> message.text
    }
    
    var isExpanded by remember { mutableStateOf(false) }
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 40.dp, top = 8.dp),
        horizontalAlignment = Alignment.End
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = screenWidth * 0.6f, max = screenWidth * 0.85f)
                .clip(RoundedCornerShape(16.dp).copy(bottomEnd = CornerSize(0.dp)))
                .background(AppTealBrush)
                .clickable(enabled = message.selectedIds != null) { isExpanded = !isExpanded }
                .padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = text,
                    style = Typography.body1.copy(fontSize = 15.sp),
                    color = Color.White,
                    maxLines = if (isExpanded || message.selectedIds == null) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = remember(message.timestamp) { formatTimestamp(message.timestamp) },
                    style = Typography.caption.copy(fontSize = 10.sp),
                    color = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}

@Composable
fun AgentMessage(
    message: ChatMessage,
    onStopClick: (Long) -> Unit,
    onViewAnalysisClick: (Long) -> Unit
) {
    val title = when (message.analysisType) {
        AnalysisWorkflow.DTC -> stringResource(R.string.analysis_dtc)
        AnalysisWorkflow.INPUT_DATA -> stringResource(R.string.analysis_input_data)
        AnalysisWorkflow.FULL -> stringResource(R.string.analysis_full)
        AnalysisWorkflow.FUEL_CONSUMPTION -> stringResource(R.string.analysis_fuel_consumption)
        AnalysisWorkflow.COOLING_SYSTEM -> stringResource(R.string.analysis_cooling_system)
        AnalysisWorkflow.O2_SENSOR -> stringResource(R.string.analysis_o2_sensor)
        AnalysisWorkflow.FUEL_SYSTEM -> stringResource(R.string.analysis_fuel_system)
        AnalysisWorkflow.IGNITION_SYSTEM -> stringResource(R.string.analysis_ignition_system)
        AnalysisWorkflow.ENGINE_PERFORMANCE -> stringResource(R.string.analysis_engine_performance)
        AnalysisWorkflow.EGR_SYSTEM -> stringResource(R.string.analysis_egr_system)
        AnalysisWorkflow.FUEL_TRIMS -> stringResource(R.string.analysis_fuel_trims)
        else -> message.title ?: ""
    }

    val displayMessage = when {
        message.status == MessageStatus.ANALYZING -> {
            stringResource(R.string.ai_agent_analysis_in_progress_msg)
        }
        message.status == MessageStatus.COMPLETED -> {
            val durationStr = if (message.analysisType != AnalysisWorkflow.DTC && message.duration > 0) {
                val seconds = message.duration / 1000
                val formattedTime = if (seconds >= 60) {
                    stringResource(R.string.duration_min_format, (seconds / 60).toInt())
                } else {
                    stringResource(R.string.duration_sec_format, seconds.toInt())
                }
                stringResource(R.string.analysis_duration_template, formattedTime)
            } else ""

            val carNameStr = message.carName ?: stringResource(R.string.car_label_default)
            val titleWithCar = stringResource(R.string.analysis_for_params, title, carNameStr)

            if (message.analysisType == AnalysisWorkflow.DTC) {
                if (message.selectedIds.isNullOrEmpty()) {
                    stringResource(R.string.analysis_dtc_completed_no_errors_with_car, carNameStr)
                } else {
                    stringResource(R.string.analysis_dtc_completed_with_errors_with_car, carNameStr, message.selectedIds?.joinToString(", ") ?: "")
                }
            } else {
                val sensorList = if (message.selectedIds.isNullOrEmpty()) {
                    stringResource(R.string.no_data_available)
                } else {
                    message.selectedIds?.joinToString(", ") ?: ""
                }
                
                stringResource(
                    R.string.analysis_success_completed_template_with_car,
                    titleWithCar,
                    sensorList,
                    durationStr
                )
            }
        }
        message.status == MessageStatus.FAILED -> {
            val sensorList = message.selectedIds?.joinToString(", ") ?: ""
            val stoppedText = if (message.resId != null && message.resId != 0) {
                stringResource(message.resId)
            } else {
                stringResource(R.string.ai_agent_analysis_stopped)
            }
            val carNameStr = message.carName ?: stringResource(R.string.car_label_default)
            val titleWithCar = stringResource(R.string.analysis_for_params, title, carNameStr)
            stringResource(R.string.analysis_completed_template, titleWithCar, sensorList, stoppedText)
        }
        message.stepId != null -> {
             val altResId = when(message.stepId) {
                 ChatStepId.LIST_ANALYSIS -> R.string.ai_agent_greeting
                 ChatStepId.ANALYSIS_DURATION -> R.string.ai_agent_select_duration
                 ChatStepId.DTC_FETCHING -> R.string.ai_agent_fetching_dtcs
                 ChatStepId.INPUT_DATA_SELECTION -> R.string.ai_agent_select_pids
                 ChatStepId.DTC_SELECTION -> R.string.ai_agent_select_dtcs
                 ChatStepId.INTERRUPTED_ANALYSIS -> R.string.ai_agent_analysis_interrupted
                 else -> 0
             }
             if (altResId != 0) stringResource(altResId) else message.text
        }
        else -> message.text
    }

    var isExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 40.dp, top = 8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        if (title.isNotEmpty()) {
            Text(
                text = title,
                style = Typography.body2.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
                color = if (message.status == MessageStatus.FAILED) AppRed else AppTeal,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            )
        }

        Column(
            modifier = Modifier
                .widthIn(min = 100.dp, max = LocalConfiguration.current.screenWidthDp.dp * 0.85f)
                .clip(RoundedCornerShape(16.dp).copy(topStart = CornerSize(0.dp)))
                .background(Color(0xCC384543))
                .clickable(enabled = message.status == MessageStatus.COMPLETED || message.status == MessageStatus.FAILED) {
                    isExpanded = !isExpanded
                }
                .padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Start
            ) {
                Text(
                    text = displayMessage,
                    style = Typography.body1.copy(fontSize = 15.sp),
                    color = Color.White,
                    maxLines = if (isExpanded) Int.MAX_VALUE else 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = remember(message.timestamp) { formatTimestamp(message.timestamp) },
                    style = Typography.caption.copy(fontSize = 10.sp),
                    color = AppGray.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }

            if (message.status == MessageStatus.ANALYZING) {
                AnalysisProgressView(message, onStopClick)
            }

            if (message.status == MessageStatus.COMPLETED && message.fullAnalysis != null) {
                Spacer(modifier = Modifier.height(12.dp))
                AppOrangeButton(
                    text = stringResource(R.string.btn_view_analysis),
                    onClick = { onViewAnalysisClick(message.id) },
                    modifier = Modifier.height(44.dp)
                )
            }
        }
    }
}

@Composable
fun AnalysisProgressView(message: ChatMessage, onStopClick: (Long) -> Unit) {
    val isAiThinking = message.progress >= 100
    
    Column(modifier = Modifier.padding(top = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val progressText = if (isAiThinking) {
                stringResource(R.string.analysis_ai_thinking)
            } else {
                val remainingMs = if (message.remainingTime > 0) message.remainingTime else {
                    val durationToUse = if (message.duration > 0) message.duration else 10000L
                    (durationToUse * (100 - message.progress) / 100)
                }
                val totalSec = (remainingMs / 1000).toInt()
                val seconds = totalSec % 60
                stringResource(R.string.analysis_remaining_sec, seconds)
            }
            
            Text(
                text = progressText,
                style = Typography.caption.copy(fontSize = 12.sp),
                color = AppTeal
            )
            
            Text(
                text = stringResource(R.string.btn_stop),
                style = Typography.body2.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
                color = AppRed,
                modifier = Modifier
                    .clickable { onStopClick(message.id) }
                    .padding(start = 8.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(6.dp))
        
        if (isAiThinking) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(4.dp),
                color = AppTeal,
                backgroundColor = Color.White.copy(alpha = 0.1f)
            )
        } else {
            LinearProgressIndicator(
                progress = message.progress / 100f,
                modifier = Modifier.fillMaxWidth().height(4.dp),
                color = AppTeal,
                backgroundColor = Color.White.copy(alpha = 0.1f)
            )
        }
    }
}

@Composable
fun AiAgentOptionsSheet(
    currentStep: ChatStep?,
    isConnected: Boolean,
    isBackVisible: Boolean,
    viewModel: AiAgentViewModel,
    onConnectClick: () -> Unit,
    onHeightChanged: (Dp) -> Unit
) {
    val density = LocalDensity.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { onHeightChanged(with(density) { it.size.height.toDp() }) }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Handle
        Box(
            modifier = Modifier
                .size(40.dp, 4.dp)
                .clip(CircleShape.copy(CornerSize(6.dp)))
                .background(AppTealBrush)
                .align(Alignment.CenterHorizontally)
        )
        
        Spacer(modifier = Modifier.height(12.dp))

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val titleText = when {
                !isConnected -> stringResource(R.string.ai_agent_no_connection)
                currentStep == null -> stringResource(R.string.waiting_status)
                else -> when (currentStep.id) {
                    ChatStepId.LIST_ANALYSIS -> stringResource(R.string.ai_agent_select_action)
                    ChatStepId.CONFIRM_ANALYSIS -> stringResource(R.string.title_analysis_result)
                    ChatStepId.ANALYSIS_DURATION -> stringResource(R.string.ai_agent_select_duration)
                    ChatStepId.INPUT_DATA_SELECTION -> stringResource(R.string.ai_agent_select_pids)
                    ChatStepId.DTC_SELECTION -> stringResource(R.string.ai_agent_select_dtcs)
                    ChatStepId.DTC_FETCHING -> stringResource(R.string.ai_agent_fetching_dtcs)
                    else -> stringResource(R.string.ai_agent_select_action)
                }
            }

            Text(
                text = titleText.uppercase(),
                style = Typography.caption.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
                color = if (!isConnected) AppRed else Color.White
            )

            if (isBackVisible && isConnected) {
                Text(
                    text = stringResource(R.string.btn_back).uppercase(),
                    style = Typography.caption.copy(fontWeight = FontWeight.Medium, fontSize = 12.sp),
                    color = AppTeal,
                    modifier = Modifier
                        .clickable { viewModel.goBack() }
                        .padding(4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!isConnected) {
            AppOrangeButton(
                text = stringResource(R.string.btn_connect),
                onClick = onConnectClick
            )
            Spacer(modifier = Modifier.height(24.dp))
        } else if (currentStep != null) {
            OptionsContent(currentStep, viewModel)
        }
    }
}

@Composable
fun OptionsContent(step: ChatStep, viewModel: AiAgentViewModel) {
    when (step.uiType) {
        ChatUiType.Buttons -> {
            if (step.id == ChatStepId.CONFIRM_ANALYSIS) {
                Column {
                    Text(
                        text = viewModel.getAnalysisSummary(),
                        style = Typography.body2.copy(fontSize = 14.sp),
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    AppOrangeButton(
                        text = stringResource(R.string.btn_start_analysis),
                        onClick = { viewModel.startConfirmedAnalysis() }
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    step.options.forEach { option ->
                        val resId = getMessageResId(option.id)
                        val text = if (resId != 0) stringResource(resId) else option.text
                        
                        ChatOptionButton(
                            text = text,
                            enabled = option.isSupported,
                            onClick = { viewModel.onOptionSelected(option) }
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
        ChatUiType.MultiSelect, ChatUiType.SearchableMultiSelect -> {
            var searchQuery by remember { mutableStateOf("") }
            val selectedIds = remember { mutableStateListOf<String>() }
            
            if (step.uiType == ChatUiType.SearchableMultiSelect) {
                AppTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = stringResource(R.string.search_hint),
                    leadingIcon = {
                         Icon(
                             painter = painterResource(id = R.drawable.ic_dd_search),
                             contentDescription = null,
                             modifier = Modifier.size(20.dp),
                             tint = AppGray
                         )
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            val filteredItems = remember(searchQuery, step.selectionItems) {
                step.selectionItems.filter {
                    it.text.contains(searchQuery, ignoreCase = true) || it.id.contains(searchQuery, ignoreCase = true)
                }
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 300.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = filteredItems,
                    key = { it.id }
                ) { item ->
                    val isSelected = selectedIds.contains(item.id)
                    SelectionItemRow(
                        item = item,
                        isSelected = isSelected,
                        onClick = {
                            if (isSelected) selectedIds.remove(item.id) else selectedIds.add(item.id)
                        }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            AppTealButton(
                text = stringResource(R.string.btn_confirm),
                onClick = { viewModel.onSelectionConfirmed(selectedIds.toList()) }
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ChatOptionButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    if (enabled) {
        AppTealButton(
            text = text,
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().height(44.dp)
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(19.dp))
                .background(Color(0x0DFFFFFF))
                .clickable(enabled = false) { }
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = Typography.button.copy(fontSize = 14.sp),
                color = AppGray,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun SelectionItemRow(
    item: SelectionItem,
    isSelected: Boolean, 
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(19.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .clickable(enabled = item.isSupported) { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (item.iconRes != null) {
            Image(
                painter = painterResource(id = item.iconRes),
                contentDescription = null,
                modifier = Modifier.size(28.dp).padding(4.dp),
                colorFilter = if (item.color != null) ColorFilter.tint(colorResource(id = item.color)) else null
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.text,
                style = Typography.body1.copy(fontSize = 14.sp),
                color = if (item.isSupported) Color.White else AppGray
            )
            if (!item.isSupported) {
                Text(
                    text = stringResource(R.string.not_supported_by_car),
                    style = Typography.caption.copy(fontSize = 10.sp),
                    color = AppRed
                )
            }
        }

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

private fun formatTimestamp(timestamp: Long): String {
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
}

/**
 * Mapping helper to avoid using reflection-based getIdentifier which requires Context.
 * In a real KMP project, this would be handled by a resource management library.
 */
private fun getMessageResId(id: String): Int {
    return when(id) {
        "analysis_dtc" -> R.string.analysis_dtc
        "analysis_input_data" -> R.string.analysis_input_data
        "analysis_full" -> R.string.analysis_full
        "analysis_fuel_consumption" -> R.string.analysis_fuel_consumption
        "analysis_cooling_system" -> R.string.analysis_cooling_system
        "analysis_o2_sensor" -> R.string.analysis_o2_sensor
        "analysis_fuel_system" -> R.string.analysis_fuel_system
        "analysis_ignition_system" -> R.string.analysis_ignition_system
        "analysis_engine_performance" -> R.string.analysis_engine_performance
        "analysis_egr_system" -> R.string.analysis_egr_system
        "analysis_fuel_trims" -> R.string.analysis_fuel_trims
        "ai_agent_msg_list_analysis" -> R.string.ai_agent_greeting
        "ai_agent_msg_analysis_duration" -> R.string.ai_agent_select_duration
        "ai_agent_msg_dtc_fetching" -> R.string.ai_agent_fetching_dtcs
        "ai_agent_msg_input_data_selection" -> R.string.ai_agent_select_pids
        "ai_agent_msg_dtc_selection" -> R.string.ai_agent_select_dtcs
        "ai_agent_msg_interrupted_analysis" -> R.string.ai_agent_analysis_interrupted
        else -> 0
    }
}
