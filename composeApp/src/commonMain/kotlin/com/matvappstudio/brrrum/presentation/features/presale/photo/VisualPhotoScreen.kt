package com.matvappstudio.brrrum.presentation.features.presale.photo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.btn_confirm
import brrrum.composeapp.generated.resources.presale_btn_retake
import brrrum.composeapp.generated.resources.presale_rotate_landscape
import brrrum.composeapp.generated.resources.presale_rotate_portrait
import brrrum.composeapp.generated.resources.presale_take_photo
import brrrum.composeapp.generated.resources.presale_waiting_correct_orientation
import coil3.compose.AsyncImage
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.features.presale.models.RequiredOrientation
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import com.matvappstudio.brrrum.utils.rememberDeviceOrientation
import org.jetbrains.compose.resources.stringResource

@Composable
expect fun PlatformPhotoCameraView(
    modifier: Modifier,
    onPhotoCaptured: (String) -> Unit
)

@Composable
fun VisualPhotoScreen(
    viewModel: VisualPhotoViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val previewPhoto by viewModel.previewPhoto.collectAsState()
    val currentSlot = viewModel.getCurrentSlot()

    val deviceOrientation by rememberDeviceOrientation()
    val isOrientationCorrect = deviceOrientation == currentSlot.requiredOrientation || previewPhoto != null

    LaunchedEffect(uiState.isAnalysisComplete) {
        if (uiState.isAnalysisComplete) {
            onContinue()
        }
    }

    Box(modifier = Modifier.fillMaxSize().padding(bottom = 8.dp)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = FullToolbarHeight + 32.dp, start = 4.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(currentSlot.titleRes),
                    color = AppWhite,
                    fontSize = 20.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
            }

            Text(
                text = stringResource(currentSlot.subtitleRes),
                color = AppGray,
                fontSize = 15.sp,
                fontFamily = Montserrat,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            )

            // Camera or Preview Window
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                    .background(Color.Black)
            ) {
                if (previewPhoto != null) {
                    AsyncImage(
                        model = previewPhoto?.localPath,
                        contentDescription = "Preview",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    PlatformPhotoCameraView(
                        modifier = Modifier.fillMaxSize(),
                        onPhotoCaptured = { viewModel.onPhotoCaptured(it) }
                    )
                }

                // Orientation Warning Overlay
                if (!isOrientationCorrect) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.8f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = AppTeal,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            val rotateText = if (currentSlot.requiredOrientation == RequiredOrientation.LANDSCAPE) {
                                stringResource(Res.string.presale_rotate_landscape)
                            } else {
                                stringResource(Res.string.presale_rotate_portrait)
                            }
                            Text(
                                text = rotateText,
                                color = AppWhite,
                                fontSize = 18.sp,
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 32.dp)
                            )
                        }
                    }
                }
            }

            // Progress Bar and Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PhotoSegmentedProgressBar(
                    totalSegments = viewModel.getTotalSlots(),
                    currentSegment = uiState.currentSlotIndex,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                if (previewPhoto != null) {
                    // Confirmation Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFF2C3735))
                                .clickable { viewModel.retakePhoto() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(stringResource(Res.string.presale_btn_retake), color = AppWhite, fontFamily = Montserrat, fontWeight = FontWeight.Medium)
                        }

                        AppTealButton(
                            text = stringResource(Res.string.btn_confirm),
                            onClick = { viewModel.confirmPhoto() },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Text(
                        text = if (isOrientationCorrect) stringResource(Res.string.presale_take_photo) else stringResource(Res.string.presale_waiting_correct_orientation),
                        color = if (isOrientationCorrect) AppTeal else AppGray,
                        fontSize = 13.sp,
                        fontFamily = Montserrat,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun PhotoSegmentedProgressBar(
    totalSegments: Int,
    currentSegment: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(totalSegments) { index ->
            val color = when {
                index < currentSegment -> AppTeal
                index == currentSegment -> AppTeal.copy(alpha = 0.5f)
                else -> Color.White.copy(alpha = 0.15f)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}
