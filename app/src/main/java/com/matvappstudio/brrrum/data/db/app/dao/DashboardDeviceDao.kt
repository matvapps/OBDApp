package com.matvappstudio.brrrum.data.db.app.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.matvappstudio.brrrum.domain.model.DashboardDevice
import io.reactivex.Completable
import io.reactivex.Observable

@Dao
interface DashboardDeviceDao {

    @Insert
    fun insert(device: DashboardDevice): Completable

    @Update
    fun update(device: DashboardDevice): Completable

    @Delete
    fun delete(device: DashboardDevice): Completable

    @Query("DELETE FROM dashboard_device_table")
    fun deleteAllDashboardDevices(): Completable

    @Query("SELECT * FROM dashboard_device_table")
    fun getAllDashboardDevices(): Observable<List<DashboardDevice>>

}