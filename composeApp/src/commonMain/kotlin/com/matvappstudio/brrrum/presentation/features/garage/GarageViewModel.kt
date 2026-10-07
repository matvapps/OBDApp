package com.matvappstudio.brrrum.presentation.features.garage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.domain.model.CarEntity
import com.matvappstudio.brrrum.domain.model.UserProfile
import com.matvappstudio.brrrum.domain.repository.CarsRepository
import com.matvappstudio.brrrum.domain.repository.MonetizationRepository
import com.matvappstudio.brrrum.utils.analytics.AnalyticsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GarageUiState(
    val cars: List<CarEntity> = emptyList(),
    val selectedCarId: Long = -1L,
    val isLoading: Boolean = false
)

class GarageViewModel(
    private val carsRepository: CarsRepository,
    private val prefs: PrefsRepo,
    private val monetizationRepository: MonetizationRepository
) : ViewModel() {

    val userProfile: StateFlow<UserProfile> = monetizationRepository.userProfile

    private val _uiState = MutableStateFlow(GarageUiState())
    val uiState: StateFlow<GarageUiState> = _uiState.asStateFlow()

    init {
        _uiState.update { it.copy(selectedCarId = prefs.selectedCarId) }
        observeCars()
        observeSettings()
    }

    private fun observeCars() {
        carsRepository.getAllCars()
            .onStart { _uiState.update { it.copy(isLoading = true) } }
            .onEach { cars ->
                val carList = mutableListOf(prefs.defaultCar ?: CarEntity.DEFAULT)
                carList.addAll(cars)
                _uiState.update { state ->
                    val newSelectedId = if (state.selectedCarId != -1L && cars.none { it.id == state.selectedCarId }) -1L else state.selectedCarId
                    state.copy(
                        cars = carList,
                        isLoading = false,
                        selectedCarId = newSelectedId
                    )
                }
                if (_uiState.value.selectedCarId != prefs.selectedCarId) {
                    prefs.selectedCarId = _uiState.value.selectedCarId
                }
            }
            .launchIn(viewModelScope)
    }

    private fun observeSettings() {
        prefs.defaultCarFlow.onEach {
            // Re-trigger car list update if default car changes
            observeCars() 
        }.launchIn(viewModelScope)
    }

    fun selectCar(carId: Long) {
        prefs.selectedCarId = carId
        _uiState.update { it.copy(selectedCarId = carId) }
        val car = _uiState.value.cars.find { it.id == carId }
        AnalyticsManager.logCarSelected(car?.name ?: "Car #$carId")
    }

    fun deleteCar(car: CarEntity) {
        if (car.id == -1L) return
        viewModelScope.launch {
            if (_uiState.value.selectedCarId == car.id) {
                selectCar(-1L)
            }
            carsRepository.deleteCar(car)
        }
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
            mockCars.forEach { carsRepository.addCar(it) }
        }
    }
}


