package com.matvappstudio.brrrum.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.presentation.theme.AppBackground
import com.matvappstudio.brrrum.utils.PlatformUtils
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeSourceSelection
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource

val LocalBlurManager = staticCompositionLocalOf<BlurManager> {
    error("No BlurManager provided")
}

class BlurManager {
    val overlays = mutableStateListOf<@Composable () -> Unit>()
    private val requesters = mutableStateMapOf<Any, Unit>()

    val isBlurEnabled: Boolean
        get() = requesters.isNotEmpty()

    fun requestBlur(requester: Any) {
        requesters[requester] = Unit
    }

    fun releaseBlur(requester: Any) {
        requesters.remove(requester)
    }
}

@Composable
fun BlurryScene(
    content: @Composable () -> Unit
) {
    val blurManager = remember { BlurManager() }
    val hazeState = remember { HazeState() }
    val isPreview = LocalInspectionMode.current

    CompositionLocalProvider(LocalBlurManager provides blurManager) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (isPreview) Modifier
                        else Modifier.hazeSource(hazeState)
                    )
            ) {
                content()
            }

            if (blurManager.isBlurEnabled && !isPreview) {
                if (PlatformUtils.isBlurSupported()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .hazeBlur(
                                input = HazeInput.Sources(
                                    state = hazeState,
                                    selection = HazeSourceSelection.All
                                ),
                                style = HazeBlurStyle {
                                    blurRadius(15.dp)
                                }
                            )
                            .hazeSource(hazeState) // Allows nesting blur
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(AppBackground.copy(alpha = 0.65f))
                    )
                }
            }

            blurManager.overlays.forEach { overlay ->
                overlay()
            }
        }
    }
}

