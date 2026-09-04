package com.matvappstudio.brrrum.presentation.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.presentation.ui.theme.BlurBg

@Composable
fun BrrrumToolbar(
    title: String,
    onNavigationClick: (() -> Unit)? = null,
    navigationIcon: Painter? = null,
    actionIcon: Painter? = null,
    onActionClick: (() -> Unit)? = null,
    actionIcon2: Painter? = null,
    onActionClick2: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .background(BlurBg)
            .padding(top = 28.dp)
    ) {
        if (onNavigationClick != null && navigationIcon != null) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .align(Alignment.CenterStart)
                    .clickable { onNavigationClick() }
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = navigationIcon,
                    contentDescription = "Navigation",
                    tint = Color.White
                )
            }
        }

        Text(
            text = title,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 56.dp),
            style = MaterialTheme.typography.body1.copy(fontSize = 16.sp),
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onActionClick2 != null && actionIcon2 != null) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clickable { onActionClick2() }
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = actionIcon2,
                        contentDescription = "Action 2",
                        tint = Color.White
                    )
                }
            }
            if (onActionClick != null && actionIcon != null) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clickable { onActionClick() }
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = actionIcon,
                        contentDescription = "Action",
                        tint = Color.Unspecified // To keep original color of ic_adapter_connected/disconnected
                    )
                }
            }
        }
    }
}
