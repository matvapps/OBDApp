package com.matvappstudio.brrrum.presentation.features.ai_agent.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.model.ChatMessage
import com.matvappstudio.brrrum.domain.model.ChatOption
import com.matvappstudio.brrrum.domain.model.ChatStepId
import com.matvappstudio.brrrum.domain.model.MessageSender
import com.matvappstudio.brrrum.domain.model.MessageStatus
import org.koin.compose.koinInject
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.cards.ConfirmAnalysisCard
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.cards.PrepareToDriveCard
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.cards.StartEngineCard
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.cards.VinScanPromptCard
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.cards.WaitForTempCard
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.messages.AgentMessage
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.messages.SystemMessage
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.messages.UserMessage
import com.matvappstudio.brrrum.presentation.theme.AppTeal

@Composable
fun ChatMessageItem(
    message: ChatMessage,
    isNewestMessage: Boolean,
    animationDurationMillis: Int = 600,
    msgAbove: ChatMessage? = null,
    msgBelow: ChatMessage? = null,
    messages: List<ChatMessage> = emptyList(),
    isEngineRunning: Boolean = false,
    liveCoolantTemp: Float = 0f,
    isSubmitting: Boolean = false,
    onOptionClick: (ChatOption) -> Unit,
    onStopClick: (Long) -> Unit,
    onViewAnalysisClick: (Long) -> Unit,
    onOpenPreSale: (Long) -> Unit,
    onRetryClick: (Long) -> Unit
) {
    if (message.sender == MessageSender.SYSTEM) {
        SystemMessage(message)
        return
    }

    val messageIndex = messages.indexOfFirst { it.id == message.id }
    val hasUserRespondedAfter = messageIndex >= 0 && messages.take(messageIndex).any { it.sender == MessageSender.USER }

    val isButtonsEnabled =
        isNewestMessage && message.status != MessageStatus.COMPLETED && message.status != MessageStatus.FAILED && !isSubmitting && !hasUserRespondedAfter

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
                    onOpenPreSale = onOpenPreSale,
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

    val hasLineAbove = remember(message, msgAbove, isStartMessage, messages) {
        !isStartMessage && shouldConnectMessages(message, msgAbove, messages)
    }
    val hasLineBelow = remember(message, msgBelow, isEndMessage, messages) {
        !isEndMessage && shouldConnectMessages(message, msgBelow, messages)
    }

    val prefs: PrefsRepo = koinInject()
    val preSaleSessionAbove = remember(msgAbove?.analysisSessionId, prefs) {
        msgAbove?.let { if (it.analysisType == AnalysisWorkflow.PRE_SALE) prefs.getPresaleSession(it.analysisSessionId) else null }
    }
    val preSaleSessionBelow = remember(msgBelow?.analysisSessionId, prefs) {
        msgBelow?.let { if (it.analysisType == AnalysisWorkflow.PRE_SALE) prefs.getPresaleSession(it.analysisSessionId) else null }
    }
    val preSaleSessionCurrent = remember(message.analysisSessionId, prefs) {
        if (message.analysisType == AnalysisWorkflow.PRE_SALE) prefs.getPresaleSession(message.analysisSessionId) else null
    }

    val isPreSaleCompletedCurrent = preSaleSessionCurrent != null && preSaleSessionCurrent.stepIndex >= 12
    val isPreSaleCompletedAbove = preSaleSessionAbove != null && preSaleSessionAbove.stepIndex >= 12
    val isPreSaleCompletedBelow = preSaleSessionBelow != null && preSaleSessionBelow.stepIndex >= 12

    val colorCurrent = remember(message, isSessionCompleted, isPreSaleCompletedCurrent) {
        getMessageNodeColor(message, isSessionCompleted, isPreSaleCompletedCurrent)
    }
    val colorAbove = remember(msgAbove, isSessionCompleted, isPreSaleCompletedAbove) {
        msgAbove?.let { getMessageNodeColor(it, isSessionCompleted, isPreSaleCompletedAbove) } ?: colorCurrent
    }
    val colorBelow = remember(msgBelow, isSessionCompleted, isPreSaleCompletedBelow) {
        msgBelow?.let { getMessageNodeColor(it, isSessionCompleted, isPreSaleCompletedBelow) } ?: colorCurrent
    }

    val nodeFillColor = when {
        message.status == MessageStatus.COMPLETED && message.analysisType != null -> colorCurrent
        isSessionCompleted && isOrangeNode -> getMessageRating(message).getColor()
        isSessionCompleted -> AppTeal
        else -> Color.Transparent
    }

    val nodeBorderColor = colorCurrent

    val animatedFillColor by animateColorAsState(
        targetValue = nodeFillColor,
        animationSpec = tween(animationDurationMillis, easing = FastOutSlowInEasing)
    )
    val animatedBorderColor by animateColorAsState(
        targetValue = nodeBorderColor,
        animationSpec = tween(animationDurationMillis, easing = FastOutSlowInEasing)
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
                animationSpec = tween(animationDurationMillis, easing = FastOutSlowInEasing)
            )
            val lineAlphaBelow by animateFloatAsState(
                targetValue = if (hasLineBelow) 1f else 0f,
                animationSpec = tween(animationDurationMillis, easing = FastOutSlowInEasing)
            )

            var nodeScale by remember { mutableStateOf(0f) }
            LaunchedEffect(Unit) {
                nodeScale = 1f
            }
            val animatedNodeScale by animateFloatAsState(
                targetValue = nodeScale,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessVeryLow
                )
            )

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
                            onOpenPreSale = onOpenPreSale,
                            onRetryClick = onRetryClick
                        )
                    }
                }
            }
        }
    }
}
