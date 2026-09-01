package com.matvappstudio.brrrum.presentation.main.garage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.entities.CarEntity
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.domain.repository.ICarsRepo
import com.matvappstudio.brrrum.domain.util.IResourceManager
import com.matvappstudio.brrrum.utils.RxExtensions.applySchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

class MyGarageViewModel(
    private val carsRepo: ICarsRepo,
    private val prefs: PrefsRepo,
    private val resourceManager: IResourceManager
) : ViewModel() {
    private val disposables = CompositeDisposable()
    
    private val _cars = MutableStateFlow<List<CarEntity>>(emptyList())
    val cars = _cars.asStateFlow()

    private val _selectedCarId = MutableStateFlow(prefs.selectedCarId)
    val selectedCarId = _selectedCarId.asStateFlow()

    private val unknownCar: CarEntity
        get() = prefs.defaultCar ?: CarEntity(
            id = -1,
            name = resourceManager.getString(R.string.car_label_default),
            vin = "---",
            fuelType = "",
            engineCapacity = "---"
        )

    init {
        loadCars()
        observeChanges()
    }

    private fun observeChanges() {
        viewModelScope.launch {
            prefs.defaultCarFlow.collect {
                loadCars()
            }
        }
    }

    fun loadCars() {
        carsRepo.getAllCars()
            .applySchedulers()
            .subscribe({
                val carList = mutableListOf(unknownCar)
                carList.addAll(it)
                _cars.value = carList
                
                if (_selectedCarId.value != -1L && it.none { car -> car.id == _selectedCarId.value }) {
                    selectCar(-1L)
                }
            }, { Timber.e(it) })
            .addTo(disposables)
    }

    fun selectCar(carId: Long) {
        prefs.selectedCarId = carId
        _selectedCarId.value = carId
    }

    fun getSelectedCarId() = _selectedCarId.value

    fun deleteCar(car: CarEntity) {
        if (car.id == -1L) return
        if (_selectedCarId.value == car.id) {
            selectCar(-1L)
        }
        carsRepo.deleteCar(car)
            .applySchedulers()
            .subscribe({ loadCars() }, { Timber.e(it) })
            .addTo(disposables)
    }

    fun addCar(car: CarEntity) {
        carsRepo.addCar(car)
            .applySchedulers()
            .subscribe({ loadCars() }, { Timber.e(it) })
            .addTo(disposables)
    }

    fun updateCar(car: CarEntity) {
        if (car.id == -1L) {
            prefs.defaultCar = car
            val currentCars = _cars.value.toMutableList()
            if (currentCars.isNotEmpty() && currentCars[0].id == -1L) {
                currentCars[0] = car
                _cars.value = currentCars
            }
            loadCars()
            return
        }
        carsRepo.updateCar(car)
            .applySchedulers()
            .subscribe({ loadCars() }, { Timber.e(it) })
            .addTo(disposables)
    }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }
}