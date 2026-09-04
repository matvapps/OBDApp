package com.matvappstudio.brrrum.presentation.ui.common.base

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.matvappstudio.brrrum.presentation.ui.common.LocalBlurManager
import com.matvappstudio.brrrum.presentation.ui.theme.AppTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * KMP-friendly Overlay BottomSheet using the Portal pattern.
 * It renders itself on a sharp layer above the blur.
 */
@Composable
fun BaseComposeBottomSheet(
    onDismissRequest: () -> Unit,
    peekHeight: Dp = 400.dp,
    hasBlur: Boolean = true,
    hasDim: Boolean = true,
    content: @Composable () -> Unit
) {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val blurManager = LocalBlurManager.current
    val requesterId = remember { Any() }

    val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }
    val peekHeightPx = with(density) { peekHeight.toPx() }

    val hiddenAnchor = screenHeightPx
    val collapsedAnchor = screenHeightPx - peekHeightPx
    val expandedAnchor = 0f

    val offset = remember { Animatable(hiddenAnchor) }

    val closeWithAnimation = {
        scope.launch {
            offset.animateTo(hiddenAnchor, tween(300))
            blurManager.releaseBlur(requesterId)
            onDismissRequest()
        }
    }

    val dialogController = remember {
        object : DialogController {
            override fun dismiss() {
                closeWithAnimation()
            }
        }
    }

    // The Portal Content
    val sheetContent = @Composable {
        BackHandler(enabled = offset.value < hiddenAnchor - 10f) {
            closeWithAnimation()
        }

        AppTheme {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(1000f)
            ) {
                // Background Layer (Dimming)
                val alpha = ((hiddenAnchor - offset.value) / screenHeightPx).coerceIn(0f, 0.5f)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = if (hasDim) alpha else 0f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            closeWithAnimation()
                        }
                )

                // Sheet Content
                CompositionLocalProvider(LocalDialogController provides dialogController) {
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(0, offset.value.roundToInt()) }
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                            .background(MaterialTheme.colors.surface)
                            .draggable(
                                orientation = Orientation.Vertical,
                                state = rememberDraggableState { delta ->
                                    val newOffset = (offset.value + delta).coerceIn(expandedAnchor, hiddenAnchor)
                                    scope.launch { offset.snapTo(newOffset) }
                                },
                                onDragStopped = { velocity ->
                                    scope.launch {
                                        val target = when {
                                            velocity > 500 -> hiddenAnchor
                                            velocity < -500 -> expandedAnchor
                                            offset.value > (hiddenAnchor + collapsedAnchor) / 2 -> hiddenAnchor
                                            offset.value > (collapsedAnchor + expandedAnchor) / 2 -> collapsedAnchor
                                            else -> expandedAnchor
                                        }
                                        offset.animateTo(target, tween(300))
                                        if (target == hiddenAnchor) {
                                            onDismissRequest()
                                        }
                                    }
                                }
                            )
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Handle
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    Modifier
                                        .size(45.dp, 4.dp)
                                        .background(Color.Gray.copy(alpha = 0.5f), RoundedCornerShape(2.dp))
                                )
                            }
                            content()
                        }
                    }
                }
            }
        }
    }

    // Portal lifecycle
    DisposableEffect(Unit) {
        blurManager.overlays.add(sheetContent)
        scope.launch {
            offset.animateTo(collapsedAnchor, tween(400))
        }
        onDispose {
            blurManager.overlays.remove(sheetContent)
            blurManager.releaseBlur(requesterId)
        }
    }

    // Coordinate blur
    LaunchedEffect(offset.value, hasBlur) {
        if (hasBlur) {
            val isVisiblyOpen = offset.value < hiddenAnchor - 10f
            if (isVisiblyOpen) {
                blurManager.requestBlur(requesterId)
            } else {
                blurManager.releaseBlur(requesterId)
            }
        }
    }
}
