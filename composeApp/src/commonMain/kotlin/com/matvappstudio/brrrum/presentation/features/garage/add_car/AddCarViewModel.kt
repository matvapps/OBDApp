package com.matvappstudio.brrrum.presentation.features.garage.add_car

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.domain.model.CarEntity
import com.matvappstudio.brrrum.domain.model.SubscriptionTier
import com.matvappstudio.brrrum.domain.repository.CarsRepository
import com.matvappstudio.brrrum.domain.repository.MonetizationRepository
import com.matvappstudio.brrrum.domain.repository.NhtsaRepository
import com.matvappstudio.brrrum.presentation.Contract
import com.matvappstudio.brrrum.utils.ToastManager
import com.matvappstudio.brrrum.utils.ToastType
import com.matvappstudio.brrrum.utils.analytics.AnalyticsManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddCarUiState(
    val carId: Long = 0,
    val make: String = "",
    val model: String = "",
    val year: String = "",
    val fuelType: String = "",
    val engineCapacity: String = "",
    val vin: String = "",
    val note: String = "",
    val selectedColorIndex: Int = 0,
    val isProfessionalMode: Boolean = false,
    val showProUpgradeDialog: Boolean = false,
    val initString: String = Contract.DEFAULT_PRO_INIT_STRING,
    val selectedCsvFiles: List<String> = emptyList(),
    val allCsvFiles: List<String> = emptyList(),
    val makes: List<String> = emptyList(),
    val models: List<String> = emptyList(),
    val isLoadingMakes: Boolean = false,
    val isLoadingModels: Boolean = false,
    val initialCar: CarEntity? = null
) {
    val isDefaultCar: Boolean get() = carId == -1L

    fun isChanged(): Boolean {
        val initial = initialCar
        if (initial == null) {
            return make.isNotEmpty() || model.isNotEmpty() || year.isNotEmpty() ||
                    fuelType.isNotEmpty() || engineCapacity.isNotEmpty() ||
                    vin.isNotEmpty() || note.isNotEmpty() ||
                    selectedCsvFiles.isNotEmpty() ||
                    initString != Contract.DEFAULT_PRO_INIT_STRING ||
                    isProfessionalMode || selectedColorIndex != 0
        }

        return make != initial.make ||
                model != initial.model ||
                (year.toIntOrNull() ?: 0) != initial.year ||
                fuelType != initial.fuelType ||
                engineCapacity != initial.engineCapacity ||
                vin != initial.vin ||
                note != (initial.note ?: "") ||
                selectedCsvFiles != (initial.csvFiles ?: emptyList<String>()) ||
                initString != (initial.initString ?: Contract.DEFAULT_PRO_INIT_STRING) ||
                isProfessionalMode != initial.isProfessionalMode ||
                selectedColorIndex != initial.carColor
    }
}

class AddCarViewModel(
    private val carsRepository: CarsRepository,
    private val nhtsaRepository: NhtsaRepository,
    private val prefs: PrefsRepo,
    private val monetizationRepository: MonetizationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddCarUiState())
    val uiState: StateFlow<AddCarUiState> = _uiState.asStateFlow()

    private val popularMakes = listOf(
        "Audi", "BMW", "Mercedes-Benz", "Volkswagen", "Toyota", "Honda",
        "Hyundai", "Kia", "Nissan", "Ford", "Chevrolet", "Tesla",
        "Renault", "Peugeot", "Skoda", "Volvo", "Mazda", "Lexus",
        "Jeep", "Porsche", "Mitsubishi", "Subaru", "Suzuki", "Fiat",
        "Opel", "Seat", "Citroen", "Alfa Romeo", "Land Rover", "Jaguar",
        "Infiniti", "Genesis", "Chery", "BYD", "Geely", "Great Wall",
        "Haval", "Cupra", "Dacia", "SsangYong", "Dodge", "RAM",
        "Cadillac", "Chrysler", "Buick", "Lincoln", "Lada", "Mini",
        "Aston Martin", "Bentley", "Ferrari", "Lamborghini", "Maserati", "McLaren", "Rolls-Royce"
    )

    fun initCar(car: CarEntity?) {
        loadCsvFiles()
        if (car == null) {
            fetchMakes()
            return
        }
        _uiState.update {
            it.copy(
                carId = car.id,
                make = car.make,
                model = car.model,
                year = if (car.year != 0) car.year.toString() else "",
                fuelType = car.fuelType,
                engineCapacity = car.engineCapacity,
                vin = car.vin,
                note = car.note ?: "",
                selectedColorIndex = if (car.carColor in 0..5) car.carColor else 0,
                isProfessionalMode = car.isProfessionalMode,
                initString = car.initString ?: Contract.DEFAULT_PRO_INIT_STRING,
                selectedCsvFiles = car.csvFiles ?: emptyList(),
                initialCar = car
            )
        }
        fetchMakes()
        if (car.make.isNotEmpty()) {
            fetchModels(car.make)
        }
    }

    private fun loadCsvFiles() {
        _uiState.update { it.copy(allCsvFiles = Contract.BUILT_IN_PID_FILES) }
    }

    fun updateMake(make: String) {
        val currentMake = _uiState.value.make
        _uiState.update { it.copy(make = make) }
        if (make != currentMake && make.length > 1) {
            fetchModels(make)
        }
    }

    fun updateModel(model: String) {
        _uiState.update { it.copy(model = model) }
    }

    fun updateYear(year: String) {
        _uiState.update { it.copy(year = year) }
    }

    fun updateFuelType(fuelType: String) {
        _uiState.update { it.copy(fuelType = fuelType) }
    }

    fun updateEngineCapacity(capacity: String) {
        _uiState.update { it.copy(engineCapacity = capacity) }
    }

    fun updateVin(vin: String) {
        _uiState.update { it.copy(vin = vin) }
    }

    fun updateNote(note: String) {
        _uiState.update { it.copy(note = note) }
    }

    fun updateColor(index: Int) {
        _uiState.update { it.copy(selectedColorIndex = index) }
    }

    fun updateProfMode(enabled: Boolean) {
        val tier = monetizationRepository.getSubscriptionTier()
        if (enabled && tier == SubscriptionTier.STEEL) {
            _uiState.update { it.copy(showProUpgradeDialog = true) }
            AnalyticsManager.logPaywallShown("professional_mode")
            return
        }
        _uiState.update { it.copy(isProfessionalMode = enabled) }
    }

    fun dismissProUpgradeDialog() {
        _uiState.update { it.copy(showProUpgradeDialog = false) }
    }

    fun updateInitString(initString: String) {
        _uiState.update { it.copy(initString = initString) }
    }

    fun updateCsvFiles(files: List<String>) {
        _uiState.update { it.copy(selectedCsvFiles = files) }
    }

    private var fetchModelsJob: Job? = null

    private fun fetchMakes() {
        _uiState.update { it.copy(makes = popularMakes, isLoadingMakes = false) }
        viewModelScope.launch {
            try {
                val apiMakes = nhtsaRepository.getMakes()
                if (apiMakes.isNotEmpty()) {
                    val popularSet = popularMakes.toSet()
                    val otherMakes = apiMakes
                        .filterNot { popularSet.contains(it) }
                        .sorted()
                    val combinedMakes = popularMakes + otherMakes
                    _uiState.update { it.copy(makes = combinedMakes) }
                }
            } catch (e: Exception) {
                // Keep popularMakes
            }
        }
    }

    private fun fetchModels(make: String) {
        fetchModelsJob?.cancel()
        val trimmedMake = make.trim()
        if (trimmedMake.length < 2) return

        _uiState.update { it.copy(isLoadingModels = true) }
        fetchModelsJob = viewModelScope.launch {
            try {
                val models = nhtsaRepository.getModels(trimmedMake).sorted()
                _uiState.update { it.copy(models = models, isLoadingModels = false) }

                val brandCsv = _uiState.value.allCsvFiles.find { it.equals("$trimmedMake.csv", ignoreCase = true) }
                if (brandCsv != null && !_uiState.value.selectedCsvFiles.contains(brandCsv)) {
                    _uiState.update { it.copy(selectedCsvFiles = it.selectedCsvFiles + brandCsv) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingModels = false) }
            }
        }
    }

    fun saveCar(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (!state.isDefaultCar && (state.make.isEmpty() || state.model.isEmpty())) {
            ToastManager.show("Please fill in both make and model", ToastType.WARNING)
            return
        }

        val newCar = CarEntity(
            id = state.carId,
            name = if (state.make.isNotEmpty() && state.model.isNotEmpty()) "${state.make} ${state.model}" else (state.initialCar?.name ?: ""),
            make = state.make,
            model = state.model,
            year = state.year.toIntOrNull() ?: 0,
            fuelType = state.fuelType,
            engineCapacity = state.engineCapacity,
            vin = state.vin,
            note = state.note,
            csvFiles = state.selectedCsvFiles,
            imagePath = state.initialCar?.imagePath,
            initString = state.initString,
            isProfessionalMode = state.isProfessionalMode,
            carColor = state.selectedColorIndex
        )

        viewModelScope.launch {
            if (newCar.id == 0L) {
                val currentCars = carsRepository.getAllCars().first()
                val maxProfiles = monetizationRepository.userProfile.value.subscription.tier.maxCustomCarProfiles
                if (currentCars.size >= maxProfiles) {
                    ToastManager.show("Car profile limit reached for your subscription tier", ToastType.WARNING)
                    return@launch
                }
                carsRepository.addCar(newCar)
                AnalyticsManager.logCarAdded(newCar.make, newCar.model)
            } else {
                if (newCar.id == -1L) {
                    prefs.defaultCar = newCar
                } else {
                    carsRepository.updateCar(newCar)
                }
                AnalyticsManager.logCarAdded(newCar.make, newCar.model)
            }
            onSuccess()
        }
    }

    fun hasChanges(): Boolean = _uiState.value.isChanged()
}
