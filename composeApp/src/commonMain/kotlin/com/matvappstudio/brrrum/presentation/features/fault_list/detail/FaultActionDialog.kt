package com.matvappstudio.brrrum.presentation.features.fault_list.detail

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.btn_ai_analyze
import brrrum.composeapp.generated.resources.cancel
import brrrum.composeapp.generated.resources.dialog_subtitle_missing_dtc_description
import brrrum.composeapp.generated.resources.dialog_title_analyze_dtc
import com.matvappstudio.brrrum.obd.models.Fault
import com.matvappstudio.brrrum.presentation.base.LocalDialogController
import com.matvappstudio.brrrum.presentation.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppStrokeButton
import org.jetbrains.compose.resources.stringResource

fun Fault.hasStoredDescription(): Boolean {
    return !description.isNullOrBlank() || descriptions.values.any { it.isNotBlank() } || title.isNotBlank()
}

@Composable
fun FaultActionDialog(
    faultCode: String,
    onAnalyze: () -> Unit,
    onDismiss: () -> Unit
) {
    AppAlertDialog(
        title = stringResource(Res.string.dialog_title_analyze_dtc),
        subtitle = stringResource(Res.string.dialog_subtitle_missing_dtc_description),
        onDismissRequest = onDismiss
    ) {
        val controller = LocalDialogController.current
        AppOrangeButton(
            text = stringResource(Res.string.btn_ai_analyze),
            onClick = {
                controller.dismiss()
                onAnalyze()
            },
            modifier = Modifier.weight(1f)
        )
        AppStrokeButton(
            text = stringResource(Res.string.cancel),
            onClick = {
                controller.dismiss()
                onDismiss()
            },
            modifier = Modifier.weight(1f)
        )
    }
}
