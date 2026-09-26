package com.matvappstudio.brrrum.presentation.features.presale.photo

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.matvappstudio.brrrum.presentation.features.presale.components.PhotoCameraPreview

@Composable
actual fun PlatformPhotoCameraView(
    modifier: Modifier,
    onPhotoCaptured: (String) -> Unit
) {
    PhotoCameraPreview(
        modifier = modifier,
        onPhotoCaptured = onPhotoCaptured
    )
}
