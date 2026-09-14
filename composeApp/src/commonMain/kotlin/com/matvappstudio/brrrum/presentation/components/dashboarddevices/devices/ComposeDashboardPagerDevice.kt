package com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppTealDark

val DashboardDeviceBackground = Color(0xFF091210)
val DashboardDeviceShape = RoundedCornerShape(16.dp)

@Composable
fun DashboardDeviceContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier
        .fillMaxSize()
    ) {
        content()
    }
}

/**
 * Modifier that applies the standard dashboard device background and border.
 */
fun Modifier.dashboardDeviceBackground(
    innerBackground: Color = DashboardDeviceBackground,
    innerBrush: Brush? = null,
    borderBrush: Brush? = null
) = composed {
    val defaultBorderBrush = remember {
        Brush.linearGradient(
            colors = listOf(AppTeal, AppTealDark)
        )
    }
    this
        .fillMaxSize()
        .padding(3.dp)
        .clip(DashboardDeviceShape)
        .background(brush = borderBrush ?: defaultBorderBrush)
        .padding(2.dp) // Border thickness
        .clip(DashboardDeviceShape)
        .then(
            if (innerBrush != null) {
                Modifier.background(innerBrush)
            } else {
                Modifier.background(innerBackground)
            }
        )
}

