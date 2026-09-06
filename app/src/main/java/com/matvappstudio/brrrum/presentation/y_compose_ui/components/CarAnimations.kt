package com.matvappstudio.brrrum.presentation.y_compose_ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.connect.ConnectionStatus
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppOrange
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTeal
import android.graphics.PathMeasure as AndroidPathMeasure

private object CarPaths {
    // Всі 4 частини Mustang з car_loading_anim.xml.
    const val P0 = "M 186.283 174.817 C 181.567 175.172 178.837 177.335 178.772 181.308 C 178.93 190.031 191.921 190.031 192.062 181.308 C 191.991 177.333 189.254 175.17 186.283 174.817 L 186.283 130.087 C 186.283 129.599 185.89 129.206 185.402 129.206 L 136.492 129.206 L 136.492 90.071 C 136.817 89.759 152.296 89.9 171.725 90.077 L 171.726 90.077 C 202.03 90.353 241.943 90.716 248.953 89.584 C 249.097 89.873 249.396 90.071 249.743 90.071 L 257.175 90.071 C 257.555 100.586 264.751 110.831 278.762 111.099 C 278.773 111.1 278.784 111.1 278.795 111.1 C 278.807 111.1 278.818 111.1 278.829 111.099 C 307.643 110.548 307.632 67.8 278.795 67.281 C 264.762 67.534 257.556 77.787 257.175 88.311 L 249.975 88.311 C 247.972 46.647 309.151 46.926 306.242 89.191 C 306.226 89.663 306.651 90.087 307.124 90.071 C 309.425 89.867 312.506 89.977 315.907 90.099 C 325.311 90.436 337.164 90.861 341.767 84.963 C 342.563 84.035 343.612 83.021 344.737 81.934 C 346.706 80.031 348.908 77.902 350.395 75.613 C 354.186 75.919 358.271 73.224 357.687 68.193 C 356.364 59.565 343.483 61.309 344.507 69.969 C 344.929 72.758 346.56 74.465 348.541 75.205 C 347.163 77.169 345.215 79.033 343.481 80.693 C 342.313 81.811 341.241 82.837 340.507 83.737 C 336.35 89.075 325.224 88.661 316.435 88.334 C 313.138 88.211 310.169 88.101 308.021 88.311 C 310.588 44.791 245.727 44.76 248.278 88.311 C 247.954 88.623 232.475 88.482 213.045 88.305 C 179.665 88.002 134.625 87.592 134.744 89.191 L 134.744 130.087 C 134.744 130.574 135.138 130.967 135.626 130.967 L 184.536 130.967 L 184.536 174.818 Z M 278.795 69.041 C 305.016 69.508 305.325 107.976 279.677 109.294 L 279.677 100.93 C 285.772 100.478 290.605 95.386 290.605 89.191 C 290.59 74.322 268.135 73.552 267.033 88.311 L 258.924 88.311 C 259.3 78.657 265.924 69.27 278.795 69.041 Z M 279.677 95.68 L 279.677 99.156 C 291.969 98.084 291.69 79.409 278.795 79.179 C 273.268 79.179 268.765 83.674 268.765 89.191 C 268.765 89.678 268.371 90.071 267.883 90.071 L 258.925 90.071 C 259.299 99.496 265.628 108.662 277.914 109.294 L 277.914 95.68 C 274.945 95.324 272.215 93.161 272.15 89.191 C 272.308 80.468 285.299 80.468 285.44 89.191 C 285.376 93.161 282.646 95.324 279.677 95.68 Z"
    const val P1 = "M 354.663 45.985 C 353.85 40.617 348.557 39.257 344.916 41.086 C 343.897 40.569 342.75 40.28 341.546 40.28 C 325.615 42.327 303.334 32.811 282.672 23.986 C 273.353 20.006 264.364 16.167 256.435 13.592 C 212.628 -0.789 151.152 -3.24 143.94 5.985 L 116.084 35.753 C 115.832 36.02 115.769 36.382 115.911 36.712 C 116.998 37.765 248.357 38.708 249.538 37.812 C 249.522 35.926 244.011 29.702 228.233 22.174 C 215.119 16.319 192.368 10.1 157.154 12.602 C 156.54 9.653 154.107 7.098 150.097 7.416 C 141.421 8.406 142.681 21.325 151.389 20.618 C 155.459 20.154 157.347 17.078 157.308 14.008 C 201.069 13.59 224.922 16.997 246.766 36.508 L 118.73 35.486 C 118.753 35.455 125.383 28.373 132.013 21.293 C 138.642 14.213 145.271 7.133 145.295 7.101 C 151.294 -0.757 210.47 0.374 255.868 15.274 C 263.031 17.579 272.381 21.527 282.248 25.693 C 300.711 33.489 320.985 42.05 332.129 42.04 C 333.198 42.133 334.511 42.078 335.913 42.02 C 338.313 41.92 340.975 41.81 343.117 42.408 C 341.918 43.667 341.217 45.472 341.483 47.761 C 342.806 56.389 355.687 54.645 354.663 45.985 Z"
    const val P2 = "M 116.714 82.558 C 112.741 82.622 110.574 85.337 110.213 88.295 L 92.307 88.295 C 94.873 44.775 30.013 44.743 32.564 88.295 C 31.183 88.178 29.415 88.243 27.486 88.313 C 21.847 88.519 14.835 88.775 12.124 84.711 C 11.914 84.389 11.066 83.387 9.998 82.126 C 7.63 79.331 4.182 75.259 4.204 74.479 C 20.675 76.57 13.51 57.647 2.44 55.368 C 0.605 43.899 49.955 39.097 96.167 38.032 C 96.57 40.95 98.739 43.602 102.668 43.659 C 111.407 43.501 111.376 30.519 102.636 30.394 C 98.592 30.474 96.426 33.293 96.132 36.313 C 60.706 37.278 -5.559 40.255 1.432 56.955 C 7.699 58.338 12.077 63.462 12.077 69.387 C 12.077 71.226 10.424 72.735 8.392 72.735 L 3.164 72.735 C 2.661 72.719 2.235 73.191 2.283 73.694 C 2.361 74.998 2.834 76.24 3.668 77.246 C 4.547 78.206 5.473 79.396 6.457 80.662 C 9.95 85.155 14.182 90.598 19.698 90.071 L 33.43 90.071 C 33.666 90.071 33.886 89.976 34.059 89.819 C 31.761 47.018 91.9 46.012 90.564 88.31 L 83.961 88.31 C 83.58 77.786 76.373 67.534 62.341 67.281 C 33.504 67.8 33.493 110.548 62.307 111.099 C 62.318 111.1 62.329 111.1 62.34 111.1 C 62.352 111.1 62.363 111.1 62.374 111.099 C 76.385 110.831 83.581 100.586 83.961 90.07 L 91.353 90.07 C 91.372 90.071 91.391 90.071 91.409 90.071 L 110.213 90.071 C 110.572 93.03 112.739 95.751 116.714 95.823 C 125.453 95.666 125.453 82.699 116.714 82.558 Z M 63.222 109.294 C 75.515 108.662 81.849 99.496 82.223 90.07 L 73.269 90.07 C 72.781 90.07 72.387 89.677 72.387 89.19 C 72.387 83.674 67.883 79.179 62.356 79.179 C 49.483 79.409 49.169 98.069 61.459 99.155 L 61.459 95.679 C 58.494 95.321 55.767 93.158 55.695 89.191 C 55.853 80.468 68.844 80.468 68.986 89.191 C 68.921 93.163 66.191 95.327 63.222 95.681 L 63.222 109.294 Z M 61.459 100.93 C 55.366 100.478 50.546 95.385 50.546 89.19 C 50.562 74.306 73.017 73.552 74.119 88.31 L 82.224 88.31 C 81.847 78.656 75.219 69.27 62.341 69.041 C 36.12 69.508 35.826 107.975 61.459 109.294 L 61.459 100.93 Z"
    const val P3 = "M 201.76 58.418 L 201.762 58.418 C 215.441 58.305 227.374 58.206 234.355 58.231 C 234.642 61.265 236.816 64.104 240.877 64.169 C 249.617 64.012 249.617 51.046 240.877 50.904 C 236.819 50.97 234.645 53.805 234.356 56.837 C 227.459 56.859 215.728 56.761 202.254 56.648 C 174.134 56.413 138.424 56.115 123.222 56.708 C 122.884 53.725 120.715 50.969 116.714 50.904 C 107.975 51.046 107.975 64.012 116.714 64.169 C 120.718 64.105 122.887 61.345 123.223 58.36 C 138.336 58.944 173.717 58.651 201.758 58.419 L 201.76 58.418 Z"
}

@Composable
fun AnimatedCar(
    status: ConnectionStatus,
    modifier: Modifier = Modifier
) {
    // Всі 4 частини Mustang з car_loading_anim.xml. Кожну частину розбиваємо на окремі контури.
    val parts = remember {
        listOf(CarPaths.P0, CarPaths.P1, CarPaths.P2, CarPaths.P3).map { data ->
            data.split("(?=M)").filter { it.isNotBlank() }.map { 
                PathParser().parsePathString(it).toPath().apply { 
                    fillType = PathFillType.EvenOdd // Обов'язково для "дірок" у колесах
                }
            }
        }
    }

    val animatableProgress = remember { Animatable(0f) }

    LaunchedEffect(status) {
        when (status) {
            ConnectionStatus.LOADING, ConnectionStatus.INIT -> {
                animatableProgress.snapTo(0f)
                animatableProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(2000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    )
                )
            }
            ConnectionStatus.ERROR -> {
                animatableProgress.snapTo(0f)
                animatableProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(1200, easing = FastOutSlowInEasing)
                )
            }
            ConnectionStatus.SUCCESS -> {
                animatableProgress.snapTo(0f)
                animatableProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(800, easing = FastOutSlowInEasing)
                )
            }
            ConnectionStatus.IDLE -> {
                animatableProgress.snapTo(0f)
            }
        }
    }

    val progress = animatableProgress.value

    Canvas(modifier = modifier) {
        val scale = size.width / 358f
        val offsetX = 0f
        val offsetY = (size.height - (190f * scale)) / 2f
        
        withTransform({
            translate(left = offsetX, top = offsetY)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        }) {
            // 1. Неактивний фон (0.1 alpha)
            parts.flatten().forEach { drawPath(it, Color.White.copy(alpha = 0.1f)) }

            val strokeStyle = Stroke(width = 2.dp.toPx() / scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val successBrush = Brush.linearGradient(listOf(AppTeal, AppTeal))

            when (status) {
                ConnectionStatus.SUCCESS -> {
                    // 2. SUCCESS: Повне заповнення всіх частин і контурів
                    parts.flatten().forEach { path ->
                        drawTrimmed(path, progress, AppTeal, strokeStyle)
                        if (progress >= 1f) {
                            drawPath(path, successBrush) // Зафарбовує деталі (точки)
                        }
                    }
                }
                ConnectionStatus.ERROR -> {
                    // 3. ERROR: Тільки задня нижня частина (P0) промальовується поступово
                    parts[0].forEach { drawTrimmed(it, progress, AppOrange, strokeStyle) }
                }
                else -> {
                    // 4. LOADING/INIT: Плавне каскадне малювання всіх контурів
                    val accent = AppTeal
                    parts[0].forEach { drawTrimmed(it, (progress / 0.6f).coerceIn(0f, 1f), accent, strokeStyle) }
                    parts[1].forEach { drawTrimmed(it, ((progress - 0.4f) / 0.4f).coerceIn(0f, 1f), accent, strokeStyle) }
                    parts[2].forEach { drawTrimmed(it, ((progress - 0.6f) / 0.4f).coerceIn(0f, 1f), accent, strokeStyle) }
                    parts[3].forEach { drawTrimmed(it, ((progress - 0.8f) / 0.2f).coerceIn(0f, 1f), accent, strokeStyle) }
                }
            }
        }
    }
}

private fun DrawScope.drawTrimmed(
    path: Path,
    progress: Float,
    color: Color,
    style: Stroke
) {
    if (progress <= 0f) return
    val androidPathMeasure = AndroidPathMeasure(path.asAndroidPath(), false)
    do {
        val resultPath = android.graphics.Path()
        if (androidPathMeasure.getSegment(0f, androidPathMeasure.length * progress, resultPath, true)) {
            drawPath(resultPath.asComposePath(), color, style = style)
        }
    } while (androidPathMeasure.nextContour())
}
