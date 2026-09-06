package com.matvappstudio.brrrum.presentation.y_compose_ui.base

import androidx.compose.runtime.compositionLocalOf

interface DialogController {
    fun dismiss()
}

val LocalDialogController = compositionLocalOf<DialogController> {
    error("No DialogController provided")
}
