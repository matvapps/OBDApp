package com.matvappstudio.brrrum.presentation.components

import androidx.compose.ui.graphics.painter.Painter

data class SelectionItem(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val icon: Painter? = null,
    val isSupported: Boolean? = null
)
