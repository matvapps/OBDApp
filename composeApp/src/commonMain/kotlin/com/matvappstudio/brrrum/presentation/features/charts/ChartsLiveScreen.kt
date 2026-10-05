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
import brrrum.composeapp.generated.resources.label_data_collection_stopped
import brrrum.composeapp.generated.resources.label_waiting_for_data
import brrrum.composeapp.generated.resources.no_charts_found
import brrrum.composeapp.generated.resources.no_connection_found
import brrrum.composeapp.generated.resources.title_charts
import brrrum.composeapp.generated.resources.title_choose_sensor
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.components.SelectionBottomSheet
import com.matvappstudio.brrrum.presentation.components.SelectionItem
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppOrangeBrush
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.getAppTypography
import com.matvappstudio.brrrum.utils.PidUtility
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
import com.matvappstudio.brrrum.presentation.navigation.LocalNavController
import com.matvappstudio.brrrum.presentation.navigation.Screen
import com.matvappstudio.brrrum.presentation.base.LocalDialogController
import com.matvappstudio.brrrum.presentation.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import brrrum.composeapp.generated.resources.chart_limit_title
import brrrum.composeapp.generated.resources.chart_limit_subtitle
import brrrum.composeapp.generated.resources.btn_subscribe
import brrrum.composeapp.generated.resources.cancel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ChartsLiveScreen(
    viewModel: ChartsLiveViewModel,
    onBack: () -> Unit,
    onDetails: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val showLimitDialog by viewModel.showLimitDialog.collectAsState()
    val navController = LocalNavController.current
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
                    val listPadding = PaddingValues(
                        top = FullToolbarHeight + 16.dp,
                        bottom = 120.dp
                    )
                    if (isLandscape) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = listPadding,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(uiState.charts, key = { it.id }) { chart ->
                                ChartItem(
                                    chart = chart,
                                    onStart = { viewModel.startCollection(chart.id) },
                                    onDetails = { onDetails(chart.id) },
                                    onDelete = { viewModel.deleteChart(chart.id) }
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = listPadding,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(uiState.charts, key = { it.id }) { chart ->
                                ChartItem(
                                    chart = chart,
                                    onStart = { viewModel.startCollection(chart.id) },
                                    onDetails = { onDetails(chart.id) },
                                    onDelete = { viewModel.deleteChart(chart.id) }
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
                    onClick = { showAddDialog = true },
                    backgroundColor = Color.Transparent,
                    contentColor = Color.White,
                    elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(56.dp)
                        .background(AppOrangeBrush, CircleShape)
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_plus),
                        contentDescription = null,
                        modifier = Modifier.size(36.dp),
                        tint = Color.White
                    )
                }
            }

            if (showAddDialog) {
                val pidItems = uiState.pidOptions.map { opt ->
                    SelectionItem(
                        id = opt.id,
                        title = opt.title,
                        subtitle = opt.subtitle,
                        icon = PidUtility.getDeviceIconBy(opt.id)?.let { painterResource(it) },
                        isSupported = opt.isSupported
                    )
                }
                SelectionBottomSheet(
                    title = stringResource(Res.string.title_choose_sensor),
                    items = pidItems,
                    showSearch = true,
                    selectionType = SelectionType.MULTISELECT,
                    maxSelection = 3,
                    onSelected = { selectedItems ->
                        if (selectedItems.isNotEmpty()) {
                            val title = selectedItems.joinToString(" & ") { it.subtitle.toString() }
                            viewModel.addChart(title, selectedItems.map { it.id })
                        }
                        showAddDialog = false
                    },
                    onDismissRequest = { showAddDialog = false }
                )
            }

            if (showLimitDialog) {
                AppAlertDialog(
                    title = stringResource(Res.string.chart_limit_title),
                    subtitle = stringResource(Res.string.chart_limit_subtitle),
                    onDismissRequest = { viewModel.dismissLimitDialog() }
                ) {
                    val controller = LocalDialogController.current
                    AppTealButton(
                        text = stringResource(Res.string.btn_subscribe),
                        onClick = {
                            viewModel.dismissLimitDialog()
                            controller.dismiss()
                            navController.navigate(Screen.Profile.route)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    AppOrangeButton(
                        text = stringResource(Res.string.cancel),
                        onClick = {
                            viewModel.dismissLimitDialog()
                            controller.dismiss()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun ChartItem(
    chart: ChartCardUi,
    onStart: () -> Unit,
    onDetails: () -> Unit,
    onDelete: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = chart.canOpenDetails, onClick = onDetails)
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
                        contentDescription = null,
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
                if (chart.status == ChartCardStatus.Ready) {
                    LineChart(
                        dataSet = LineDataSet(
                            series = chart.series.map { series ->
                                LineSeries(
                                    id = series.id,
                                    label = series.label,
                                    points = series.points.map { pt ->
                                        LineDataPoint(x = pt.x, y = pt.y)
                                    },
                                    fillAlpha = 0.4f,
                                    color = series.color
                                )
                            }
                        ),
                        modifier = Modifier.fillMaxSize(),
                        style = LineChartStyle(
                            showDots = false,
                            curveType = LineCurveType.MonotoneCubic,
                            valueLabels = LineValueLabelConfig(enabled = false)
                        ),
                        axisConfig = LineAxisConfig(
                            showGrid = false,
                            showXLabels = false
                        ),
                        crosshairConfig = LineCrosshairConfig(enabled = false),
                        animationConfig = LineAnimationConfig(
                            entrySpec = tween(
                                durationMillis = 400,
                                easing = FastOutSlowInEasing
                            ),
                            startDelayMs = 50,
                            staggerMs = 20,
                            seriesStaggerMs = 200
                        )
                    )
                } else {
                    Text(
                        text = stringResource(
                            when (chart.status) {
                                ChartCardStatus.NoConnection -> Res.string.no_connection_found
                                ChartCardStatus.Waiting -> Res.string.label_waiting_for_data
                                else -> Res.string.label_data_collection_stopped
                            }
                        ),
                        style = getAppTypography().body2,
                        color = when (chart.status) {
                            ChartCardStatus.NoConnection -> AppRed
                            ChartCardStatus.Waiting -> AppTeal
                            else -> AppGray
                        }
                    )
                }

                if (chart.showStartButton) {
                    IconButton(onStart, modifier = Modifier.size(56.dp)) {
                        Icon(
                            painter = painterResource(Res.drawable.fab_power),
                            contentDescription = null,
                            tint = Color.Unspecified
                        )
                    }
                }
            }
        }
    }
}
