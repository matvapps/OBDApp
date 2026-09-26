package com.matvappstudio.brrrum.utils

import android.content.Context
import android.content.Intent
import android.print.PdfShareHelper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File

@Composable
actual fun rememberShareManager(): ShareManager {
    val context = LocalContext.current
    return remember(context) { AndroidShareManager(context) }
}

class AndroidShareManager(private val context: Context) : ShareManager {
    override fun shareText(text: String, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    override fun sharePdf(htmlContent: String, title: String, onComplete: (() -> Unit)?) {
        PdfShareHelper.generatePdf(context, htmlContent, title, object : PdfShareHelper.Callback {
            override fun onPdfGenerated(file: File) {
                onComplete?.invoke()
                shareFile(file, title)
            }

            override fun onError(e: Exception) {
                e.printStackTrace()
                onComplete?.invoke()
                // Fallback to text sharing if PDF fails
                shareText(htmlContent, title)
            }
        })
    }

    private fun shareFile(file: File, title: String) {
        val contentUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, contentUri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        
        context.startActivity(Intent.createChooser(intent, title))
    }
}
