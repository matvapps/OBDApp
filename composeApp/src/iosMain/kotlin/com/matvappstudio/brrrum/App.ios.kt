package com.matvappstudio.brrrum

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key

@Composable
actual fun AppEnvironment(languageCode: String, content: @Composable () -> Unit) {
    key(languageCode) {
        content()
    }
}
