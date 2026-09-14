package com.matvappstudio.brrrum.utils

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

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

    // TODO: create share pdf logic
    override fun sharePdf(htmlContent: String, title: String) {
        // PDF sharing could be implemented here as in the legacy code
        // For now, falling back to text sharing of the raw content if needed
        shareText(htmlContent, title)
    }
}
