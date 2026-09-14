package com.matvappstudio.brrrum.data.repository

import com.matvappstudio.brrrum.data.db.app.kmp.dao.DashboardDeviceDao
import com.matvappstudio.brrrum.domain.model.DashboardDevice
import com.matvappstudio.brrrum.domain.repository.DashboardDeviceRepository
import kotlinx.coroutines.flow.Flow

class KmpDashboardDeviceRepository(private val dao: DashboardDeviceDao) : DashboardDeviceRepository {
    override suspend fun add(device: DashboardDevice) = dao.insert(device)
    override suspend fun update(device: DashboardDevice) = dao.update(device)
    override suspend fun delete(device: DashboardDevice) = dao.delete(device)
    override suspend fun deleteAllDashboardDevices() = dao.deleteAllDashboardDevices()
    override fun getAllDashboardDevices(): Flow<List<DashboardDevice>> = dao.getAllDashboardDevices()
}
