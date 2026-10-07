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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.btn_base_pdf
import brrrum.composeapp.generated.resources.btn_light_pdf
import brrrum.composeapp.generated.resources.dialog_subtitle_pdf_export
import brrrum.composeapp.generated.resources.dialog_title_pdf_export
import brrrum.composeapp.generated.resources.ic_share
import brrrum.composeapp.generated.resources.share_title
import brrrum.composeapp.generated.resources.title_analysis_result
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.base.LocalLanguageCode
import com.matvappstudio.brrrum.presentation.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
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

    val showExportDialog = remember { mutableStateOf(false) }

    val htmlContent = remember(message, languageCode) {
        val msg = message ?: return@remember ""
        val content = msg.fullAnalysis ?: msg.text
        val title = reportTitle
        val timestamp = DateTimeUtils.formatDate(msg.timestamp, languageCode)
        wrapHtmlContent(title, timestamp, content, false)
    }

    BaseScreen(
        title = stringResource(Res.string.title_analysis_result),
        onBackClick = onBack,
        actions = {
            IconButton(
                onClick = {
                    showExportDialog.value = true
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_share),
                    contentDescription = stringResource(Res.string.share_title),
                    modifier = Modifier.size(28.dp),
                    tint = Color.White
                )
            }
        }
    ) {
        if (showExportDialog.value) {
            AppAlertDialog(
                title = stringResource(Res.string.dialog_title_pdf_export),
                subtitle = stringResource(Res.string.dialog_subtitle_pdf_export),
                onDismissRequest = { showExportDialog.value = false },
                buttons = {
                    AppTealButton(
                        text = stringResource(Res.string.btn_light_pdf),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showExportDialog.value = false
                            val msg = message ?: return@AppTealButton
                            val content = msg.fullAnalysis ?: msg.text
                            val timestamp = DateTimeUtils.formatDate(msg.timestamp, languageCode)
                            val lightHtml = wrapHtmlContent(reportTitle, timestamp, content, true)
                            shareManager.sharePdf(lightHtml, reportTitle)
                        }
                    )
                    AppOrangeButton(
                        text = stringResource(Res.string.btn_base_pdf),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showExportDialog.value = false
                            shareManager.sharePdf(htmlContent, reportTitle)
                        }
                    )
                }
            )
        }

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

private fun wrapHtmlContent(title: String, timestamp: String, content: String, isLight: Boolean): String {
    val backgroundColor = if (isLight) "#FFFFFF" else "#161D1C"
    val textColor = if (isLight) "#000000" else "#FFFFFF"
    val accentColor = if (isLight) "#00806B" else "#00FFD1"
    val grayColor = if (isLight) "#666666" else "#9EABA9"
    val dividerColor = if (isLight) "rgba(0, 0, 0, 0.1)" else "rgba(158, 171, 169, 0.2)"
    val tableBg = if (isLight) "rgba(0, 0, 0, 0.02)" else "rgba(255, 255, 255, 0.03)"

    return """
        <html>
        <head>
            <meta charset="UTF-8">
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
                .header-container {
                    display: flex;
                    align-items: center;
                    margin-bottom: 20px;
                }
                .app-icon {
                    width: 48px;
                    height: 48px;
                    margin-right: 15px;
                }
                .header-text {
                    flex: 1;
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
                    background-color: $dividerColor;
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
                    background-color: $tableBg;
                    font-size: 13px;
                }
                th, td {
                    border: 1px solid $dividerColor;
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
                .status-badge {
                    display: inline-block;
                    padding: 6px 14px;
                    border-radius: 20px;
                    font-size: 13px;
                    font-weight: bold;
                    margin: 8px 0 16px 0;
                }
                .status-success {
                    background-color: rgba(0, 255, 170, 0.15);
                    color: #00FFAA;
                    border: 1px solid #00FFAA;
                }
                .status-warning {
                    background-color: rgba(255, 165, 0, 0.15);
                    color: #FFA500;
                    border: 1px solid #FFA500;
                }
                .status-error {
                    background-color: rgba(255, 77, 77, 0.15);
                    color: #FF4D4D;
                    border: 1px solid #FF4D4D;
                }
                .score-badge-card {
                    padding: 12px 16px;
                    border-radius: 12px;
                    font-size: 15px;
                    font-weight: bold;
                    margin: 12px 0 20px 0;
                    display: inline-block;
                }
                .score-badge-card span {
                    font-size: 18px;
                    font-weight: 800;
                }
                .score-green {
                    background-color: rgba(0, 255, 170, 0.12);
                    color: #00FFAA;
                    border: 1px solid rgba(0, 255, 170, 0.4);
                }
                .score-yellow {
                    background-color: rgba(255, 165, 0, 0.12);
                    color: #FFA500;
                    border: 1px solid rgba(255, 165, 0, 0.4);
                }
                .score-red {
                    background-color: rgba(255, 77, 77, 0.12);
                    color: #FF4D4D;
                    border: 1px solid rgba(255, 77, 77, 0.4);
                }
                .highlight-val {
                    color: $accentColor;
                    font-weight: bold;
                }
                .highlight-critical {
                    color: #FF4D4D;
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
            <div class="header-container">
                <div class="app-icon">
                    <svg viewBox="0 0 1024 1024" xmlns="http://www.w3.org/2000/svg">
                        <path d="M411.3,27.1c-16.3,2.1 -36.6,9.5 -52,19 -10.6,6.6 -29.6,25 -37,35.9 -7.1,10.5 -14.6,25.9 -17.8,36.5 -1.5,4.9 -2.9,9.6 -3.1,10.2 -0.2,0.7 -1.6,1.3 -3.1,1.3 -3.8,-0 -20.1,4.5 -29,8.1 -64.8,25.7 -104.2,87.9 -104.3,164.7l-0.1,14.7 -7.7,5.7c-26.8,19.7 -48.1,46.9 -58.5,74.9 -14.7,39.2 -14.1,78.2 1.8,115.9 10.1,23.7 25.3,44.1 47.6,63.7 3.5,3 3.6,3.3 2.8,7.5 -0.5,2.3 -1.2,12.8 -1.5,23.3 -0.5,14.8 -0.3,21.6 1,31 5.1,37 18.3,67 41.8,95 29.7,35.5 67.6,55.8 114,61.1l5.7,0.7 0.6,5.6c2.1,20.1 7.3,38.3 15.6,54.1 20.3,38.7 63.1,69.9 109.3,79.6 24.2,5 46.9,4.3 62.3,-1.9 24,-9.7 46,-36.5 56.8,-69 7.7,-23.3 8.5,-32.1 8.5,-95.7 0,-29.4 0.3,-64 0.7,-76.7l0.6,-23.3 41.4,-0 41.3,-0 0,57.7 0,57.8 -5.1,3c-2.8,1.6 -8,6 -11.5,9.8 -10.6,11.2 -15.4,23.2 -15.4,38.5 0,19.7 9,36.5 25.3,47.1 9.9,6.4 16.4,8.4 29.5,8.9 10,0.4 12.2,0.1 19.6,-2.2 13.7,-4.2 25.6,-13.7 33,-26 14.9,-24.8 6.4,-57.5 -19.2,-74.5l-8.2,-5.5 0,-71.3c0,-77.7 0.2,-74.4 -5.7,-82.1 -1.4,-1.9 -5,-4.6 -8.2,-6.1l-5.6,-2.6 -53.9,-0.3 -54,-0.3 0.2,-4.2c0.2,-2.3 0.9,-15.2 1.7,-28.7 0.8,-13.5 1.5,-28.7 1.5,-33.8l0,-9.2 133,-0 133,-0 0,92.3 0,92.3 -6.1,3.5c-12.1,6.7 -23,21.9 -26.5,36.5 -2.2,9.3 -1.4,24.5 1.6,33.3 3.1,8.7 11,20.2 17.8,25.7 11.2,9.1 23,13.4 37,13.4 15.9,-0 29.9,-5.7 41.3,-17 18.5,-18.2 22.8,-44.5 11.2,-68 -4.5,-9.2 -16.1,-21.3 -24,-24.9l-5.3,-2.4 -0.2,-107.7 -0.3,-107.7 -3,-4.9c-1.9,-3 -4.9,-6 -7.9,-7.9l-4.9,-3 -146.9,-0.3 -146.8,-0.2 0.2,-39.8 0.3,-39.7 118.7,-0.3 118.7,-0.2 2.7,5.7c3.9,8.2 16.1,20.4 24.6,24.3 7.2,3.4 18,6 24.8,6 7,-0 17.9,-2.7 24.8,-6.1 7.8,-3.8 18.5,-13.7 23.1,-21.3 9.2,-15.3 9.5,-36.6 0.8,-53 -4.2,-8 -14,-18.2 -21.8,-22.9 -24.8,-14.7 -56,-8.5 -72.1,14.3l-4.2,6 -121.3,-0 -121.3,-0 0,-8.3c0,-4.6 -0.3,-17.9 -0.7,-29.5l-0.6,-21.1 61.9,-0.3c61.5,-0.3 61.9,-0.3 66,-2.5 4.8,-2.5 10.1,-8.3 12,-12.9 1.1,-2.7 1.4,-14.7 1.4,-63.3l0,-59.9 5.8,-3.2c12.5,-7.1 24.6,-23.9 27.2,-37.9 6.6,-35.9 -21.2,-70 -57.2,-70.1 -21.4,-0 -40.7,11.7 -50.5,30.6 -9.5,18.2 -9.8,36.5 -1,54.4 4.3,8.8 15.1,19.7 23.4,23.6l6.2,2.9 0,46 0.1,46 -48.8,-0 -48.7,-0 -2.1,-25.5c-5.5,-65 -13,-108.4 -24,-139.2 -13.1,-36.4 -52.6,-66.9 -94.9,-73.3 -10.6,-1.6 -27.9,-1.8 -38.2,-0.4zM444,79.1c22.8,3.6 45.9,23 57.5,48.3 3.8,8.3 8.6,22.7 11.2,34.1 1.7,7.7 1.8,20.6 1.7,325.5 -0.2,235.2 -0.5,320 -1.4,327.2 -3.5,29.1 -15.6,49.4 -35,58.7 -7,3.3 -8.3,3.6 -18.5,3.9 -7.6,0.3 -13.1,-0.1 -17.8,-1.2 -32.6,-7.6 -59.9,-34.2 -68.9,-67.1 -1.7,-6.5 -2.2,-10.8 -2.2,-23.5 -0.1,-13.4 0.2,-16.5 2.2,-23.3 9.7,-32.6 33.7,-58.5 74.4,-80.1 13.3,-7 16,-9.3 19.2,-15.9 3.5,-7.4 4.2,-13.3 2.1,-20.3 -4.6,-15.8 -18.4,-24 -34.4,-20.4 -10.5,2.3 -32,14.6 -51.6,29.4 -26.7,20.2 -53.8,54.8 -63.1,80.7l-1.8,5 -4.6,-0.7c-12.3,-1.8 -34.1,-10.8 -47.5,-19.6 -28.6,-19.1 -48.1,-47.7 -54.5,-80.3 -2.9,-14.6 -3.1,-36.1 -0.4,-53 3.9,-25 2.1,-31.2 -12.6,-42.5 -11.1,-8.5 -24.9,-21.8 -31.1,-30 -6.7,-8.7 -15.4,-26.5 -18.1,-37 -3.1,-12.2 -3.1,-32.9 0,-45.3 4.1,-16.3 11.5,-30.5 23.6,-44.9 7.2,-8.6 17.7,-17.6 32.9,-28 17.9,-12.3 20.3,-17.3 17.3,-35.1 -5,-29.5 0.6,-62 15.1,-87.2 12.8,-22.3 28.2,-36.6 51.8,-48.1 6.1,-3 11.3,-5.4 11.7,-5.4 0.4,-0 1.7,3.3 2.9,7.2 6.8,21.3 23,45.1 42.2,61.9 12.5,10.9 17.9,13.4 28.2,13.4 6.2,-0 8.9,-0.5 12,-2.2 14.2,-7.5 18.8,-22.6 11.4,-37.1 -2.8,-5.3 -4.7,-7.6 -10.4,-11.9 -23.5,-17.8 -34.7,-40.1 -33.2,-66.3 1,-18.7 8.1,-33.6 22.6,-48 9.8,-9.7 18.1,-14.9 29.6,-18.6 12.8,-4.1 22.1,-4.7 37.5,-2.3zM698.9,108.7c3.5,2.7 6.1,7.6 6.1,11.5 0,1.3 -0.9,4.2 -2,6.6 -1.5,3.3 -2.9,4.7 -6.2,6.2 -5.5,2.5 -7.9,2.5 -12.9,-0 -5,-2.6 -7.9,-7.2 -7.9,-12.8 0,-7.2 2.9,-11.3 9.7,-13.8 4.7,-1.7 8.8,-0.9 13.2,2.3zM872.8,385c6.9,4.2 9.4,13.9 5.2,20.7 -8.1,13.3 -28.5,6.1 -26.7,-9.5 0.6,-5.3 3,-8.8 7.7,-11.3 4.5,-2.4 9.7,-2.4 13.8,0.1zM872.8,770.7c8.8,6.4 8,20.8 -1.3,26 -9.3,5.3 -19.7,0.7 -22.5,-9.8 -2,-7.2 2,-14.9 9,-17.8 3.7,-1.6 11.7,-0.7 14.8,1.6zM682.8,821.7c5.1,3.8 6.7,7 6.7,13.6 0,7.7 -2.7,12 -9.3,14.9 -14.3,6.4 -28.4,-11.3 -19.3,-24.1 4.9,-6.9 15.7,-9 21.9,-4.4z" fill="${accentColor}"/></svg>
                </div>
                <div class="header-text">
                    <div class="title">$title</div>
                    <div class="timestamp">$timestamp</div>
                </div>
            </div>
            <div class="divider"></div>
            <div class="content">
                $content
            </div>
        </body>
        </html>
    """.trimIndent()
}
