package com.matvappstudio.obdapp.presentation.aiagent.result

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.view.View
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.data.db.app.dao.ChatDao
import com.matvappstudio.obdapp.databinding.FragmentAnalysisResultBinding
import com.matvappstudio.obdapp.presentation.base.BaseFragment
import com.matvappstudio.obdapp.utils.makeVisible
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.koin.android.ext.android.inject
import timber.log.Timber
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import kotlin.coroutines.resume
import com.matvappstudio.obdapp.presentation.base.BaseActivity
import com.matvappstudio.obdapp.databinding.ActivityBaseBinding
import com.matvappstudio.obdapp.utils.dpToPx

class AnalysisResultFragment : BaseFragment<FragmentAnalysisResultBinding>() {

    private val chatDao: ChatDao by inject()
    private var messageId: Long = -1
    private var fullReport: String? = null

    override fun getViewBinding() = FragmentAnalysisResultBinding.inflate(layoutInflater)

    override fun setUp() {
        messageId = arguments?.getLong(EXTRA_MESSAGE_ID, -1L) ?: -1L
        
        if (messageId == -1L) {
            getBaseActivity()?.goBack()
            return
        }

        loadAnalysis()
    }

    private fun loadAnalysis() {
        lifecycleScope.launch {
            val message = chatDao.getMessageById(messageId)
            if (message != null) {
                fullReport = message.fullAnalysis ?: message.text
                val title = message.title ?: getString(R.string.title_analysis_result)
                val timestamp = SimpleDateFormat("dd MMMM, HH:mm", Locale.getDefault()).format(Date(message.timestamp))
                
                val iconBase64 = getIconBase64()
                val styledHtml = wrapHtmlContent(title, timestamp, fullReport ?: "", iconBase64)
                val webView = view?.findViewById<WebView>(R.id.web_analysis_content)
                
                webView?.addJavascriptInterface(object {
                    @JavascriptInterface
                    fun onContentChanged(newContent: String) {
                        lifecycleScope.launch(Dispatchers.IO) {
                            val currentMessage = chatDao.getMessageById(messageId)
                            if (currentMessage != null) {
                                chatDao.insertMessage(currentMessage.copy(fullAnalysis = newContent))
                                fullReport = newContent
                            }
                        }
                    }
                }, "AndroidInterface")

                webView?.settings?.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    loadsImagesAutomatically = true
                    mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                }
                webView?.loadDataWithBaseURL(null, styledHtml, "text/html", "UTF-8", null)
                
                getBaseActivity()?.apply {
                    btnAction.makeVisible()
                    btnAction.setImageResource(R.drawable.ic_share)
                    btnAction.setOnClickListener {
                        shareAnalysis()
                    }
                }
            } else {
                getBaseActivity()?.goBack()
            }
        }
    }

    private fun getIconBase64(): String {
        return try {
            val drawable = ContextCompat.getDrawable(requireContext(), R.mipmap.ic_launcher) ?: return ""
            val bitmap = if (drawable is BitmapDrawable) {
                drawable.bitmap
            } else {
                val b = Bitmap.createBitmap(drawable.intrinsicWidth.coerceAtLeast(1), drawable.intrinsicHeight.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
                val canvas = Canvas(b)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                b
            }
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
        } catch (e: Exception) {
            ""
        }
    }

    private fun wrapHtmlContent(title: String, timestamp: String, content: String, iconBase64: String): String {
        val backgroundColor = "#161D1C"
        val textColor = "#FFFFFF"
        val accentColor = "#00FFD1"
        val grayColor = "#9EABA9"

        val iconHtml = if (iconBase64.isNotEmpty()) {
            "<img src=\"data:image/png;base64,$iconBase64\" class=\"app-icon\" />"
        } else ""

        return """
            <html>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1.0, user-scalable=no">
                <style>
                    body {
                        background-color: $backgroundColor;
                        color: $textColor;
                        font-family: 'Montserrat', sans-serif;
                        line-height: 1.6;
                        padding: 20px;
                        margin: 0;
                        font-size: 14px;
                    }
                    .header {
                        display: flex;
                        align-items: center;
                        margin-bottom: 20px;
                    }
                    .app-icon {
                        width: 40px;
                        height: 40px;
                        margin-right: 12px;
                        border-radius: 8px;
                    }
                    .title-container {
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
                        box-shadow: 0 4px 8px rgba(0,0,0,0.5);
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

                    .print-mode {
                        background-color: white !important;
                        color: black !important;
                    }
                    .print-mode .header { color: black !important; }
                    .print-mode .title, .print-mode h2, .print-mode strong { color: #008B76 !important; }
                    .print-mode .divider { background-color: #eee !important; opacity: 1 !important; }
                    .print-mode .timestamp { color: #666 !important; }
                    .print-mode table { background-color: white !important; }
                    .print-mode th { background-color: #f0f0f0 !important; color: #008B76 !important; }
                    .print-mode td, .print-mode th { border: 1px solid #ccc !important; }
                    .print-mode img { box-shadow: none !important; }

                    @media print {
                        body {
                            background-color: white !important;
                            color: black !important;
                            padding: 0 !important;
                            font-size: 12pt !important;
                        }
                        .header {
                            color: black !important;
                        }
                        .title {
                            color: #008B76 !important;
                        }
                        h2, strong {
                            color: #008B76 !important;
                        }
                        .divider {
                            background-color: #eee !important;
                            opacity: 1 !important;
                        }
                        .timestamp {
                            color: #666 !important;
                        }
                        table {
                            background-color: white !important;
                            width: 100% !important;
                            table-layout: auto !important;
                            border-collapse: collapse !important;
                            margin: 10px 0 !important;
                        }
                        th {
                            background-color: #f0f0f0 !important;
                            color: #008B76 !important;
                        }
                        td, th {
                            border: 1px solid #ccc !important;
                            word-break: break-word !important;
                            font-size: 10pt !important;
                        }
                        img {
                            box-shadow: none !important;
                            max-width: 100% !important;
                        }
                        * {
                            -webkit-print-color-adjust: exact;
                            print-color-adjust: exact;
                        }
                    }
                </style>
                <script>
                    function notifyContentChanged() {
                        const content = document.querySelector('.content').innerHTML;
                        AndroidInterface.onContentChanged(content);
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
                    $iconHtml
                    <div class="title-container">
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

    private fun shareAnalysis() {
        val html = fullReport ?: return
        val title = (getBaseActivity() as? BaseActivity<*>)?.let { it.baseBinding.toolbar.txtvTitle.text.toString() } ?: getString(R.string.title_analysis_result)
        val timestamp = SimpleDateFormat("dd MMMM, HH:mm", Locale.getDefault()).format(Date()) // Use current or saved timestamp
        
        lifecycleScope.launch {
            try {
                val iconBase64 = getIconBase64()
                val styledHtml = wrapHtmlContent(title, timestamp, html, iconBase64)
                
                val pdfFile = generatePdfFromHtml(styledHtml)
                if (pdfFile != null && pdfFile.exists()) {
                    val contentUri = FileProvider.getUriForFile(
                        requireContext(),
                        "${requireContext().packageName}.fileprovider",
                        pdfFile
                    )
                    
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, contentUri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    startActivity(Intent.createChooser(intent, getString(R.string.share_title)))
                }
            } catch (e: Exception) {
                Timber.e(e, "Error sharing PDF")
            }
        }
    }

    private suspend fun generatePdfFromHtml(html: String): File? = withContext(Dispatchers.Main) {
        val cacheDir = requireContext().cacheDir
        val pdfFile = File(cacheDir, "analysis_report.pdf")

        suspendCancellableCoroutine { continuation ->
            val webView = WebView(requireContext())
            val renderWidth = 1200 // Logical width for rendering (desktop-like)
            val pageWidth = 595    // A4 width in points (1/72 inch)
            val pageHeight = 842   // A4 height in points
            
            val scale = pageWidth.toFloat() / renderWidth.toFloat()

            webView.settings.javaScriptEnabled = true
            webView.settings.loadWithOverviewMode = true
            webView.settings.useWideViewPort = true
            
            // Crucial for capturing off-screen content
            webView.setLayerType(View.LAYER_TYPE_SOFTWARE, null)
            
            // Initial layout
            webView.layout(0, 0, renderWidth, pageHeight)

            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    lifecycleScope.launch {
                        delay(1200) // Wait for rendering
                        
                        try {
                            view?.evaluateJavascript("document.body.classList.add('print-mode');", null)
                            delay(300)

                            // 1. Measure full content height accurately
                            view?.measure(
                                View.MeasureSpec.makeMeasureSpec(renderWidth, View.MeasureSpec.EXACTLY),
                                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                            )
                            val contentHeight = view?.measuredHeight ?: 0
                            
                            // 2. Re-layout to the FULL content height
                            view?.layout(0, 0, renderWidth, contentHeight)
                            delay(500) // Let it settle

                            val document = PdfDocument()
                            
                            // Calculate dynamic page height in points
                            val dynamicPageHeight = (contentHeight * scale).toInt().coerceAtLeast(pageHeight)

                            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, dynamicPageHeight, 1).create()
                            val page = document.startPage(pageInfo)
                            val canvas = page.canvas

                            // Scale from logical render width (1200) to A4 points (595)
                            canvas.scale(scale, scale)
                            
                            // Draw everything at once
                            view?.draw(canvas)
                            document.finishPage(page)

                            withContext(Dispatchers.IO) {
                                FileOutputStream(pdfFile).use { out ->
                                    document.writeTo(out)
                                }
                            }
                            document.close()
                            if (continuation.isActive) continuation.resume(pdfFile)
                        } catch (e: Exception) {
                            Timber.e(e, "PDF generation failed")
                            if (continuation.isActive) continuation.resume(null)
                        } finally {
                            view?.destroy()
                        }
                    }
                }
            }

            webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
        }
    }

    companion object {
        const val EXTRA_MESSAGE_ID = "extra_message_id"

        fun createBundle(messageId: Long): Bundle {
            return Bundle().apply {
                putLong(EXTRA_MESSAGE_ID, messageId)
            }
        }
    }
}
