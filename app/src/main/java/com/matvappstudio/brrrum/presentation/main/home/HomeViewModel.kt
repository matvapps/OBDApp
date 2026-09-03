package com.matvappstudio.brrrum.presentation.main.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.entities.CarEntity
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.domain.repository.ICarsRepo
import com.matvappstudio.brrrum.domain.util.IResourceManager
import com.matvappstudio.brrrum.obd.OBDReader
import com.matvappstudio.brrrum.obd.ObdService
import com.matvappstudio.brrrum.utils.RxExtensions.applySchedulers
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import io.reactivex.schedulers.Schedulers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import timber.log.Timber

sealed class VinEvent {
    data class SuggestChangeProfile(val car: CarEntity, val vin: String) : VinEvent()
    data class SuggestSaveVin(val car: CarEntity, val vin: String) : VinEvent()
}

class HomeViewModel(
    private val obdReader: OBDReader,
    private val carsRepo: ICarsRepo,
    private val prefs: PrefsRepo,
    private val resourceManager: IResourceManager
) : ViewModel() {

    private val disposables = CompositeDisposable()
    var isFirstRun = true
    val obdData = ObdService.obdDataFlow
    val voltageData = ObdService.voltageFlow
    val connectionState = ObdService.connectionFlow
    val isHistoryEnabled = prefs.historyEnableFlow

    private val _selectedCar = MutableStateFlow<CarEntity?>(null)
    val selectedCar = _selectedCar.asStateFlow()

    private val _vinEvent = Channel<VinEvent>(Channel.BUFFERED)
    val vinEvent = _vinEvent.receiveAsFlow()

    private var lastReceivedVin: String? = null
    private var isVinHandledForCurrentSession = false

    init {
        viewModelScope.launch {
            obdData.collect { (pid, value) ->
                if (pid == "0902" && value.length >= 17 && value != "---") {
                    Timber.d("RECEIVED VIN -> $value")
                    Timber.d("RECIVED VIN: lastReceivedVin=$lastReceivedVin, isVinHandled=$isVinHandledForCurrentSession")
                    if (value != lastReceivedVin && !isVinHandledForCurrentSession) {
                        lastReceivedVin = value
                        isVinHandledForCurrentSession = true
                        handleVinReceived(value)
                    }
                }
            }
        }

        viewModelScope.launch {
            connectionState.collect { deviceName ->
                if (deviceName == null) {
                    isVinHandledForCurrentSession = false
                    lastReceivedVin = null
                }
            }
        }

        viewModelScope.launch {
            prefs.selectedCarIdFlow.collect {
                loadSelectedCar()
            }
        }

        viewModelScope.launch {
            prefs.defaultCarFlow.collect {
                if (prefs.selectedCarId == -1L) {
                    loadSelectedCar()
                }
            }
        }
    }

    private fun handleVinReceived(vin: String) {
        Timber.d("handleVinReceived() -> $vin")
        val currentCar = selectedCar.value

        carsRepo.getAllCars()
            .take(1)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({ allCars ->
                val carWithVin = allCars.find { it.vin == vin }

                if (carWithVin != null) {
                    if (carWithVin.id != currentCar?.id) {
                        viewModelScope.launch {
                            _vinEvent.send(VinEvent.SuggestChangeProfile(carWithVin, vin))
                        }
                    }
                } else if (currentCar != null && currentCar.id != -1L &&
                    (currentCar.vin.isBlank() || currentCar.vin == "---")) {
                    viewModelScope.launch {
                        _vinEvent.send(VinEvent.SuggestSaveVin(currentCar, vin))
                    }
                }
            }, { Timber.e(it) })
            .addTo(disposables)
    }

    fun selectCar(car: CarEntity) {
        prefs.selectedCarId = car.id
        loadSelectedCar()
    }

    fun updateCarVin(car: CarEntity, vin: String) {
        val updatedCar = car.copy(vin = vin)
        carsRepo.updateCar(updatedCar)
            .applySchedulers()
            .subscribe({
                loadSelectedCar()
            }, { Timber.e(it) })
            .addTo(disposables)
    }

    fun loadSelectedCar() {
        val carId = prefs.selectedCarId
        if (carId == -1L) {
            _selectedCar.value = prefs.defaultCar ?: getDefaultCar()
        } else {
            carsRepo.getCarById(carId)
                .applySchedulers()
                .subscribe({ car ->
                    _selectedCar.value = car
                }, { error ->
                    Timber.e(error)
                    _selectedCar.value = prefs.defaultCar ?: getDefaultCar()
                })
                .addTo(disposables)
        }
    }

    private fun getDefaultCar() = CarEntity(
        id = -1,
        name = resourceManager.getString(R.string.car_label_default),
        vin = "---"
    )

    fun disconnect() = obdReader.disconnect()

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }
}
