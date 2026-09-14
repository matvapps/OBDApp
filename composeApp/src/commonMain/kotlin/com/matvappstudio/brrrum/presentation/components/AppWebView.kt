package com.matvappstudio.brrrum.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun AppWebView(
    htmlContent: String,
    modifier: Modifier = Modifier,
    onContentChanged: ((String) -> Unit)? = null
)
