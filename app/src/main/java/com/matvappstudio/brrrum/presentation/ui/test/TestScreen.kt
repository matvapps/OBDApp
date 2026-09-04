package com.matvappstudio.brrrum.presentation.ui.test

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.presentation.ui.common.ActionIconButton
import com.matvappstudio.brrrum.presentation.ui.common.AppAlertDialog
import com.matvappstudio.brrrum.presentation.ui.common.AppMainButton
import com.matvappstudio.brrrum.presentation.ui.common.AppOrangeButton
import com.matvappstudio.brrrum.presentation.ui.common.AppStrokeButton
import com.matvappstudio.brrrum.presentation.ui.common.base.BaseComposeBottomSheet
import com.matvappstudio.brrrum.presentation.ui.common.base.BaseComposeDialog
import com.matvappstudio.brrrum.presentation.ui.common.base.BaseScreen
import com.matvappstudio.brrrum.presentation.ui.common.base.LocalDialogController

@Preview
@Composable
fun TestScreen() {
    var showNormalDialog by remember { mutableStateOf(false) }
    var showBottomDialog by remember { mutableStateOf(false) }
    var showDimDialog by remember { mutableStateOf(false) }
    var showAppBottomSheet by remember { mutableStateOf(false) }
    var connected by remember { mutableStateOf(false) }

    BaseScreen(
        title = "Home",
        onBackClick = {

        },
        actions = {
            ActionIconButton(
                painterResource(
                    if (connected) R.drawable.ic_adapter_connected
                    else R.drawable.ic_adapter_disconnected
                )
            ) {
                connected = !connected
            }
        }

    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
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
        }

        // 1. Normal Blur Dialog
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
                    onClick = {
                        controller.dismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 2. Dim Dialog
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

        // 3. Bottom Sheet Dialog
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
        // 4. App Bottom Sheet (Draggable)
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
                    
                    Text(
                        text = "This sheet can be dragged up to full screen, down to peek height (400dp), or dismissed by dragging further down.",
                        color = MaterialTheme.colors.onSurface.copy(alpha = 0.7f)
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
