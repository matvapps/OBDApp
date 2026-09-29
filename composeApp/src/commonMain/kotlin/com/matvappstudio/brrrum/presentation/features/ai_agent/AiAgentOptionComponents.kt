package com.matvappstudio.brrrum.presentation.features.ai_agent

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.analysis_ai_thinking
import brrrum.composeapp.generated.resources.analysis_remaining_sec
import brrrum.composeapp.generated.resources.are_you_sure
import brrrum.composeapp.generated.resources.btn_cancel
import brrrum.composeapp.generated.resources.btn_stop
import brrrum.composeapp.generated.resources.car_label_default
import brrrum.composeapp.generated.resources.car_mustang_blue
import brrrum.composeapp.generated.resources.car_mustang_orange
import brrrum.composeapp.generated.resources.car_mustang_red
import brrrum.composeapp.generated.resources.car_mustang_teal
import brrrum.composeapp.generated.resources.car_mustang_violet
import brrrum.composeapp.generated.resources.car_mustang_yellow
import brrrum.composeapp.generated.resources.chbx_off
import brrrum.composeapp.generated.resources.chbx_on
import brrrum.composeapp.generated.resources.dialog_btn_stop
import brrrum.composeapp.generated.resources.dialog_title_cancel_analisys
import brrrum.composeapp.generated.resources.label_collecting_data
import brrrum.composeapp.generated.resources.label_freeze_frame
import brrrum.composeapp.generated.resources.label_vin_prefix
import brrrum.composeapp.generated.resources.not_supported_by_car
import com.matvappstudio.brrrum.domain.model.CarEntity
import com.matvappstudio.brrrum.domain.model.ChatOptionStyle
import com.matvappstudio.brrrum.domain.model.SelectionItem
import com.matvappstudio.brrrum.presentation.base.LocalDialogController
import com.matvappstudio.brrrum.presentation.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AnalysisProgressView(
    messageId: Long,
    progress: Int,
    remainingTime: Long,
    duration: Long,
    onStopClick: (Long) -> Unit
) {
    val isAiThinking = progress >= 100
    val isIndeterminate = progress < 0
    val typography = MaterialTheme.typography
    var showStopConfirmation by remember { mutableStateOf(false) }

    if (showStopConfirmation) {
        AppAlertDialog(
            onDismissRequest = { showStopConfirmation = false },
            title = stringResource(Res.string.are_you_sure),
            subtitle = stringResource(Res.string.dialog_title_cancel_analisys),
        ) {
            val controller = LocalDialogController.current
            AppOrangeButton(
                text = stringResource(Res.string.dialog_btn_stop),
                modifier = Modifier
                    .padding(start = 8.dp, bottom = 0.dp)
                    .weight(1f),
                onClick = {
//                    showStopConfirmation = false
                    controller.dismiss()
                    onStopClick(messageId)
                }
            )
            AppTealButton(
                text = stringResource(Res.string.btn_cancel),
                modifier = Modifier
                    .padding(bottom = 16.dp, end = 8.dp)
                    .weight(1f),
                onClick = {
//                    showStopConfirmation = false
                    controller.dismiss()
                }
            )
        }

    }

    Column(modifier = Modifier.padding(top = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val progressText = when {
                isAiThinking -> stringResource(Res.string.analysis_ai_thinking)
                isIndeterminate -> stringResource(Res.string.label_collecting_data)
                else -> {
                    val remainingMs = if (remainingTime > 0) remainingTime else {
                        val durationToUse = if (duration > 0) duration else 10000L
                        durationToUse * (100 - progress) / 100
                    }
                    val totalSec = (remainingMs / 1000).toInt()
                    val minutes = totalSec / 60
                    val seconds = totalSec % 60
                    if (minutes > 0) {
                        "$minutes:${seconds.toString().padStart(2, '0')}"
                    } else {
                        stringResource(Res.string.analysis_remaining_sec, seconds)
                    }
                }
            }

            Text(
                text = progressText,
                style = typography.caption.copy(fontSize = 12.sp),
                color = AppTeal
            )
            Text(
                text = stringResource(Res.string.btn_stop),
                style = typography.body2.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
                color = AppRed,
                modifier = Modifier
                    .clickable { showStopConfirmation = true }
                    .padding(start = 8.dp),

                )
        }

        Spacer(modifier = Modifier.height(6.dp))
        if (isAiThinking || isIndeterminate) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = AppTeal,
                backgroundColor = Color.White.copy(alpha = 0.1f)
            )
        } else {
            LinearProgressIndicator(
                progress = progress / 100f,
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = AppTeal,
                backgroundColor = Color.White.copy(alpha = 0.1f)
            )
        }
    }
}

@Composable
fun CarOptionCard(
    car: CarEntity,
    displayText: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val typography = MaterialTheme.typography
    val colorToDrawable: Map<Int, DrawableResource> = mapOf(
        0 to Res.drawable.car_mustang_red,
        1 to Res.drawable.car_mustang_teal,
        2 to Res.drawable.car_mustang_orange,
        3 to Res.drawable.car_mustang_blue,
        4 to Res.drawable.car_mustang_yellow,
        5 to Res.drawable.car_mustang_violet
    )

    val shape = RoundedCornerShape(12.dp)
    val alphaModifier = Modifier.graphicsLayer { alpha = if (enabled) 1f else 0.4f }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(AppCardBg.copy(alpha = 0.5f))
            .border(1.dp, AppTeal.copy(alpha = 0.6f), shape)
            .clickable(enabled = enabled) { onClick() }
            .then(alphaModifier)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(
                    colorToDrawable[car.carColor] ?: Res.drawable.car_mustang_red
                ),
                contentDescription = null,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Inside
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val carNameText = if (car.isBaseCar()) {
                        displayText.ifBlank { stringResource(Res.string.car_label_default) }
                    } else {
                        car.name.ifBlank { displayText }
                    }
                    Text(
                        text = carNameText,
                        style = typography.body1.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.weight(1f, fill = false),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
//                    if (car.isProfessionalMode) {
//                        Spacer(modifier = Modifier.width(6.dp))
//                        Text(
//                            text = stringResource(Res.string.label_pro),
//                            style = typography.caption.copy(
//                                fontWeight = FontWeight.SemiBold,
//                                fontSize = 10.sp
//                            ),
//                            color = Color.White,
//                            modifier = Modifier
//                                .background(AppOrangeBrush, RoundedCornerShape(6.dp))
//                                .padding(horizontal = 5.dp, vertical = 2.dp)
//                        )
//                    }
                }

                if (car.engineInfo.isNotBlank()) {
                    Text(
                        text = car.engineInfo,
                        style = typography.caption.copy(fontSize = 12.sp),
                        color = AppGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (car.vin.isNotBlank()) {
                    Text(
                        text = stringResource(Res.string.label_vin_prefix, car.vin),
                        style = typography.caption.copy(fontSize = 11.sp),
                        color = AppGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun ChatOptionButton(
    text: String,
    enabled: Boolean,
    style: ChatOptionStyle = ChatOptionStyle.Primary,
    car: CarEntity? = null,
    onClick: () -> Unit
) {
    if (car != null) {
        CarOptionCard(
            car = car,
            displayText = text,
            enabled = enabled,
            onClick = onClick
        )
        return
    }

    val typography = MaterialTheme.typography
    val alphaModifier = Modifier.graphicsLayer { alpha = if (enabled) 1f else 0.4f }

    when (style) {
        ChatOptionStyle.Primary -> AppTealButton(
            text = text,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().height(44.dp).then(alphaModifier),
            onClick = onClick
        )

        ChatOptionStyle.Secondary -> AppOrangeButton(
            text = text,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().height(44.dp).then(alphaModifier),
            onClick = onClick
        )

        else -> Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(AppCardBg)
                .clickable(enabled = enabled) { onClick() }
                .then(alphaModifier)
                .padding(16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = text,
                style = typography.button.copy(fontSize = 14.sp),
                color = Color.White,
                textAlign = TextAlign.Start
            )
        }
    }
}

@Composable
fun SelectionItemRow(
    item: SelectionItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    hasFreezeFrame: Boolean = false
) {
    val typography = MaterialTheme.typography
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(19.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .clickable(enabled = item.isSupported) { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item.iconDrawable?.let {
            androidx.compose.material.Icon(
                painter = painterResource(it),
                contentDescription = null,
                modifier = Modifier.size(24.dp).padding(end = 12.dp),
                tint = if (item.isSupported) Color.White else AppGray
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.text,
                    style = typography.body1.copy(fontSize = 14.sp),
                    color = if (item.isSupported) Color.White else AppGray
                )
                if (hasFreezeFrame) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(Res.string.label_freeze_frame),
                        style = typography.caption.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = AppTeal,
                        modifier = Modifier.clip(RoundedCornerShape(4.dp))
                            .background(AppTeal.copy(alpha = 0.1f))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
            if (!item.isSupported) {
                Text(
                    stringResource(Res.string.not_supported_by_car),
                    style = typography.caption.copy(fontSize = 10.sp),
                    color = AppRed
                )
            }
        }
        androidx.compose.material.Icon(
            painter = painterResource(if (isSelected) Res.drawable.chbx_on else Res.drawable.chbx_off),
            contentDescription = if (isSelected) {
                "Selected ${item.text}"
            } else {
                "Select ${item.text}"
            },
            tint = if (isSelected) AppTeal else Color.White.copy(alpha = 0.6f),
            modifier = Modifier.size(24.dp)
        )
    }
}
