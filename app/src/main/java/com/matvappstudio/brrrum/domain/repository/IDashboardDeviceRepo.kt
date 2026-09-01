package com.matvappstudio.brrrum.domain.repository

import com.matvappstudio.brrrum.domain.model.DashboardDevice
import io.reactivex.Completable
import io.reactivex.Observable

interface IDashboardDeviceRepo {

    fun add(device: DashboardDevice): Completable
    fun update(device: DashboardDevice): Completable
    fun delete(device: DashboardDevice): Completable

    fun deleteAllDashboardDevices(): Completable
    fun getAllDashboardDevices(): Observable<List<DashboardDevice>>

}