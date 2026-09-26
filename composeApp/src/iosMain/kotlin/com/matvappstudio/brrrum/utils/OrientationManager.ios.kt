package com.matvappstudio.brrrum.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.matvappstudio.brrrum.presentation.features.presale.models.RequiredOrientation

@Composable
actual fun rememberDeviceOrientation(): State<RequiredOrientation> {
    // Basic implementation for iOS, can be improved with UIDevice orientation if needed
    return remember { mutableStateOf(RequiredOrientation.PORTRAIT) }
}
