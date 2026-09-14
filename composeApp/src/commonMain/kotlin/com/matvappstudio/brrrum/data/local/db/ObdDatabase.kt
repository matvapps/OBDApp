package com.matvappstudio.brrrum.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.matvappstudio.brrrum.data.local.db.dao.ObdFaultsDao
import com.matvappstudio.brrrum.obd.models.Fault

@Database(
    entities = [
        Fault::class
    ], 
    version = 1
)
abstract class ObdDatabase : RoomDatabase() {
    abstract fun troubleCodesDao(): ObdFaultsDao
}

interface ObdDBFactory {
    fun create(): ObdDatabase
}
