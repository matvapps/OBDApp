package com.matvappstudio.brrrum.presentation.features.presale.dynamic_cold

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.label_waiting_for_data
import brrrum.composeapp.generated.resources.presale_analyzing_ellipsis
import brrrum.composeapp.generated.resources.presale_btn_next
import brrrum.composeapp.generated.resources.presale_btn_start_analysis
import brrrum.composeapp.generated.resources.presale_btn_start_generator_test
import brrrum.composeapp.generated.resources.presale_dynamic_analysis_title
import brrrum.composeapp.generated.resources.presale_pedal_press_instruction
import brrrum.composeapp.generated.resources.presale_pedal_press_left_format
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisStatus
import com.matvappstudio.brrrum.presentation.theme.AppBackground
import com.matvappstudio.brrrum.presentation.theme.AppBlue
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import io.grafima.charts.line.LineAxisConfig
import io.grafima.charts.line.LineChart
import io.grafima.charts.line.LineChartStyle
import io.grafima.charts.line.LineCurveType
import io.grafima.charts.line.LineDataPoint
import io.grafima.charts.line.LineDataSet
import io.grafima.charts.line.LineSeries
import io.grafima.charts.line.LineValueLabelConfig
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun DynamicColdScreen(
    viewModel: DynamicColdViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val items by viewModel.items.collectAsState()
    val isAnyRunning by viewModel.isAnyRunning.collectAsState()
    val isAllComplete by viewModel.isAllComplete.collectAsState()
    val liveData by viewModel.liveData.collectAsState()
    val chartHistory by viewModel.chartHistory.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, bottom = 120.dp, end = 16.dp, top = FullToolbarHeight + 32.dp,),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = stringResource(Res.string.presale_dynamic_analysis_title),
                    color = AppWhite,
                    fontSize = 20.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )
            }

            items(items) { item ->
                DynamicColdAnalysisCard(
                    item = item,
                    liveData = liveData,
                    chartHistory = chartHistory,
                    onToggleLoad = { viewModel.toggleLoadAction(it) },
                    onStartGenerator = { viewModel.startGeneratorAnalysis() }
                )
            }
        }

        // Bottom Action with Gradient
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(130.dp)
                .background(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, AppBackground.copy(alpha = 0.95f), AppBackground)
                    )
                )
                .padding(horizontal = 24.dp, vertical = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            val buttonText = when {
                isAllComplete -> stringResource(Res.string.presale_btn_next)
                isAnyRunning -> stringResource(Res.string.presale_analyzing_ellipsis)
                else -> stringResource(Res.string.presale_btn_start_analysis)
            }

            AppTealButton(
                text = buttonText,
                onClick = {
                    if (isAllComplete) onContinue() else viewModel.startSequence()
                },
                enabled = !isAnyRunning,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun DynamicColdAnalysisCard(
    item: ColdAnalysisItem,
    liveData: Map<String, Float>,
    chartHistory: Map<String, List<ChartPoint>>,
    onToggleLoad: (StringResource) -> Unit,
    onStartGenerator: () -> Unit
) {
    val progressColor = item.status.getProgressColor()
    val isRunning = item.status == AnalysisStatus.RUNNING

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppCardBg)
            .border(
                width = 1.dp,
                color = when {
                    isRunning -> AppTeal.copy(alpha = 0.5f)
                    item.status != AnalysisStatus.IDLE -> progressColor
                    else -> Color.Transparent
                },
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(item.type.titleRes),
            color = AppWhite,
            fontSize = 16.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(item.type.descriptionRes),
            color = AppGray,
            fontSize = 13.sp,
            fontFamily = Montserrat,
            lineHeight = 18.sp
        )

        item.resultMessage?.let { msg ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = msg,
                color = progressColor,
                fontSize = 12.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isRunning) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                color = AppTeal,
                trackColor = AppTeal.copy(alpha = 0.1f)
            )
        } else {
            val progress = if (item.status == AnalysisStatus.IDLE) 0f else 1f
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                color = progressColor,
                trackColor = AppGray.copy(alpha = 0.1f)
            )
        }

        val shouldShowChart = if (item.hideChartWhenCompleted) {
            item.isExpanded && item.status == AnalysisStatus.RUNNING
        } else {
            item.isExpanded || item.status == AnalysisStatus.COMPLETED_SUCCESS
        }

        if (shouldShowChart) {
            when (item.type) {
                ColdAnalysisType.THROTTLE_SYNC -> {
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Box(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                        val pids = listOf("0111", "0149", "015A")
                        val colors = listOf(AppTeal, AppOrange, AppBlue)
                        val labels = listOf("Throttle", "Pedal D", "Pedal E")
                        
                        val seriesList = pids.mapIndexed { index, pid ->
                            val points = chartHistory[pid] ?: emptyList()
                            LineSeries(
                                id = pid,
                                label = labels[index],
                                points = points.map { LineDataPoint(it.timestamp.toFloat(), it.value) },
                                color = colors[index],
                                fillAlpha = 0.1f
                            )
                        }

                        if (seriesList.any { it.points.isNotEmpty() }) {
                            LineChart(
                                dataSet = LineDataSet(series = seriesList),
                                modifier = Modifier.fillMaxSize(),
                                style = LineChartStyle(
                                    showDots = false,
                                    curveType = LineCurveType.MonotoneCubic,
                                    valueLabels = LineValueLabelConfig(enabled = false)
                                ),
                                axisConfig = LineAxisConfig(
                                    showGrid = true,
                                    gridColor = Color.White.copy(alpha = 0.05f),
                                    xMin = seriesList.flatMap { it.points }.minOfOrNull { it.x } ?: 0f,
                                    xMax = seriesList.flatMap { it.points }.maxOfOrNull { it.x } ?: 100f,
                                    xLabelFormatter = { x -> "${(x / 1000f).toInt()}s" },
                                    yLabelFormatter = { it.toInt().toString() }
                                )
                            )
                        } else {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(stringResource(Res.string.label_waiting_for_data), color = AppGray, fontSize = 12.sp)
                            }
                        }
                    }

                    if (item.status == AnalysisStatus.RUNNING && item.pedalPressesLeft > 0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(Res.string.presale_pedal_press_instruction),
                            color = AppWhite,
                            fontSize = 14.sp,
                            fontFamily = Montserrat,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = stringResource(Res.string.presale_pedal_press_left_format, item.pedalPressesLeft),
                            color = AppOrange,
                            fontSize = 15.sp,
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                        )
                    }
                }

                ColdAnalysisType.GENERATOR_LOAD -> {
                    if (item.status != AnalysisStatus.COMPLETED_SUCCESS) {
                        Spacer(modifier = Modifier.height(16.dp))
                        GENERATOR_LOAD_ACTIONS.forEach { actionRes ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleLoad(actionRes) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = item.selectedLoadActions.contains(actionRes),
                                    onCheckedChange = { onToggleLoad(actionRes) },
                                    colors = CheckboxDefaults.colors(checkedColor = AppTeal)
                                )
                                Text(text = stringResource(actionRes), color = AppWhite, fontFamily = Montserrat, fontSize = 14.sp)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        AppTealButton(
                            text = stringResource(Res.string.presale_btn_start_generator_test),
                            onClick = onStartGenerator,
                            enabled = item.selectedLoadActions.isNotEmpty() && !isRunning,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Spacer(modifier = Modifier.height(12.dp))
                        PidMiniValue("Voltage", liveData["0142"] ?: 0f, "V")
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
fun PidMiniValue(label: String, value: Float, unit: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = AppGray, fontFamily = Montserrat, fontSize = 11.sp)
        Text(text = "${value.toInt()} $unit", color = AppTeal, fontFamily = Montserrat, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}
