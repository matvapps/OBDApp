package com.matvappstudio.brrrum.domain.repository

import com.matvappstudio.brrrum.domain.model.CarEntity
import kotlinx.coroutines.flow.Flow

interface CarsRepository {
    suspend fun addCar(car: CarEntity)
    suspend fun updateCar(car: CarEntity)
    suspend fun deleteCar(car: CarEntity)
    fun getAllCars(): Flow<List<CarEntity>>
    fun getCarById(id: Long): Flow<CarEntity?>
    suspend fun getCarByVin(vin: String): CarEntity?
}
