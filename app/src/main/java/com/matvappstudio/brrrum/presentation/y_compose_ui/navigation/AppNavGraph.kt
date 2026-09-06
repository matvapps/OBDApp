package com.matvappstudio.brrrum.presentation.y_compose_ui.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.connect.ConnectScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.settings.SettingsScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.splash.SplashScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.test.TestScreen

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

@Composable
fun AppNavGraph(
    startDestination: String = Screen.Splash.route
) {
    val navController = rememberNavController()

    // Прокидаємо navController вниз по дереву Compose
    CompositionLocalProvider(LocalNavController provides navController) {
        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            // Екран Splash
            composable(
                route = Screen.Splash.route,
                exitTransition = {
                    fadeOut(animationSpec = tween(300))
                }
            ) {
                SplashScreen(onAnimationFinished = {
                    navController.navigate(Screen.Test.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                })
            }

            // Екран Test
            composable(
                route = Screen.Test.route,
                enterTransition = {
                    scaleIn(
                        initialScale = 1.1f,
                        animationSpec = tween(700, easing = FastOutSlowInEasing)
                    ) + fadeIn(animationSpec = tween(700))
                }
            ) {
                TestScreen()
            }

            // Екран Connect
            composable(Screen.Connect.route) {
                ConnectScreen(onBack = { navController.popBackStack() })
            }

            composable(Screen.Settings.route) {
                SettingsScreen(onBack = { navController.popBackStack() })
            }

        }
    }
}
