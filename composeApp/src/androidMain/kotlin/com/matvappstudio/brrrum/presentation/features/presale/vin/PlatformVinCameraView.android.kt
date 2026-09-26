package com.matvappstudio.brrrum.presentation.features.presale.vin

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.matvappstudio.brrrum.presentation.features.presale.components.VinCameraPreview

@Composable
actual fun PlatformVinCameraView(
    modifier: Modifier,
    isError: Boolean,
    onVinDetected: (String) -> Unit
) {
    VinCameraPreview(
        modifier = modifier,
        isError = isError,
        onVinDetected = onVinDetected
    )
}
