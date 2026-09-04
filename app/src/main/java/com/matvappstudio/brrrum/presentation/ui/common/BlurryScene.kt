package com.matvappstudio.brrrum.presentation.ui.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Manager that coordinates blur requests and provides a sharp layer for overlays.
 */
class BlurManager(private val currentBlur: MutableState<Dp>) {
    private val requesters = mutableStateListOf<Any>()
    
    // A list of composables that should be rendered on the sharp layer
    val overlays = mutableStateListOf<@Composable () -> Unit>()

    fun requestBlur(source: Any) {
        if (!requesters.contains(source)) {
            requesters.add(source)
            updateBlur()
        }
    }

    fun releaseBlur(source: Any) {
        requesters.remove(source)
        updateBlur()
    }

    private fun updateBlur() {
        currentBlur.value = if (requesters.isNotEmpty()) 16.dp else 0.dp
    }
}

val LocalBlurManager = compositionLocalOf<BlurManager> {
    error("No BlurManager provided. Wrap your screen in BlurryScene.")
}

@Composable
fun BlurryScene(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val blurAmount = remember { mutableStateOf(0.dp) }
    val manager = remember { BlurManager(blurAmount) }

    CompositionLocalProvider(LocalBlurManager provides manager) {
        Box(modifier = modifier.fillMaxSize()) {
            // LAYER 1: The main content (gets blurred)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .blur(blurAmount.value)
            ) {
                content()
            }

            // LAYER 2: The sharp overlay layer (never blurred)
            manager.overlays.forEach { overlay ->
                overlay()
            }
        }
    }
}
