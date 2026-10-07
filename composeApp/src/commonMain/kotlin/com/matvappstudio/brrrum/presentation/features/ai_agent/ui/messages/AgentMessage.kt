package com.matvappstudio.brrrum.presentation.features.ai_agent.ui.messages

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ai_agent_analysis_in_progress_msg
import brrrum.composeapp.generated.resources.ai_agent_analysis_interrupted
import brrrum.composeapp.generated.resources.ai_agent_analysis_stopped
import brrrum.composeapp.generated.resources.ai_agent_ask_add_dtc
import brrrum.composeapp.generated.resources.ai_agent_fetching_dtcs
import brrrum.composeapp.generated.resources.ai_agent_select_dtcs
import brrrum.composeapp.generated.resources.ai_agent_select_duration
import brrrum.composeapp.generated.resources.ai_agent_select_pids
import brrrum.composeapp.generated.resources.analysis_completed_template
import brrrum.composeapp.generated.resources.analysis_dtc_completed_no_errors_with_car
import brrrum.composeapp.generated.resources.analysis_dtc_completed_with_errors_with_car
import brrrum.composeapp.generated.resources.analysis_duration_template
import brrrum.composeapp.generated.resources.analysis_for_params
import brrrum.composeapp.generated.resources.analysis_success_completed_template_with_car
import brrrum.composeapp.generated.resources.btn_no
import brrrum.composeapp.generated.resources.btn_try_again
import brrrum.composeapp.generated.resources.btn_view_analysis
import brrrum.composeapp.generated.resources.btn_yes
import brrrum.composeapp.generated.resources.car_label_default
import brrrum.composeapp.generated.resources.duration_min_format
import brrrum.composeapp.generated.resources.duration_sec_format
import brrrum.composeapp.generated.resources.ic_engine_base
import brrrum.composeapp.generated.resources.label_analysis
import brrrum.composeapp.generated.resources.no_data_available
import brrrum.composeapp.generated.resources.presale_car_passport_title
import brrrum.composeapp.generated.resources.presale_engine_warmed_up
import brrrum.composeapp.generated.resources.presale_prepare_title
import brrrum.composeapp.generated.resources.presale_turn_on_engine
import brrrum.composeapp.generated.resources.results_ready
import brrrum.composeapp.generated.resources.analyzing
import brrrum.composeapp.generated.resources.label_status_rating
import brrrum.composeapp.generated.resources.label_car
import brrrum.composeapp.generated.resources.label_used_pids
import brrrum.composeapp.generated.resources.label_duration
import brrrum.composeapp.generated.resources.analysis_interrupted
import brrrum.composeapp.generated.resources.analysis_failed_generic
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.model.ChatMessage
import com.matvappstudio.brrrum.domain.model.ChatOption
import com.matvappstudio.brrrum.domain.model.ChatStepId
import com.matvappstudio.brrrum.domain.model.MessageStatus
import com.matvappstudio.brrrum.presentation.components.AppButton
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.features.ai_agent.AnalysisProgressView
import com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.cards.StandaloneLocalAnalysisCard
import com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.cards.StandalonePreSaleAnalysisCard
import com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.model.isLocalAnalysis
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.components.getMessageRating
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.utils.formatTimestamp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AgentMessage(
    message: ChatMessage,
    enabled: Boolean = true,
    isEngineRunning: Boolean = false,
    liveCoolantTemp: Float = 0f,
    onOptionClick: (ChatOption) -> Unit = {},
    onStopClick: (Long) -> Unit,
    onViewAnalysisClick: (Long) -> Unit,
    onOpenPreSale: (Long) -> Unit = {},
    onRetryClick: (Long) -> Unit
) {
    if (message.analysisType == AnalysisWorkflow.PRE_SALE) {
        StandalonePreSaleAnalysisCard(
            message = message,
            onOpenPreSale = onOpenPreSale,
            modifier = Modifier.fillMaxWidth().padding(end = 0.dp, bottom = 12.dp)
        )
        return
    }

    if (message.analysisType != null && message.analysisType.isLocalAnalysis()) {
        StandaloneLocalAnalysisCard(
            workflow = message.analysisType,
            message = message,
            modifier = Modifier.fillMaxWidth().padding(end = 0.dp, bottom = 12.dp)
        )
        return
    }

    val typography = MaterialTheme.typography
    val isFaultAnalysis =
        remember(message.analysisType) { message.analysisType == AnalysisWorkflow.DTC }
    val displayTitle = if (message.analysisType != null) {
        stringResource(message.analysisType.titleRes)
    } else {
        message.title ?: if (message.status == MessageStatus.COMPLETED) stringResource(Res.string.results_ready) else ""
    }

    val timeText = remember(message.timestamp) { formatTimestamp(message.timestamp) }
    var isExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 0.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Crossfade(
            targetState = message.status,
            animationSpec = tween(durationMillis = 0),
            modifier = Modifier.fillMaxWidth()
        ) { status ->
            when (status) {
                MessageStatus.ANALYZING -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, AppOrange.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(AppOrange.copy(alpha = 0.55f))
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(Res.string.analyzing),
                                style = typography.body1.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                ),
                                color = Color.White
                            )
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF222B29))
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            AgentMessageText(
                                message = message,
                                isExpanded = isExpanded,
                                modifier = Modifier.fillMaxWidth()
                            )
                            AnalysisProgressView(
                                messageId = message.id,
                                progress = message.progress,
                                remainingTime = message.remainingTime,
                                duration = message.duration,
                                onStopClick = onStopClick
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Text(
                                    text = timeText,
                                    style = typography.caption.copy(fontSize = 10.sp),
                                    color = AppGray.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }
                MessageStatus.COMPLETED -> {
                    if (message.analysisType != null) {
                        val rating = getMessageRating(message)
                        val ratingColor = rating.getColor()

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, ratingColor.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        ) {
                            // Header banner matching Analyzing style
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(ratingColor.copy(alpha = 0.55f))
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isFaultAnalysis) {
                                        Icon(
                                            painter = painterResource(Res.drawable.ic_engine_base),
                                            contentDescription = displayTitle,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp).padding(end = 6.dp)
                                        )
                                    }
                                    if (displayTitle.isNotEmpty()) {
                                        Text(
                                            text = displayTitle,
                                            style = typography.body1.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                                Text(
                                    text = timeText,
                                    style = typography.caption.copy(fontSize = 10.sp),
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }

                            // Body content: two-column data breakdown
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF222B29))
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TwoColumnRow(label = stringResource(Res.string.label_status_rating), value = rating.name, valueColor = ratingColor)

                                val carNameStr = message.carName ?: stringResource(Res.string.car_label_default)
                                TwoColumnRow(label = stringResource(Res.string.label_car), value = carNameStr)

                                if (!message.selectedIds.isNullOrEmpty()) {
                                    TwoColumnRow(
                                        label = stringResource(Res.string.label_used_pids),
                                        value = message.selectedIds.joinToString(", ")
                                    )
                                }

                                if (message.duration > 0 && message.analysisType != AnalysisWorkflow.DTC) {
                                    val seconds = message.duration / 1000
                                    val timeStr = if (seconds >= 60) {
                                        stringResource(Res.string.duration_min_format, (seconds / 60).toInt())
                                    } else {
                                        stringResource(Res.string.duration_sec_format, seconds.toInt())
                                    }
                                    TwoColumnRow(label = stringResource(Res.string.label_duration), value = timeStr)
                                }

                                if (message.fullAnalysis != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    AppButton(
                                        text = stringResource(Res.string.btn_view_analysis),
                                        onClick = { onViewAnalysisClick(message.id) },
                                        backgroundBrush = rating.getBrush(),
                                        modifier = Modifier
                                            .height(40.dp)
                                            .fillMaxWidth()
                                    )
                                }
                            }
                        }
                    } else {
                        val strokeColor = Color(0xFF33403F)

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF222B29))
                                .border(1.dp, strokeColor, RoundedCornerShape(16.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (displayTitle.isNotEmpty()) {
                                        Text(
                                            text = displayTitle,
                                            style = typography.body1.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                                Text(
                                    text = timeText,
                                    style = typography.caption.copy(fontSize = 10.sp),
                                    color = AppGray.copy(alpha = 0.7f)
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                AgentMessageText(
                                    message = message,
                                    isExpanded = isExpanded,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
                MessageStatus.FAILED -> {
                    val failColor = AppRed
                    val errorText = when {
                        message.resId != null -> stringResource(message.resId)
                        message.text.isNotEmpty() -> message.text
                        else -> stringResource(Res.string.analysis_failed_generic)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, failColor.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    ) {
                        // Header banner
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(failColor.copy(alpha = 0.75f))
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = displayTitle.ifEmpty { stringResource(Res.string.analysis_interrupted) },
                                style = typography.body1.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = timeText,
                                style = typography.caption.copy(fontSize = 10.sp),
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }

                        // Body content: cancellation/error message ONLY, no pids/status breakdown!
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF222B29))
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = errorText,
                                style = typography.body1.copy(fontSize = 14.sp),
                                color = Color.White.copy(alpha = 0.9f)
                            )

                            Spacer(modifier = Modifier.height(4.dp))
                            AppButton(
                                text = stringResource(Res.string.btn_try_again),
                                onClick = { onRetryClick(message.id) },
                                backgroundBrush = getMessageRating(message).getBrush(),
                                modifier = Modifier.height(40.dp).fillMaxWidth()
                            )
                        }
                    }
                }
                else -> {
                    val strokeColor = Color(0xFF33403F)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF222B29))
                            .border(1.dp, strokeColor, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (displayTitle.isNotEmpty()) {
                                    Text(
                                        text = displayTitle,
                                        style = typography.body1.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        ),
                                        color = Color.White
                                    )
                                }
                            }
                            Text(
                                text = timeText,
                                style = typography.caption.copy(fontSize = 10.sp),
                                color = AppGray.copy(alpha = 0.7f)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            AgentMessageText(
                                message = message,
                                isExpanded = isExpanded,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (message.stepId == ChatStepId.ASK_ADD_DTC || message.stepId == ChatStepId.ASK_ADD_FREEZE_FRAME) {
                            var clicked by remember(message.id) { mutableStateOf(false) }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppTealButton(
                                    text = stringResource(Res.string.btn_yes),
                                    enabled = enabled && !clicked,
                                    onClick = { 
                                        clicked = true
                                        onOptionClick(ChatOption("btn_yes")) 
                                    },
                                    modifier = Modifier.weight(1f).height(38.dp)
                                )
                                AppOrangeButton(
                                    text = stringResource(Res.string.btn_no),
                                    enabled = enabled && !clicked,
                                    onClick = { 
                                        clicked = true
                                        onOptionClick(ChatOption("btn_no")) 
                                    },
                                    modifier = Modifier.weight(1f).height(38.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AgentMessageText(message: ChatMessage, isExpanded: Boolean, modifier: Modifier = Modifier) {
    val typography = MaterialTheme.typography
    val messageStyle = remember(typography.body1) { typography.body1.copy(fontSize = 15.sp) }

    val content = when {
        message.status == MessageStatus.ANALYZING -> {
            stringResource(Res.string.ai_agent_analysis_in_progress_msg)
        }

        message.status == MessageStatus.COMPLETED -> {
            val duration = message.duration
            val carName = message.carName
            val selectedIds = message.selectedIds

            val timeStr = if (duration > 0 && message.analysisType != AnalysisWorkflow.DTC) {
                val seconds = duration / 1000
                val time = if (seconds >= 60) {
                    stringResource(Res.string.duration_min_format, (seconds / 60).toInt())
                } else {
                    stringResource(Res.string.duration_sec_format, seconds.toInt())
                }
                stringResource(Res.string.analysis_duration_template, time)
            } else ""

            val carNameStr = carName ?: stringResource(Res.string.car_label_default)
            val currentTitleRes = message.analysisType?.titleRes
            val titleToUse =
                if (currentTitleRes != null) stringResource(currentTitleRes) else stringResource(Res.string.label_analysis)
            val titleWithCar =
                stringResource(Res.string.analysis_for_params, titleToUse, carNameStr)

            if (message.analysisType == AnalysisWorkflow.DTC) {
                if (selectedIds.isNullOrEmpty()) {
                    stringResource(Res.string.analysis_dtc_completed_no_errors_with_car, carNameStr)
                } else {
                    val sensorList = selectedIds.joinToString(", ")
                    stringResource(
                        Res.string.analysis_dtc_completed_with_errors_with_car,
                        carNameStr,
                        sensorList
                    )
                }
            } else {
                val sensorList = selectedIds?.joinToString(", ") ?: ""
                val defaultNoData = stringResource(Res.string.no_data_available)
                val finalSensorList = if (sensorList.isEmpty()) defaultNoData else sensorList
                stringResource(
                    Res.string.analysis_success_completed_template_with_car,
                    titleWithCar,
                    finalSensorList,
                    timeStr
                )
            }
        }

        message.status == MessageStatus.FAILED -> {
            val carName = message.carName
            val selectedIds = message.selectedIds
            val errorText = when {
                message.resId != null -> stringResource(message.resId)
                message.text.isNotEmpty() -> message.text
                else -> stringResource(Res.string.ai_agent_analysis_stopped)
            }
            val carNameStr = carName ?: stringResource(Res.string.car_label_default)
            val currentTitleRes = message.analysisType?.titleRes
            val titleToUse =
                if (currentTitleRes != null) stringResource(currentTitleRes) else stringResource(Res.string.label_analysis)
            val titleWithCar =
                stringResource(Res.string.analysis_for_params, titleToUse, carNameStr)
            val sensorList = selectedIds?.joinToString(", ") ?: ""
            stringResource(
                Res.string.analysis_completed_template,
                titleWithCar,
                sensorList,
                errorText
            )
        }

        message.resId != null -> stringResource(message.resId)
        message.text.isNotBlank() -> message.text
        message.stepId != null -> {
            val altRes = when (message.stepId) {
                ChatStepId.LIST_ANALYSIS -> null
                ChatStepId.ANALYSIS_DURATION -> Res.string.ai_agent_select_duration
                ChatStepId.DTC_FETCHING -> Res.string.ai_agent_fetching_dtcs
                ChatStepId.INPUT_DATA_SELECTION -> Res.string.ai_agent_select_pids
                ChatStepId.DTC_SELECTION -> Res.string.ai_agent_select_dtcs
                ChatStepId.INTERRUPTED_ANALYSIS -> Res.string.ai_agent_analysis_interrupted
                ChatStepId.ASK_ADD_DTC -> Res.string.ai_agent_ask_add_dtc
                ChatStepId.START_ENGINE -> Res.string.presale_turn_on_engine
                ChatStepId.WAIT_FOR_TEMP -> Res.string.presale_engine_warmed_up
                ChatStepId.PREPARE_TO_DRIVE -> Res.string.presale_prepare_title
                ChatStepId.VIN_SCAN_PROMPT -> Res.string.presale_car_passport_title
                ChatStepId.CAR_SELECTION,
                ChatStepId.SESSION_SELECTION,
                ChatStepId.ASK_ADD_FREEZE_FRAME,
                ChatStepId.CONFIRM_ANALYSIS -> null
            }
            if (altRes != null) stringResource(altRes) else message.text
        }

        else -> message.text
    }

    Text(
        text = content,
        style = messageStyle,
        color = Color.White,
        maxLines = if (isExpanded) Int.MAX_VALUE else 3,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}
