package com.matvappstudio.obdapp.domain.repository

import com.matvappstudio.obdapp.data.db.app.entities.CarEntity
import io.reactivex.Completable
import io.reactivex.Observable

interface ICarsRepo {
    fun addCar(car: CarEntity): Completable
    fun updateCar(car: CarEntity): Completable
    fun deleteCar(car: CarEntity): Completable
    fun getAllCars(): Observable<List<CarEntity>>
    fun getCarById(id: Long): Observable<CarEntity>
    fun getCarByVin(vin: String): Observable<CarEntity>
}