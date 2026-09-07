package com.matvappstudio.brrrum.presentation.y_compose_ui.features.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppOrange
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTeal
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Montserrat
import com.matvappstudio.brrrum.presentation.y_compose_ui.utils.rememberAppPainter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen(onAnimationFinished: () -> Unit) {
    val carScale = remember { Animatable(0.7f) }
    val carAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val pulseProgress = remember { Animatable(0f) }
    val textPulseProgress = remember { Animatable(0f) }
    
    val ripple1Progress = remember { Animatable(0f) }
    val ripple2Progress = remember { Animatable(0f) }
    val ripple3Progress = remember { Animatable(0f) }
    
    val explosionProgress = remember { Animatable(0f) }
    val explosionAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { carScale.animateTo(1f, tween(450, easing = FastOutSlowInEasing)) }
        launch { carAlpha.animateTo(1f, tween(450, easing = FastOutSlowInEasing)) }
        launch { textAlpha.animateTo(1f, tween(500, easing = FastOutSlowInEasing)) }

        delay(450)

        launch {
            delay(400)
            repeat(30) {
                pulseProgress.snapTo(0f)
                pulseProgress.animateTo(1f, tween(1200, easing = LinearEasing))
            }
        }

        launch {
            delay(400)
            repeat(60) {
                textPulseProgress.snapTo(0f)
                textPulseProgress.animateTo(1f, tween(900, easing = LinearEasing))
            }
        }

        launch {
            delay(400)
            repeat(3) {
                ripple3Progress.snapTo(0f)
                ripple3Progress.animateTo(1f, tween(1200, easing = FastOutSlowInEasing))
            }
        }
        launch {
            delay(400)
            repeat(3) {
                ripple2Progress.snapTo(0f)
                ripple2Progress.animateTo(1f, tween(1200, easing = FastOutSlowInEasing))
            }
        }
        launch {
            delay(400)
            repeat(3) {
                ripple1Progress.snapTo(0f)
                ripple1Progress.animateTo(1f, tween(1200, easing = FastOutSlowInEasing))
            }
        }
        
        delay(3500)

        launch { carAlpha.animateTo(0f, tween(300, easing = FastOutSlowInEasing)) }
        launch { textAlpha.animateTo(0f, tween(300, easing = FastOutSlowInEasing)) }

        delay(300)

        launch {
            explosionAlpha.snapTo(0.8f)
            launch {
                explosionAlpha.animateTo(0f, tween(400, easing = FastOutSlowInEasing))
            }
            explosionProgress.animateTo(15f, tween(400, easing = FastOutSlowInEasing))
        }

        delay(400)
        onAnimationFinished()
    }

    val r1Scale = if (explosionProgress.value > 0f) explosionProgress.value else 1f + (0.15f * ripple1Progress.value)
    val r1Alpha = if (explosionProgress.value > 0f) explosionAlpha.value else (sin(ripple1Progress.value * PI.toFloat()) * 0.4f).coerceAtLeast(0f)
    val r2Scale = if (explosionProgress.value > 0f) explosionProgress.value else 1f + (0.25f * ripple2Progress.value)
    val r2Alpha = if (explosionProgress.value > 0f) explosionAlpha.value else (sin(ripple2Progress.value * PI.toFloat()) * 0.4f).coerceAtLeast(0f)
    val r3Scale = if (explosionProgress.value > 0f) explosionProgress.value else 1f + (0.4f * ripple3Progress.value)
    val r3Alpha = if (explosionProgress.value > 0f) explosionAlpha.value else (sin(ripple3Progress.value * PI.toFloat()) * 0.4f).coerceAtLeast(0f)

    val currentCarScale = carScale.value + (0.04f * sin(pulseProgress.value * PI.toFloat()))
    // Text pulses independently from the car
    val textPulseFactor = (1f - cos(textPulseProgress.value * 2 * PI.toFloat())) / 2f
    // Inverted: text is mostly dim and pulses to full brightness
    val currentTextAlpha = (textAlpha.value * (0.2f + 0.8f * textPulseFactor)).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = rememberAppPainter(id = R.drawable.app_bg_2),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        RippleView(r1Scale, r1Alpha, 340, 170)
        RippleView(r2Scale, r2Alpha, 240, 120)
        RippleView(r3Scale, r3Alpha, 140, 70)

        Image(
            painter = rememberAppPainter(id = R.drawable.car_mustang_),
            contentDescription = null,
            modifier = Modifier
                .width(120.dp)
                .scale(currentCarScale)
                .alpha(carAlpha.value),
            contentScale = ContentScale.FillWidth
        )

        Text(
            text = stringResource(id = R.string.splash_initializing),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 64.dp)
                .alpha(currentTextAlpha),
            color = AppTeal,
            fontSize = 11.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium,
            letterSpacing = 2.sp
        )
    }
}

@Composable
fun RippleView(scale: Float, alpha: Float, width: Int, height: Int) {
    if (alpha <= 0.005f) return
    Canvas(
        modifier = Modifier
            .size(width.dp, height.dp)
            .scale(scale)
            .alpha(alpha)
            .blur(4.dp)
    ) {
        val accentColor = AppOrange
        drawOval(
            brush = Brush.radialGradient(
                0.0f to accentColor.copy(alpha = 0.6f),
                1.0f to accentColor.copy(alpha = 0.2f),
                center = center,
                radius = size.width / 2f
            )
        )
    }
}
