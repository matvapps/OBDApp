package com.matvappstudio.brrrum.presentation.features.settings.pid_sets

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.btn_upload_csv
import brrrum.composeapp.generated.resources.built_in_file
import brrrum.composeapp.generated.resources.ic_delete_red
import brrrum.composeapp.generated.resources.ic_file
import brrrum.composeapp.generated.resources.no_pid_sets_added
import brrrum.composeapp.generated.resources.pid_set_uploaded_on
import brrrum.composeapp.generated.resources.settings_pid_sets
import com.matvappstudio.brrrum.domain.model.PidFileInfo
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.theme.AppBackground
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppTealBrush
import com.matvappstudio.brrrum.presentation.theme.getAppTypography
import com.matvappstudio.brrrum.utils.DateTimeUtils
import com.matvappstudio.brrrum.utils.rememberFilePicker
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun PidSetsScreen(
    viewModel: PidSetsViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    val filePicker = rememberFilePicker { path, fileName ->
        if (path != null && fileName != null) {
            viewModel.importFile(path, fileName) { success ->
                // Handle success/failure
            }
        }
    }

    BaseScreen(
        title = stringResource(Res.string.settings_pid_sets),
        onBackClick = onBack,
        useTopPadding = false
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            if (uiState.files.isEmpty() && !uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(Res.string.no_pid_sets_added),
                        style = getAppTypography().h2.copy(fontSize = 24.sp),
                        color = AppGray,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = FullToolbarHeight + 16.dp,
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 130.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.files) { fileInfo ->
                        PidSetItem(
                            fileInfo = fileInfo,
                            onDelete = {
                                viewModel.deleteFile(fileInfo) { success ->
                                    // Handle success/failure
                                }
                            }
                        )
                    }
                }
            }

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
                AppOrangeButton(
                    text = stringResource(Res.string.btn_upload_csv),
                    onClick = {
                        filePicker.launch()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun PidSetItem(
    fileInfo: PidFileInfo,
    onDelete: () -> Unit
) {
    val dateStr = if (fileInfo.isAsset) {
        stringResource(Res.string.built_in_file)
    } else {
        stringResource(Res.string.pid_set_uploaded_on, DateTimeUtils.formatDate(fileInfo.lastModified))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppTealBrush)
            .padding(2.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF091210))
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(Res.drawable.ic_file),
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                colorFilter = ColorFilter.tint(AppTeal)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = fileInfo.fileName,
                    style = getAppTypography().body1.copy(fontWeight = FontWeight.Medium),
                    color = Color.White
                )
                Text(
                    text = dateStr,
                    style = getAppTypography().caption,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }

            if (!fileInfo.isAsset) {
                IconButton(onClick = onDelete) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_delete_red),
                        contentDescription = "Delete",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}
