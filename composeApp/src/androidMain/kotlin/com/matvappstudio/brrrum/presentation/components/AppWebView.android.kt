package com.matvappstudio.brrrum.presentation.components

import android.graphics.Color
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
actual fun AppWebView(
    htmlContent: String,
    modifier: Modifier,
    onContentChanged: ((String) -> Unit)?
) {
    val currentOnContentChanged by rememberUpdatedState(onContentChanged)
    // Use a simple object to hold the flag without triggering recomposition
    val state = remember { object { var skipNextUpdate = false } }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                webViewClient = WebViewClient()
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = true
                setBackgroundColor(Color.TRANSPARENT)
                setLayerType(View.LAYER_TYPE_HARDWARE, null)
                
                if (onContentChanged != null) {
                    addJavascriptInterface(object {
                        @JavascriptInterface
                        fun onContentChanged(newContent: String) {
                            post {
                                state.skipNextUpdate = true
                                currentOnContentChanged?.invoke(newContent)
                            }
                        }
                    }, "AndroidInterface")
                }
                
                if (htmlContent.isNotEmpty()) {
                    loadDataWithBaseURL("file:///", htmlContent, "text/html", "UTF-8", null)
                    tag = htmlContent
                }
            }
        },
        update = { webView ->
            if (htmlContent.isEmpty()) return@AndroidView
            
            if (state.skipNextUpdate) {
                state.skipNextUpdate = false
                webView.tag = htmlContent
                return@AndroidView
            }
            
            if (webView.tag != htmlContent) {
                webView.tag = htmlContent
                webView.loadDataWithBaseURL("file:///", htmlContent, "text/html", "UTF-8", null)
            }
        }
    )
}
