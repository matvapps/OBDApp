package com.matvappstudio.brrrum.presentation.features.ai_agent.ui.messages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.domain.model.ChatMessage
import com.matvappstudio.brrrum.presentation.theme.AppGray
import org.jetbrains.compose.resources.stringResource

@Composable
fun SystemMessage(message: ChatMessage) {
    val typography = MaterialTheme.typography
    val text = if (message.resId != null) {
        if (message.formatArgs != null) {
            stringResource(message.resId, *message.formatArgs.toTypedArray())
        } else {
            stringResource(message.resId)
        }
    } else {
        message.text
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = typography.caption.copy(fontSize = 11.sp),
            color = AppGray,
            modifier = Modifier
                .clip(RoundedCornerShape(19.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .padding(horizontal = 16.dp, vertical = 6.dp)
        )
    }
}
