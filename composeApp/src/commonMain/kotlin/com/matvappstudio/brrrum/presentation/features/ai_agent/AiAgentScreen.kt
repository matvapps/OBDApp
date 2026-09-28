package com.matvappstudio.brrrum.presentation.features.ai_agent

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.BottomSheetScaffold
import androidx.compose.material.BottomSheetValue
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.FloatingActionButtonDefaults
import androidx.compose.material.Icon
import androidx.compose.material.rememberBottomSheetScaffoldState
import androidx.compose.material.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ic_scroll_to_bottom
import brrrum.composeapp.generated.resources.title_ai_agent
import com.matvappstudio.brrrum.domain.model.ChatOption
import com.matvappstudio.brrrum.domain.model.ChatStepId
import com.matvappstudio.brrrum.domain.model.ChatUiType
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.components.AiAgentOptionsSheet
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.components.MessagesLazyColumn
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.AnalysisResultData
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.VinReportData
import com.matvappstudio.brrrum.presentation.features.presale.vin.VinCodeScreen
import com.matvappstudio.brrrum.presentation.features.presale.vin.VinCodeViewModel
import com.matvappstudio.brrrum.presentation.theme.AppGrayDark
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.utils.KmpBackHandler
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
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
    onOpenPreSale: (Long) -> Unit = {},
    onPreSalePhoto: () -> Unit = {}
) {
    val messages by viewModel.chatMessages.collectAsState()

    var showVinScanScreen by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.openVinScanEvent.collect {
            showVinScanScreen = true
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.openPreSaleEvent.collect { sessionId ->
            onOpenPreSale(sessionId)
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
            isAgentMode = true,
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

                    // Auto-scroll to bottom (index 0) when a new message is added
                    val newestMessageId = messages.firstOrNull()?.id
                    LaunchedEffect(newestMessageId) {
                        if (newestMessageId != null) {
                            listState.animateScrollToItem(0)
                        }
                    }

                    // Load more when scrolled near the top of the loaded list (reverseLayout = true)
                    LaunchedEffect(listState) {
                        snapshotFlow { listState.firstVisibleItemIndex }
                            .collect { firstIndex ->
                                if (firstIndex >= messages.size - 5 && messages.isNotEmpty()) {
                                    viewModel.loadMoreMessages()
                                }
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
                    val openPreSaleClick = remember { { sessionId: Long -> onOpenPreSale(sessionId) } }

                    val isEngineRunning by viewModel.isEngineRunning.collectAsState()
                    val liveCoolantTemp by viewModel.liveCoolantTemp.collectAsState()

                    MessagesLazyColumn(
                        messages = messages,
                        listState = listState,
                        bottomPadding = visibleSheetHeightDp,
                        isEngineRunning = isEngineRunning,
                        liveCoolantTemp = liveCoolantTemp,
                        isSubmitting = isSubmitting,
                        onOptionClick = optionClick,
                        onStopClick = stopClick,
                        onViewAnalysisClick = viewClick,
                        onOpenPreSale = openPreSaleClick,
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
                            .zIndex(100f)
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
