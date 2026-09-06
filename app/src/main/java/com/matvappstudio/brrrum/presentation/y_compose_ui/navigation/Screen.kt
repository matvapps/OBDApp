package com.matvappstudio.brrrum.presentation.y_compose_ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Test : Screen("test")
    object Connect : Screen("connect")

    object Settings: Screen("settings")

}
