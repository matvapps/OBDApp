package com.matvappstudio.brrrum.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "cars_table")
@Serializable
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
) {
    val engineInfo: String
        get() = if (fuelType.isNotEmpty()) "$fuelType $engineCapacity" else engineCapacity
    fun isBaseCar() = id == -1L

    companion object {
        val DEFAULT = CarEntity(
            id = -1,
            name = "",
            vin = "",
            fuelType = "",
            engineCapacity = ""
        )
    }
}
