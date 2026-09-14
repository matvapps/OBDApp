package com.matvappstudio.brrrum.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp

@Composable
fun ActionIconButton(
    painter: Painter,
    contentDescription: String? = null,
    tint: Color = Color.Unspecified,
    onClick: () -> Unit = {}
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(56.dp)) {
        Icon(
            painter = painter,
            modifier = Modifier.size(56.dp)
                .padding(10.dp),
            tint = tint,
            contentDescription = contentDescription
        )
    }
}
