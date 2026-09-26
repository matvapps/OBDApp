package com.matvappstudio.brrrum.utils

import android.view.OrientationEventListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.matvappstudio.brrrum.presentation.features.presale.models.RequiredOrientation

@Composable
actual fun rememberDeviceOrientation(): State<RequiredOrientation> {
    val context = LocalContext.current
    val orientationState = remember { mutableStateOf(RequiredOrientation.PORTRAIT) }

    DisposableEffect(context) {
        val listener = object : OrientationEventListener(context) {
            override fun onOrientationChanged(orientation: Int) {
                if (orientation == ORIENTATION_UNKNOWN) return
                
                // Detect landscape (left or right) and portrait
                val newOrientation = when (orientation) {
                    in 45..135 -> RequiredOrientation.LANDSCAPE // Landscape Right
                    in 225..315 -> RequiredOrientation.LANDSCAPE // Landscape Left
                    else -> RequiredOrientation.PORTRAIT
                }
                
                if (orientationState.value != newOrientation) {
                    orientationState.value = newOrientation
                }
            }
        }
        
        if (listener.canDetectOrientation()) {
            listener.enable()
        }

        onDispose {
            listener.disable()
        }
    }

    return orientationState
}
