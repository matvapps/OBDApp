package com.matvappstudio.brrrum.presentation.features.history.pid_data

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.label_raw_prefix
import com.matvappstudio.brrrum.domain.model.ObdDataPointEntity
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.base.LocalLanguageCode
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.utils.DateTimeUtils
import org.jetbrains.compose.resources.stringResource

@Composable
fun HistoryPidDataScreen(
    viewModel: HistoryPidDataViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val languageCode = LocalLanguageCode.current

    BaseScreen(
        title = uiState.pidName,
        onBackClick = onBack,
        useTopPadding = false
    ) {
        if (uiState.isLoading) {
            Box(
                Modifier.fillMaxSize().padding(top = FullToolbarHeight),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AppTeal)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = FullToolbarHeight + 16.dp,
                    start = 16.dp,
                    end = 16.dp,
                    bottom = 100.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.points) { point ->
                    DataPointItem(point, languageCode)
                }
            }
        }
    }
}

@Composable
fun DataPointItem(point: ObdDataPointEntity, languageCode: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AppCardBg)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = DateTimeUtils.formatTime(point.timestamp, true, languageCode),
                    color = AppGray,
                    fontSize = 12.sp
                )
                Text(
                    text = point.formattedValue ?: point.value.toString(),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                if (point.rawValue != null) {
                    Text(
                        text = stringResource(Res.string.label_raw_prefix, point.rawValue),
                        color = AppGray.copy(alpha = 0.5f),
                        fontSize = 10.sp
                    )
                }
            }
            

        }
    }
}
