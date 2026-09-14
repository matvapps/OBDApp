package com.matvappstudio.brrrum

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.ui.platform.LocalConfiguration
import java.util.Locale

@Composable
actual fun AppEnvironment(languageCode: String, content: @Composable () -> Unit) {
    val configuration = Configuration(LocalConfiguration.current)
    val locale = if (languageCode.contains("-")) {
        val parts = languageCode.split("-")
        Locale(parts[0], parts[1])
    } else {
        Locale(languageCode)
    }
    
    configuration.setLocale(locale)
    Locale.setDefault(locale)
    
    CompositionLocalProvider(
        LocalConfiguration provides configuration
    ) {
        key(languageCode) {
            content()
        }
    }
}
