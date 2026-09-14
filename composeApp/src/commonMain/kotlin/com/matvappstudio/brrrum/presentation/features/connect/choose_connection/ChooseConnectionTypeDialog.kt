package com.matvappstudio.brrrum.presentation.features.connect.choose_connection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.IconButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ic_bt_connection_big
import brrrum.composeapp.generated.resources.ic_wifi_connection
import com.matvappstudio.brrrum.presentation.base.BaseComposeDialog
import com.matvappstudio.brrrum.presentation.base.LocalDialogController
import org.jetbrains.compose.resources.painterResource

@Composable
fun ChooseConnectionTypeDialog(
    onBluetoothClick: () -> Unit = {},
    onWifiClick: () -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    BaseComposeDialog(
        onDismissRequest = onDismiss,
        hasBlur = true
    ) {
        val controller = LocalDialogController.current
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 32.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            IconButton(
                onClick = {
                    onBluetoothClick()
                    controller.dismiss()
                },
                modifier = Modifier
                    .size(100.dp)
                    .fillMaxWidth()
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_bt_connection_big),
                    modifier = Modifier.fillMaxSize(),
                    tint = Color.Unspecified,
                    contentDescription = null
                )
            }

            Spacer(modifier = Modifier.width(60.dp))

            IconButton(
                onClick = {
                    onWifiClick()
                    controller.dismiss()
                },
                modifier = Modifier.size(100.dp)
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_wifi_connection),
                    modifier = Modifier.fillMaxSize(),
                    tint = Color.Unspecified,
                    contentDescription = null
                )
            }
        }
    }
}

