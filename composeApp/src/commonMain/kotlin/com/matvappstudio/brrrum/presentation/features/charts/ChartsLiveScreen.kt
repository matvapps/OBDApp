package com.matvappstudio.brrrum.presentation.features.charts

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.fab_power
import brrrum.composeapp.generated.resources.ic_delete_red
import brrrum.composeapp.generated.resources.ic_plus
import brrrum.composeapp.generated.resources.no_charts_found
import brrrum.composeapp.generated.resources.no_connection_found
import brrrum.composeapp.generated.resources.title_charts
import brrrum.composeapp.generated.resources.title_choose_sensor
import com.matvappstudio.brrrum.domain.model.ObdChartEntity
import com.matvappstudio.brrrum.domain.model.ObdDataPointEntity
import com.matvappstudio.brrrum.obd.models.PidObj
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.components.SelectionBottomSheet
import com.matvappstudio.brrrum.presentation.components.SelectionItem
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppOrangeBrush
import com.matvappstudio.brrrum.presentation.theme.AppPurple
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppTealDark
import com.matvappstudio.brrrum.presentation.theme.AppYellow
import com.matvappstudio.brrrum.presentation.theme.getAppTypography
import com.matvappstudio.brrrum.utils.ScreenOrientation
import com.matvappstudio.brrrum.utils.SelectionType
import io.grafima.charts.line.LineAnimationConfig
import io.grafima.charts.line.LineAxisConfig
import io.grafima.charts.line.LineChart
import io.grafima.charts.line.LineChartStyle
import io.grafima.charts.line.LineCrosshairConfig
import io.grafima.charts.line.LineCurveType
import io.grafima.charts.line.LineDataPoint
import io.grafima.charts.line.LineDataSet
import io.grafima.charts.line.LineSeries
import io.grafima.charts.line.LineValueLabelConfig
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ChartsLiveScreen(
    viewModel: ChartsLiveViewModel,
    onBack: () -> Unit,
    onDetails: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    BaseScreen(
        title = stringResource(Res.string.title_charts),
        onBackClick = onBack,
        useTopPadding = false,
        orientation = ScreenOrientation.UNSPECIFIED
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isLandscape = maxWidth > maxHeight

            Column(modifier = Modifier.fillMaxSize()) {
                if (uiState.charts.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(Res.string.no_charts_found),
                            style = getAppTypography().subtitle1,
                            color = AppGray
                        )
                    }
                } else {
                    if (isLandscape) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                top = FullToolbarHeight + 16.dp,
                                bottom = 120.dp
                            ),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(uiState.charts, key = { it.id }) { chart ->
                                val dataMap = uiState.chartData[chart.id] ?: emptyMap()
                                ChartItem(
                                    chart = chart,
                                    dataMap = dataMap,
                                    isActive = uiState.activeChartIds.contains(chart.id),
                                    isConnected = uiState.isConnected,
                                    allPids = uiState.allPids,
                                    onStart = { viewModel.startCollection(chart) },
                                    onStop = { viewModel.stopCollection(chart) },
                                    onDetails = { onDetails(chart.id) },
                                    onDelete = { viewModel.deleteChart(chart) }
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                top = FullToolbarHeight + 16.dp,
                                bottom = 120.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(uiState.charts, key = { it.id }) { chart ->
                                val dataMap = uiState.chartData[chart.id] ?: emptyMap()
                                ChartItem(
                                    chart = chart,
                                    dataMap = dataMap,
                                    isActive = uiState.activeChartIds.contains(chart.id),
                                    isConnected = uiState.isConnected,
                                    allPids = uiState.allPids,
                                    onStart = { viewModel.startCollection(chart) },
                                    onStop = { viewModel.stopCollection(chart) },
                                    onDetails = { onDetails(chart.id) },
                                    onDelete = { viewModel.deleteChart(chart) }
                                )
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 24.dp, end = 24.dp)
            ) {
                FloatingActionButton(
                    onClick = {
                        showAddDialog = true
                    },
                    backgroundColor = Color.Transparent,
                    contentColor = Color.White,
                    elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(56.dp)
                        .background(AppOrangeBrush, CircleShape)
                ) {
                    androidx.compose.material.Icon(
                        painter = painterResource(Res.drawable.ic_plus),
                        contentDescription = null,
                        modifier = Modifier.size(36.dp),
                        tint = Color.White
                    )
                }
            }


            if (showAddDialog) {
                SelectionBottomSheet(
                    title = stringResource(Res.string.title_choose_sensor),
                    items = uiState.allPids.map {
                        SelectionItem(it.pidCode, it.shortName ?: it.name ?: it.pid)
                    },
                    showSearch = true,
                    selectionType = SelectionType.MULTISELECT,
                    maxSelection = 3,
                    onSelected = { selectedItems ->
                        if (selectedItems.isNotEmpty()) {
                            val title = selectedItems.joinToString(" & ") { it.title }
                            viewModel.addChart(title, selectedItems.map { it.id })
                        }
                        showAddDialog = false
                    },
                    onDismissRequest = { showAddDialog = false }
                )
            }
        }
    }
}

@Composable
fun ChartItem(
    chart: ObdChartEntity,
    dataMap: Map<String, List<ObdDataPointEntity>>,
    isActive: Boolean,
    isConnected: Boolean,
    allPids: List<PidObj>,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onDetails: () -> Unit,
    onDelete: () -> Unit
) {
    val chartColors = listOf(
        AppTeal,
        AppOrange,
        AppYellow,
        AppRed,
        AppPurple
    )
    val chartGradients = listOf(
        listOf(AppTeal, AppTealDark),
        listOf(AppOrange, AppRed),
        listOf(AppYellow, Color(0xFFFFD600))
    )
    
    val chartPids = chart.pids.map { pid ->
        val fullPid = if (pid.length == 2) "01$pid" else pid
        allPids.find { it.pidCode == fullPid }
    }
    val minVal = chartPids.mapNotNull { it?.minValue }.minOrNull() ?: 0.0
    val maxVal = chartPids.mapNotNull { it?.maxValue }.maxOrNull() ?: 100.0

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (isConnected && isActive && dataMap.isNotEmpty())
                    onDetails()
            }
            .padding(horizontal = 16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = chart.title,
                    style = getAppTypography().body1,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = onDelete) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_delete_red),
                        contentDescription = "Delete",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isActive && dataMap.isNotEmpty() && isConnected) {
                    val allPoints = dataMap.values.flatten()
                    val minTimestamp = allPoints.minOfOrNull { it.timestamp } ?: 0L
                    
                    val seriesList = chart.pids.mapIndexed { index, pid ->
                        val points = dataMap[pid] ?: emptyList()
                        LineSeries(
                            id = pid,
                            label = pid,
                            points = points.takeLast(25).map { pt ->
                                LineDataPoint(
                                    x = (pt.timestamp - minTimestamp).toFloat(),
                                    y = pt.value
                                )
                            },
                            fillAlpha = 0.4f,
                            color = chartColors.getOrElse(index) { AppOrange },
//                            strokeGradientColors = chartGradients.getOrElse(index) { listOf(Color.Cyan, Color.Blue) }
                        )
                    }

                    if (seriesList.any { it.points.isNotEmpty() }) {
                        LineChart(
                            dataSet = LineDataSet(series = seriesList),
                            modifier = Modifier.fillMaxSize(),
                            style = LineChartStyle(
                                showDots = false,
                                curveType = LineCurveType.MonotoneCubic,
                                valueLabels = LineValueLabelConfig(
                                    enabled = false
                                )
                            ),
                            axisConfig = LineAxisConfig(
                                showGrid = false,
                                showXLabels = false,
//                                xLabelFormatter = { x ->
//                                    DateTimeUtils.formatTime(minTimestamp + x.toLong(), true)
//                                }
                            ),
                            crosshairConfig = LineCrosshairConfig(enabled = false),
                            animationConfig = LineAnimationConfig(
                                entrySpec = tween(
                                    durationMillis = 400,
                                    easing = FastOutSlowInEasing
                                ),
//                                morphSpec = spring(
//                                    dampingRatio = Spring.DampingRatioMediumBouncy,
//                                    stiffness = Spring.StiffnessLow
//                                ),
                                startDelayMs = 50,
                                staggerMs = 20,
                                seriesStaggerMs = 200
                            )
                        )
                    } else {
                        Text("Waiting for data...", color = AppTeal)
                    }
                } else {
                    Text(
                        text = when {
                            !isConnected -> stringResource(Res.string.no_connection_found)
                            isActive -> "Waiting for data..."
                            else -> "Data collection stopped"
                        },
                        style = getAppTypography().body2,
                        color = if (!isConnected) AppRed else AppGray
                    )
                }

                if (!isActive && isConnected) {
                    IconButton(onStart, modifier = Modifier.size(56.dp)) {
                        Icon(
                            painter = painterResource(Res.drawable.fab_power),
                            contentDescription = null,
                            tint = Color.Unspecified
                        )
                    }
                }

            }



//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.spacedBy(8.dp)
//            ) {
//                if (isActive) {
//                    AppOrangeButton(
//                        text = stringResource(Res.string.btn_stop),
//                        onClick = onStop,
//                        modifier = Modifier.weight(1f)
//                    )
//                } else {
//                    AppTealButton(
//                        text = "Start",
//                        onClick = onStart,
//                        modifier = Modifier.weight(1f)
//                    )
//                }

//                AppStrokeButton(
//                    text = "Details",
//                    onClick = onDetails,
//                    modifier = Modifier.weight(1f)
//                )
//            }
        }
    }
}
