package com.matvappstudio.brrrum.data.db.app.kmp.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.matvappstudio.brrrum.obd.models.Fault
import kotlinx.coroutines.flow.Flow

@Dao
interface FaultsDao {
    @Insert
    suspend fun insertAll(vararg faults: Fault)

    @Delete
    suspend fun delete(fault: Fault)

    @Query("SELECT * FROM trouble_codes")
    fun getAllFaults(): Flow<List<Fault>>

    @Query("SELECT * FROM trouble_codes WHERE UPPER(code) = UPPER(:code) LIMIT 1")
    suspend fun getFault(code: String): Fault?
}
