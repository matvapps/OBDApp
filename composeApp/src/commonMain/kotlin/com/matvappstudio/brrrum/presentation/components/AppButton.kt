package com.matvappstudio.brrrum.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.token
import com.matvappstudio.brrrum.domain.repository.MonetizationRepository
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppDisabledBrush
import com.matvappstudio.brrrum.presentation.theme.AppGrayDark
import com.matvappstudio.brrrum.presentation.theme.AppOrangeBrush
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppTealBrush
import com.matvappstudio.brrrum.presentation.theme.AppTheme
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject

@Composable
fun AppButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    textColor: Color = Color.White,
    backgroundBrush: Brush? = null,
    backgroundColor: Color? = null,
    borderBrush: Brush? = null,
    borderWidth: Dp = 0.dp,
    rippleColor: Color = Color.White,
    onClick: () -> Unit
) {
    AppTheme {
        val shape = RoundedCornerShape(19.dp)
        var boxModifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)

        if (backgroundBrush != null) {
            boxModifier = boxModifier.background(backgroundBrush)
        } else if (backgroundColor != null) {
            boxModifier = boxModifier.background(backgroundColor)
        }

        if (borderBrush != null && borderWidth > 0.dp) {
            boxModifier = boxModifier.border(borderWidth, borderBrush, shape)
        }

        boxModifier = boxModifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = rippleColor),
            enabled = enabled,
            onClick = onClick
        )

        Box(
            modifier = boxModifier,
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Text(
                    text = text,
                    color = textColor,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = Montserrat,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun AppTealButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    AppButton(
        text = text,
        modifier = modifier,
        icon = icon,
        enabled = enabled,
        backgroundBrush = if (enabled) AppTealBrush else AppDisabledBrush,
        rippleColor = Color.Black,
        onClick = onClick
    )
}

@Composable
fun AppOrangeButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    AppButton(
        text = text,
        modifier = modifier,
        icon = icon,
        enabled = enabled,
        backgroundBrush = if (enabled) AppOrangeBrush else AppDisabledBrush,
        rippleColor = Color.Black,
        onClick = onClick
    )
}

@Composable
fun AppGrayButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    textColor: Color = Color.White,
    onClick: () -> Unit
) {
    AppButton(
        text = text,
        modifier = modifier,
        icon = icon,
        enabled = enabled,
        textColor = textColor,
        backgroundColor = AppGrayDark,
        rippleColor = Color.White,
        onClick = onClick
    )
}

@Composable
fun AppStrokeButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    brush: Brush = AppTealBrush,
    textColor: Color = Color.White,
    onClick: () -> Unit
) {
    AppButton(
        text = text,
        modifier = modifier,
        icon = icon,
        enabled = enabled,
        textColor = textColor,
        borderBrush = brush,
        borderWidth = 1.dp,
        rippleColor = Color.White,
        onClick = onClick
    )
}

@Composable
fun TokenBadgeButton(
    text: String,
    tokenCost: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isTeal: Boolean = false
) {
    val monetizationRepository: MonetizationRepository = koinInject()
    val profile by monetizationRepository.userProfile.collectAsState()
    val canAfford = profile.tokenBalance >= tokenCost
    val isButtonEnabled = enabled

    var showNotEnoughTokensDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        if (isTeal) {
            AppTealButton(
                text = text,
                onClick = {
                    if (canAfford) {
                        onClick()
                    } else {
                        showNotEnoughTokensDialog = true
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                enabled = isButtonEnabled
            )
        } else {
            AppOrangeButton(
                text = text,
                onClick = {
                    if (canAfford) {
                        onClick()
                    } else {
                        showNotEnoughTokensDialog = true
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                enabled = isButtonEnabled
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(end = 8.dp)
                .align(Alignment.TopEnd)
                .clip(RoundedCornerShape(6.dp))
                .background(AppCardBg)
                .border(
                    1.dp,
                    if (canAfford) AppTeal.copy(alpha = 0.5f) else AppRed.copy(alpha = 0.7f),
                    RoundedCornerShape(6.dp)
                )
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Image(
                painter = painterResource(Res.drawable.token),
                contentDescription = "Token",
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "$tokenCost",
                color = if (canAfford) AppTeal else AppRed,
                fontSize = 11.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Bold
            )
        }
    }

    NotEnoughTokensDialog(
        show = showNotEnoughTokensDialog,
        onDismiss = { showNotEnoughTokensDialog = false }
    )
}
