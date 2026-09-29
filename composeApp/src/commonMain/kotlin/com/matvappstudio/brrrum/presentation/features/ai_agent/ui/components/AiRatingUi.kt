package com.matvappstudio.brrrum.presentation.features.ai_agent.ui.components

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.model.ChatMessage
import com.matvappstudio.brrrum.domain.model.MessageSender
import com.matvappstudio.brrrum.domain.model.MessageStatus
import com.matvappstudio.brrrum.presentation.theme.AppGreen
import com.matvappstudio.brrrum.presentation.theme.AppGreenBrush
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppOrangeBrush
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppRedBrush
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppYellow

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

fun getMessageNodeColor(message: ChatMessage, isSessionCompleted: Boolean, isPreSaleCompleted: Boolean = false): Color {
    if (message.analysisType == AnalysisWorkflow.PRE_SALE) {
        return if (isPreSaleCompleted) {
            AppGreen
        } else {
            AppYellow
        }
    }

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
