package com.matvappstudio.brrrum.utils

import androidx.compose.runtime.Composable

@Composable
expect fun rememberFilePicker(onResult: (String?, String?) -> Unit): FilePickerLauncher

interface FilePickerLauncher {
    fun launch()
}
