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
    val state = rememberDeviceOrientationState()
    val requiredState = remember(state.value) {
        mutableStateOf(
            if (state.value == DeviceOrientationState.PORTRAIT) RequiredOrientation.PORTRAIT
            else RequiredOrientation.LANDSCAPE
        )
    }
    requiredState.value = if (state.value == DeviceOrientationState.PORTRAIT) RequiredOrientation.PORTRAIT else RequiredOrientation.LANDSCAPE
    return requiredState
}

@Composable
actual fun rememberDeviceOrientationState(): State<DeviceOrientationState> {
    val context = LocalContext.current
    val orientationState = remember { mutableStateOf(DeviceOrientationState.PORTRAIT) }

    DisposableEffect(context) {
        val listener = object : OrientationEventListener(context) {
            override fun onOrientationChanged(orientation: Int) {
                if (orientation == ORIENTATION_UNKNOWN) return
                
                val newState = when (orientation) {
                    in 45..135 -> DeviceOrientationState.LANDSCAPE_RIGHT
                    in 225..315 -> DeviceOrientationState.LANDSCAPE_LEFT
                    else -> DeviceOrientationState.PORTRAIT
                }
                
                if (orientationState.value != newState) {
                    orientationState.value = newState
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
