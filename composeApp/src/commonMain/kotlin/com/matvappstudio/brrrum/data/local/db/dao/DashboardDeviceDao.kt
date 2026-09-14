package com.matvappstudio.brrrum.data.db.app.kmp.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.matvappstudio.brrrum.domain.model.DashboardDevice
import kotlinx.coroutines.flow.Flow

@Dao
interface DashboardDeviceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(device: DashboardDevice)

    @Update
    suspend fun update(device: DashboardDevice)

    @Delete
    suspend fun delete(device: DashboardDevice)

    @Query("DELETE FROM dashboard_device_table")
    suspend fun deleteAllDashboardDevices()

    @Query("SELECT * FROM dashboard_device_table")
    fun getAllDashboardDevices(): Flow<List<DashboardDevice>>
}
