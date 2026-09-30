package com.matvappstudio.brrrum.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.matvappstudio.brrrum.presentation.features.presale.models.RequiredOrientation

@Composable
actual fun rememberDeviceOrientation(): State<RequiredOrientation> {
    return remember { mutableStateOf(RequiredOrientation.PORTRAIT) }
}

@Composable
actual fun rememberDeviceOrientationState(): State<DeviceOrientationState> {
    return remember { mutableStateOf(DeviceOrientationState.PORTRAIT) }
}
