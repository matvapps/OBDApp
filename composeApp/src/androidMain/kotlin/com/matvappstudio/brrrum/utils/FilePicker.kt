package com.matvappstudio.brrrum.utils

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.io.File
import java.io.FileOutputStream

@Composable
actual fun rememberFilePicker(onResult: (String?, String?) -> Unit): FilePickerLauncher {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val fileName = getFileName(context, uri)
            val path = copyToTemp(context, uri, fileName)
            onResult(path, fileName)
        } else {
            onResult(null, null)
        }
    }

    return remember {
        object : FilePickerLauncher {
            override fun launch() {
                launcher.launch(arrayOf("text/*", "application/octet-stream", "*/*"))
            }
        }
    }
}

private fun getFileName(context: Context, uri: Uri): String {
    return uri.path?.substringAfterLast('/') ?: "file_${System.currentTimeMillis()}.csv"
}

private fun copyToTemp(context: Context, uri: Uri, fileName: String): String? {
    return try {
        val tempFile = File(context.cacheDir, fileName)
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(tempFile).use { output ->
                input.copyTo(output)
            }
        }
        tempFile.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
