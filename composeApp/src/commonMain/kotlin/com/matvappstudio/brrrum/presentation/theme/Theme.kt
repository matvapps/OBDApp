package com.matvappstudio.brrrum.presentation.theme

import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorPalette = darkColors(
    primary = AppTeal,
    primaryVariant = AppTealDark,
    secondary = AppOrange,
    background = AppBackground,
    surface = AppGrayDark,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun AppTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colors = DarkColorPalette,
        typography = getAppTypography(),
        shapes = Shapes,
        content = content
    )
}
