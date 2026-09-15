package com.matvappstudio.brrrum.data.repository

import com.matvappstudio.brrrum.data.local.db.dao.ObdChartDao
import com.matvappstudio.brrrum.domain.model.ObdChart
import com.matvappstudio.brrrum.domain.model.ObdChartEntity
import com.matvappstudio.brrrum.domain.model.toObdChart
import com.matvappstudio.brrrum.domain.repository.ChartsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class KmpChartsRepository(
    private val chartDao: ObdChartDao
) : ChartsRepository {
    override fun observeCharts(): Flow<List<ObdChart>> =
        chartDao.getAllCharts().map { charts -> charts.map { it.toObdChart() } }

    override suspend fun getChart(id: Long): ObdChart? =
        chartDao.getChartById(id)?.toObdChart()

    override suspend fun addChart(title: String, pids: List<String>): Long =
        chartDao.insertChart(ObdChartEntity(title = title, pids = pids))

    override suspend fun deleteChart(id: Long) {
        chartDao.deleteChartById(id)
    }
}
