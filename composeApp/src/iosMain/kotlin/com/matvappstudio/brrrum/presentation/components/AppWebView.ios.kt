package com.matvappstudio.brrrum.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.interop.UIKitView
import kotlinx.cinterop.readValue
import platform.CoreGraphics.CGRectZero
import platform.WebKit.WKWebView
import platform.WebKit.WKNavigationDelegateProtocol
import platform.WebKit.WKUserContentController
import platform.WebKit.WKScriptMessageHandlerProtocol
import platform.WebKit.WKScriptMessage
import platform.Foundation.NSObject
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask
import platform.Foundation.NSURL
import platform.UIKit.UIColor
import platform.WebKit.WKWebViewConfiguration
import platform.darwin.NSObject

@Composable
actual fun AppWebView(
    htmlContent: String,
    modifier: Modifier,
    onContentChanged: ((String) -> Unit)?
) {
    val currentOnContentChanged by rememberUpdatedState(onContentChanged)
    // Use a simple object to hold state without triggering recomposition
    val state = remember { 
        object { 
            var skipNextUpdate = false 
            var lastContent = ""
        } 
    }

    UIKitView(
        modifier = modifier,
        factory = {
            val config = WKWebViewConfiguration()
            if (onContentChanged != null) {
                val controller = WKUserContentController()
                val handler = object : NSObject(), WKScriptMessageHandlerProtocol {
                    override fun userContentController(userContentController: WKUserContentController, didReceiveScriptMessage: WKScriptMessage) {
                        val body = didReceiveScriptMessage.body() as? String
                        if (body != null) {
                            state.skipNextUpdate = true
                            currentOnContentChanged?.invoke(body)
                        }
                    }
                }
                controller.addScriptMessageHandler(handler, "AndroidInterface") // Keep same name for compatibility
                config.userContentController = controller
            }
            
            val documentsDir = NSFileManager.defaultManager.URLsForDirectory(NSDocumentDirectory, NSUserDomainMask).first() as? NSURL

            WKWebView(frame = CGRectZero.readValue(), configuration = config).apply {
                setOpaque(false)
                backgroundColor = UIColor.clearColor()
                scrollView.backgroundColor = UIColor.clearColor()
                if (htmlContent.isNotEmpty()) {
                    loadHTMLString(htmlContent, documentsDir)
                    state.lastContent = htmlContent
                }
            }
        },
        update = { webView ->
            if (htmlContent.isEmpty()) return@UIKitView

            if (state.skipNextUpdate) {
                state.skipNextUpdate = false
                state.lastContent = htmlContent
                return@UIKitView
            }
            
            if (state.lastContent != htmlContent) {
                state.lastContent = htmlContent
                webView.setOpaque(false)
                webView.backgroundColor = UIColor.clearColor()
                webView.scrollView.backgroundColor = UIColor.clearColor()
                val documentsDir = NSFileManager.defaultManager.URLsForDirectory(NSDocumentDirectory, NSUserDomainMask).first() as? NSURL
                webView.loadHTMLString(htmlContent, documentsDir)
            }
        }
    )
}
