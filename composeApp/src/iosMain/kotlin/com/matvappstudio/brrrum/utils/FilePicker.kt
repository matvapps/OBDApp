package com.matvappstudio.brrrum.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

// TODO: finish
@Composable
actual fun rememberFilePicker(onResult: (String?, String?) -> Unit): FilePickerLauncher {
    return remember {
        object : FilePickerLauncher {
            override fun launch() {
                // TODO: Implement UIDocumentPickerViewController
                onResult(null, null)
            }
        }
    }
}
