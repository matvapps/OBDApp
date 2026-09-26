package com.matvappstudio.brrrum.presentation.features.presale.check_temp

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ic_coolant_temp
import brrrum.composeapp.generated.resources.presale_btn_continue_analysis
import brrrum.composeapp.generated.resources.presale_coolant_icon_desc
import brrrum.composeapp.generated.resources.presale_current_temp_format
import brrrum.composeapp.generated.resources.presale_engine_warmed_up
import brrrum.composeapp.generated.resources.presale_engine_warming_up_format
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.theme.AppBlue
import com.matvappstudio.brrrum.presentation.theme.AppGreen
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppTealBrush
import com.matvappstudio.brrrum.presentation.theme.AppYellow
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun CheckTempScreen(
    viewModel: CheckTempViewModel,
    onContinue: () -> Unit,
) {
    val currentTemp by viewModel.currentTemp.collectAsState()
    val isWarmedUp by viewModel.isWarmedUp.collectAsState()
    val targetTemp = viewModel.targetTemp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = FullToolbarHeight + 16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // Center content: Coolant Icon + Vertical Gradient Progress Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth(),
            ) {
                val iconSize = 150.dp

                // Central Coolant Icon
                Image(
                    painter = painterResource(Res.drawable.ic_coolant_temp),
                    contentDescription = stringResource(Res.string.presale_coolant_icon_desc),
                    modifier = Modifier.size(iconSize),
                )

                Spacer(modifier = Modifier.width(28.dp))

                // Vertical Progress Bar (same height as icon)
                val tempVal = currentTemp ?: 0f
                val progressFraction = (tempVal / targetTemp).coerceIn(0f, 1f)

                val animatedProgress by animateFloatAsState(
                    targetValue = progressFraction,
                    animationSpec = tween(600),
                    label = "CoolantTempProgress",
                )

                VerticalGradientProgressBar(
                    progress = animatedProgress,
                    height = iconSize,
                    width = 20.dp,
                )
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Text under icon and progress bar: "Current temp: 75 , need 80"
            val currentTempStr = currentTemp?.toInt()?.toString() ?: "--"
            val targetTempStr = targetTemp.toInt().toString()

            Text(
                text = stringResource(Res.string.presale_current_temp_format, currentTempStr),
                color = if (isWarmedUp) AppGreen else Color.White,
                fontSize = 20.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )

            if (!isWarmedUp) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.presale_engine_warming_up_format, targetTempStr),
                    color = AppOrange,
                    fontSize = 14.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.presale_engine_warmed_up),
                    color = AppTeal,
                    fontSize = 14.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Continue button at the very bottom, inactive until engine is warmed up
            AppTealButton(
                text = stringResource(Res.string.presale_btn_continue_analysis),
                enabled = isWarmedUp,
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
            )
        }
    }
}

@Composable
fun VerticalGradientProgressBar(
    progress: Float,
    height: Dp,
    width: Dp,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .height(height)
            .width(width),
    ) {
        val barWidth = size.width
        val barHeight = size.height

        val cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)


        // Stroke з градієнтом AppTealBrush
        drawRoundRect(
            brush = AppTealBrush,
            size = size,
            cornerRadius = cornerRadius,
            style = Stroke(width = 2f) // товщина обводки
        )

        // Track background
        drawRoundRect(
            color = Color.White.copy(alpha = 0.15f),
            size = Size(barWidth - 2f, barHeight - 2f),
            cornerRadius = cornerRadius,
        )

        // Filled gradient bar from bottom to top
        if (progress > 0f) {
            val filledHeight = barHeight * progress.coerceIn(0f, 1f)
            val topY = barHeight - filledHeight

            // Gradient: Bottom AppBlue -> AppYellow -> AppOrange -> Top AppRed
            val gradient = Brush.verticalGradient(
                colors = listOf(AppRed, AppOrange, AppYellow, AppBlue),
                startY = 0f,
                endY = barHeight,
            )

            clipRect(
                left = 0f,
                top = topY,
                right = barWidth,
                bottom = barHeight,
            ) {
                drawRoundRect(
                    brush = gradient,
                    size = size,
                    cornerRadius = cornerRadius,
                )
            }
        }
    }
}
