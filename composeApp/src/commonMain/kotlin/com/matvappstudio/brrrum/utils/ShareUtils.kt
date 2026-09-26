package com.matvappstudio.brrrum.utils

import androidx.compose.runtime.Composable

@Composable
expect fun rememberShareManager(): ShareManager

interface ShareManager {
    fun shareText(text: String, title: String)
    fun sharePdf(htmlContent: String, title: String, onComplete: (() -> Unit)? = null)
}
