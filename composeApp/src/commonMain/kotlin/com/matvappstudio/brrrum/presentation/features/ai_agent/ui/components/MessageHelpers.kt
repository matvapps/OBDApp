package com.matvappstudio.brrrum.presentation.features.ai_agent.ui.components

import androidx.compose.runtime.Composable
import com.matvappstudio.brrrum.domain.model.ChatMessage
import com.matvappstudio.brrrum.domain.model.ChatStepId
import com.matvappstudio.brrrum.domain.model.MessageSender
import com.matvappstudio.brrrum.domain.model.MessageStatus
import com.matvappstudio.brrrum.utils.ResourceMapper
import org.jetbrains.compose.resources.stringResource

fun isAnalysisSessionMessage(message: ChatMessage?): Boolean {
    if (message == null) return false
    if (message.sender == MessageSender.SYSTEM) return false
    if (message.optionId == "btn_start_over" || message.optionId == "btn_analyze_history") return false
    if (message.status == MessageStatus.ANALYZING || message.analysisType != null) return true
    if (message.sender == MessageSender.AGENT && message.stepId == ChatStepId.LIST_ANALYSIS) return false
    return true
}

fun isAnalysisStartMessage(message: ChatMessage?): Boolean {
    if (message == null) return false
    return message.sender == MessageSender.USER && message.stepId == ChatStepId.LIST_ANALYSIS
}

fun isAnalysisEndMessage(message: ChatMessage?): Boolean {
    if (message == null) return false
    return message.analysisType != null && message.stepId == null
}

fun shouldConnectMessages(msg1: ChatMessage?, msg2: ChatMessage?, messages: List<ChatMessage> = emptyList()): Boolean {
    if (!isAnalysisSessionMessage(msg1) || !isAnalysisSessionMessage(msg2)) return false
    if (msg1 != null && msg2 != null) {
        if (msg1.analysisSessionId != 0L && msg2.analysisSessionId != 0L) {
            return msg1.analysisSessionId == msg2.analysisSessionId
        }
    }
    return true
}

fun isMessageInCompletedSession(
    message: ChatMessage,
    messages: List<ChatMessage>
): Boolean {
    val messageIndex = messages.indexOfFirst { it.id == message.id }
    if (messageIndex < 0) return false

    var startIndex = messageIndex
    while (startIndex > 0) {
        val prev = messages[startIndex - 1]
        if (prev.sender == MessageSender.SYSTEM || prev.optionId == "btn_start_over" || (prev.sender == MessageSender.USER && prev.stepId == ChatStepId.LIST_ANALYSIS)) {
            break
        }
        startIndex--
    }

    var endIndex = messageIndex
    while (endIndex < messages.size - 1) {
        val curr = messages[endIndex]
        if (curr.sender == MessageSender.SYSTEM || curr.optionId == "btn_start_over" || (curr.sender == MessageSender.USER && curr.stepId == ChatStepId.LIST_ANALYSIS)) {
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
fun getOptionText(message: ChatMessage): String {
    if (message.optionId != null) {
        val res = ResourceMapper.fromKey(message.optionId)
        if (res != null) return stringResource(res)
    }
    if (message.resId != null) return stringResource(message.resId)
    return message.text.ifBlank { "Selected" }
}
