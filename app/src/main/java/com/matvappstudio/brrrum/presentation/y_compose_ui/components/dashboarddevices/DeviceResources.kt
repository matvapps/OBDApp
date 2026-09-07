package com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource

/**
 * Compose-friendly resource mappings for the new ComposeDeviceType and ComposeDeviceSize.
 */

@Composable
fun ComposeDeviceType.getComposeTitle(): String {
    return stringResource(id = this.getTextRes())
}

@Composable
fun ComposeDeviceType.getComposeIcon(): Painter {
    return painterResource(id = this.getImageResource())
}

@Composable
fun ComposeDeviceSize.getComposeTitle(): String {
    return stringResource(id = this.titleRes)
}
