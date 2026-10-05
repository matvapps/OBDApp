package com.matvappstudio.brrrum.presentation.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val AppTeal = Color(0xFF00FFD1)
val AppTealDark = Color(0xFF009C93)
val AppOrange = Color(0xFFFF4D00)
val AppGrayDark = Color(0xff1e1f22)
val AppGray = Color(0xFF9EABA9)
val AppDisabled = Color(0xFF2F3E3C)
val AppBlack = Color(0xFF000000)
val AppWhite = Color(0xFFFFFFFF)

val AppGreen = Color(0xFF00FF99)
val AppGreenDark = Color(0xFF00B36B)
val AppRed = Color(0xFFFF0000)
val AppPurple = Color(0xFFBA8FFF)
val AppYellow = Color(0xFFFFEB3B)
val AppBlue = Color(0xFF2196F3)
val AppBackground = Color(0xFF121212)
val AppBackgroundTop = Color(0xFF161D1C)
val AppCardBg = Color(0xff1d2724)

val BlurBg = Color(0x400C0C0C)

// Gradients
val AppOrangeGradient = listOf(AppOrange, AppRed)
val AppTealGradient = listOf(AppTeal, AppTealDark)
val AppRedGradient = listOf(AppRed, Color(0xFFFF5252))
val AppYellowGradient = listOf(AppYellow, AppOrange)
val AppGreenGradient = listOf(AppGreen, AppGreenDark)
val AppGrayGradient = listOf(Color(0xFF9EABA9), Color(0xFF2C3735))
val AppGrayGradient2 = listOf(Color(0xB02C3735), Color(0xFF2C3735))

val AppYellowBrush = Brush.linearGradient(AppYellowGradient)
val AppOrangeBrush = Brush.linearGradient(AppOrangeGradient)
val AppRedBrush = Brush.linearGradient(AppRedGradient)
val AppGreenBrush = Brush.linearGradient(AppGreenGradient)
val AppTealBrush = Brush.linearGradient(AppTealGradient)

val AppGrayBrush = Brush.linearGradient(AppGrayGradient)
val AppGrayBrush2 = Brush.linearGradient(AppGrayGradient2)
val AppDisabledBrush = Brush.linearGradient(listOf(AppDisabled, AppDisabled))

val SteelGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFF1E1E1E), // темно-графітовий
        Color(0xFF2A2A2A)  // трохи світліший графіт
    )
)

val SilverGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFFC0C0C0), // світло-сірий
        Color(0xFF7A7A7A)  // темніший сірий
    )
)

val GoldGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFFFFEB3B),  // AppYellow
        Color(0xFFFF4D00), // AppOrange
    )
)
