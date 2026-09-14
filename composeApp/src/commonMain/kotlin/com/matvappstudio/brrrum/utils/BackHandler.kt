package com.matvappstudio.brrrum.utils

import androidx.compose.runtime.Composable

@Composable
expect fun KmpBackHandler(enabled: Boolean = true, onBack: () -> Unit)
