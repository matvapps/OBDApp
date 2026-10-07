package com.matvappstudio.brrrum.presentation.features.ai_agent.ui.components

import androidx.compose.runtime.Composable
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ai_agent_ask_add_dtc
import brrrum.composeapp.generated.resources.ai_agent_ask_add_freeze_frame
import brrrum.composeapp.generated.resources.ai_agent_select_analysis
import brrrum.composeapp.generated.resources.ai_agent_select_car
import brrrum.composeapp.generated.resources.ai_agent_select_dtcs
import brrrum.composeapp.generated.resources.ai_agent_select_duration
import brrrum.composeapp.generated.resources.ai_agent_select_pids
import brrrum.composeapp.generated.resources.ai_agent_select_session
import brrrum.composeapp.generated.resources.presale_car_passport_title
import brrrum.composeapp.generated.resources.presale_engine_warming_up_format
import brrrum.composeapp.generated.resources.presale_prepare_title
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
    if (message.stepId == ChatStepId.ASK_ADD_DTC || message.stepId == ChatStepId.DTC_SELECTION) {
        return false
    }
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
        ChatStepId.LIST_ANALYSIS -> stringResource(Res.string.ai_agent_select_analysis)
        ChatStepId.CAR_SELECTION -> stringResource(Res.string.ai_agent_select_car)
        ChatStepId.SESSION_SELECTION -> stringResource(Res.string.ai_agent_select_session)
        ChatStepId.ANALYSIS_DURATION -> stringResource(Res.string.ai_agent_select_duration)
        ChatStepId.DTC_SELECTION -> stringResource(Res.string.ai_agent_select_dtcs)
        ChatStepId.INPUT_DATA_SELECTION -> stringResource(Res.string.ai_agent_select_pids)
        ChatStepId.ASK_ADD_DTC -> stringResource(Res.string.ai_agent_ask_add_dtc)
        ChatStepId.ASK_ADD_FREEZE_FRAME -> stringResource(Res.string.ai_agent_ask_add_freeze_frame)
        ChatStepId.VIN_SCAN_PROMPT -> stringResource(Res.string.presale_car_passport_title)
        ChatStepId.WAIT_FOR_TEMP -> stringResource(Res.string.presale_engine_warming_up_format, "70")
        ChatStepId.PREPARE_TO_DRIVE -> stringResource(Res.string.presale_prepare_title)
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
    return message.text.cleanRatingTag().ifBlank { "Selected" }
}

fun String.cleanRatingTag(): String {
    return this
        .replace(Regex("\\[?\\s*RATING[:\\-\\s]+(PERFECT|GOOD|WARNING|CRITICAL|CRITICAl)\\s*]?", RegexOption.IGNORE_CASE), "")
        .replace(Regex("\\[?\\s*(PERFECT|GOOD|WARNING|CRITICAL|CRITICAl)\\s*]", RegexOption.IGNORE_CASE), "")
        .trim()
}
