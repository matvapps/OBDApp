package com.matvappstudio.brrrum.presentation.features.ai_agent

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ic_scroll_to_bottom
import brrrum.composeapp.generated.resources.title_ai_agent
import brrrum.composeapp.generated.resources.token
import com.matvappstudio.brrrum.domain.model.ChatOption
import com.matvappstudio.brrrum.domain.repository.MonetizationRepository
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.components.AiAgentOptionsSheet
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.components.MessagesLazyColumn
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.components.TokenInfoDialog
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.AnalysisResultData
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.VinReportData
import com.matvappstudio.brrrum.presentation.features.presale.vin.VinCodeScreen
import com.matvappstudio.brrrum.presentation.features.presale.vin.VinCodeViewModel
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppDisabled
import com.matvappstudio.brrrum.presentation.theme.AppGrayDark
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import com.matvappstudio.brrrum.utils.KmpBackHandler
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.math.abs
import kotlin.math.round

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

    val showTokenInfoDialog by viewModel.showTokenInfoDialog.collectAsState()
    if (showTokenInfoDialog) {
        TokenInfoDialog(
            onConfirm = { dontShowAgain ->
                viewModel.confirmTokenInfoDialog(dontShowAgain)
            },
            onCancel = {
                viewModel.cancelTokenInfoDialog()
            }
        )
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
    var targetSheetHeight by remember { mutableStateOf(248.dp) }
    val animatedSheetHeight by animateDpAsState(
        targetValue = targetSheetHeight,
        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing)
    )
    val sheetPeekHeight = animatedSheetHeight
    val visibleSheetHeightDp by remember {
        derivedStateOf {
            with(density) {
                val dpVal = visibleSheetHeightPx.toDp().value
                (round(dpVal / 2f) * 2).dp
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

    val monetizationRepository: MonetizationRepository = koinInject()
    val profile by monetizationRepository.userProfile.collectAsState()

    BaseScreen(
        title = stringResource(Res.string.title_ai_agent),
        onBackClick = onBack,
        useTopPadding = false,
        actions = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppCardBg)
                    .border(1.dp, AppTeal.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${profile.tokenBalance}",
                    color = AppWhite,
                    fontSize = 13.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Image(
                    painter = painterResource(Res.drawable.token),
                    contentDescription = "Token",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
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
                            onContentHeightChanged = { heightPx ->
                                sheetContentHeightPx = heightPx
                                val heightDp = with(density) { heightPx.toDp() }
                                val newTarget = heightDp.coerceIn(248.dp, 350.dp)
                                if (abs(targetSheetHeight.value - newTarget.value) > 4f) {
                                    targetSheetHeight = newTarget
                                }
                            }
                        )
                    }
                },
                sheetPeekHeight = sheetPeekHeight,
                sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                sheetBackgroundColor = AppDisabled,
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

                    LaunchedEffect(scrollMessageId) {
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
