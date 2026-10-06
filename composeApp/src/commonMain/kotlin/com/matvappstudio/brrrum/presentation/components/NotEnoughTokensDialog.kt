package com.matvappstudio.brrrum.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.btn_cancel
import brrrum.composeapp.generated.resources.btn_earn
import brrrum.composeapp.generated.resources.dialog_subtitle_not_enough_tokens
import brrrum.composeapp.generated.resources.dialog_title_not_enough_tokens
import com.matvappstudio.brrrum.presentation.navigation.LocalNavController
import com.matvappstudio.brrrum.presentation.navigation.Screen
import org.jetbrains.compose.resources.stringResource

@Composable
fun NotEnoughTokensDialog(
    show: Boolean,
    onDismiss: () -> Unit
) {
    if (!show) return
    val navController = LocalNavController.current

    AppAlertDialog(
        onDismissRequest = onDismiss,
        title = stringResource(Res.string.dialog_title_not_enough_tokens),
        subtitle = stringResource(Res.string.dialog_subtitle_not_enough_tokens)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            AppTealButton(
                text = stringResource(Res.string.btn_earn),
                onClick = {
                    onDismiss()
                    navController.navigate(Screen.Profile.route)
                },
                modifier = Modifier.weight(1f).height(44.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))

            AppOrangeButton(
                text = stringResource(Res.string.btn_cancel),
                onClick = onDismiss,
                modifier = Modifier.weight(1f).height(44.dp)
            )
        }
    }
}
