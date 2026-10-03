package com.matvappstudio.brrrum.presentation.base

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.matvappstudio.brrrum.presentation.components.LocalBlurManager
import com.matvappstudio.brrrum.presentation.theme.AppTheme
import com.matvappstudio.brrrum.utils.KmpBackHandler
import kotlinx.coroutines.delay

@Composable
fun BaseComposeDialog(
    onDismissRequest: () -> Unit,
    hasBlur: Boolean = false,
    hasDim: Boolean = false,
    isBottomDialog: Boolean = false,
    content: @Composable () -> Unit
) {
    val blurManager = LocalBlurManager.current
    val requesterId = remember { Any() }
    var visible by remember { mutableStateOf(false) }

    val dismissWithAnimation: () -> Unit = {
        visible = false
    }

    val dialogController = remember {
        object : DialogController {
            override fun dismiss() {
                dismissWithAnimation()
            }
        }
    }

    val dialogContent = @Composable {
        KmpBackHandler(enabled = visible) {
            dismissWithAnimation()
        }

        AppTheme {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(1000f),
                contentAlignment = if (isBottomDialog) Alignment.BottomCenter else Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (hasDim) Color.Black.copy(alpha = 0.45f)
                            else Color.Transparent
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            dismissWithAnimation()
                        }
                )

                CompositionLocalProvider(LocalDialogController provides dialogController) {
                    AnimatedVisibility(
                        visible = visible,
                        enter = if (isBottomDialog) {
                            fadeIn(animationSpec = tween(300, easing = FastOutSlowInEasing)) +
                                    scaleIn(
                                        initialScale = 0.9f,
                                        animationSpec = tween(300, easing = FastOutSlowInEasing)
                                    )
                        } else {
                            fadeIn(animationSpec = tween(300, easing = FastOutSlowInEasing)) +
                                    scaleIn(
                                        initialScale = 0.5f,
                                        animationSpec = tween(300, easing = FastOutSlowInEasing)
                                    )
                        },
                        exit = fadeOut(animationSpec = tween(300, easing = FastOutSlowInEasing)) +
                                scaleOut(
                                    targetScale = 0.5f,
                                    animationSpec = tween(300, easing = FastOutSlowInEasing)
                                )
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = if (isBottomDialog) 0.dp else 16.dp)
                                .clip(
                                    if (isBottomDialog) {
                                        RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                                    } else {
                                        RoundedCornerShape(19.dp)
                                    }
                                )
                                .background(MaterialTheme.colors.surface)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {}
                        ) {
                            content()
                        }
                    }
                }
            }
        }
    }

    if (blurManager != null) {
        DisposableEffect(dialogContent) {
            blurManager.overlays.add(dialogContent)
            onDispose {
                blurManager.overlays.remove(dialogContent)
            }
        }
    } else {
        dialogContent()
    }

    DisposableEffect(Unit) {
        visible = true
        onDispose {
            blurManager?.releaseBlur(requesterId)
        }
    }

    LaunchedEffect(visible, hasBlur) {
        if (visible && hasBlur) {
            blurManager?.requestBlur(requesterId)
        } else {
            blurManager?.releaseBlur(requesterId)
        }
    }

    LaunchedEffect(visible) {
        if (!visible) {
            delay(300)
            onDismissRequest()
        }
    }
}
