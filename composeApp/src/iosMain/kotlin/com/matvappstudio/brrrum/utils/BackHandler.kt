package com.matvappstudio.brrrum.utils

import androidx.compose.runtime.Composable

@Composable
actual fun KmpBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // iOS handles back differently (swipe, etc), but we can implement it if needed
}
