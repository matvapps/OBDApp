package com.matvappstudio.brrrum.data.db.app.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.matvappstudio.brrrum.data.db.app.entities.CarEntity
import io.reactivex.Completable
import io.reactivex.Observable

@Dao
interface CarDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(car: CarEntity): Completable

    @Update
    fun update(car: CarEntity): Completable

    @Delete
    fun delete(car: CarEntity): Completable

    @Query("SELECT * FROM cars_table")
    fun getAllCars(): Observable<List<CarEntity>>

    @Query("SELECT * FROM cars_table WHERE id = :id")
    fun getCarById(id: Long): Observable<CarEntity>

    @Query("SELECT * FROM cars_table WHERE vin = :vin LIMIT 1")
    fun getCarByVin(vin: String): Observable<CarEntity>
}