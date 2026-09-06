package com.matvappstudio.brrrum.presentation.y_compose_ui.theme

import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorPalette = darkColors(
    primary = AppTeal,
    primaryVariant = AppTealDark,
    secondary = AppOrange,
    background = AppGrayDark,
    surface = AppGrayDark,
    onPrimary = Color.White,
    onSecondary = Color.Blue,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun AppTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colors = DarkColorPalette,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
