package com.matvappstudio.brrrum.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication

@Composable
actual fun rememberShareManager(): ShareManager {
    return remember { IosShareManager() }
}

class IosShareManager : ShareManager {
    override fun shareText(text: String, title: String) {
        val activityViewController = UIActivityViewController(listOf(text), null)
        UIApplication.sharedApplication.keyWindow?.rootViewController?.presentViewController(
            activityViewController,
            animated = true,
            completion = null
        )
    }
    // TODO: create share pdf logic
    override fun sharePdf(htmlContent: String, title: String) {
        shareText(htmlContent, title)
    }
}
