package com.matvappstudio.brrrum.domain.repository

import com.matvappstudio.brrrum.domain.model.ObdChart
import kotlinx.coroutines.flow.Flow

interface ChartsRepository {
    fun observeCharts(): Flow<List<ObdChart>>
    suspend fun getChart(id: Long): ObdChart?
    suspend fun addChart(title: String, pids: List<String>): Long
    suspend fun deleteChart(id: Long)
}
