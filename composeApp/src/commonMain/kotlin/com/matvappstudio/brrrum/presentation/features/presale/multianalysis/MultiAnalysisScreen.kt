package com.matvappstudio.brrrum.presentation.features.presale.multianalysis

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.presale_analyzing_ellipsis
import brrrum.composeapp.generated.resources.presale_btn_next
import brrrum.composeapp.generated.resources.presale_btn_start_analysis
import brrrum.composeapp.generated.resources.presale_system_deep_analysis_title
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.theme.AppBackground
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import org.jetbrains.compose.resources.stringResource

@Composable
fun MultiAnalysisScreen(
    viewModel: MultiAnalysisViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val items by viewModel.items.collectAsState()
    val isAnyRunning by viewModel.isAnyRunning.collectAsState()
    val isAllComplete by viewModel.isAllComplete.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = FullToolbarHeight + 32.dp)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, bottom = 120.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = stringResource(Res.string.presale_system_deep_analysis_title),
                    color = AppWhite,
                    fontSize = 20.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )
            }
            
            items(items) { item ->
                AnalysisCard(item)
            }
        }

        // Bottom Action with Gradient Overlay to ensure text readability while scrolling under
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(130.dp)
                .background(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, AppBackground.copy(alpha = 0.95f), AppBackground)
                    )
                )
                .padding(horizontal = 24.dp, vertical = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            val buttonText = when {
                isAllComplete -> stringResource(Res.string.presale_btn_next)
                isAnyRunning -> stringResource(Res.string.presale_analyzing_ellipsis)
                else -> stringResource(Res.string.presale_btn_start_analysis)
            }

            AppTealButton(
                text = buttonText,
                onClick = {
                    if (isAllComplete) onContinue() else viewModel.startSequence()
                },
                enabled = !isAnyRunning,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun AnalysisCard(item: AnalysisItem) {
    val progressColor = item.status.getProgressColor()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppCardBg)
            .border(
                width = 1.dp,
                color = when {
                    item.status == AnalysisStatus.RUNNING -> AppTeal.copy(alpha = 0.5f)
                    item.status != AnalysisStatus.IDLE -> progressColor
                    else -> Color.Transparent
                },
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(item.type.titleRes),
            color = AppWhite,
            fontSize = 16.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(item.type.descriptionRes),
            color = AppGray,
            fontSize = 13.sp,
            fontFamily = Montserrat,
            lineHeight = 18.sp
        )

        item.resultMessage?.let { msg ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = msg,
                color = progressColor,
                fontSize = 12.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (item.status == AnalysisStatus.RUNNING) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                color = AppTeal,
                trackColor = AppTeal.copy(alpha = 0.1f)
            )
        } else {
            val progress = if (item.status == AnalysisStatus.IDLE) 0f else 1f
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                color = progressColor,
                trackColor = AppGray.copy(alpha = 0.1f)
            )
        }
    }
}
