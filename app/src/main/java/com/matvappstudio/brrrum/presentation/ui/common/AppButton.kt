package com.matvappstudio.brrrum.presentation.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.presentation.ui.theme.AppGray
import com.matvappstudio.brrrum.presentation.ui.theme.AppGrayDark
import com.matvappstudio.brrrum.presentation.ui.theme.AppOrangeBrush
import com.matvappstudio.brrrum.presentation.ui.theme.AppTealBrush
import com.matvappstudio.brrrum.presentation.ui.theme.AppTheme
import com.matvappstudio.brrrum.presentation.ui.theme.Montserrat

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colors.primary,
    backgroundBrush: Brush? = null,
    contentColor: Color = Color.White,
    border: BorderStroke? = null,
    enabled: Boolean = true
) {
    val shape = RoundedCornerShape(16.dp)
    val disabledColor = Color(0xFF2F3E3C)

    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .then(
                if (backgroundBrush != null && enabled) Modifier.background(backgroundBrush, shape)
                else Modifier
            ),
        colors = ButtonDefaults.buttonColors(
            backgroundColor = if (backgroundBrush != null && enabled) Color.Transparent else backgroundColor,
            contentColor = contentColor,
            disabledBackgroundColor = disabledColor,
            disabledContentColor = AppGray
        ),
        shape = shape,
        border = border,
        enabled = enabled,
        elevation = ButtonDefaults.elevation(0.dp, 0.dp)
    ) {
        Text(
            text = text,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium,
            style = MaterialTheme.typography.button
        )
    }
}

@Composable
fun AppOrangeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    AppButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        backgroundBrush = AppOrangeBrush,
        enabled = enabled
    )
}

@Composable
fun AppMainButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    AppButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        backgroundBrush = AppTealBrush,
        enabled = enabled
    )
}

@Composable
fun AppStrokeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    AppButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        backgroundColor = Color.Transparent,
        border = if (enabled) BorderStroke(1.dp, AppTealBrush) else null,
        enabled = enabled
    )
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
private fun ButtonsPreview() {
    AppTheme {
        Column(
            modifier = Modifier
                .background(AppGrayDark)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppMainButton(text = "Main Button", onClick = {})
            AppOrangeButton(text = "Orange Button", onClick = {})
            AppStrokeButton(text = "Stroke Button", onClick = {})
            AppButton(text = "Disabled Button", onClick = {}, enabled = false)
        }
    }
}
