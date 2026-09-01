package com.matvappstudio.brrrum.data.db.obd.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.matvappstudio.brrrum.obd.models.Fault
import io.reactivex.Flowable
import io.reactivex.Single

@Dao
interface FaultsDao {

    @Insert
    fun insertAll(vararg faults: Fault)

    @Delete
    fun delete(fault: Fault)

    @Query("SELECT * FROM trouble_codes")
    fun getAllFaults(): Flowable<List<Fault>>

    @Query("SELECT * FROM trouble_codes WHERE UPPER(code) = UPPER(:code) LIMIT 1")
    fun getFault(code: String): Single<Fault>

}