package com.matvappstudio.brrrum.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGRectZero
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.NSMutableData
import platform.Foundation.NSValue
import platform.Foundation.create
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIEdgeInsetsMake
import platform.UIKit.UIGraphicsBeginPDFContextToData
import platform.UIKit.UIGraphicsBeginPDFPage
import platform.UIKit.UIGraphicsEndPDFContext
import platform.UIKit.UIGraphicsGetPDFContextBounds
import platform.UIKit.UIMarkupTextPrintFormatter
import platform.UIKit.UIPrintPageRenderer
import platform.UIKit.valueWithCGRect
import platform.darwin.NSObject
import platform.objc.sel_registerName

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
    
    @OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
    override fun sharePdf(htmlContent: String, title: String, onComplete: (() -> Unit)?) {
        val printFormatter = UIMarkupTextPrintFormatter(htmlContent)
        val renderer = UIPrintPageRenderer()
        renderer.addPrintFormatter(printFormatter, startingAtPageAtIndex = 0L)

        val pageSize = CGSizeMake(595.2, 841.8) // A4
        val pageMargins = UIEdgeInsetsMake(20.0, 20.0, 20.0, 20.0)
        
        val paperRect = pageSize.useContents { CGRectMake(0.0, 0.0, width, height) }
        val printableRect = pageSize.useContents {
            val sz = this
            pageMargins.useContents {
                val mg = this
                CGRectMake(mg.left, mg.top, sz.width - mg.left - mg.right, sz.height - mg.top - mg.bottom)
            }
        }
        
        val nsRenderer = renderer as NSObject
        nsRenderer.performSelector(sel_registerName("setValue:forKey:"), withObject = NSValue.valueWithCGRect(paperRect), _withObject = "paperRect")
        nsRenderer.performSelector(sel_registerName("setValue:forKey:"), withObject = NSValue.valueWithCGRect(printableRect), _withObject = "printableRect")
        
        val pdfData = NSMutableData.create(capacity = 0UL) ?: run {
            onComplete?.invoke()
            return
        }
        UIGraphicsBeginPDFContextToData(pdfData, paperRect, null)
        
        for (i in 0 until renderer.numberOfPages.toInt()) {
            UIGraphicsBeginPDFPage()
            renderer.drawPageAtIndex(i.toLong(), inRect = UIGraphicsGetPDFContextBounds())
        }
        
        UIGraphicsEndPDFContext()
        
        onComplete?.invoke()
        val activityViewController = UIActivityViewController(listOf(pdfData), null)
        UIApplication.sharedApplication.keyWindow?.rootViewController?.presentViewController(
            activityViewController,
            animated = true,
            completion = null
        )
    }
}
