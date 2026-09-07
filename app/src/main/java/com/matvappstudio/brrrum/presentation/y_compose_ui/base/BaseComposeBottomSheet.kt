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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.ui.geometry.Offset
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
    isWrapContent: Boolean = false,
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

    var contentHeightPx by remember { mutableFloatStateOf(0f) }

    val hiddenAnchor = screenHeightPx
    val expandedAnchor = statusBarHeightPx
    
    val collapsedAnchor = if (isWrapContent && contentHeightPx > 0) {
        (screenHeightPx - contentHeightPx.coerceAtMost(peekHeightPx)).coerceIn(statusBarHeightPx, hiddenAnchor)
    } else {
        (screenHeightPx - peekHeightPx).coerceIn(statusBarHeightPx, hiddenAnchor)
    }

    val offset = remember { Animatable(hiddenAnchor) }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                if (delta < 0 && offset.value > expandedAnchor) {
                    scope.launch {
                        offset.snapTo((offset.value + delta).coerceIn(expandedAnchor, hiddenAnchor))
                    }
                    return Offset(0f, delta)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                val delta = available.y
                if (delta > 0 && offset.value < hiddenAnchor) {
                    scope.launch {
                        offset.snapTo((offset.value + delta).coerceIn(expandedAnchor, hiddenAnchor))
                    }
                    return Offset(0f, delta)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (offset.value > expandedAnchor && offset.value < hiddenAnchor) {
                    val velocity = available.y
                    scope.launch {
                        val target = when {
                            velocity < -500 -> { // Свайп вгору
                                if (offset.value < collapsedAnchor + 10f) expandedAnchor else collapsedAnchor
                            }
                            velocity > 500 -> { // Свайп вниз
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
                        if (target == hiddenAnchor) onDismissRequest()
                    }
                    return available
                }
                return Velocity.Zero
            }
        }
    }
    
    val isFullScreen = offset.value <= statusBarHeightPx + 5f && !offset.isRunning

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

                if (isFullScreen) {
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
                            .nestedScroll(nestedScrollConnection)
                            .draggable(
                                orientation = Orientation.Vertical,
                                state = rememberDraggableState { delta ->
                                    val newOffset = (offset.value + delta).coerceIn(expandedAnchor, hiddenAnchor)
                                    scope.launch { offset.snapTo(newOffset) }
                                },
                                onDragStopped = { velocity ->
                                    scope.launch {
                                        val target = when {
                                            velocity < -500 -> {
                                                if (offset.value < collapsedAnchor + 10f) expandedAnchor else collapsedAnchor
                                            }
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
                                .matchParentSize()
                                .padding(top = if (isFullScreen) 0.dp else 60.dp)
                                .background(Color(0xFF2C3735))
                        )

                        if (!isFullScreen) {
                            BottomSheetWave(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(94.dp)
                            )
                        }

                        Column(
                            modifier = (if (isWrapContent) Modifier.wrapContentHeight() else Modifier.fillMaxSize())
                                .onGloballyPositioned {
                                    contentHeightPx = it.size.height.toFloat()
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedEllipseHandle(
                                    play = isFullScreen,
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
            // Animate to peek height initially, then LaunchedEffect will adjust if wrap content is smaller
            offset.animateTo(collapsedAnchor, tween(400))
        }
        onDispose {
            blurManager.releaseBlur(requesterId)
        }
    }

    // Adjust offset for wrap content after measurement
    LaunchedEffect(collapsedAnchor) {
        if (isWrapContent && offset.value > collapsedAnchor && offset.value < hiddenAnchor) {
            offset.animateTo(collapsedAnchor, tween(300))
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
