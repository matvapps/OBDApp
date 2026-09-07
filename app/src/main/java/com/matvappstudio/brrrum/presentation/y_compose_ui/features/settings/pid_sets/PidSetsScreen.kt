package com.matvappstudio.brrrum.presentation.y_compose_ui.features.settings.pid_sets

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.obd.models.PidFileInfo
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.BaseScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppGray
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTeal
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTealBrush
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Typography
import com.matvappstudio.brrrum.presentation.y_compose_ui.utils.rememberAppPainter
import com.matvappstudio.brrrum.utils.CustomToast
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PidSetsScreen(
    viewModel: PidSetsViewModel = koinViewModel(),
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val pickFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        result.data?.data?.let { uri ->
            viewModel.importFile(uri) { success ->
                if (success) {
                    CustomToast.showToast(context, context.resources.getString(R.string.save))
                } else {
                    CustomToast.showToast(context, context.resources.getString(R.string.error_copying_file))
                }
            }
        }
    }

    BaseScreen(
        title = stringResource(id = R.string.settings_pid_sets),
        onBackClick = onBack,
        useTopPadding = false
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (uiState.files.isEmpty() && !uiState.isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.no_pid_sets_added),
                            style = Typography.h2.copy(fontSize = 24.sp),
                            color = AppGray,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = FullToolbarHeight + 16.dp, bottom = 120.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(uiState.files) { fileInfo ->
                            PidSetItem(
                                fileInfo = fileInfo,
                                onDelete = {
                                    viewModel.deleteFile(fileInfo) { success ->
                                        if (success) {
                                            CustomToast.showToast(context, context.resources.getString(R.string.file_deleted))
                                        } else {
                                            CustomToast.showToast(context, context.resources.getString(R.string.built_in_file_cannot_be_deleted))
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            AppOrangeButton(
                text = stringResource(id = R.string.btn_upload_csv),
                onClick = {
                    val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                        type = "text/*"
                        addCategory(Intent.CATEGORY_OPENABLE)
                    }
                    pickFileLauncher.launch(Intent.createChooser(intent, "Select CSV"))
                },
                modifier = Modifier
                    .padding(bottom = 24.dp)
            )
        }
    }
}

@Composable
fun PidSetItem(
    fileInfo: PidFileInfo,
    onDelete: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()) }
    val dateStr = if (fileInfo.isAsset) {
        stringResource(R.string.built_in_file)
    } else {
        stringResource(R.string.pid_set_uploaded_on, dateFormat.format(Date(fileInfo.lastModified)))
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
                painter = painterResource(id = R.drawable.ic_file),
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
                    style = Typography.body1.copy(fontWeight = FontWeight.Medium),
                    color = Color.White
                )
                Text(
                    text = dateStr,
                    style = Typography.caption,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }

            if (!fileInfo.isAsset) {
                IconButton(onClick = onDelete) {
                    Icon(
                        painter = rememberAppPainter(id = R.drawable.ic_delete_red),
                        contentDescription = "Delete",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}
