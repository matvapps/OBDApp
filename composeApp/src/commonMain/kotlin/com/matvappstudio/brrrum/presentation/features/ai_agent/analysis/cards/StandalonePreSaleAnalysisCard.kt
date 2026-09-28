package com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ic_shopping_with_car
import brrrum.composeapp.generated.resources.pre_sale_analysis
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.domain.model.ChatMessage
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppGreen
import com.matvappstudio.brrrum.presentation.theme.AppYellow
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun StandalonePreSaleAnalysisCard(
    message: ChatMessage,
    onOpenPreSale: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs: PrefsRepo = koinInject()
    val session = remember(message.analysisSessionId, prefs) {
        prefs.getPresaleSession(message.analysisSessionId)
    }

    val vinCode = session?.reportData?.vinInfo?.vin?.takeIf { it.isNotBlank() } ?: "Не вказано"
    val stepIndex = session?.stepIndex ?: 0
    val totalSteps = 13 // PreSaleStep.entries.size
    val progressPercent = ((stepIndex.toFloat() / (totalSteps - 1).coerceAtLeast(1)) * 100f).coerceIn(0f, 100f).toInt()
    val isCompleted = stepIndex >= totalSteps - 1

    val cardColor = if (isCompleted) AppGreen else AppYellow
    val titleText = stringResource(Res.string.pre_sale_analysis)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(AppCardBg)
            .border(1.dp, cardColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .clickable { onOpenPreSale(message.analysisSessionId) }
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_shopping_with_car),
                    contentDescription = null,
                    tint = cardColor,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = titleText,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }
            Text(
                text = "$progressPercent%",
                fontFamily = Montserrat,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = cardColor
            )
        }

        // VIN info above progress bar
        Text(
            text = "VIN: $vinCode",
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = AppGray
        )

        // Linear Progress Bar
        LinearProgressIndicator(
            progress = progressPercent / 100f,
            color = cardColor,
            backgroundColor = AppGray.copy(alpha = 0.3f),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}
