package com.matvappstudio.brrrum.presentation.components.dashboarddevices

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Compose-friendly resource mappings for the new ComposeDeviceType and ComposeDeviceSize.
 */

@Composable
fun ComposeDeviceType.getComposeTitle(): String {
    return stringResource(this.getTextRes())
}

@Composable
fun ComposeDeviceType.getComposeIcon(): Painter {
    return painterResource(this.getImageResource())
}

@Composable
fun ComposeDeviceSize.getComposeTitle(): String {
    return stringResource(this.titleRes)
}
