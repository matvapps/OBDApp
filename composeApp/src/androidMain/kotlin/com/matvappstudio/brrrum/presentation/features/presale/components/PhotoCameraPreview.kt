package com.matvappstudio.brrrum.presentation.features.presale.components

import android.content.Context
import android.net.Uri
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.matvappstudio.brrrum.presentation.features.presale.models.PhotoSlot
import com.matvappstudio.brrrum.presentation.features.presale.models.RequiredOrientation
import com.matvappstudio.brrrum.utils.DeviceOrientationState
import org.jetbrains.compose.resources.painterResource
import timber.log.Timber
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.Executor

@Composable
fun PhotoCameraPreview(
    modifier: Modifier = Modifier,
    currentSlot: PhotoSlot,
    orientationState: DeviceOrientationState,
    isOrientationCorrect: Boolean,
    onPhotoCaptured: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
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

                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                provider.unbindAll()
                provider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    imageCapture
                )
            } catch (e: Exception) {
                Timber.e(e, "PhotoCamera binding failed")
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            try {
                cameraProvider?.unbindAll()
            } catch (e: Exception) {
                Timber.e(e, "Error unbinding PhotoCamera")
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        // 1. Car Outline Overlay (Above camera preview)
        currentSlot.carOutline?.let { outline ->
            val isLandscape = currentSlot.requiredOrientation == RequiredOrientation.LANDSCAPE
            val outlineModifier = if (isLandscape) {
                Modifier.rotate(-90f).fillMaxSize().scale(1.5f)
            } else {
                Modifier.fillMaxSize()
            }
            val horizontalFlip = if (isLandscape && orientationState == DeviceOrientationState.LANDSCAPE_LEFT) -1f else 1f

            Image(
                painter = painterResource(outline),
                contentDescription = "Car Outline",
                modifier = outlineModifier.graphicsLayer {
                    scaleX = horizontalFlip
                },
                alpha = 0.3f,
                contentScale = ContentScale.Fit
            )
        }

        // 2. Interactive Shutter Button (Above the outline, only when orientation is correct)
        if (isOrientationCorrect) {
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            
            val scale by animateFloatAsState(if (isPressed) 0.9f else 1f, label = "buttonScale")
            val innerPadding by animateDpAsState(if (isPressed) 8.dp else 4.dp, label = "buttonPadding")

            val targetHorizontalBias = if (currentSlot.requiredOrientation == RequiredOrientation.PORTRAIT) {
                0f
            } else {
                when (orientationState) {
                    DeviceOrientationState.LANDSCAPE_RIGHT -> 0.85f
                    DeviceOrientationState.LANDSCAPE_LEFT -> -0.85f
                    else -> 0f
                }
            }
            val animatedBias by animateFloatAsState(
                targetValue = targetHorizontalBias,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "shutterBias"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    /*.padding(24.dp)*/,
                contentAlignment = BiasAlignment(animatedBias, 0.9f)
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.3f))
                        .padding(innerPadding)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) {
                            takePhoto(context, imageCapture, ContextCompat.getMainExecutor(context), onPhotoCaptured)
                        }
                )
            }
        }
    }
}

private fun takePhoto(
    context: Context,
    imageCapture: ImageCapture,
    executor: Executor,
    onPhotoCaptured: (String) -> Unit
) {
    val outputDirectory = getOutputDirectory(context)
    val photoFile = File(
        outputDirectory,
        SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS", Locale.US).format(System.currentTimeMillis()) + ".jpg"
    )

    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

    imageCapture.takePicture(
        outputOptions,
        executor,
        object : ImageCapture.OnImageSavedCallback {
            override fun onError(exc: ImageCaptureException) {
                Timber.e(exc, "Photo capture failed")
            }

            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                val savedUri = Uri.fromFile(photoFile)
                onPhotoCaptured(savedUri.toString())
            }
        }
    )
}

private fun getOutputDirectory(context: Context): File {
    val mediaDir = context.externalMediaDirs.firstOrNull()?.let {
        File(it, "Brrrum_Photos").apply { mkdirs() }
    }
    return if (mediaDir != null && mediaDir.exists()) mediaDir else context.filesDir
}
