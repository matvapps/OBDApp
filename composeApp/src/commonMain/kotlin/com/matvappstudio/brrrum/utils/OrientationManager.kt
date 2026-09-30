package com.matvappstudio.brrrum.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import com.matvappstudio.brrrum.presentation.features.presale.models.RequiredOrientation

enum class DeviceOrientationState {
    PORTRAIT,
    LANDSCAPE_LEFT,
    LANDSCAPE_RIGHT
}

@Composable
expect fun rememberDeviceOrientation(): State<RequiredOrientation>

@Composable
expect fun rememberDeviceOrientationState(): State<DeviceOrientationState>
