package com.matvappstudio.brrrum.presentation.features.fault_list.detail

import androidx.compose.foundation.background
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
import brrrum.composeapp.generated.resources.btn_ai_analyze
import brrrum.composeapp.generated.resources.btn_analyze_ai
import brrrum.composeapp.generated.resources.label_translating
import brrrum.composeapp.generated.resources.no_description_str
import brrrum.composeapp.generated.resources.title_fault_detail
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.getAppTypography
import org.jetbrains.compose.resources.stringResource

@Composable
fun FaultDetailScreen(
    viewModel: FaultDetailViewModel,
    onAnalyzeAi: (String) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val fault = state.fault

    BaseScreen(
        title = stringResource(Res.string.title_fault_detail),
        onBackClick = onBack,
        useTopPadding = false
    ) {
        if (state.isLoading || state.isTranslating) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = AppTeal)
                    if (state.isTranslating) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = stringResource(Res.string.label_translating),
                            color = AppGray,
                            style = getAppTypography().body2
                        )
                    }
                }
            }
        } else if (fault != null) {
            Box(Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = FullToolbarHeight + 16.dp,
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 110.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = fault.code,
                            color = AppTeal,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    item {
                        FaultDetailCard(
                            title = state.title,
                            description = state.description.ifBlank {
                                stringResource(Res.string.no_description_str)
                            }
                        )
                    }
                }
                AppOrangeButton(
                    text = stringResource(Res.string.btn_ai_analyze),
                    onClick = { onAnalyzeAi(fault.code) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun FaultDetailCard(title: String, description: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppCardBg)
            .padding(16.dp)
    ) {
        Text(
            text = title,
            color = Color.White,
            style = getAppTypography().h6.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = description,
            color = AppGray,
            style = getAppTypography().body1
        )
    }
}
