package com.matvappstudio.brrrum.presentation.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.presentation.ui.theme.BrrrumOrange
import com.matvappstudio.brrrum.presentation.ui.theme.BrrrumTeal

@Composable
fun BrrrumButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colors.primary,
    contentColor: Color = Color.White,
    border: BorderStroke? = null,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        colors = ButtonDefaults.buttonColors(
            backgroundColor = backgroundColor,
            contentColor = contentColor
        ),
        shape = RoundedCornerShape(16.dp),
        border = border,
        enabled = enabled,
        elevation = ButtonDefaults.elevation(0.dp, 0.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.button
        )
    }
}

@Composable
fun BrrrumOrangeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BrrrumButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        backgroundColor = BrrrumOrange
    )
}

@Composable
fun BrrrumStrokeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BrrrumButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        backgroundColor = Color.Transparent,
        border = BorderStroke(1.dp, BrrrumTeal)
    )
}
