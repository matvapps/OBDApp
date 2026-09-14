package com.matvappstudio.brrrum.data.db.app.kmp.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.matvappstudio.brrrum.domain.model.CarEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CarDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(car: CarEntity)

    @Update
    suspend fun update(car: CarEntity)

    @Delete
    suspend fun delete(car: CarEntity)

    @Query("SELECT * FROM cars_table")
    fun getAllCars(): Flow<List<CarEntity>>

    @Query("SELECT * FROM cars_table WHERE id = :id")
    fun getCarById(id: Long): Flow<CarEntity?>

    @Query("SELECT * FROM cars_table WHERE vin = :vin LIMIT 1")
    suspend fun getCarByVin(vin: String): CarEntity?
}
