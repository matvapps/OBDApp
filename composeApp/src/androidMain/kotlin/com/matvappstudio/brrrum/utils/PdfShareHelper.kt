package android.print // Hack to access package-private constructors

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.File
import java.io.IOException

object PdfShareHelper {

    interface Callback {
        fun onPdfGenerated(file: File)
        fun onError(e: Exception)
    }

    fun generatePdf(context: Context, htmlContent: String, title: String, callback: Callback) {
        val handler = Handler(Looper.getMainLooper())
        handler.post {
            val webView = WebView(context).apply {
                settings.allowFileAccess = true
            }
            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    createPdf(context, webView, title, callback)
                }
            }
            webView.loadDataWithBaseURL("file:///", htmlContent, "text/html", "utf-8", null)
        }
    }

    private fun createPdf(context: Context, webView: WebView, title: String, callback: Callback) {
        val attributes = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setResolution(PrintAttributes.Resolution("pdf", "pdf", 600, 600))
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()

        val fileName = "${title.replace(" ", "_")}.pdf"
        val file = File(context.cacheDir, fileName)

        val adapter = webView.createPrintDocumentAdapter(title)

        try {
            val descriptor = ParcelFileDescriptor.open(
                file,
                ParcelFileDescriptor.MODE_READ_WRITE or ParcelFileDescriptor.MODE_CREATE or ParcelFileDescriptor.MODE_TRUNCATE
            )

            adapter.onLayout(null, attributes, null, object : PrintDocumentAdapter.LayoutResultCallback() {
                override fun onLayoutFinished(info: PrintDocumentInfo?, changed: Boolean) {
                    adapter.onWrite(arrayOf(PageRange.ALL_PAGES), descriptor, null, object : PrintDocumentAdapter.WriteResultCallback() {
                        override fun onWriteFinished(pages: Array<out PageRange>?) {
                            try {
                                descriptor.close()
                                callback.onPdfGenerated(file)
                            } catch (e: IOException) {
                                callback.onError(e)
                            }
                        }

                        override fun onWriteFailed(error: CharSequence?) {
                            try {
                                descriptor.close()
                            } catch (ignored: IOException) {
                            }
                            callback.onError(Exception(error?.toString() ?: "Unknown write error"))
                        }
                    })
                }

                override fun onLayoutFailed(error: CharSequence?) {
                    try {
                        descriptor.close()
                    } catch (ignored: IOException) {
                    }
                    callback.onError(Exception(error?.toString() ?: "Unknown layout error"))
                }
            }, null)
        } catch (e: Exception) {
            callback.onError(e)
        }
    }
}
