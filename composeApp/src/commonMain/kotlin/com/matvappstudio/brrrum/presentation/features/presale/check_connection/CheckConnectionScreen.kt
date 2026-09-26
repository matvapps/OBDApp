package com.matvappstudio.brrrum.presentation.features.presale.check_connection

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.btn_connect
import brrrum.composeapp.generated.resources.btn_scan_again
import brrrum.composeapp.generated.resources.ic_adapter_connected
import brrrum.composeapp.generated.resources.ic_done
import brrrum.composeapp.generated.resources.presale_btn_continue_analysis
import brrrum.composeapp.generated.resources.presale_check_connection_header
import brrrum.composeapp.generated.resources.presale_connected_to_device
import brrrum.composeapp.generated.resources.presale_successfully_connected
import brrrum.composeapp.generated.resources.vin_correct_overlay
import brrrum.composeapp.generated.resources.vin_mismatch_subtitle
import brrrum.composeapp.generated.resources.vin_mismatch_title
import com.matvappstudio.brrrum.presentation.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisStatus
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.AnalysisResultData
import com.matvappstudio.brrrum.presentation.theme.AppGreen
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun CheckConnectionScreen(
    viewModel: CheckConnectionViewModel,
    userVin: String?,
    onBack: () -> Unit,
    onConnectClick: () -> Unit,
    onContinue: () -> Unit,
    onRecordObdVinAnalysis: (AnalysisResultData) -> Unit,
    onResetToVinScan: () -> Unit
) {
    val status by viewModel.status.collectAsState()
    val connectedDeviceName by viewModel.connectedDeviceName.collectAsState()
    val obdVin by viewModel.obdVin.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    var isFirstResume by remember { mutableStateOf(true) }
    var showMismatchDialog by remember { mutableStateOf(false) }
    var showSuccessOverlay by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.startChecking(withAnimation = true)
    }

    LaunchedEffect(status) {
        if (status == ConnectionCheckStatus.CONNECTED) {
            delay(1000) // Wait for VIN request 0902 to arrive from ECU
            val ecuVin = obdVin?.trim()?.uppercase()
            val scannedVin = userVin?.trim()?.uppercase()

            if (!ecuVin.isNullOrBlank() && !scannedVin.isNullOrBlank()) {
                if (ecuVin == scannedVin) {
                    onRecordObdVinAnalysis(AnalysisResultData(AnalysisStatus.COMPLETED_SUCCESS, "OBD VIN matches scanned VIN: $ecuVin"))
                    showSuccessOverlay = true
                    delay(1000)
                    showSuccessOverlay = false
                    onContinue()
                } else {
                    onRecordObdVinAnalysis(AnalysisResultData(AnalysisStatus.COMPLETED_ERROR, "OBD VIN mismatch: ECU=$ecuVin, Scanned=$scannedVin"))
                    showMismatchDialog = true
                }
            } else {
                onRecordObdVinAnalysis(AnalysisResultData(AnalysisStatus.COMPLETED_SUCCESS, "OBD VIN verification skipped or not reported"))
                delay(500)
                onContinue()
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (!isFirstResume) {
                    viewModel.quickCheck()
                }
                isFirstResume = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = FullToolbarHeight - 16.dp)
    ) {
        // Ripple alpha state to handle smooth termination
        val rippleLayerAlpha by animateFloatAsState(
            targetValue = if (status == ConnectionCheckStatus.CHECKING) 1f else 0f,
            animationSpec = tween(1000),
            label = "RippleLayerAlpha"
        )

        // 1. Adapter and Ripples - ABSOLUTELY FIXED IN SCREEN CENTER
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (rippleLayerAlpha > 0.01f) {
                Box(modifier = Modifier.graphicsLayer(alpha = rippleLayerAlpha)) {
                    DynamicRippleEffect(waveCount = 9, status)
                }
            }

            val pulseAlpha by rememberInfiniteTransition().animateFloat(
                initialValue = 0.4f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1150, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )

            val adapterAlpha =
                if (status == ConnectionCheckStatus.CHECKING) /*pulseAlpha*/ 1f else 1f

            Image(
                painter = painterResource(Res.drawable.ic_adapter_connected),
                contentDescription = null,
                colorFilter = ColorFilter.tint(if (status == ConnectionCheckStatus.CONNECTED) AppTeal else AppOrange),
                modifier = Modifier
                    .fillMaxWidth(if (status == ConnectionCheckStatus.CONNECTED) 0.35f else 0.30f)
                    .aspectRatio(1f)
                    .alpha(adapterAlpha)
                    .offset(y = (-40).dp),
                contentScale = ContentScale.Fit
            )

            // Success Text
            if (status == ConnectionCheckStatus.CONNECTED) {
                Text(
                    text = stringResource(Res.string.presale_connected_to_device, connectedDeviceName.orEmpty()),
                    color = AppTeal,
                    fontSize = 22.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (-180).dp)
                        .padding(horizontal = 24.dp)
                )
            }
        }

        // 2. Bottom Area - Fixed position area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 20.dp, start = 24.dp, end = 24.dp)
                .height(80.dp),
            contentAlignment = Alignment.Center
        ) {
            when (status) {
                ConnectionCheckStatus.CHECKING -> {
                    Text(
                        text = stringResource(Res.string.presale_check_connection_header),
                        color = AppOrange,
                        fontSize = 11.sp,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 3.sp,
                        textAlign = TextAlign.Center
                    )
                }

                ConnectionCheckStatus.NOT_CONNECTED -> {
                    AppOrangeButton(
                        text = stringResource(Res.string.btn_connect),
                        onClick = onConnectClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                ConnectionCheckStatus.CONNECTED -> {
                    Text(
                        text = stringResource(Res.string.presale_successfully_connected),
                        color = AppTeal,
                        fontSize = 11.sp,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 3.sp,
                        textAlign = TextAlign.Center
                    )
                }

                else -> {}
            }
        }

        if (showMismatchDialog) {
            AppAlertDialog(
                title = stringResource(Res.string.vin_mismatch_title),
                subtitle = stringResource(Res.string.vin_mismatch_subtitle),
                onDismissRequest = {}, // Non-dismissible
                buttons = {
                    AppTealButton(
                        text = stringResource(Res.string.btn_scan_again),
                        onClick = {
                            showMismatchDialog = false
                            onResetToVinScan()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    AppOrangeButton(
                        text = stringResource(Res.string.presale_btn_continue_analysis),
                        onClick = {
                            showMismatchDialog = false
                            onContinue()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            )
        }

        if (showSuccessOverlay) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .background(AppGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_done),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(Res.string.vin_correct_overlay),
                        color = AppWhite,
                        fontSize = 18.sp,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun DynamicRippleEffect(waveCount: Int = 5, status: ConnectionCheckStatus) {
    val infiniteTransition = rememberInfiniteTransition()

    val rippleProgress = List(waveCount) { index ->
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2300, delayMillis = index * 460, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            )
        )
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        rippleProgress.forEach { progress ->
            val t = progress.value
            val currentScale = 1f + (t * 1.5f)

            val alpha = (sin(t * PI.toFloat()) * 0.4f).coerceAtLeast(0f)

            if (alpha > 0.005f) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(alpha)
                        .blur(2.dp)
                ) {
                    val baseWidth = 240.dp.toPx()
                    val baseHeight = 120.dp.toPx()
                    val w = baseWidth * currentScale
                    val h = baseHeight * currentScale
                    val centerX = size.width / 2f
                    val centerY = size.height / 2f

                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                if (status == ConnectionCheckStatus.CONNECTED) AppTeal else AppOrange,
                                (if (status == ConnectionCheckStatus.CONNECTED) AppTeal else AppOrange).copy(alpha = 0.2f),
                                Color.Transparent
                            ),
                            center = Offset(centerX, centerY),
                            radius = w / 2f
                        ),
                        topLeft = Offset(centerX - w / 2f, centerY - h / 2f),
                        size = Size(w, h)
                    )
                }
            }
        }
    }
}
