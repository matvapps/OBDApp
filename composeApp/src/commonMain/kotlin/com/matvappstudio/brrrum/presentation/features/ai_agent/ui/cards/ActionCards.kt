package com.matvappstudio.brrrum.presentation.features.ai_agent.ui.cards

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.action_no_phone_in_hand
import brrrum.composeapp.generated.resources.car_day_lights
import brrrum.composeapp.generated.resources.car_seat_belt
import brrrum.composeapp.generated.resources.ic_coolant_temp
import brrrum.composeapp.generated.resources.presale_btn_lets_go
import brrrum.composeapp.generated.resources.presale_current_temp_format
import brrrum.composeapp.generated.resources.presale_day_lights_subtitle
import brrrum.composeapp.generated.resources.presale_day_lights_title
import brrrum.composeapp.generated.resources.presale_engine_started
import brrrum.composeapp.generated.resources.presale_engine_warmed_up
import brrrum.composeapp.generated.resources.presale_engine_warming_up_format
import brrrum.composeapp.generated.resources.presale_no_phone_subtitle
import brrrum.composeapp.generated.resources.presale_no_phone_title
import brrrum.composeapp.generated.resources.presale_prepare_title
import brrrum.composeapp.generated.resources.presale_seat_belt_subtitle
import brrrum.composeapp.generated.resources.presale_seat_belt_title
import brrrum.composeapp.generated.resources.presale_turn_on_engine
import brrrum.composeapp.generated.resources.presale_waiting_for_engine_start
import brrrum.composeapp.generated.resources.steering_wheel_ignition_key
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppGreen
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppYellow
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun StartEngineCard(
    isEngineRunning: Boolean = false,
    isCompleted: Boolean = false,
    isCancelled: Boolean = false
) {
    val running = isEngineRunning || isCompleted
    val infiniteTransition = rememberInfiniteTransition()
    val alpha by infiniteTransition.animateFloat(
        initialValue = if (isCancelled) 1f else 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF222B29))
            .border(1.dp, Color(0xFF33403F), RoundedCornerShape(16.dp))
            .padding(vertical = 8.dp, horizontal = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(Res.drawable.steering_wheel_ignition_key),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(60.dp).alpha(0.35f)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.presale_turn_on_engine),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = when {
                        isCancelled -> "Скасовано"
                        running -> stringResource(Res.string.presale_engine_started)
                        else -> stringResource(Res.string.presale_waiting_for_engine_start)
                    },
                    color = when {
                        isCancelled -> AppGray
                        running -> AppGreen
                        else -> AppOrange
                    },
                    fontSize = 13.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.alpha(if (running || isCancelled) 1f else alpha)
                )
            }
        }
    }
}

@Composable
fun WaitForTempCard(
    currentTemp: Float? = null,
    targetTemp: Float = 70f,
    isCompleted: Boolean = false,
    isCancelled: Boolean = false
) {
    val tempVal = if (isCompleted || isCancelled) targetTemp else (currentTemp ?: 0f)
    val isWarmedUp = isCompleted || tempVal >= targetTemp
    val progressFraction = if (isCompleted || isCancelled) 1f else ((currentTemp ?: 0f) / targetTemp).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF222B29))
            .border(1.dp, Color(0xFF33403F), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(Res.drawable.ic_coolant_temp),
                contentDescription = null,
                modifier = Modifier.size(60.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                val currentTempStr =
                    if (isCompleted || isCancelled || currentTemp == null || currentTemp <= 0f) "--" else currentTemp.toInt().toString()
                val targetTempStr = targetTemp.toInt().toString()

                Text(
                    text = stringResource(Res.string.presale_current_temp_format, currentTempStr),
                    color = if (isWarmedUp || isCancelled) AppGreen else Color.White,
                    fontSize = 16.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = when {
                        isCancelled -> "Скасовано"
                        isWarmedUp -> stringResource(Res.string.presale_engine_warmed_up)
                        else -> stringResource(Res.string.presale_engine_warming_up_format, targetTempStr)
                    },
                    color = when {
                        isCancelled -> AppGray
                        isWarmedUp -> AppTeal
                        else -> AppOrange
                    },
                    fontSize = 13.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val tempGradientBrush = remember {
            Brush.horizontalGradient(
                colors = listOf(AppTeal, AppYellow, AppOrange, AppRed)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White.copy(alpha = 0.1f))
        ) {
            if (progressFraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction = progressFraction)
                        .clip(RoundedCornerShape(4.dp))
                        .background(tempGradientBrush)
                )
            }
        }
    }
}

@Composable
fun PrepareToDriveCard(
    enabled: Boolean = true,
    isCompleted: Boolean = false,
    onContinue: () -> Unit
) {
    var clicked by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF222B29))
            .border(1.dp, Color(0xFF33403F), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(Res.string.presale_prepare_title),
            color = Color.White,
            fontSize = 16.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Bold
        )

        PrepareToDriveRuleRow(
            icon = Res.drawable.car_seat_belt,
            title = stringResource(Res.string.presale_seat_belt_title),
            subtitle = stringResource(Res.string.presale_seat_belt_subtitle)
        )

        PrepareToDriveRuleRow(
            icon = Res.drawable.car_day_lights,
            title = stringResource(Res.string.presale_day_lights_title),
            subtitle = stringResource(Res.string.presale_day_lights_subtitle)
        )

        PrepareToDriveRuleRow(
            icon = Res.drawable.action_no_phone_in_hand,
            title = stringResource(Res.string.presale_no_phone_title),
            subtitle = stringResource(Res.string.presale_no_phone_subtitle)
        )

        if (!isCompleted) {
            Spacer(modifier = Modifier.height(4.dp))

            AppOrangeButton(
                text = stringResource(Res.string.presale_btn_lets_go),
                enabled = enabled && !clicked,
                onClick = {
                    if (!clicked) {
                        clicked = true
                        onContinue()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(40.dp)
            )
        }
    }
}

@Composable
fun PrepareToDriveRuleRow(
    icon: DrawableResource,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1B2423), RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = title,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                color = AppGray,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun VinScanPromptCard(
    enabled: Boolean = true,
    onScanClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF222B29))
            .border(1.dp, Color(0xFF33403F), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Text(
            text = "Потрібно відсканувати VIN",
            color = Color.White,
            fontSize = 16.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Для проведення перевірки авто за паспортом (VIN) відскануйте VIN-код вашого автомобіля.",
            color = AppGray,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        AppTealButton(
            text = "Сканувати",
            enabled = enabled,
            onClick = onScanClick,
            modifier = Modifier.fillMaxWidth().height(40.dp)
        )
    }
}

@Composable
fun ConfirmAnalysisCard(
    summary: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF222B29))
            .border(1.dp, Color(0xFF33403F), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AnalysisSummaryContent(summary = summary)
    }
}

@Composable
fun AnalysisSummaryContent(summary: String) {
    val lines = summary.split("\n").filter { it.isNotBlank() }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Analysis summary",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 15.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(4.dp))

        lines.forEach { line ->
            val parts = line.split(":", limit = 2)
            if (parts.size == 2) {
                val key = parts[0].trim()
                val value = parts[1].trim()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = key,
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 13.sp,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Normal,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = value,
                        color = Color.White.copy(alpha = 1.0f),
                        fontSize = 13.sp,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else if (line.isNotBlank()) {
                Text(
                    text = line,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 13.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}
