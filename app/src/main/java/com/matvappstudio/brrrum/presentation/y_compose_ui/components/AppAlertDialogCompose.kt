package com.matvappstudio.brrrum.presentation.y_compose_ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.BaseComposeDialog
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Montserrat

@Composable
fun AppAlertDialog(
    title: String? = null,
    subtitle: CharSequence? = null,
    onDismissRequest: () -> Unit,
    hasBlur: Boolean = true,
    hasDim: Boolean = false,
    buttons: @Composable RowScope.() -> Unit
) {
    BaseComposeDialog(
        onDismissRequest = onDismissRequest,
        hasBlur = hasBlur,
        hasDim = hasDim,
        isBottomDialog = false
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!title.isNullOrEmpty()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.h6,
                    fontWeight = FontWeight.Bold,
                    fontFamily = Montserrat,
                    color = MaterialTheme.colors.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!subtitle.isNullOrEmpty()) {
                Text(
                    text = subtitle.toString(),
                    style = MaterialTheme.typography.body1,
                    fontFamily = Montserrat,
                    color = MaterialTheme.colors.onSurface.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                content = buttons
            )
        }
    }
}
