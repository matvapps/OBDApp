package com.matvappstudio.obdapp.data.db.obd.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.matvappstudio.obdapp.obd.models.PidObj
import io.reactivex.Flowable
import io.reactivex.Single

/**
 * Created by Alexandr
 */
@Dao
interface PidDao {
    @Insert
    fun insertAll(vararg pids: PidObj)

//    @Delete
//    fun delete(pid: PidObj)

    @get:Query("SELECT * FROM pids")
    val defaultPids: Flowable<List<PidObj>>

    @Query("SELECT * FROM pids WHERE pid LIKE :pid")
    fun getPidItem(pid: String): Single<PidObj>
}