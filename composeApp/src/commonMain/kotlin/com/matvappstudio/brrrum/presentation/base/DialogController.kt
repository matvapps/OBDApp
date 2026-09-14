package com.matvappstudio.brrrum.presentation.base

import androidx.compose.runtime.compositionLocalOf

interface DialogController {
    fun dismiss()
}

val LocalDialogController = compositionLocalOf<DialogController> {
    error("No DialogController provided")
}
