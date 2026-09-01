package com.matvappstudio.brrrum.data.db.obd

import androidx.room.Database
import androidx.room.RoomDatabase
import com.matvappstudio.brrrum.data.db.obd.dao.FaultsDao
import com.matvappstudio.brrrum.obd.models.Fault

@Database(
    entities = [
        Fault::class
    ], version = 1
)
abstract class ObdDatabase : RoomDatabase() {
    abstract fun troubleCodesDao(): FaultsDao
}
