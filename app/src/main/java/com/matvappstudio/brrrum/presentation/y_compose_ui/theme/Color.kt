package com.matvappstudio.brrrum.presentation.y_compose_ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val AppTeal = Color(0xFF00FFD1)
val AppTealDark = Color(0xFF009C93)
val AppOrange = Color(0xFFFF4D00)
val AppGrayDark = Color(0xFF2C3735)
val AppGray = Color(0xFF9EABA9)
val AppDisabled = Color(0xFF2F3E3C)
val AppBlack = Color(0xFF000000)
val AppWhite = Color(0xFFFFFFFF)

val AppGreen = Color(0xFF00FF99)
val AppRed = Color(0xFFFF0000)
val AppPurple = Color(0xFFBA8FFF)
val AppYellow = Color(0xFFFFEB3B)
val AppBlue = Color(0xFF2196F3)

val BlurBg = Color(0x400C0C0C)

// Gradients
val AppOrangeGradient = listOf(AppOrange, AppRed)
val AppTealGradient = listOf(AppTeal, AppTealDark)
val AppGrayGradient = listOf(Color(0xFF9EABA9), Color(0xFF2C3735))

val AppOrangeBrush = Brush.linearGradient(AppOrangeGradient)
val AppTealBrush = Brush.linearGradient(AppTealGradient)
val AppGrayBrush = Brush.linearGradient(AppGrayGradient)
val AppDisabledBrush = Brush.linearGradient(listOf(AppDisabled, AppDisabled))
