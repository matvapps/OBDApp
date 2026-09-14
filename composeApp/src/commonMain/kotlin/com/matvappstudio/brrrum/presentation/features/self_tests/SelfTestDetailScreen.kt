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
            Text("Test ID: ${result.testIdHex}", style = getAppTypography().h2)
            Text("Component ID: ${result.componentIdHex}")
            Text("Status: ${result.status}")
            Text("Measured value: ${result.measuredValue}")
            Text("Minimum: ${result.minimumValue}")
            Text("Maximum: ${result.maximumValue}")
            Text("Raw record: ${result.rawRecord}", modifier = Modifier.fillMaxWidth())
            AppOrangeButton(
                text = stringResource(Res.string.self_tests_ai_analyze),
                enabled = false,
                onClick = {}
            )
        }
    }
}
