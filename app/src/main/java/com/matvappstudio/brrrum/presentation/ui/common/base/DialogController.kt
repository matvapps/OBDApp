package com.matvappstudio.brrrum.presentation.ui.common.base

import androidx.compose.runtime.compositionLocalOf

/**
 * Controller to handle dialog dismissal with animations.
 */
interface DialogController {
    fun dismiss()
}

val LocalDialogController = compositionLocalOf<DialogController> {
    object : DialogController {
        override fun dismiss() {}
    }
}
