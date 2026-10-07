package com.matvappstudio.brrrum.presentation.features.ai_agent.ui.components

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.model.ChatMessage
import com.matvappstudio.brrrum.domain.model.ChatStepId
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

fun parseRatingFromString(rawText: String?): AiRating {
    if (rawText.isNullOrBlank()) return AiRating.GOOD
    val text = rawText.uppercase()

    // 1. Regex search for RATING tag with any separator (:, -, space)
    val ratingMatchRegex = Regex("RATING[:\\-\\s]+([A-Z]+)", RegexOption.IGNORE_CASE)
    val match = ratingMatchRegex.find(text)
    if (match != null) {
        val keyword = match.groupValues[1]
        return when {
            keyword.contains("CRIT") -> AiRating.CRITICAL
            keyword.contains("WARN") -> AiRating.WARNING
            keyword.contains("PERF") -> AiRating.PERFECT
            keyword.contains("GOOD") -> AiRating.GOOD
            else -> AiRating.GOOD
        }
    }

    // 2. Direct string contains checks for common formats
    return when {
        text.contains("[RATING: CRITICAL]") || text.contains("RATING: CRITICAL") || text.contains("RATING-CRITICAL") || text.contains("RATING - CRITICAL") || text.contains("RATING:CRITICAL") -> AiRating.CRITICAL
        text.contains("[RATING: WARNING]") || text.contains("RATING: WARNING") || text.contains("RATING-WARNING") || text.contains("RATING - WARNING") || text.contains("RATING:WARNING") -> AiRating.WARNING
        text.contains("[RATING: PERFECT]") || text.contains("RATING: PERFECT") || text.contains("RATING-PERFECT") || text.contains("RATING - PERFECT") || text.contains("RATING:PERFECT") -> AiRating.PERFECT
        text.contains("[RATING: GOOD]") || text.contains("RATING: GOOD") || text.contains("RATING-GOOD") || text.contains("RATING - GOOD") || text.contains("RATING:GOOD") -> AiRating.GOOD
        else -> AiRating.GOOD
    }
}

fun getMessageRating(message: ChatMessage): AiRating {
    if (message.status == MessageStatus.FAILED) return AiRating.CRITICAL
    if (message.status == MessageStatus.ANALYZING) return AiRating.WARNING

    val text = message.fullAnalysis ?: message.text
    val rating = parseRatingFromString(text)
    val upper = text.uppercase()

    if (upper.contains("RATING") || upper.contains("CRIT") || upper.contains("WARN")) {
        return rating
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

    if (message.stepId == ChatStepId.ASK_ADD_DTC || message.stepId == ChatStepId.DTC_SELECTION) {
        return AppTeal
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
