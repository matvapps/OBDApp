package com.matvappstudio.brrrum.presentation.y_compose_ui.features.garage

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
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

data class GarageUiState(
    val cars: List<CarEntity> = emptyList(),
    val selectedCarId: Long = -1L,
    val isLoading: Boolean = false
)

class GarageViewModel(
    private val carsRepo: ICarsRepo,
    private val prefs: PrefsRepo,
    private val resourceManager: IResourceManager
) : ViewModel() {
    private val disposables = CompositeDisposable()

    private val _uiState = MutableStateFlow(GarageUiState())
    val uiState: StateFlow<GarageUiState> = _uiState.asStateFlow()

    private val unknownCar: CarEntity
        get() = prefs.defaultCar ?: CarEntity(
            id = -1,
            name = resourceManager.getString(R.string.car_label_default),
            vin = "---",
            fuelType = "",
            engineCapacity = "---"
        )

    init {
        _uiState.update { it.copy(selectedCarId = prefs.selectedCarId) }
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
        _uiState.update { it.copy(isLoading = true) }
        carsRepo.getAllCars()
            .applySchedulers()
            .subscribe({ cars ->
                val carList = mutableListOf(unknownCar)
                carList.addAll(cars)
                _uiState.update { 
                    it.copy(
                        cars = carList,
                        isLoading = false,
                        selectedCarId = if (it.selectedCarId != -1L && cars.none { car -> car.id == it.selectedCarId }) -1L else it.selectedCarId
                    )
                }
                if (_uiState.value.selectedCarId != prefs.selectedCarId) {
                    prefs.selectedCarId = _uiState.value.selectedCarId
                }
            }, { 
                Timber.e(it)
                _uiState.update { it.copy(isLoading = false) }
            })
            .addTo(disposables)
    }

    fun selectCar(carId: Long) {
        prefs.selectedCarId = carId
        _uiState.update { it.copy(selectedCarId = carId) }
    }

    fun deleteCar(car: CarEntity) {
        if (car.id == -1L) return
        if (_uiState.value.selectedCarId == car.id) {
            selectCar(-1L)
        }
        carsRepo.deleteCar(car)
            .applySchedulers()
            .subscribe({ loadCars() }, { Timber.e(it) })
            .addTo(disposables)
    }

    fun addMockCars() {
        val mockCars = listOf(
            CarEntity(
                name = "Tesla Model 3",
                make = "Tesla",
                model = "Model 3",
                year = 2023,
                fuelType = "Electric",
                engineCapacity = "---",
                vin = "5YJ3E1EAXP8XXXXXX",
                carColor = 3,
                isProfessionalMode = true
            ),
            CarEntity(
                name = "BMW M5",
                make = "BMW",
                model = "M5",
                year = 2022,
                fuelType = "Gasoline",
                engineCapacity = "4.4L",
                vin = "WBS53CH09NBXXXXXX",
                carColor = 0,
                isProfessionalMode = false
            ),
            CarEntity(
                name = "Toyota Supra",
                make = "Toyota",
                model = "Supra",
                year = 2021,
                fuelType = "Gasoline",
                engineCapacity = "3.0L",
                vin = "JTDBA1DB1M0XXXXXX",
                carColor = 4,
                isProfessionalMode = true
            )
        )

        viewModelScope.launch {
            mockCars.forEach { car ->
                carsRepo.addCar(car)
                    .applySchedulers()
                    .subscribe({ loadCars() }, { Timber.e(it) })
                    .addTo(disposables)
            }
        }
    }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }
}
