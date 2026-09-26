package com.matvappstudio.brrrum.presentation.features.presale.components

import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import timber.log.Timber
import java.util.concurrent.Executors
import kotlin.math.max

@Composable
fun VinCameraPreview(
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    onVinDetected: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
        }
    }
    
    var activeDetectionRect by remember { mutableStateOf<Rect?>(null) }
    val detectionTracker = remember { DetectionTracker() }

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    val textRecognizer = remember {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    DisposableEffect(lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        var cameraProvider: ProcessCameraProvider? = null

        cameraProviderFuture.addListener({
            try {
                val provider = cameraProviderFuture.get()
                cameraProvider = provider
                
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                val executor = if (cameraExecutor.isShutdown) {
                    Executors.newSingleThreadExecutor()
                } else {
                    cameraExecutor
                }

                imageAnalysis.setAnalyzer(executor) { imageProxy ->
                    processImageProxy(
                        imageProxy, 
                        textRecognizer, 
                        previewView,
                        detectionTracker,
                        onUpdateRect = { activeDetectionRect = it },
                        onVinConfirmed = { onVinDetected(it) }
                    )
                }

                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageAnalysis)
            } catch (e: Exception) {
                Timber.e(e, "Camera binding failed")
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            try {
                cameraProvider?.unbindAll()
            } catch (e: Exception) {
                Timber.e(e, "Error unbinding Camera")
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            
            val boxWidth = canvasWidth * 0.85f
            val boxHeight = boxWidth * 0.4f
            val left = (canvasWidth - boxWidth) / 2
            val top = (canvasHeight - boxHeight) / 2.3f
            val cornerRadiusPx = 16.dp.toPx()
            
            val scanningRect = Rect(left, top, left + boxWidth, top + boxHeight)

            // 1. Draw dark background with a transparent hole
            drawRect(color = Color.Black.copy(alpha = 0.65f), size = size)
            drawRoundRect(
                color = Color.Transparent,
                topLeft = Offset(left, top),
                size = Size(boxWidth, boxHeight),
                cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                blendMode = BlendMode.Clear
            )

            // 2. Draw Active Highlight with extra padding to wrap text better
            activeDetectionRect?.let { rect ->
                val padding = 6.dp.toPx()
                val expandedRect = Rect(
                    left = rect.left - padding,
                    top = rect.top - padding,
                    right = rect.right + padding,
                    bottom = rect.bottom + padding
                )
                
                drawRoundRect(
                    color = Color(0xFF00FFD1).copy(alpha = 0.25f),
                    topLeft = Offset(expandedRect.left, expandedRect.top),
                    size = Size(expandedRect.width, expandedRect.height),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                drawRoundRect(
                    color = Color(0xFF00FFD1),
                    topLeft = Offset(expandedRect.left, expandedRect.top),
                    size = Size(expandedRect.width, expandedRect.height),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    style = Stroke(width = 2.dp.toPx())
                )
            }

            // 3. Draw AppTeal (or AppRed) rounded corners
            val activeColor = if (isError) Color(0xFFFF0000) else Color(0xFF00FFD1)
            val strokeWidth = 4.dp.toPx()
            val bracketLength = 32.dp.toPx()
            val r = cornerRadiusPx

            // Top Left bracket
            val pathTL = Path().apply {
                moveTo(scanningRect.left, scanningRect.top + bracketLength)
                lineTo(scanningRect.left, scanningRect.top + r)
                arcTo(
                    rect = Rect(scanningRect.left, scanningRect.top, scanningRect.left + r * 2, scanningRect.top + r * 2),
                    startAngleDegrees = 180f, sweepAngleDegrees = 90f, forceMoveTo = false
                )
                lineTo(scanningRect.left + bracketLength, scanningRect.top)
            }
            drawPath(pathTL, activeColor, style = Stroke(strokeWidth))

            // Top Right bracket
            val pathTR = Path().apply {
                moveTo(scanningRect.right - bracketLength, scanningRect.top)
                lineTo(scanningRect.right - r, scanningRect.top)
                arcTo(
                    rect = Rect(scanningRect.right - r * 2, scanningRect.top, scanningRect.right, scanningRect.top + r * 2),
                    startAngleDegrees = 270f, sweepAngleDegrees = 90f, forceMoveTo = false
                )
                lineTo(scanningRect.right, scanningRect.top + bracketLength)
            }
            drawPath(pathTR, activeColor, style = Stroke(strokeWidth))

            // Bottom Left bracket
            val pathBL = Path().apply {
                moveTo(scanningRect.left, scanningRect.bottom - bracketLength)
                lineTo(scanningRect.left, scanningRect.bottom - r)
                arcTo(
                    rect = Rect(scanningRect.left, scanningRect.bottom - r * 2, scanningRect.left + r * 2, scanningRect.bottom),
                    startAngleDegrees = 180f, sweepAngleDegrees = -90f, forceMoveTo = false
                )
                lineTo(scanningRect.left + bracketLength, scanningRect.bottom)
            }
            drawPath(pathBL, activeColor, style = Stroke(strokeWidth))

            // Bottom Right bracket
            val pathBR = Path().apply {
                moveTo(scanningRect.right, scanningRect.bottom - bracketLength)
                lineTo(scanningRect.right, scanningRect.bottom - r)
                arcTo(
                    rect = Rect(scanningRect.right - r * 2, scanningRect.bottom - r * 2, scanningRect.right, scanningRect.bottom),
                    startAngleDegrees = 0f, sweepAngleDegrees = 90f, forceMoveTo = false
                )
                lineTo(scanningRect.right - bracketLength, scanningRect.bottom)
            }
            drawPath(pathBR, activeColor, style = Stroke(strokeWidth))
        }
    }
}

private class DetectionTracker {
    private var lastVin: String? = null
    private var firstDetectionTime: Long = 0
    private val CONFIRMATION_THRESHOLD_MS = 100L

    fun track(vin: String): Boolean {
        val now = System.currentTimeMillis()
        if (vin == lastVin) {
            if (now - firstDetectionTime > CONFIRMATION_THRESHOLD_MS) {
                return true
            }
        } else {
            lastVin = vin
            firstDetectionTime = now
        }
        return false
    }

    fun reset() {
        lastVin = null
        firstDetectionTime = 0
    }
}

@OptIn(ExperimentalGetImage::class)
private fun processImageProxy(
    imageProxy: ImageProxy,
    recognizer: TextRecognizer,
    previewView: PreviewView,
    tracker: DetectionTracker,
    onUpdateRect: (Rect?) -> Unit,
    onVinConfirmed: (String) -> Unit
) {
    val mediaImage = imageProxy.image
    if (mediaImage != null) {
        val rotation = imageProxy.imageInfo.rotationDegrees
        val image = InputImage.fromMediaImage(mediaImage, rotation)
        
        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                val viewWidth = previewView.width.toFloat()
                val viewHeight = previewView.height.toFloat()
                
                val boxWidth = viewWidth * 0.85f
                val boxHeight = boxWidth * 0.4f
                val left = (viewWidth - boxWidth) / 2
                val top = (viewHeight - boxHeight) / 2.3f
                val scanningRect = Rect(left, top, left + boxWidth, top + boxHeight)

                var foundVin: String? = null
                var foundRect: Rect? = null

                for (block in visionText.textBlocks) {
                    for (line in block.lines) {
                        // Improved sanitization: remove all non-alphanumeric chars (dashes, dots, spaces)
                        val sanitizedText = line.text.uppercase().replace(Regex("[^A-Z0-9]"), "")
                        
                        // VIN standard check: 17 chars, no I, O, Q
                        if (sanitizedText.length == 17 && sanitizedText.matches(Regex("[A-HJ-NPR-Z0-9]{17}"))) {
                            
                            val boundingBox = line.boundingBox
                            if (boundingBox != null) {
                                val uiRect = mapRectToUi(boundingBox, imageProxy, viewWidth, viewHeight)
                                
                                // Center check to ensure user is aiming correctly
                                if (scanningRect.containsCenterOf(uiRect)) {
                                    foundVin = sanitizedText
                                    foundRect = uiRect
                                    break
                                }
                            }
                        }
                    }
                    if (foundVin != null) break
                }

                if (foundVin != null) {
                    onUpdateRect(foundRect)
                    if (tracker.track(foundVin)) {
                        onVinConfirmed(foundVin)
                        tracker.reset()
                    }
                } else {
                    onUpdateRect(null)
                    tracker.reset()
                }
            }
            .addOnFailureListener { e ->
                Timber.e(e, "Text recognition failed")
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    } else {
        imageProxy.close()
    }
}

private fun mapRectToUi(rect: android.graphics.Rect, imageProxy: ImageProxy, viewWidth: Float, viewHeight: Float): Rect {
    // 1. Get raw image dimensions considering rotation
    val isRotated = imageProxy.imageInfo.rotationDegrees % 180 != 0
    val imgWidth = if (isRotated) imageProxy.height.toFloat() else imageProxy.width.toFloat()
    val imgHeight = if (isRotated) imageProxy.width.toFloat() else imageProxy.height.toFloat()

    // 2. Calculate Scale matching PreviewView.ScaleType.FILL_CENTER (CenterCrop)
    val scale = max(viewWidth / imgWidth, viewHeight / imgHeight)
    
    // 3. Calculate Offsets (how much of the image is cropped out from edges)
    val offsetX = (imgWidth * scale - viewWidth) / 2
    val offsetY = (imgHeight * scale - viewHeight) / 2

    // 4. Map and apply scale/offset
    return Rect(
        left = rect.left * scale - offsetX,
        top = rect.top * scale - offsetY,
        right = rect.right * scale - offsetX,
        bottom = rect.bottom * scale - offsetY
    )
}

private fun Rect.containsCenterOf(other: Rect): Boolean {
    val centerX = (other.left + other.right) / 2
    val centerY = (other.top + other.bottom) / 2
    return centerX in left..right && centerY in top..bottom
}
