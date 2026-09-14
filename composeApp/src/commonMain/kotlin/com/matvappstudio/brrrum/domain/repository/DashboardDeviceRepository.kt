package com.matvappstudio.brrrum.domain.repository

import com.matvappstudio.brrrum.domain.model.DashboardDevice
import kotlinx.coroutines.flow.Flow

interface DashboardDeviceRepository {
    suspend fun add(device: DashboardDevice)
    suspend fun update(device: DashboardDevice)
    suspend fun delete(device: DashboardDevice)
    suspend fun deleteAllDashboardDevices()
    fun getAllDashboardDevices(): Flow<List<DashboardDevice>>
}
