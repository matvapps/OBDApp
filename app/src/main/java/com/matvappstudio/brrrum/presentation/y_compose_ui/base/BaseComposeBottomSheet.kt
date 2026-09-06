package com.matvappstudio.brrrum.presentation.y_compose_ui.base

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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AnimatedEllipseHandle
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.BottomSheetWave
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.LocalBlurManager
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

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
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val statusBarHeightPx = with(density) { statusBarHeight.toPx() }

    val hiddenAnchor = screenHeightPx
    val collapsedAnchor = screenHeightPx - peekHeightPx
    val expandedAnchor = statusBarHeightPx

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

                val isExpanded = offset.value <= expandedAnchor + 5f && !offset.isRunning

                if (isExpanded) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(statusBarHeight)
                            .background(Color(0xFF2C3735))
                    )
                }

                CompositionLocalProvider(LocalDialogController provides dialogController) {
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(0, offset.value.roundToInt()) }
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .draggable(
                                orientation = Orientation.Vertical,
                                state = rememberDraggableState { delta ->
                                    val newOffset = (offset.value + delta).coerceIn(expandedAnchor, hiddenAnchor)
                                    scope.launch { offset.snapTo(newOffset) }
                                },
                                onDragStopped = { velocity ->
                                    scope.launch {
                                        val target = when {
                                            velocity < -500 -> expandedAnchor
                                            velocity > 500 -> {
                                                if (offset.value < collapsedAnchor - 20f) {
                                                    collapsedAnchor
                                                } else {
                                                    hiddenAnchor
                                                }
                                            }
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
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = if (isExpanded) 0.dp else 60.dp)
                                .background(Color(0xFF2C3735))
                        )

                        if (!isExpanded) {
                            BottomSheetWave(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(94.dp)
                            )
                        }

                        Column(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedEllipseHandle(
                                    play = isExpanded,
                                    modifier = Modifier.size(49.dp, 10.dp)
                                )
                            }
                            content()
                        }
                    }
                }
            }
        }
    }

    // Use SideEffect to keep the overlays list updated with the current sheetContent
    DisposableEffect(sheetContent) {
        blurManager.overlays.add(sheetContent)
        onDispose {
            blurManager.overlays.remove(sheetContent)
        }
    }

    DisposableEffect(Unit) {
        scope.launch {
            offset.animateTo(collapsedAnchor, tween(400))
        }
        onDispose {
            blurManager.releaseBlur(requesterId)
        }
    }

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
