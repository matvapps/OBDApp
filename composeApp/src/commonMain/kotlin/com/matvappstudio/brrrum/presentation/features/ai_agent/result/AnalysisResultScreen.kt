package com.matvappstudio.brrrum.presentation.features.ai_agent.result

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ic_share
import brrrum.composeapp.generated.resources.share_title
import brrrum.composeapp.generated.resources.title_analysis_result
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.base.LocalLanguageCode
import com.matvappstudio.brrrum.utils.DateTimeUtils
import com.matvappstudio.brrrum.utils.rememberShareManager
import com.multiplatform.webview.jsbridge.IJsMessageHandler
import com.multiplatform.webview.jsbridge.JsMessage
import com.multiplatform.webview.jsbridge.rememberWebViewJsBridge
import com.multiplatform.webview.web.WebView
import com.multiplatform.webview.web.WebViewNavigator
import com.multiplatform.webview.web.rememberWebViewStateWithHTMLData
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AnalysisResultScreen(
    viewModel: AnalysisResultViewModel,
    onBack: () -> Unit
) {
    val message by viewModel.message.collectAsStateWithLifecycle()
    val shareManager = rememberShareManager()
    val languageCode = LocalLanguageCode.current
    
    val defaultTitle = stringResource(Res.string.title_analysis_result)
    val reportTitle = remember(message, defaultTitle) { message?.analysisType?.name ?: defaultTitle }
    val reportText = remember(message) { message?.fullAnalysis ?: message?.text ?: "" }

    val htmlContent = remember(message, languageCode) {
        val msg = message ?: return@remember ""
        val content = msg.fullAnalysis ?: msg.text
        val title = reportTitle
        val timestamp = DateTimeUtils.formatDate(msg.timestamp, languageCode)
        wrapHtmlContent(title, timestamp, content)
    }

    BaseScreen(
        title = stringResource(Res.string.title_analysis_result),
        onBackClick = onBack,
        actions = {
            IconButton(onClick = {
                shareManager.shareText(reportText, reportTitle)
            }) {
                Icon(
                    painter = painterResource(Res.drawable.ic_share),
                    contentDescription = stringResource(Res.string.share_title),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp)) {
            val webViewState = rememberWebViewStateWithHTMLData(htmlContent)
            val jsBridge = rememberWebViewJsBridge()

            LaunchedEffect(jsBridge) {
                jsBridge.register(object : IJsMessageHandler {
                    override fun methodName(): String = "onContentChanged"
                    override fun handle(
                        message: JsMessage,
                        navigator: WebViewNavigator?,
                        callback: (String) -> Unit
                    ) {
                        viewModel.updateContent(message.params)
                        callback("OK")
                    }
                })
            }

            WebView(
                state = webViewState,
                modifier = Modifier.fillMaxSize(),
                webViewJsBridge = jsBridge
            )
        }
    }
}

private fun wrapHtmlContent(title: String, timestamp: String, content: String): String {
    val backgroundColor = "#161D1C"
    val textColor = "#FFFFFF"
    val accentColor = "#00FFD1"
    val grayColor = "#9EABA9"

    return """
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0, user-scalable=no">
            <style>
                body {
                    background-color: $backgroundColor;
                    color: $textColor;
                    font-family: sans-serif;
                    line-height: 1.6;
                    padding: 20px;
                    margin: 0;
                    font-size: 14px;
                }
                .header {
                    margin-bottom: 20px;
                }
                .title {
                    color: $accentColor;
                    font-size: 20px;
                    font-weight: bold;
                    margin: 0;
                }
                .timestamp {
                    color: $grayColor;
                    font-size: 12px;
                    margin-top: 4px;
                }
                .divider {
                    height: 1px;
                    background-color: $grayColor;
                    opacity: 0.2;
                    margin: 16px 0;
                }
                h2 {
                    color: $accentColor;
                    font-size: 18px;
                    margin-top: 24px;
                    margin-bottom: 12px;
                    border-left: 4px solid $accentColor;
                    padding-left: 10px;
                }
                p {
                    margin-bottom: 14px;
                }
                table {
                    width: 100%;
                    border-collapse: collapse;
                    margin: 20px 0;
                    background-color: rgba(255, 255, 255, 0.03);
                    font-size: 13px;
                }
                th, td {
                    border: 1px solid rgba(158, 171, 169, 0.3);
                    padding: 10px;
                    text-align: left;
                }
                th {
                    background-color: rgba(0, 255, 209, 0.1);
                    color: $accentColor;
                }
                ul {
                    padding-left: 25px;
                    margin-bottom: 16px;
                }
                li {
                    margin-bottom: 10px;
                }
                input[type="checkbox"] {
                    margin-right: 12px;
                    transform: scale(1.3);
                    accent-color: $accentColor;
                }
                img {
                    max-width: 100%;
                    height: auto;
                    border-radius: 12px;
                    margin: 15px 0;
                }
                strong {
                    color: $accentColor;
                }
                .warning {
                    color: #FF4D00;
                    font-weight: bold;
                }
                .critical {
                    color: #FF0000;
                    font-weight: bold;
                }
            </style>
            <script>
                function notifyContentChanged() {
                    const content = document.querySelector('.content').innerHTML;
                    if (window.kmpJsBridge) {
                        window.kmpJsBridge.callNative("onContentChanged", content, function(res){});
                    } else if (window.AndroidInterface) {
                        window.AndroidInterface.onContentChanged(content);
                    }
                }
                
                document.addEventListener('change', function(e) {
                    if (e.target && e.target.type === 'checkbox') {
                        if (e.target.checked) {
                            e.target.setAttribute('checked', 'checked');
                        } else {
                            e.target.removeAttribute('checked');
                        }
                        notifyContentChanged();
                    }
                });
            </script>
        </head>
        <body>
            <div class="header">
                <div class="title">$title</div>
                <div class="timestamp">$timestamp</div>
            </div>
            <div class="divider"></div>
            <div class="content">
                $content
            </div>
        </body>
        </html>
    """.trimIndent()
}
