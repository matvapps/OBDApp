package com.matvappstudio.brrrum.presentation.y_compose_ui.features.connect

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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.BaseComposeDialog
import com.matvappstudio.brrrum.presentation.y_compose_ui.base.LocalDialogController
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.BlurryScene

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

        Row (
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
                    painter = painterResource(R.drawable.ic_bt_connection_big),
                    modifier = Modifier
                        .fillMaxSize(),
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
                modifier = Modifier
                    .size(100.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_wifi_connection),
                    modifier = Modifier
                        .fillMaxSize(),
                    tint = Color.Unspecified,
                    contentDescription = null
                )
            }
        }
    }
}

@Preview
@Composable
fun ChooseConnectionTypeDialogPreview() {
    BlurryScene {
        ChooseConnectionTypeDialog()
    }
}
