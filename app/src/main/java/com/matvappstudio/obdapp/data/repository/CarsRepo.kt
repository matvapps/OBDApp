package com.matvappstudio.obdapp.data.repository

import com.matvappstudio.obdapp.domain.repository.ICarsRepo

import com.matvappstudio.obdapp.data.db.app.dao.CarDao
import com.matvappstudio.obdapp.data.db.app.entities.CarEntity
import io.reactivex.Completable
import io.reactivex.Observable

class CarsRepo(private val carDao: CarDao) : ICarsRepo {
    override fun addCar(car: CarEntity): Completable = carDao.insert(car)
    override fun updateCar(car: CarEntity): Completable = carDao.update(car)
    override fun deleteCar(car: CarEntity): Completable = carDao.delete(car)
    override fun getAllCars(): Observable<List<CarEntity>> = carDao.getAllCars()
    override fun getCarById(id: Long): Observable<CarEntity> = carDao.getCarById(id)
    override fun getCarByVin(vin: String): Observable<CarEntity> = carDao.getCarByVin(vin)
}