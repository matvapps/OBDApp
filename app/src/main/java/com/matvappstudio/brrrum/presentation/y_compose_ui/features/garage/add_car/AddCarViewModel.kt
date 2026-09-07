package com.matvappstudio.brrrum.presentation.y_compose_ui.features.garage.add_car

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.entities.CarEntity
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.domain.repository.ICarsRepo
import com.matvappstudio.brrrum.domain.util.IResourceManager
import com.matvappstudio.brrrum.utils.RxExtensions.applySchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.net.URL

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
    val initString: String = "ATZ;ATL0;ATE1;ATH1;ATAT1;ATSTFF;ATI;ATDP;ATSP0",
    val selectedCsvFiles: List<String> = emptyList(),
    val makes: List<String> = emptyList(),
    val models: List<String> = emptyList(),
    val isLoadingMakes: Boolean = false,
    val isLoadingModels: Boolean = false,
    val isDefaultCar: Boolean = false,
    val initialCar: CarEntity? = null,
    val allCsvFiles: List<String> = emptyList()
)

class AddCarViewModel(
    private val carsRepo: ICarsRepo,
    private val prefs: PrefsRepo,
    private val resourceManager: IResourceManager
) : ViewModel() {
    private val disposables = CompositeDisposable()
    private val gson = Gson()

    private val _uiState = MutableStateFlow(AddCarUiState())
    val uiState: StateFlow<AddCarUiState> = _uiState.asStateFlow()

    private val popularMakes = listOf(
        "Audi", "BMW", "BYD", "Chery", "Chevrolet", "Citroen", "Dacia",
        "Fiat", "Ford", "Genesis", "Geely", "Great Wall", "Honda", "Hyundai",
        "Infiniti", "Jaguar", "Jeep", "Kia", "Lada", "Land Rover", "Lexus",
        "Mazda", "Mercedes-Benz", "Mini", "Mitsubishi", "Nissan", "Opel",
        "Peugeot", "Porsche", "Renault", "Seat", "Skoda", "SsangYong",
        "Subaru", "Suzuki", "Tesla", "Toyota", "Volkswagen", "Volvo"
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
                initString = car.initString ?: "ATZ;ATL0;ATE1;ATH1;ATAT1;ATSTFF;ATI;ATDP;ATSP0",
                selectedCsvFiles = car.csvFiles ?: emptyList(),
                isDefaultCar = car.id == -1L,
                initialCar = car
            )
        }
        fetchMakes()
        if (car.make.isNotEmpty()) {
            fetchModels(car.make)
        }
    }

    fun updateMake(make: String) {
        _uiState.update { it.copy(make = make, model = "", models = emptyList()) }
        fetchModels(make)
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
        _uiState.update { it.copy(isProfessionalMode = enabled) }
    }

    fun updateInitString(initString: String) {
        _uiState.update { it.copy(initString = initString) }
    }

    fun updateCsvFiles(files: List<String>) {
        _uiState.update { it.copy(selectedCsvFiles = files) }
    }

    private fun fetchMakes() {
        _uiState.update { it.copy(isLoadingMakes = true) }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = URL("https://vpic.nhtsa.dot.gov/api/vehicles/GetAllMakes?format=json").readText()
                val result = gson.fromJson(response, NhtsaResponse::class.java)
                val allMakes = result.Results.mapNotNull { it.Make_Name }.sorted()
                val combinedMakes = popularMakes + (allMakes - popularMakes)
                
                _uiState.update { it.copy(makes = combinedMakes, isLoadingMakes = false) }
            } catch (e: Exception) {
                Timber.e(e)
                _uiState.update { it.copy(isLoadingMakes = false) }
            }
        }
    }

    private fun fetchModels(make: String) {
        _uiState.update { it.copy(isLoadingModels = true) }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = URL("https://vpic.nhtsa.dot.gov/api/vehicles/GetModelsForMake/$make?format=json").readText()
                val result = gson.fromJson(response, NhtsaResponse::class.java)
                val models = result.Results.mapNotNull { it.Model_Name }.sorted()
                
                _uiState.update { it.copy(models = models, isLoadingModels = false) }
                
                // Auto-select CSV if available in assets
                val brandCsv = _uiState.value.allCsvFiles.find { it.equals("$make.csv", ignoreCase = true) }
                if (brandCsv != null && !_uiState.value.selectedCsvFiles.contains(brandCsv)) {
                    _uiState.update { it.copy(selectedCsvFiles = it.selectedCsvFiles + brandCsv) }
                }
            } catch (e: Exception) {
                Timber.e(e)
                _uiState.update { it.copy(isLoadingModels = false) }
            }
        }
    }

    private fun loadCsvFiles() {
        viewModelScope.launch(Dispatchers.IO) {
            val allPidFiles = mutableListOf<String>()
            try {
                prefs.context.assets.list("")?.filter { it.endsWith(".csv") && it != "obd2_std_PIDs.csv" }?.forEach { name ->
                    allPidFiles.add(name)
                }
            } catch (e: Exception) {
                Timber.e(e)
            }

            val internalFiles = prefs.context.filesDir.listFiles()?.filter { it.extension == "csv" }?.map { it.name } ?: emptyList()
            allPidFiles.addAll(internalFiles)
            
            _uiState.update { it.copy(allCsvFiles = allPidFiles.distinct()) }
        }
    }

    fun saveCar(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (!state.isDefaultCar && (state.make.isEmpty() || state.model.isEmpty())) return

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

        if (newCar.id == 0L) {
            carsRepo.addCar(newCar)
                .applySchedulers()
                .subscribe({ onSuccess() }, { Timber.e(it) })
                .addTo(disposables)
        } else {
            if (newCar.id == -1L) {
                prefs.defaultCar = newCar
                onSuccess()
            } else {
                carsRepo.updateCar(newCar)
                    .applySchedulers()
                    .subscribe({ onSuccess() }, { Timber.e(it) })
                    .addTo(disposables)
            }
        }
    }

    fun hasChanges(): Boolean {
        val state = _uiState.value
        val initial = state.initialCar
        
        if (initial == null) {
            return state.make.isNotEmpty() || state.model.isNotEmpty() || state.year.isNotEmpty() ||
                    state.fuelType.isNotEmpty() || state.engineCapacity.isNotEmpty() ||
                    state.vin.isNotEmpty() || state.note.isNotEmpty() || 
                    state.selectedCsvFiles.isNotEmpty() || 
                    state.initString != "ATZ;ATL0;ATE1;ATH1;ATAT1;ATSTFF;ATI;ATDP;ATSP0" ||
                    state.isProfessionalMode || state.selectedColorIndex != 0
        }

        return state.make != initial.make || state.model != initial.model ||
                (state.year.toIntOrNull() ?: 0) != initial.year ||
                state.fuelType != initial.fuelType || state.engineCapacity != initial.engineCapacity ||
                state.vin != initial.vin || state.note != (initial.note ?: "") ||
                state.selectedCsvFiles != (initial.csvFiles ?: emptyList<String>()) ||
                state.initString != (initial.initString ?: "ATZ;ATL0;ATE1;ATH1;ATAT1;ATSTFF;ATI;ATDP;ATSP0") ||
                state.isProfessionalMode != initial.isProfessionalMode ||
                state.selectedColorIndex != initial.carColor
    }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }

    private data class NhtsaResponse(val Results: List<NhtsaResult>)
    private data class NhtsaResult(val Make_Name: String?, val Model_Name: String?)
}
