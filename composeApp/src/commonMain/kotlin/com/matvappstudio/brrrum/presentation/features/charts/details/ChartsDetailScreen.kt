package com.matvappstudio.brrrum.presentation.features.charts.details

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ic_cancel
import brrrum.composeapp.generated.resources.title_charts
import com.matvappstudio.brrrum.presentation.base.BaseScreen
import com.matvappstudio.brrrum.presentation.components.ActionIconButton
import com.matvappstudio.brrrum.presentation.theme.AppGrayDark
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppYellow
import com.matvappstudio.brrrum.utils.DateTimeUtils
import com.matvappstudio.brrrum.utils.ScreenOrientation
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
import kotlin.math.abs

@Composable
fun ChartsDetailScreen(
    viewModel: ChartsDetailViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    val chartColors = remember {
        listOf(
            AppTeal,
            AppOrange,
            AppYellow,
            AppRed,
            Color.Cyan,
            Color.Magenta
        )
    }

    // Zoom and Pan state
    var zoomFactor by remember { mutableStateOf(1f) }
    var panOffset by remember { mutableStateOf(0f) }
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    var selectedPid by remember { mutableStateOf<String?>(null) }

    val currentZoomFactor = rememberUpdatedState(zoomFactor)
    val currentPanOffset = rememberUpdatedState(panOffset)

    BaseScreen(
        title = uiState.chart?.title ?: stringResource(Res.string.title_charts),
        onBackClick = onBack,
        orientation = ScreenOrientation.LANDSCAPE,
        actions = {
            if (zoomFactor < 1f || panOffset != 0f) {
                ActionIconButton(
                    painter = painterResource(Res.drawable.ic_cancel)
                ) {
                    zoomFactor = 1f
                    panOffset = 0f
                }
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            val chart = uiState.chart
            val historyData = uiState.historyData

            if (chart != null && historyData.isNotEmpty()) {
                val allPointsList = remember(historyData) { historyData.values.flatten() }
                val minTime = remember(allPointsList) { allPointsList.minOfOrNull { it.timestamp } ?: 0L }
                val maxTime = remember(allPointsList) { allPointsList.maxOfOrNull { it.timestamp } ?: 0L }
                val totalXRange = remember(minTime, maxTime) { (maxTime - minTime).toFloat().coerceAtLeast(1f) }
                
                val combinedAxis = remember(historyData) {
                    historyData.values.flatten()
                        .map { it.timestamp }
                        .distinct()
                        .sorted()
                }

                // Calculate visible bounds for the UI
                val visibleWidth = totalXRange * zoomFactor
                val startX = (totalXRange - visibleWidth) * panOffset
                val endX = startX + visibleWidth

                // Calculate global Y range for all series to help find the closest line on touch
                val currentYRange = chart.pids.mapNotNull { pid ->
                    val seriesPoints = historyData[pid] ?: return@mapNotNull null
                    val visiblePoints = seriesPoints.filter { pt -> 
                        val x = (pt.timestamp - minTime).toFloat()
                        x in startX..endX
                    }
                    if (visiblePoints.isEmpty()) null else {
                        visiblePoints.minOf { it.value } to visiblePoints.maxOf { it.value }
                    }
                }
                val globalMinY = currentYRange.minOfOrNull { it.first } ?: 0f
                val globalMaxY = currentYRange.maxOfOrNull { it.second } ?: 100f
                val totalYRange = (globalMaxY - globalMinY).coerceAtLeast(1f)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .pointerInput(totalXRange, globalMinY, globalMaxY) {
                            awaitEachGesture {
                                awaitFirstDown()
                                do {
                                    val event = awaitPointerEvent()
                                    val pointers = event.changes.size
                                    val zFactor = currentZoomFactor.value
                                    val pOffset = currentPanOffset.value

                                    val currentVisibleWidth = totalXRange * zFactor
                                    val currentStartX = (totalXRange - currentVisibleWidth) * pOffset

                                    if (pointers >= 2) {
                                        // 1. Zoom towards centroid
                                        val zoom = event.calculateZoom()
                                        val newZoomFactor = (zFactor / zoom).coerceIn(0.01f, 1f)

                                        if (newZoomFactor != zFactor) {
                                            val centroidX = event.calculateCentroid().x
                                            val relativeCentroid = centroidX / size.width

                                            // Keep this data point fixed
                                            val dataPointUnderCentroid = currentStartX + (relativeCentroid * currentVisibleWidth)
                                            val newVisibleWidth = totalXRange * newZoomFactor

                                            val newStartX = (dataPointUnderCentroid - (relativeCentroid * newVisibleWidth))
                                                .coerceIn(0f, (totalXRange - newVisibleWidth).coerceAtLeast(0f))

                                            val newMaxOffset = (totalXRange - newVisibleWidth).coerceAtLeast(0.001f)
                                            panOffset = (newStartX / newMaxOffset).coerceIn(0f, 1f)
                                            zoomFactor = newZoomFactor
                                        }

                                        // 2. Pan (2 fingers)
                                        val pan = event.calculatePan()
                                        if (pan != Offset.Zero && zoomFactor < 1f) {
                                            val panAmount = (pan.x / size.width) * zoomFactor
                                            panOffset = (panOffset - panAmount / (1f - zoomFactor)).coerceIn(0f, 1f)
                                        }
                                        event.changes.forEach { it.consume() }
                                    } else if (pointers == 1) {
                                        val change = event.changes.first()
                                        val touchX = change.position.x
                                        
                                        // Account for chart padding (Y-axis labels usually take ~48-56dp)
                                        val leftPaddingPx = 52.dp.toPx() 
                                        val rightPaddingPx = 8.dp.toPx()
                                        
                                        val chartWidth = (size.width - leftPaddingPx - rightPaddingPx).coerceAtLeast(1f)
                                        
                                        val relativeTouchX = ((touchX - leftPaddingPx) / chartWidth).coerceIn(0f, 1f)
                                        // val relativeTouchY = 1f - ((touchY - topPaddingPx) / chartHeight).coerceIn(0f, 1f)

                                        // Update selection X based on time
                                        val touchTimeOffset = currentStartX + (relativeTouchX * currentVisibleWidth)
                                        val touchTimestamp = minTime + touchTimeOffset.toLong()
                                        
                                        // Find closest index in combined axis
                                        val bestIndex = combinedAxis.binarySearch(touchTimestamp).let { 
                                            if (it < 0) {
                                                val insertPoint = -it - 1
                                                if (insertPoint >= combinedAxis.size) combinedAxis.size - 1
                                                else if (insertPoint == 0) 0
                                                else {
                                                    // Pick closer one
                                                    val prev = combinedAxis[insertPoint - 1]
                                                    val next = combinedAxis[insertPoint]
                                                    if (touchTimestamp - prev < next - touchTimestamp) insertPoint - 1 else insertPoint
                                                }
                                            } else it
                                        }
                                        selectedIndex = bestIndex
                                        selectedPid = null // Show all values

                                        // Pan with 1 finger
                                        if (zFactor < 1f && change.pressed) {
                                            val dragAmount = change.position.x - change.previousPosition.x
                                            if (abs(dragAmount) > 0.5f) {
                                                val panDelta = (dragAmount / size.width) * zFactor
                                                panOffset = (panOffset - panDelta / (1f - zFactor)).coerceIn(0f, 1f)
                                            }
                                        }
                                    }
                                } while (event.changes.any { it.pressed })
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val seriesList = chart.pids.mapIndexed { index, pid ->
                        val points = historyData[pid] ?: emptyList()
                        LineSeries(
                            id = pid,
                            label = pid,
                            points = points.map { pt ->
                                LineDataPoint(
                                    x = (pt.timestamp - minTime).toFloat(),
                                    y = pt.value,
                                    label = DateTimeUtils.formatTime(pt.timestamp, true)
                                )
                            },
                            fillAlpha = 0.15f,
                            color = chartColors.getOrElse(index) { AppOrange },
                        )
                    }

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
                            showVerticalGrid = true,
                            gridColor = Color.Gray.copy(alpha = 0.1f),
                            gridStrokeWidth = 0.5.dp,
                            xMin = startX,
                            xMax = endX,
                            maxXLabels = 14,
                            xLabelFormatter = { x ->
                                DateTimeUtils.formatTime(minTime + x.toLong(), true)
                            }
                        ),
                        crosshairConfig = LineCrosshairConfig(
                            enabled = true,
                            showTooltip = false,
                            lineColor = Color.White.copy(alpha = 0.7f),
                            lineWidth = 1.5.dp,
                            dotBorderColor = AppGrayDark,
                            dotRadius = 4.dp
                        ),
                        selectedPointIndex = selectedIndex,
                        onPointSelected = { index ->
                            selectedIndex = index
                        },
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
                }
                
                // Navigator Strip
                Spacer(modifier = Modifier.height(8.dp))
                ChartNavigator(
                    zoomFactor = zoomFactor,
                    panOffset = panOffset,
                    onOffsetChange = { panOffset = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp)
                )
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No data to display", color = Color.Gray)
                }
            }
            
            // Legend & Selection Values
            val pids = uiState.chart?.pids ?: emptyList()
            if (pids.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val combinedAxis = remember(historyData) {
                        historyData.values.flatten()
                            .map { it.timestamp }
                            .distinct()
                            .sorted()
                    }
                    val selectedTimestamp = selectedIndex?.let { combinedAxis.getOrNull(it) }

                    pids.forEachIndexed { index, pid ->
                        val points = historyData[pid] ?: emptyList()
                        
                        // Find point closest to selectedTimestamp
                        val selectedPoint = selectedTimestamp?.let { ts ->
                            points.find { it.timestamp == ts } ?: points.minByOrNull { abs(it.timestamp - ts) }
                        }
                        
                        val fullPid = if (pid.length == 2) "01$pid" else pid
                        val pidObj = uiState.allPids.find { it.pidCode == fullPid }
                        val label = pidObj?.shortName ?: pidObj?.name ?: pid

                        LegendItem(
                            label = label,
                            value = selectedPoint?.let { it.formattedValue ?: it.value.toString() },
                            color = chartColors.getOrElse(index) { AppOrange }
                        )
                        if (index < pids.size - 1) {
                            Spacer(modifier = Modifier.width(24.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChartNavigator(
    zoomFactor: Float,
    panOffset: Float,
    onOffsetChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentZoomFactor = rememberUpdatedState(zoomFactor)
    val currentPanOffset = rememberUpdatedState(panOffset)
    var containerWidth by remember { mutableStateOf(0f) }

    Box(
        modifier = modifier
            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
            .onSizeChanged { containerWidth = it.width.toFloat() }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val totalWidth = containerWidth
                    if (totalWidth <= 0) return@detectDragGestures
                    
                    val zoom = currentZoomFactor.value
                    val pan = currentPanOffset.value
                    
                    val panRange = (1f - zoom).coerceAtLeast(0.001f)
                    val deltaOffset = (dragAmount.x / totalWidth) / panRange
                    
                    onOffsetChange((pan + deltaOffset).coerceIn(0f, 1f))
                }
            }
    ) {
        val widthFraction = zoomFactor
        val maxTranslation = containerWidth * (1f - zoomFactor)
        val currentTranslation = maxTranslation * panOffset
        
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(widthFraction)
                .graphicsLayer { 
                    translationX = currentTranslation 
                }
                .background(AppTeal.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                .border(1.dp, AppTeal.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
        )
    }
}

@Composable
fun LegendItem(label: String, value: String?, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            if (value != null) {
                Text(
                    text = value,
                    color = color,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
