package com.matvappstudio.obdapp.repo.dashboard_device

import com.matvappstudio.obdapp.data.db.app.dao.DashboardDeviceDao
import com.matvappstudio.obdapp.models.DashboardDevice
import io.reactivex.Completable
import io.reactivex.Observable

class DashboardDeviceRepo(private val dashboardDeviceDao: DashboardDeviceDao): IDashboardDeviceRepo {

    override fun add(device: DashboardDevice): Completable = dashboardDeviceDao.insert(device)

    override fun update(device: DashboardDevice): Completable = dashboardDeviceDao.update(device)

    override fun delete(device: DashboardDevice): Completable = dashboardDeviceDao.delete(device)

    override fun deleteAllDashboardDevices() = dashboardDeviceDao.deleteAllDashboardDevices()

    override fun getAllDashboardDevices(): Observable<List<DashboardDevice>> = dashboardDeviceDao.getAllDashboardDevices()
}