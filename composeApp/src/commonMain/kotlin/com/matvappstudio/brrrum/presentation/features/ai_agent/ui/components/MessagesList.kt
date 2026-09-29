package com.matvappstudio.brrrum.presentation.features.ai_agent.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.domain.model.ChatMessage
import com.matvappstudio.brrrum.domain.model.ChatOption
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight

@Composable
fun MessagesLazyColumn(
    messages: List<ChatMessage>,
    listState: LazyListState,
    bottomPadding: Dp,
    animationDurationMillis: Int = 600,
    isEngineRunning: Boolean = false,
    liveCoolantTemp: Float = 0f,
    isSubmitting: Boolean = false,
    onOptionClick: (ChatOption) -> Unit,
    onStopClick: (Long) -> Unit,
    onViewAnalysisClick: (Long) -> Unit,
    onOpenPreSale: (Long) -> Unit,
    onRetryClick: (Long) -> Unit
) {
    val toolbarHeight = FullToolbarHeight

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        reverseLayout = true,
        contentPadding = PaddingValues(
            start = 8.dp,
            end = 16.dp,
            top = toolbarHeight + 16.dp,
            bottom = bottomPadding + 16.dp
        )
    ) {
        itemsIndexed(
            items = messages,
            key = { _, item -> item.id }
        ) { index, message ->
            val isNewestMessage = (index == 0)
            val msgAbove = if (index < messages.size - 1) messages.getOrNull(index + 1) else null
            val msgBelow = if (index > 0) messages.getOrNull(index - 1) else null

            Box(
                modifier = Modifier.animateItem(
                    fadeInSpec = tween(animationDurationMillis, easing = FastOutSlowInEasing),
                    placementSpec = spring(
                        stiffness = Spring.StiffnessLow,
                        visibilityThreshold = IntOffset.VisibilityThreshold
                    ),
                    fadeOutSpec = tween(animationDurationMillis / 2)
                )
            ) {
                ChatMessageItem(
                    message = message,
                    isNewestMessage = isNewestMessage,
                    animationDurationMillis = animationDurationMillis,
                    msgAbove = msgAbove,
                    msgBelow = msgBelow,
                    messages = messages,
                    isEngineRunning = isEngineRunning,
                    liveCoolantTemp = liveCoolantTemp,
                    isSubmitting = isSubmitting,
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
