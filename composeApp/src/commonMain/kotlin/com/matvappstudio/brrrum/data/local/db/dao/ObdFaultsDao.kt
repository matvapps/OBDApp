package com.matvappstudio.brrrum.data.local.db.dao

import androidx.room.Dao
import androidx.room.Query
import com.matvappstudio.brrrum.obd.models.Fault
import kotlinx.coroutines.flow.Flow

@Dao
interface ObdFaultsDao {

    @Query("SELECT * FROM trouble_codes")
    fun getAllFaults(): Flow<List<Fault>>

    @Query("SELECT * FROM trouble_codes WHERE UPPER(code) = UPPER(:code) LIMIT 1")
    suspend fun getFault(code: String): Fault?

}
