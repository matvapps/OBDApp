package com.matvappstudio.brrrum.data.repository

import com.matvappstudio.brrrum.data.db.app.kmp.dao.CarDao
import com.matvappstudio.brrrum.domain.model.CarEntity
import com.matvappstudio.brrrum.domain.repository.CarsRepository
import kotlinx.coroutines.flow.Flow

class KmpCarsRepository(private val carDao: CarDao) : CarsRepository {
    override suspend fun addCar(car: CarEntity) = carDao.insert(car)
    override suspend fun updateCar(car: CarEntity) = carDao.update(car)
    override suspend fun deleteCar(car: CarEntity) = carDao.delete(car)
    override fun getAllCars(): Flow<List<CarEntity>> = carDao.getAllCars()
    override fun getCarById(id: Long): Flow<CarEntity?> = carDao.getCarById(id)
    override suspend fun getCarByVin(vin: String): CarEntity? = carDao.getCarByVin(vin)
}
