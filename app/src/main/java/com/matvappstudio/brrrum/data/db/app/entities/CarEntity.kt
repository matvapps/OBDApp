package com.matvappstudio.brrrum.data.db.app.entities

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Entity(tableName = "cars_table")
@Parcelize
data class CarEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val make: String = "",
    val model: String = "",
    val year: Int = 0,
    val fuelType: String = "",
    val engineCapacity: String = "",
    val vin: String,
    val note: String? = null,
    val csvFiles: List<String>? = null,
    val imagePath: String? = null,
    val initString: String? = null,
    val isProfessionalMode: Boolean = false,
    val carColor: Int = -1
): Parcelable {
    val engineInfo: String
        get() = if (fuelType.isNotEmpty()) "$fuelType $engineCapacity" else engineCapacity
    fun isBaseCar() = id == -1L
}