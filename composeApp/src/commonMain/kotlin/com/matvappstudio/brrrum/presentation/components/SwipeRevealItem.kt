package com.matvappstudio.brrrum.presentation.components

import brrrum.composeapp.generated.resources.*
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SwipeRevealItem(
    modifier: Modifier = Modifier,
    revealRatio: Float = 0.65f,
    enabled: Boolean = true,
    autoDemo: Boolean = false,
    endContent: @Composable (RowScope.() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val offset = remember { Animatable(0f) }

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth()
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val revealWidthPx = widthPx * revealRatio
        val revealWidthDp = with(density) { revealWidthPx.toDp() }

        LaunchedEffect(revealWidthPx) {
            snapshotFlow { offset.value <= -revealWidthPx + 0.5f }
                .distinctUntilChanged()
                .collect { isOpened ->
                    if (isOpened) {
                        delay(2000)
                        scope.launch {
                            offset.animateTo(0f, tween(300))
                        }
                    }
                }
        }

        if (autoDemo) {
            LaunchedEffect(Unit) {
                delay(500)
                offset.animateTo(-revealWidthPx, tween(400))
                delay(50)
                offset.animateTo(0f, tween(400))
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .draggable(
                    enabled = enabled && endContent != null,
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        val newOffset = (offset.value + delta).coerceIn(-revealWidthPx, 0f)
                        scope.launch { offset.snapTo(newOffset) }
                    },
                    onDragStopped = { velocity ->
                        val target = if (velocity < -500 || offset.value < -revealWidthPx / 2) {
                            -revealWidthPx
                        } else {
                            0f
                        }
                        scope.launch {
                            offset.animateTo(target, tween(300))
                        }
                    }
                )
        ) {
            if (endContent != null && enabled) {
                Row(
                    modifier = Modifier
                        .matchParentSize()
                        .align(Alignment.CenterEnd),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    Row(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(revealWidthDp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        endContent()
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset {
                        IntOffset(
                            x = offset.value.roundToInt(),
                            y = 0
                        )
                    }
            ) {
                content()
            }
        }
    }
}


