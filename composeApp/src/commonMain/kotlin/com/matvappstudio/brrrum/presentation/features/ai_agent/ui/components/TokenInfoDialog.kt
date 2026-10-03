package com.matvappstudio.brrrum.presentation.features.ai_agent.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.btn_cancel
import brrrum.composeapp.generated.resources.btn_confirm
import brrrum.composeapp.generated.resources.dont_show_again
import brrrum.composeapp.generated.resources.tokens_purchase_info_subtitle
import brrrum.composeapp.generated.resources.tokens_purchase_info_title
import com.matvappstudio.brrrum.presentation.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.components.AppCheckbox
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import org.jetbrains.compose.resources.stringResource

@Composable
fun TokenInfoDialog(
    onConfirm: (dontShowAgain: Boolean) -> Unit,
    onCancel: () -> Unit
) {
    var dontShowAgain by remember { mutableStateOf(false) }

    AppAlertDialog(
        onDismissRequest = onCancel,
        title = stringResource(Res.string.tokens_purchase_info_title),
        subtitle = stringResource(Res.string.tokens_purchase_info_subtitle)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { dontShowAgain = !dontShowAgain }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppCheckbox(
                    checked = dontShowAgain,
                    onCheckedChange = { dontShowAgain = it }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(Res.string.dont_show_again),
                    style = MaterialTheme.typography.body2,
                    color = AppWhite,
                    fontFamily = Montserrat
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppOrangeButton(
                    text = stringResource(Res.string.btn_cancel),
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                )

                AppTealButton(
                    text = stringResource(Res.string.btn_confirm),
                    onClick = { onConfirm(dontShowAgain) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                )
            }
        }
    }
}
