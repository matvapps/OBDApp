package com.matvappstudio.brrrum.presentation.features.presale.photo

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.matvappstudio.brrrum.presentation.features.presale.components.PhotoCameraPreview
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
    PhotoCameraPreview(
        modifier = modifier,
        currentSlot = currentSlot,
        orientationState = orientationState,
        isOrientationCorrect = isOrientationCorrect,
        onPhotoCaptured = onPhotoCaptured
    )
}
