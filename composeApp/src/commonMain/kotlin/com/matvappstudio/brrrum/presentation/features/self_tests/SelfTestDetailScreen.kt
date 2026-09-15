package com.matvappstudio.brrrum.presentation.features.self_tests

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.label_component_id
import brrrum.composeapp.generated.resources.label_maximum
import brrrum.composeapp.generated.resources.label_measured_value
import brrrum.composeapp.generated.resources.label_minimum
import brrrum.composeapp.generated.resources.label_raw_record
import brrrum.composeapp.generated.resources.label_status
import brrrum.composeapp.generated.resources.label_test_id
import brrrum.composeapp.generated.resources.self_tests_ai_analyze
import brrrum.composeapp.generated.resources.self_tests_detail_title
import com.matvappstudio.brrrum.obd.SelfTestResult
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.theme.getAppTypography
import org.jetbrains.compose.resources.stringResource

@Composable
fun SelfTestDetailScreen(
    result: SelfTestResult,
    onBack: () -> Unit
) {
    BaseScreen(
        title = stringResource(Res.string.self_tests_detail_title),
        onBackClick = onBack
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(Res.string.label_test_id, result.testIdHex), style = getAppTypography().h2)
            Text(stringResource(Res.string.label_component_id, result.componentIdHex))
            Text(stringResource(Res.string.label_status, result.status.toString()))
            Text(stringResource(Res.string.label_measured_value, result.measuredValue.toString()))
            Text(stringResource(Res.string.label_minimum, result.minimumValue.toString()))
            Text(stringResource(Res.string.label_maximum, result.maximumValue.toString()))
            Text(stringResource(Res.string.label_raw_record, result.rawRecord), modifier = Modifier.fillMaxWidth())
            AppOrangeButton(
                text = stringResource(Res.string.self_tests_ai_analyze),
                enabled = false,
                onClick = {}
            )
        }
    }
}
