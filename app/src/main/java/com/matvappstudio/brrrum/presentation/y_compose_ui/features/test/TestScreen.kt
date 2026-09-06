package com.matvappstudio.brrrum.presentation.y_compose_ui.features.test

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.BaseComposeBottomSheet
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.BaseComposeDialog
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.BaseScreen
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.LocalDialogController
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.ActionIconButton
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppMainButton
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppStrokeButton
import com.matvappstudio.brrrum.presentation.y_compose_ui.navigation.LocalNavController
import com.matvappstudio.brrrum.presentation.y_compose_ui.navigation.Screen
import com.matvappstudio.brrrum.presentation.y_compose_ui.utils.rememberAppPainter

@Composable
fun TestScreen() {
    val navController = LocalNavController.current
    var showNormalDialog by remember { mutableStateOf(false) }
    var showBottomDialog by remember { mutableStateOf(false) }
    var showDimDialog by remember { mutableStateOf(false) }
    var showAppBottomSheet by remember { mutableStateOf(false) }
    var connected by remember { mutableStateOf(false) }

    BaseScreen(
        title = "Home",
        useTopPadding = false,
        actions = {
            ActionIconButton(
                rememberAppPainter(
                    if (connected) R.drawable.ic_adapter_connected
                    else R.drawable.ic_adapter_disconnected
                )
            ) {
                navController.navigate(Screen.Connect.route)
            }
        }
    ) {
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(top = 100.dp, bottom = 1000.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AppMainButton(
                text = "Show Blur Alert Dialog",
                onClick = { showNormalDialog = true }
            )

            AppOrangeButton(
                text = "Show Dim Alert Dialog",
                onClick = { showDimDialog = true }
            )

            AppStrokeButton(
                text = "Show Bottom Sheet Dialog",
                onClick = { showBottomDialog = true }
            )

            AppMainButton(
                text = "Show App Bottom Sheet (Draggable)",
                onClick = { showAppBottomSheet = true }
            )

            AppMainButton(
                text = "Settings)",
                onClick = { navController.navigate(Screen.Settings.route) }
            )
        }

        if (showNormalDialog) {
            AppAlertDialog(
                title = "Clear Fault Codes",
                subtitle = "Are you sure you want to clear all stored fault codes from the vehicle memory?",
                hasBlur = true,
                onDismissRequest = { showNormalDialog = false }
            ) {
                val controller = LocalDialogController.current
                AppStrokeButton(
                    text = "Cancel",
                    onClick = { controller.dismiss() },
                    modifier = Modifier.weight(1f)
                )
                AppOrangeButton(
                    text = "Clear",
                    onClick = { controller.dismiss() },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (showDimDialog) {
            AppAlertDialog(
                title = "Connection Lost",
                subtitle = "Please check your OBD-II adapter connection and try again.",
                hasBlur = false,
                hasDim = true,
                onDismissRequest = { showDimDialog = false }
            ) {
                val controller = LocalDialogController.current
                AppMainButton(
                    text = "Retry",
                    onClick = { controller.dismiss() },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (showBottomDialog) {
            BaseComposeDialog(
                onDismissRequest = { showBottomDialog = false },
                hasBlur = true,
                isBottomDialog = true
            ) {
                val controller = LocalDialogController.current
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Bottom Sheet Options",
                        style = MaterialTheme.typography.h6,
                        color = MaterialTheme.colors.onSurface
                    )
                    AppMainButton(
                        text = "Option 1",
                        onClick = { controller.dismiss() }
                    )
                    AppStrokeButton(
                        text = "Close",
                        onClick = { controller.dismiss() }
                    )
                }
            }
        }
        
        if (showAppBottomSheet) {
            BaseComposeBottomSheet(
                onDismissRequest = { showAppBottomSheet = false },
                peekHeight = 400.dp,
                hasBlur = true
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Advanced Bottom Sheet",
                        style = MaterialTheme.typography.h5,
                        color = MaterialTheme.colors.onSurface
                    )
                    
                    repeat(5) {
                        Text("List Item #$it", modifier = Modifier.padding(vertical = 8.dp))
                    }
                    
                    val controller = LocalDialogController.current
                    AppMainButton(
                        text = "Close Sheet",
                        onClick = { controller.dismiss() }
                    )
                    Spacer(modifier = Modifier.height(50.dp))
                }
            }
        }
    }
}
