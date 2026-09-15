package com.matvappstudio.brrrum.presentation.features.freeze_frame

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.getAppTypography
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.label_no_freeze_frame_data
import brrrum.composeapp.generated.resources.title_freeze_frame_with_dtc
import org.jetbrains.compose.resources.stringResource

@Composable
fun FreezeFrameScreen(
    dtc: String,
    viewModel: FreezeFrameViewModel,
    onBack: () -> Unit
) {
    val data by viewModel.data.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    BaseScreen(
        title = stringResource(Res.string.title_freeze_frame_with_dtc, dtc),
        onBackClick = onBack,
        useTopPadding = false
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(top = 16.dp)) {
            if (data.isEmpty() && !isLoading) {
                Text(
                    text = stringResource(Res.string.label_no_freeze_frame_data),
                    style = getAppTypography().body1,
                    color = AppGray,
                    modifier = Modifier.align(Alignment.Center).padding(horizontal = 32.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = FullToolbarHeight + 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(data.toList()) { (name, value) ->
                        FreezeFrameItem(name, value)
                    }
                }
            }

            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = AppTeal
                )
            }
        }
    }
}

@Composable
fun FreezeFrameItem(name: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AppCardBg)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = getAppTypography().body2,
                color = AppGray
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = getAppTypography().body1.copy(fontWeight = FontWeight.Bold),
                color = AppTeal
            )
        }
    }
}
