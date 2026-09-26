package com.matvappstudio.brrrum.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import com.matvappstudio.brrrum.presentation.features.presale.models.RequiredOrientation

@Composable
expect fun rememberDeviceOrientation(): State<RequiredOrientation>
