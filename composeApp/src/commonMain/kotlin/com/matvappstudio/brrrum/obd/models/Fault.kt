package com.matvappstudio.brrrum.obd.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey

@Entity("trouble_codes")
data class Fault(
    val id: Int,
    @PrimaryKey val code: String,
    val title: String,
    @ColumnInfo("title_ru") val titleRu: String,
    val description: String?,
    @ColumnInfo("description_ru") val descriptionRu: String,
    @Ignore var status: FaultStatus = FaultStatus.CONFIRMED,
    @Ignore var hasFreezeFrame: Boolean = false
) {
    constructor(id: Int, code: String, title: String, titleRu: String, description: String?, descriptionRu: String) : 
        this(id, code, title, titleRu, description, descriptionRu, FaultStatus.CONFIRMED, false)
}
