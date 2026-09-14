package com.matvappstudio.brrrum.presentation.navigation

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation.NavHostController

/**
 * Глобальний доступ до NavController для будь-якого Composable.
 */
val LocalNavController = staticCompositionLocalOf<NavHostController> {
    error("NavController not provided")
}

/**
 * Платформозалежний обробник виходу (наприклад, finish() для Android)
 */
val LocalAppExitHandler = staticCompositionLocalOf<() -> Unit> {
    { /* Default: do nothing */ }
}
