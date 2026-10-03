package com.matvappstudio.brrrum.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.matvappstudio.brrrum.domain.model.CarEntity
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.features.ai_agent.AiAgentScreen
import com.matvappstudio.brrrum.presentation.features.ai_agent.AiAgentViewModel
import com.matvappstudio.brrrum.presentation.features.ai_agent.result.AnalysisResultScreen
import com.matvappstudio.brrrum.presentation.features.ai_agent.result.AnalysisResultViewModel
import com.matvappstudio.brrrum.presentation.features.charts.ChartsLiveScreen
import com.matvappstudio.brrrum.presentation.features.charts.ChartsLiveViewModel
import com.matvappstudio.brrrum.presentation.features.charts.details.ChartsDetailScreen
import com.matvappstudio.brrrum.presentation.features.connect.ConnectScreen
import com.matvappstudio.brrrum.presentation.features.connect.ConnectViewModel
import com.matvappstudio.brrrum.presentation.features.fault_list.FaultListScreen
import com.matvappstudio.brrrum.presentation.features.fault_list.FaultListViewModel
import com.matvappstudio.brrrum.presentation.features.fault_list.detail.FaultDetailScreen
import com.matvappstudio.brrrum.presentation.features.freeze_frame.FreezeFrameScreen
import com.matvappstudio.brrrum.presentation.features.freeze_frame.FreezeFrameViewModel
import com.matvappstudio.brrrum.presentation.features.garage.GarageScreen
import com.matvappstudio.brrrum.presentation.features.garage.GarageViewModel
import com.matvappstudio.brrrum.presentation.features.garage.add_car.AddCarScreen
import com.matvappstudio.brrrum.presentation.features.garage.add_car.AddCarViewModel
import com.matvappstudio.brrrum.presentation.features.history.details.HistorySessionDetailsScreen
import com.matvappstudio.brrrum.presentation.features.history.pid_data.HistoryPidDataScreen
import com.matvappstudio.brrrum.presentation.features.history.sessions.HistorySessionsScreen
import com.matvappstudio.brrrum.presentation.features.main.MainScreen
import com.matvappstudio.brrrum.presentation.features.main.MainViewModel
import com.matvappstudio.brrrum.presentation.features.profile.ProfileScreen
import com.matvappstudio.brrrum.presentation.features.profile.ProfileViewModel
import com.matvappstudio.brrrum.presentation.features.settings.SettingsScreen
import com.matvappstudio.brrrum.presentation.features.settings.SettingsViewModel
import com.matvappstudio.brrrum.presentation.features.settings.pid_sets.PidSetsScreen
import com.matvappstudio.brrrum.presentation.features.settings.pid_sets.PidSetsViewModel
import com.matvappstudio.brrrum.presentation.features.self_tests.SelfTestDetailScreen
import com.matvappstudio.brrrum.presentation.features.self_tests.SelfTestsScreen
import com.matvappstudio.brrrum.presentation.features.self_tests.SelfTestsViewModel
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.PreSaleScreen
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.PreSaleViewModel
import com.matvappstudio.brrrum.obd.SelfTestResult
import com.matvappstudio.brrrum.obd.SelfTestStatus
import com.matvappstudio.brrrum.presentation.features.splash.SplashScreen
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.title_statistics
import brrrum.composeapp.generated.resources.label_statistics_screen
import org.jetbrains.compose.resources.stringResource
import kotlinx.serialization.json.Json
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun AppNavGraph(
    startDestination: String = Screen.Splash.route
) {
    val navController = rememberNavController()

    CompositionLocalProvider(LocalNavController provides navController) {
        LaunchedEffect(navController) {
            AppNavigationEvents.request.collect { request ->
                request ?: return@collect

                if (navController.currentDestination?.route == Screen.Splash.route) {
                    snapshotFlow { navController.currentDestination?.route }
                        .filter { it != Screen.Splash.route }
                        .first()
                }

                when (request.destination) {
                    AppNavigationRequest.Destination.AI_AGENT -> {
                        val messageId = request.messageId
                        val route = if (messageId != null) {
                            "${Screen.AiAgent.route}?scrollMessageId=$messageId"
                        } else {
                            Screen.AiAgent.route
                        }
                        navController.navigate(route) {
                            launchSingleTop = true
                        }
                    }
                    AppNavigationRequest.Destination.ANALYSIS_RESULT -> {
                        request.messageId?.let { messageId ->
                            navController.navigate("${Screen.AnalysisResult.route}/$messageId")
                        }
                    }
                }

                AppNavigationEvents.clear(request)
            }
        }

        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(onAnimationFinished = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                })
            }

            // Central Orchestrator for all Pre-Sale steps
            composable(
                route = Screen.PreSaleOrchestrator.route,
                arguments = listOf(navArgument("sessionId") { type = NavType.LongType; defaultValue = -1L })
            ) { backStackEntry ->
                val sessionIdVal = backStackEntry.arguments?.getLong("sessionId") ?: -1L
                val actualSessionId = if (sessionIdVal > 0L) sessionIdVal else null
                PreSaleScreen(
                    viewModel = koinViewModel<PreSaleViewModel>(parameters = { parametersOf(actualSessionId) }),
                    onExit = { navController.popBackStack() },
                    onFinish = { navController.popBackStack() },
                    onConnectClick = {
                        navController.navigate(Screen.Connect.route)
                    },
                    onOpenFaultDetail = { code ->
                        navController.navigate("fault_detail/${encodeRouteValue(code)}")
                    },
                    onOpenFreezeFrame = { dtc, data ->
                        navController.currentBackStackEntry?.savedStateHandle?.set("freeze_frame_data", data)
                        navController.navigate("freeze_frame/${encodeRouteValue(dtc)}")
                    }
                )
            }

            composable(Screen.Main.route) {
                MainScreen(viewModel = koinViewModel<MainViewModel>())
            }

            composable(Screen.Profile.route) {
                ProfileScreen(viewModel = koinViewModel<ProfileViewModel>())
            }

            composable(Screen.Diagnostics.route) {
                FaultListScreen(
                    viewModel = koinViewModel<FaultListViewModel>(),
                    onBack = { navController.popBackStack() },
                    onConnectClick = { navController.navigate(Screen.Connect.route) },
                    onAnalyzeAi = { codes ->
                        val codesStr = codes.joinToString(",")
                        navController.navigate(
                            Screen.AiAgent.route + "?workflow=DTC&selectedIds=${encodeRouteValue(codesStr)}&goToSummary=true"
                        )
                    },
                    onOpenFaultDetail = { code ->
                        navController.navigate("fault_detail/${encodeRouteValue(code)}")
                    },
                    onFreezeFrameClick = { dtc ->
                        navController.navigate("freeze_frame/${encodeRouteValue(dtc)}")
                    }
                )
            }

            composable(
                route = Screen.FaultDetail.route,
                arguments = listOf(navArgument("code") { type = NavType.StringType })
            ) { backStackEntry ->
                val code = backStackEntry.arguments?.getString("code") ?: ""
                FaultDetailScreen(
                    viewModel = koinInject(parameters = { parametersOf(code) }),
                    onAnalyzeAi = { faultCode ->
                        navController.navigate(
                            Screen.AiAgent.route +
                                "?workflow=DTC&selectedIds=${encodeRouteValue(faultCode)}&goToSummary=true"
                        )
                    },
                    onOpenFaultDetail = { relatedCode ->
                        navController.navigate("fault_detail/$relatedCode")
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.FreezeFrame.route,
                arguments = listOf(
                    navArgument("dtc") { type = NavType.StringType },
                    navArgument("sessionId") { type = NavType.LongType; defaultValue = -1L }
                )
            ) { backStackEntry ->
                val dtc = backStackEntry.arguments?.getString("dtc") ?: ""
                val sessionIdVal = backStackEntry.arguments?.getLong("sessionId") ?: -1L
                val sessionId = if (sessionIdVal == -1L) null else sessionIdVal
                
                val historyData = navController.previousBackStackEntry?.savedStateHandle?.get<Map<String, String>>("freeze_frame_data")
                
                val vm = koinInject<FreezeFrameViewModel>(parameters = { parametersOf(dtc, sessionId, historyData) })

                FreezeFrameScreen(
                    dtc = dtc,
                    viewModel = vm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Connect.route) {
                ConnectScreen(
                    viewModel = koinViewModel<ConnectViewModel>(),
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    viewModel = koinViewModel<SettingsViewModel>(),
                    onBack = { navController.popBackStack() },
                    onPidSetsClick = { navController.navigate(Screen.PidSets.route) },
                    onSelfTestsClick = { navController.navigate(Screen.SelfTests.route) },
                    onPreSalePhoto = { navController.navigate(Screen.PreSaleOrchestrator.createRoute()) }
                )
            }

            composable(Screen.Garage.route) {
                GarageScreen(
                    viewModel = koinViewModel<GarageViewModel>(),
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.AddCar.route) {
                val carJson = navController.previousBackStackEntry?.savedStateHandle?.get<String>("car")
                val car = carJson?.let { Json.decodeFromString<CarEntity>(it) }
                AddCarScreen(
                    car = car,
                    viewModel = koinViewModel<AddCarViewModel>(),
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.HistorySessions.route,
                arguments = listOf(navArgument("carId") { type = NavType.LongType })
            ) { backStackEntry ->
                val carId = backStackEntry.arguments?.getLong("carId") ?: -1L
                HistorySessionsScreen(
                    viewModel = koinInject(parameters = { parametersOf(carId) }),
                    onSessionClick = { sessionId ->
                        navController.navigate("history_details/$sessionId")
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.HistoryDetails.route,
                arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
            ) { backStackEntry ->
                val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: -1L
                HistorySessionDetailsScreen(
                    viewModel = koinInject(parameters = { parametersOf(sessionId) }),
                    onPidClick = { pid ->
                        navController.navigate("history_pid_data/$sessionId/${encodeRouteValue(pid)}")
                    },
                    onShowChart = { pids ->
                        val pidsStr = pids.joinToString(",")
                        navController.navigate(
                            Screen.ChartsDetail.route + "?pids=${encodeRouteValue(pidsStr)}&sessionId=$sessionId"
                        )
                    },
                    onAnalyzeAi = { ids ->
                        val idsStr = ids.joinToString(",")
                        val hasDtc = ids.any { it.matches(Regex("^[PBCU][0-9A-Fa-f]{4}$", RegexOption.IGNORE_CASE)) || !it.all { c -> c.isDigit() } }
                        val workflow = if (hasDtc) "DTC" else "INPUT_DATA"
                        navController.navigate(
                            Screen.AiAgent.route +
                                "?workflow=$workflow&selectedIds=${encodeRouteValue(idsStr)}&autoStart=true&sessionId=$sessionId"
                        )
                    },
                    onOpenFaultDetail = { code ->
                        navController.navigate("fault_detail/${encodeRouteValue(code)}")
                    },
                    onFreezeFrameClick = { dtc, data ->
                        // Option 1: Pass via savedStateHandle (easiest for Map)
                        navController.currentBackStackEntry?.savedStateHandle?.set(
                            "freeze_frame_data",
                            data
                        )
                        navController.navigate("freeze_frame/${encodeRouteValue(dtc)}?sessionId=$sessionId")
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.HistoryPidData.route,
                arguments = listOf(
                    navArgument("sessionId") { type = NavType.LongType },
                    navArgument("pid") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val sessionId = backStackEntry.savedStateHandle.get<Long>("sessionId") ?: -1L
                val pid = backStackEntry.savedStateHandle.get<String>("pid") ?: ""
                HistoryPidDataScreen(
                    viewModel = koinInject(parameters = { parametersOf(sessionId, pid) }),
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.ChartsLive.route) {
                ChartsLiveScreen(
                    viewModel = koinViewModel<ChartsLiveViewModel>(),
                    onBack = { navController.popBackStack() },
                    onDetails = { chartId ->
                        navController.navigate(Screen.ChartsDetail.route + "?chartId=$chartId")
                    }
                )
            }

            composable(
                route = Screen.ChartsDetail.route + "?chartId={chartId}&pids={pids}&sessionId={sessionId}",
                arguments = listOf(
                    navArgument("chartId") { type = NavType.LongType; defaultValue = -1L },
                    navArgument("pids") { type = NavType.StringType; nullable = true },
                    navArgument("sessionId") { type = NavType.LongType; defaultValue = -1L }
                )
            ) { backStackEntry ->
                val chartId = backStackEntry.arguments?.getLong("chartId") ?: -1L
                val pidsStr = backStackEntry.arguments?.getString("pids")
                val pids = pidsStr?.split(",")
                val sessionIdVal = backStackEntry.arguments?.getLong("sessionId") ?: -1L
                val sessionId: Long? = if (sessionIdVal == -1L || sessionIdVal == 0L) null else sessionIdVal

                ChartsDetailScreen(
                    viewModel = koinInject(parameters = { parametersOf(chartId, pids, sessionId) }),
                    onBack = { navController.popBackStack() }
                )
            }
            
            composable(Screen.PidSets.route) {
                PidSetsScreen(
                    viewModel = koinViewModel<PidSetsViewModel>(),
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.SelfTests.route) {
                SelfTestsScreen(
                    viewModel = koinInject<SelfTestsViewModel>(),
                    onBack = { navController.popBackStack() },
                    onTestClick = { result ->
                        navController.navigate(
                            "self_test_detail/${result.testId}/${result.componentId}/" +
                                "${result.measuredValue}/${result.minimumValue}/${result.maximumValue}/" +
                                "${result.status}/${result.rawRecord}"
                        )
                    }
                )
            }

            composable(
                route = Screen.SelfTestDetail.route,
                arguments = listOf(
                    navArgument("testId") { type = NavType.IntType },
                    navArgument("componentId") { type = NavType.IntType },
                    navArgument("measured") { type = NavType.IntType },
                    navArgument("minimum") { type = NavType.IntType },
                    navArgument("maximum") { type = NavType.IntType },
                    navArgument("status") { type = NavType.StringType },
                    navArgument("raw") { type = NavType.StringType }
                )
            ) { entry ->
                val args = entry.arguments
                SelfTestDetailScreen(
                    result = SelfTestResult(
                        testId = args?.getInt("testId") ?: 0,
                        componentId = args?.getInt("componentId") ?: 0,
                        measuredValue = args?.getInt("measured") ?: 0,
                        minimumValue = args?.getInt("minimum") ?: 0,
                        maximumValue = args?.getInt("maximum") ?: 0,
                        status = args?.getString("status")?.let {
                            runCatching { SelfTestStatus.valueOf(it) }.getOrDefault(SelfTestStatus.UNKNOWN)
                        } ?: SelfTestStatus.UNKNOWN,
                        rawRecord = args?.getString("raw").orEmpty()
                    ),
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Statistics.route) {
                BaseScreen(title = stringResource(Res.string.title_statistics)) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(stringResource(Res.string.label_statistics_screen), color = Color.White)
                    }
                }
            }

            composable(
                route = Screen.AiAgent.route +
                        "?workflow={workflow}&selectedIds={selectedIds}&autoStart={autoStart}&goToSummary={goToSummary}&sessionId={sessionId}&scrollMessageId={scrollMessageId}",
                arguments = listOf(
                    navArgument("workflow") { type = NavType.StringType; nullable = true },
                    navArgument("selectedIds") { type = NavType.StringType; nullable = true },
                    navArgument("autoStart") { type = NavType.BoolType; defaultValue = false },
                    navArgument("goToSummary") { type = NavType.BoolType; defaultValue = false },
                    navArgument("sessionId") { type = NavType.LongType; defaultValue = -1L },
                    navArgument("scrollMessageId") { type = NavType.LongType; defaultValue = -1L }
                )
            ) { backStackEntry ->
                val workflow: String? = backStackEntry.arguments?.getString("workflow")
                val selectedIds: List<String>? =
                    backStackEntry.arguments?.getString("selectedIds")?.split(",")
                val autoStart: Boolean = backStackEntry.arguments?.getBoolean("autoStart") ?: false
                val goToSummary: Boolean = backStackEntry.arguments?.getBoolean("goToSummary") ?: false
                val sessionIdVal: Long = backStackEntry.arguments?.getLong("sessionId") ?: -1L
                val sessionId: Long? = if (sessionIdVal == -1L) null else sessionIdVal
                val scrollMessageIdVal: Long = backStackEntry.arguments?.getLong("scrollMessageId") ?: -1L
                val scrollMessageId: Long? = if (scrollMessageIdVal == -1L) null else scrollMessageIdVal

                AiAgentScreen(
                    viewModel = koinViewModel<AiAgentViewModel>(),
                    initialWorkflow = workflow,
                    initialSelectedIds = selectedIds,
                    initialAutoStart = autoStart,
                    initialGoToSummary = goToSummary,
                    initialSessionId = sessionId,
                    scrollMessageId = scrollMessageId,
                    onBack = { navController.popBackStack() },
                    onConnectClick = { navController.navigate(Screen.Connect.route) },
                    onViewAnalysis = { messageId ->
                        navController.navigate(Screen.AnalysisResult.route + "/$messageId")
                    },
                    onOpenPreSale = { sId ->
                        navController.navigate(Screen.PreSaleOrchestrator.createRoute(sId))
                    },
                    onPreSalePhoto = {
                        navController.navigate(Screen.PreSaleOrchestrator.createRoute())
                    }
                )
            }


            composable(
                route = Screen.AnalysisResult.route + "/{messageId}",
                arguments = listOf(navArgument("messageId") { type = NavType.LongType })
            ) { backStackEntry ->
                val messageId = backStackEntry.arguments?.getLong("messageId") ?: -1L
                
                // Stabilize ViewModel parameters to prevent factory re-creation on recomposition
                val viewModel = koinInject<AnalysisResultViewModel>(
                    parameters = remember(messageId) { { parametersOf(messageId) } }
                )

                AnalysisResultScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }

    }
}

private fun encodeRouteValue(value: String): String {
    val result = StringBuilder(value.length)
    value.forEach { character ->
        if (character.isLetterOrDigit() || character == '-' || character == '_' || character == '.' || character == '~') {
            result.append(character)
        } else {
            result.append('%')
            result.append(character.code.toString(16).uppercase().padStart(2, '0'))
        }
    }
    return result.toString()
}
