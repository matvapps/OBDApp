package com.matvappstudio.brrrum.data.repository

import com.matvappstudio.brrrum.data.db.app.dao.DashboardDeviceDao
import com.matvappstudio.brrrum.domain.model.DashboardDevice
import com.matvappstudio.brrrum.domain.repository.IDashboardDeviceRepo
import io.reactivex.Completable
import io.reactivex.Observable

class DashboardDeviceRepo(private val dashboardDeviceDao: DashboardDeviceDao): IDashboardDeviceRepo {

    override fun add(device: DashboardDevice): Completable = dashboardDeviceDao.insert(device)

    override fun update(device: DashboardDevice): Completable = dashboardDeviceDao.update(device)

    override fun delete(device: DashboardDevice): Completable = dashboardDeviceDao.delete(device)

    override fun deleteAllDashboardDevices() = dashboardDeviceDao.deleteAllDashboardDevices()

    override fun getAllDashboardDevices(): Observable<List<DashboardDevice>> = dashboardDeviceDao.getAllDashboardDevices()
}
