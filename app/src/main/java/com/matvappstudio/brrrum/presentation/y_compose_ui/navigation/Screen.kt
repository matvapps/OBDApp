package com.matvappstudio.brrrum.presentation.y_compose_ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Main : Screen("main")
    object Home : Screen("home")
    object Connect : Screen("connect")

    object Settings: Screen("settings")
    object Garage: Screen("garage")
    object Statistics: Screen("statistics")
    object Diagnostics: Screen("diagnostics")
    object AiAgent: Screen("ai_agent")
    object PidSets: Screen("pid_sets")

    object AddCar: Screen("add_car")
    object History: Screen("history")
}
