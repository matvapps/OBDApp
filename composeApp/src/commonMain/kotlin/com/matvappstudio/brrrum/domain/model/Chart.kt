package com.matvappstudio.brrrum.domain.model

data class ObdChart(
    val id: Long = 0,
    val title: String,
    val pids: List<String>
)

data class ChartPoint(
    val pid: String,
    val value: Float,
    val timestamp: Long,
    val formattedValue: String? = null
)

fun ObdChartEntity.toObdChart() = ObdChart(
    id = id,
    title = title,
    pids = pids
)

fun ObdDataPointEntity.toChartPoint() = ChartPoint(
    pid = pid,
    value = value,
    timestamp = timestamp,
    formattedValue = formattedValue
)

fun TemporaryDataPointEntity.toChartPoint() = ChartPoint(
    pid = pid,
    value = value,
    timestamp = timestamp,
    formattedValue = formattedValue
)
