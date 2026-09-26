package com.matvappstudio.brrrum.presentation.features.presale.vin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
actual fun PlatformVinCameraView(
    modifier: Modifier,
    isError: Boolean,
    onVinDetected: (String) -> Unit
) {
    // Placeholder view for iOS framework compilation target
    Box(
        modifier = modifier.fillMaxSize().background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Text("Камера не підтримується на iOS тренажері", color = Color.White)
    }
}
