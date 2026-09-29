package com.matvappstudio.brrrum.presentation.features.ai_agent.ui.messages

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.selected_prefix
import com.matvappstudio.brrrum.domain.model.ChatMessage
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.components.getOptionText
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.components.getQuestionTitleForStep
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import com.matvappstudio.brrrum.utils.ResourceMapper
import com.matvappstudio.brrrum.utils.formatTimestamp
import org.jetbrains.compose.resources.stringResource

@Composable
fun UserMessage(message: ChatMessage) {
    val timeText = remember(message.timestamp) { formatTimestamp(message.timestamp) }
    var isExpanded by remember { mutableStateOf(false) }
    val typography = MaterialTheme.typography
    val rawAnswerText = getOptionText(message)
    val answerText = remember(message.optionId, message.resId, message.text, rawAnswerText) { rawAnswerText }

    val parts = remember(answerText) {
        if (answerText.contains(":")) {
            val split = answerText.split(":", limit = 2)
            if (split.size == 2 && split[0].isNotBlank() && split[1].isNotBlank()) {
                split[0].trim() to split[1].trim()
            } else null
        } else null
    }

    val questionTitle =
        getQuestionTitleForStep(message.stepId) ?: message.title ?: parts?.first ?: "Option Selection"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 32.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.End
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = 160.dp, max = 320.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, AppTeal.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
        ) {
            // Top banner: Question in regular/medium font (not super bold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppTeal.copy(alpha = 0.55f))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = questionTitle,
                    style = typography.caption.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = Color.White,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = timeText,
                    style = typography.caption.copy(fontSize = 10.sp),
                    color = Color.White.copy(alpha = 0.8f)
                )
            }

            // Dark body: User's selected answer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF152A28))
                    .clickable(enabled = message.selectedIds != null) { isExpanded = !isExpanded }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                if (parts != null) {
                    val (label, value) = parts
                    Text(
                        text = label,
                        style = typography.body1.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = value,
                        style = typography.body2.copy(fontWeight = FontWeight.Normal, fontSize = 13.sp),
                        color = Color.White.copy(alpha = 0.5f),
                        maxLines = if (isExpanded || message.selectedIds == null) Int.MAX_VALUE else 3,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = answerText,
                        style = typography.body1.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
                        color = Color.White
                    )
                }

                if (message.text.isNotBlank() && message.text != answerText) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = message.text,
                        style = typography.caption.copy(fontSize = 12.sp),
                        color = AppGray,
                        maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun UserMessageText(message: ChatMessage, isExpanded: Boolean, modifier: Modifier = Modifier) {
    val typography = MaterialTheme.typography
    val messageStyle = remember(typography.body1) { typography.body1.copy(fontSize = 15.sp) }

    val text = when {
        message.selectedIds != null -> {
            val prefix = message.resId?.let { stringResource(it) }
                ?: stringResource(Res.string.selected_prefix)
            val selectedText = message.text.takeIf { it.isNotBlank() }
                ?: message.selectedIds.joinToString(", ")
            if (message.text.isNotBlank()) selectedText else "$prefix: $selectedText"
        }

        message.resId != null -> stringResource(message.resId)
        message.optionId != null -> {
            val res = ResourceMapper.fromKey(message.optionId)
            if (res != null) stringResource(res) else message.text
        }

        else -> message.text
    }

    Text(
        text = text,
        style = messageStyle,
        color = Color.White,
        maxLines = if (isExpanded || message.selectedIds == null) Int.MAX_VALUE else 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun TwoColumnRow(
    label: String,
    value: String,
    valueColor: Color = Color.White.copy(alpha = 1.0f)
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 13.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            color = valueColor,
            fontSize = 13.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}
