package com.matvappstudio.brrrum.presentation.features.charts

import androidx.compose.ui.graphics.Color
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppPurple
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppYellow

enum class ChartCardStatus {
    NoConnection,
    Waiting,
    Stopped,
    Ready
}

data class ChartPointUi(
    val x: Float,
    val y: Float
)

data class ChartSeriesUi(
    val id: String,
    val label: String,
    val color: Color,
    val points: List<ChartPointUi>
)

data class ChartCardUi(
    val id: Long,
    val title: String,
    val isActive: Boolean,
    val showStartButton: Boolean,
    val canOpenDetails: Boolean,
    val status: ChartCardStatus,
    val series: List<ChartSeriesUi>
)

data class PidOptionUi(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val isSupported: Boolean = false
)

data class ChartsLiveUiState(
    val charts: List<ChartCardUi> = emptyList(),
    val pidOptions: List<PidOptionUi> = emptyList(),
    val isConnected: Boolean = false
)

data class ChartDetailSeriesUi(
    val id: String,
    val label: String,
    val color: Color,
    val points: List<ChartDetailPointUi>
)

data class ChartDetailPointUi(
    val x: Float,
    val y: Float,
    val timestamp: Long,
    val formattedValue: String?
)

data class ChartsDetailUiState(
    val title: String = "",
    val series: List<ChartDetailSeriesUi> = emptyList(),
    val timestamps: List<Long> = emptyList(),
    val minTimestamp: Long = 0L,
    val maxTimestamp: Long = 0L,
    val hasData: Boolean = false
)

internal val ChartSeriesColors = listOf(
    AppTeal,
    AppOrange,
    AppYellow,
    AppRed,
    AppPurple
)
