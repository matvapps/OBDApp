package com.matvappstudio.brrrum

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.presentation.base.LocalLanguageCode
import com.matvappstudio.brrrum.presentation.navigation.AppNavGraph
import com.matvappstudio.brrrum.presentation.theme.AppTheme
import org.koin.compose.koinInject

@Composable
fun App() {
    val prefs: PrefsRepo = koinInject()
    val languageCode by prefs.languageFlow.collectAsState()

    AppEnvironment(languageCode) {
        CompositionLocalProvider(
            LocalLanguageCode provides languageCode
        ) {
            AppTheme {
                AppNavGraph()
            }
        }
    }
}

@Composable
expect fun AppEnvironment(languageCode: String, content: @Composable () -> Unit)
