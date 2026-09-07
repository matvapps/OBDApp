package com.matvappstudio.brrrum.presentation.y_compose_ui.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.entities.CarEntity
import com.matvappstudio.brrrum.presentation.aiagent.result.AnalysisResultFragment
import com.matvappstudio.brrrum.presentation.base.BaseContainerActivity
import com.matvappstudio.brrrum.presentation.connect.startConnectActivity
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.BaseScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.ai_agent.AiAgentScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.connect.ConnectScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.fault_list.FaultListScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.garage.GarageScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.garage.add_car.AddCarScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.main.MainScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.settings.SettingsScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.settings.pid_sets.PidSetsScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.splash.SplashScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.test.HomeScreen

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
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                })
            }

            // Екран Main
            composable(
                route = Screen.Main.route,
                enterTransition = {
                    scaleIn(
                        initialScale = 1.1f,
                        animationSpec = tween(700, easing = FastOutSlowInEasing)
                    ) + fadeIn(animationSpec = tween(700))
                }
            ) {
                MainScreen()
            }

            // Екран Home
            composable(route = Screen.Home.route) {
                HomeScreen()
            }

            // Екран Statistics Placeholder
            composable(Screen.Statistics.route) {
                BaseScreen(
                    title = "Statistics",
                    onBackClick = { navController.popBackStack() }
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Statistics Screen", color = Color.White)
                    }
                }
            }

            // Екран Diagnostics
            composable(Screen.Diagnostics.route) {
                FaultListScreen(onBack = { navController.popBackStack() })
            }

            // Екран AiAgent
            composable(Screen.AiAgent.route) {
                val context = LocalContext.current
                val analysisResultTitle = stringResource(id = R.string.title_analysis_result)
                AiAgentScreen(
                    onBack = { navController.popBackStack() },
                    onConnectClick = { context.startConnectActivity() },
                    onViewAnalysis = { messageId ->
                        val bundle = AnalysisResultFragment.createBundle(messageId)
                        BaseContainerActivity.start(
                            context,
                            AnalysisResultFragment::class.java,
                            analysisResultTitle,
                            bundle
                        )
                    }
                )
            }

            // Екран Connect
            composable(Screen.Connect.route) {
                ConnectScreen(onBack = { navController.popBackStack() })
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onPidSetsClick = { navController.navigate(Screen.PidSets.route) }
                )
            }

            composable(Screen.PidSets.route) {
                PidSetsScreen(onBack = { navController.popBackStack() })
            }

            composable(Screen.Garage.route) {
                GarageScreen(onBack = { navController.popBackStack() })
            }

            composable(Screen.AddCar.route) {
                val car = navController.previousBackStackEntry?.savedStateHandle?.get<CarEntity>("car")
                AddCarScreen(
                    car = car,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.History.route) {
                // Placeholder for History Screen
                BaseScreen(title = "History") {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        val car = navController.previousBackStackEntry?.savedStateHandle?.get<CarEntity>("car")
                        Text("History Screen for ${car?.name}", color = Color.White)
                    }
                }
            }
        }
    }
}
