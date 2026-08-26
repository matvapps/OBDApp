package com.matvappstudio.obdapp.data.db.obd

import androidx.room.Database
import androidx.room.RoomDatabase
import com.matvappstudio.obdapp.data.db.obd.dao.FaultsDao
import com.matvappstudio.obdapp.obd.models.Fault

@Database(
    entities = [
        Fault::class
    ], version = 1
)
abstract class ObdDatabase : RoomDatabase() {
    abstract fun troubleCodesDao(): FaultsDao
}
