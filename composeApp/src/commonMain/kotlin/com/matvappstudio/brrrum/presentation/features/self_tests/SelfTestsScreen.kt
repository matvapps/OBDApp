package com.matvappstudio.brrrum.presentation.features.self_tests

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.clickable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.label_component_prefix
import brrrum.composeapp.generated.resources.self_tests_run_all
import brrrum.composeapp.generated.resources.self_tests_title
import brrrum.composeapp.generated.resources.status_not_checked
import brrrum.composeapp.generated.resources.status_unavailable
import com.matvappstudio.brrrum.obd.SelfTestCatalog
import com.matvappstudio.brrrum.obd.SelfTestResult
import com.matvappstudio.brrrum.obd.SelfTestStatus
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.getAppTypography
import org.jetbrains.compose.resources.stringResource

@Composable
fun SelfTestsScreen(
    viewModel: SelfTestsViewModel,
    onBack: () -> Unit,
    onTestClick: (SelfTestResult) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val resultsByTest = state.results.groupBy { it.testIdHex }

    BaseScreen(
        title = stringResource(Res.string.self_tests_title),
        onBackClick = onBack,
        useTopPadding = false
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    top = FullToolbarHeight + 16.dp,
                    bottom = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SelfTestCatalog.definitions) { (id, name) ->
                    val result = resultsByTest[id]?.firstOrNull()
                    SelfTestRow(
                        id = id,
                        name = name,
                        result = result,
                        status = when {
                            !state.hasRun -> stringResource(Res.string.status_not_checked)
                            result == null -> stringResource(Res.string.status_unavailable)
                            else -> result.status.name
                        },
                        onClick = { result?.let(onTestClick) }
                    )
                }
            }

            if (state.error != null) {
                Text(state.error.orEmpty(), color = AppOrange, fontSize = 13.sp)
            }
            AppOrangeButton(
                text = stringResource(Res.string.self_tests_run_all),
                enabled = !state.isRunning,
                onClick = viewModel::runAll
            )
        }
    }
}

@Composable
private fun SelfTestRow(
    id: String,
    name: String,
    result: SelfTestResult?,
    status: String,
    onClick: () -> Unit
) {
    androidx.compose.material.Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        elevation = 2.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("$id - $name", style = getAppTypography().body1)
                Text(
                    text = if (result == null) status else "$status, ${stringResource(Res.string.label_component_prefix, result.componentIdHex)}",
                    color = if (result?.status == SelfTestStatus.OUT_OF_RANGE) AppOrange else AppGray,
                    fontSize = 12.sp
                )
            }
            if (result == null && status == stringResource(Res.string.status_not_checked)) {
                Text("—", color = AppGray)
            }
        }
    }
}
