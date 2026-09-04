package com.matvappstudio.brrrum.presentation.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.presentation.ui.theme.Montserrat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onAnimationFinished: () -> Unit) {
    val scale = remember { Animatable(0.7f) }
    val alpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    
    val ripple1Scale = remember { Animatable(1f) }
    val ripple1Alpha = remember { Animatable(0f) }
    val ripple2Scale = remember { Animatable(1f) }
    val ripple2Alpha = remember { Animatable(0f) }
    val ripple3Scale = remember { Animatable(1f) }
    val ripple3Alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Phase 1: Fade in
        launch {
            scale.animateTo(1f, animationSpec = tween(450, easing = FastOutSlowInEasing))
        }
        launch {
            alpha.animateTo(1f, animationSpec = tween(450))
        }
        launch {
            textAlpha.animateTo(1f, animationSpec = tween(450))
        }

        delay(450)

        // Phase 2: Pulse and Ripples
        launch {
            scale.animateTo(
                1.04f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
        }
        launch {
            textAlpha.animateTo(
                0.4f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
        }

        // Ripple animations
        launch {
            while(true) {
                ripple3Alpha.snapTo(0f)
                ripple3Scale.snapTo(1f)
                ripple3Alpha.animateTo(0.8f, tween(250))
                ripple3Alpha.animateTo(0f, tween(250))
                ripple3Scale.animateTo(1.4f, tween(500))
                delay(500)
            }
        }
        launch {
            delay(200)
            while(true) {
                ripple2Alpha.snapTo(0f)
                ripple2Scale.snapTo(1f)
                ripple2Alpha.animateTo(0.6f, tween(450))
                ripple2Alpha.animateTo(0f, tween(450))
                ripple2Scale.animateTo(1.25f, tween(900))
                delay(100)
            }
        }
        launch {
            delay(400)
            while(true) {
                ripple1Alpha.snapTo(0f)
                ripple1Scale.snapTo(1f)
                ripple1Alpha.animateTo(0.4f, tween(600))
                ripple1Alpha.animateTo(0f, tween(600))
                ripple1Scale.animateTo(1.15f, tween(1200))
            }
        }

        delay(3000)

        // Phase 3: Transition out
        launch {
            alpha.animateTo(0f, tween(300))
        }
        launch {
            textAlpha.animateTo(0f, tween(300))
        }
        launch {
            ripple1Scale.animateTo(15f, tween(400, easing = FastOutLinearInEasing))
            ripple1Alpha.animateTo(0f, tween(400))
        }
        launch {
            ripple2Scale.animateTo(15f, tween(400, easing = FastOutLinearInEasing))
            ripple2Alpha.animateTo(0f, tween(400))
        }
        launch {
            ripple3Scale.animateTo(15f, tween(400, easing = FastOutLinearInEasing))
            ripple3Alpha.animateTo(0f, tween(400))
        }
        
        delay(400)
        onAnimationFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colors.background),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.app_bg_2),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        RippleView(ripple1Scale.value, ripple1Alpha.value, 340, 170)
        RippleView(ripple2Scale.value, ripple2Alpha.value, 240, 120)
        RippleView(ripple3Scale.value, ripple3Alpha.value, 140, 70)

        Image(
            painter = painterResource(id = R.drawable.car_mustang_),
            contentDescription = null,
            modifier = Modifier
                .width(120.dp)
                .scale(scale.value)
                .alpha(alpha.value),
            contentScale = ContentScale.FillWidth
        )

        Text(
            text = stringResource(id = R.string.splash_initializing),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 64.dp)
                .alpha(textAlpha.value),
            color = MaterialTheme.colors.primary,
            fontSize = 11.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium,
            letterSpacing = 2.sp
        )
    }
}

@Composable
fun RippleView(scale: Float, alpha: Float, width: Int, height: Int) {
    Box(
        modifier = Modifier
            .size(width.dp, height.dp)
            .scale(scale)
            .alpha(alpha)
            .background(
                color = Color.White.copy(alpha = 0.2f),
                shape = GenericShape { size, _ ->
                    addOval(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height))
                }
            )
    )
}
