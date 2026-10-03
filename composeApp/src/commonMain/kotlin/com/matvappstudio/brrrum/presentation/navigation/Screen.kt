package com.matvappstudio.brrrum.presentation.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Main : Screen("main")
    data object Home : Screen("home")
    data object Connect : Screen("connect")

    data object Settings: Screen("settings")
    data object Profile: Screen("profile")
    data object Garage: Screen("garage")
    data object Statistics: Screen("statistics")
    data object Diagnostics: Screen("diagnostics")
    data object FaultDetail : Screen("fault_detail/{code}")
    data object AiAgent: Screen("ai_agent")
    data object AnalysisResult: Screen("analysis_result")
    data object PidSets: Screen("pid_sets")
    data object SelfTests: Screen("self_tests")
    data object SelfTestDetail: Screen("self_test_detail/{testId}/{componentId}/{measured}/{minimum}/{maximum}/{status}/{raw}")

    data object AddCar: Screen("add_car")
    data object HistorySessions: Screen("history_sessions/{carId}")
    data object HistoryDetails: Screen("history_details/{sessionId}")
    data object HistoryPidData: Screen("history_pid_data/{sessionId}/{pid}")

    data object ChartsLive: Screen("charts_live")
    data object ChartsDetail: Screen("charts_detail")
    data object FreezeFrame: Screen("freeze_frame/{dtc}?sessionId={sessionId}")

    data object PreSaleVin : Screen("presale_vin")
    data object PreSalePhoto : Screen("presale_photo")
    data object PreSaleCheckConnection : Screen("presale_check_connection")
    data object PreSaleDtcStatic : Screen("presale_dtc_static")
    data object PreSaleMultiAnalysis : Screen("presale_multi_analysis")
    data object PreSaleDynamicCold : Screen("presale_dynamic_cold")
    data object PreSaleOrchestrator : Screen("presale_orchestrator?sessionId={sessionId}") {
        fun createRoute(sessionId: Long? = null) = if (sessionId != null) "presale_orchestrator?sessionId=$sessionId" else "presale_orchestrator"
    }
}
