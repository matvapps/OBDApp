package com.matvappstudio.brrrum.presentation.features.ai_agent.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.model.ChatMessage
import com.matvappstudio.brrrum.domain.model.ChatOption
import com.matvappstudio.brrrum.domain.model.ChatStepId
import com.matvappstudio.brrrum.domain.model.MessageSender
import com.matvappstudio.brrrum.domain.model.MessageStatus
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.cards.ConfirmAnalysisCard
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.cards.PrepareToDriveCard
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.cards.StartEngineCard
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.cards.VinScanPromptCard
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.cards.WaitForTempCard
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.messages.AgentMessage
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.messages.SystemMessage
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.messages.UserMessage
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import org.koin.compose.koinInject

@Composable
fun ChatMessageItem(
    message: ChatMessage,
    isNewestMessage: Boolean,
    msgBelow: ChatMessage? = null,
    hasUserRespondedAfter: Boolean = false,
    isSessionCompleted: Boolean = false,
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

    val isEndMessage = remember(message) { isAnalysisEndMessage(message) }

    val hasLineBelow = remember(message, msgBelow, isEndMessage) {
        !isEndMessage && shouldConnectMessages(message, msgBelow)
    }

    val hasPreSale = message.analysisType == AnalysisWorkflow.PRE_SALE ||
            msgBelow?.analysisType == AnalysisWorkflow.PRE_SALE

    val prefs: PrefsRepo? = if (hasPreSale) koinInject() else null

    val isPreSaleCompletedCurrent = remember(message.analysisSessionId, prefs) {
        if (message.analysisType == AnalysisWorkflow.PRE_SALE && prefs != null) {
            val session = prefs.getPresaleSession(message.analysisSessionId)
            session != null && session.stepIndex >= 12
        } else false
    }
    val isPreSaleCompletedBelow = remember(msgBelow?.analysisSessionId, prefs) {
        if (msgBelow?.analysisType == AnalysisWorkflow.PRE_SALE && prefs != null) {
            val session = prefs.getPresaleSession(msgBelow.analysisSessionId)
            session != null && session.stepIndex >= 12
        } else false
    }

    val colorCurrent = remember(message, isSessionCompleted, isPreSaleCompletedCurrent) {
        getMessageNodeColor(message, isSessionCompleted, isPreSaleCompletedCurrent)
    }
    val colorBelow = remember(msgBelow, isSessionCompleted, isPreSaleCompletedBelow) {
        msgBelow?.let { getMessageNodeColor(it, isSessionCompleted, isPreSaleCompletedBelow) } ?: colorCurrent
    }

    val nodeFillColor = when {
        message.analysisType == AnalysisWorkflow.PRE_SALE -> if (isPreSaleCompletedCurrent) colorCurrent else Color.Transparent
        message.stepId == ChatStepId.ASK_ADD_DTC || message.stepId == ChatStepId.DTC_SELECTION -> Color.Transparent
        message.status == MessageStatus.COMPLETED && message.analysisType != null -> colorCurrent
        isSessionCompleted && isOrangeNode -> getMessageRating(message).getColor()
        isSessionCompleted -> AppTeal
        else -> Color.Transparent
    }

    val nodeBorderColor = colorCurrent

    val brushBelow = remember(colorCurrent, colorBelow) {
        if (colorCurrent == colorBelow) SolidColor(colorCurrent)
        else Brush.verticalGradient(listOf(colorCurrent, colorBelow))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                if (hasLineBelow) {
                    val lineX = 14.5.dp.toPx()
                    val nodeTop = 14.dp.toPx()
                    drawLine(
                        brush = brushBelow,
                        start = Offset(x = lineX, y = nodeTop),
                        end = Offset(x = lineX, y = size.height),
                        strokeWidth = 2.dp.toPx(),
                        alpha = 0.5f
                    )
                }
            },
        verticalAlignment = Alignment.Top
    ) {
        // Timeline node on the left
        Box(
            modifier = Modifier.width(28.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .border(BorderStroke(2.dp, nodeBorderColor.copy(alpha = 0.5f)), CircleShape)
                    .background(nodeFillColor.copy(alpha = 0.7f))
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Message Card on the right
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
