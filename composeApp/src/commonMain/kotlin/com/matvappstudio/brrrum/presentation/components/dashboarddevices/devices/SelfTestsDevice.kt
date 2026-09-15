package com.matvappstudio.brrrum.presentation.components.dashboarddevices.devices

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.obd.SelfTestCatalog
import com.matvappstudio.brrrum.obd.SelfTestResult
import com.matvappstudio.brrrum.obd.SelfTestStatus
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppGreen
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTheme
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.btn_run_self_tests
import brrrum.composeapp.generated.resources.label_running
import brrrum.composeapp.generated.resources.pid_name_self_tests_default
import brrrum.composeapp.generated.resources.status_fail
import brrrum.composeapp.generated.resources.status_not_supported
import brrrum.composeapp.generated.resources.status_pass
import brrrum.composeapp.generated.resources.status_wait
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun SelfTestsDevice(
    title: String,
    results: List<SelfTestResult>,
    isRunning: Boolean,
    hasRun: Boolean,
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    DashboardDeviceContainer(modifier = modifier.dashboardDeviceBackground()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp)
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title.ifEmpty { stringResource(Res.string.pid_name_self_tests_default) },
                    color = Color.White,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.Bold,
                    fontFamily = Montserrat
                )

                Button(
                    onClick = onStart,
                    enabled = !isRunning,
                    modifier = Modifier
                        .wrapContentWidth()
                        .height(30.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppOrange,
                        contentColor = Color.White,
                        disabledContainerColor = AppGray,
                    )
                ) {
                    Text(
                        text = if (isRunning) stringResource(Res.string.label_running) else stringResource(Res.string.btn_run_self_tests),
                        fontSize = 11.sp,
                        fontFamily = Montserrat,
                        textAlign = TextAlign.Center
                    )
                }

            }


            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                thickness = 1.dp,
                color = Color.White.copy(alpha = 0.2f)
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                val resultsByTest = results.groupBy { it.testIdHex }
                items(SelfTestCatalog.definitions) { (testId, testName) ->
                    val result = resultsByTest[testId]?.firstOrNull()
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = testName,
                                color = Color.White,
                                fontSize = 9.sp,
                                fontFamily = Montserrat
                            )
                            Text(
                                text = result?.let {
                                    "T${it.testIdHex}/C${it.componentIdHex}"
                                } ?: "T$testId",
                                color = AppGray,
                                fontSize = 8.sp,
                                fontFamily = Montserrat
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when {
                                    result == null && !hasRun -> stringResource(Res.string.status_wait)
                                    result == null -> stringResource(Res.string.status_not_supported)
                                    result.status == SelfTestStatus.PASSED -> stringResource(Res.string.status_pass)
                                    result.status == SelfTestStatus.FAILED ||
                                        result.status == SelfTestStatus.OUT_OF_RANGE -> stringResource(Res.string.status_fail)
                                    else -> stringResource(Res.string.status_not_supported)
                                },
                                color = when (result?.status) {
                                    SelfTestStatus.PASSED -> AppGreen
                                    SelfTestStatus.FAILED, SelfTestStatus.OUT_OF_RANGE -> AppRed
                                    SelfTestStatus.UNKNOWN -> AppOrange
                                    null -> if (hasRun) AppOrange else AppGray
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = Montserrat
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun SelfTestsDevicePreview() {
    AppTheme {
        SelfTestsDevice(
            title = stringResource(Res.string.pid_name_self_tests_default),
            results = emptyList(),
            isRunning = false,
            hasRun = false,
            onStart = {}
        )
    }
}
