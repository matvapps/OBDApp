package com.matvappstudio.brrrum.presentation.features.presale.photo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.matvappstudio.brrrum.presentation.features.presale.models.PhotoSlot
import com.matvappstudio.brrrum.utils.DeviceOrientationState

@Composable
actual fun PlatformPhotoCameraView(
    modifier: Modifier,
    currentSlot: PhotoSlot,
    orientationState: DeviceOrientationState,
    isOrientationCorrect: Boolean,
    onPhotoCaptured: (String) -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize().background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Text("Camera not supported on iOS Simulator", color = Color.White)
    }
}
