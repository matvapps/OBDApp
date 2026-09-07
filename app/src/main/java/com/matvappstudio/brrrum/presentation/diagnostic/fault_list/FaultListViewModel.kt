package com.matvappstudio.brrrum.presentation.diagnostic.fault_list

import android.content.Intent
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.presentation.y_compose_ui.Contract
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.domain.repository.IFaultsRepo
import com.matvappstudio.brrrum.obd.OBDReader
import com.matvappstudio.brrrum.obd.ObdService
import com.matvappstudio.brrrum.obd.models.Fault
import com.matvappstudio.brrrum.obd.models.FaultStatus
import com.matvappstudio.brrrum.utils.RxExtensions.applySchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class FaultListViewModel(
    private val obdReader: OBDReader,
    private val faultsRepo: IFaultsRepo
) : ViewModel() {

    enum class Filter(val id: Int, @param:StringRes val titleRes: Int, val prefix: String) {
        ALL(-1, R.string.filter_all, ""),
        POWERTRAIN(0, R.string.filter_powertrain, "P"),
        BODY(1, R.string.filter_body, "B"),
        CHASSIS(2, R.string.filter_chassis, "C"),
        NETWORK(3, R.string.filter_network, "U");

        companion object {
            fun fromInt(id: Int) = values().firstOrNull { it.id == id } ?: ALL
        }
    }

    private val disposables = CompositeDisposable()
    private val _faultMap = MutableStateFlow<Map<String, Fault>>(emptyMap())
    private val activeFilter = MutableStateFlow(Filter.ALL)

    val faults = combine(_faultMap, activeFilter) { map, filter ->
        val list = map.values.toList()
        if (filter == Filter.ALL) list
        else list.filter { it.code.startsWith(filter.prefix, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val isLoading = ObdService.scanningStateFlow
    val isConnected = ObdService.connectionFlow.map { it != null || Contract.TEST_MODE }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Contract.TEST_MODE)

    init {
        if (Contract.TEST_MODE) {
            loadMockFaults()
        }
        viewModelScope.launch {
            ObdService.currentFaults.collect { faultsSet ->
                if (!Contract.TEST_MODE) {
                    faultsSet.forEach { (code, status) ->
                        getFault(code, status)
                    }
                }
            }
        }
    }

    fun setFilter(filter: Filter) {
        activeFilter.value = filter
    }

    fun getFilter() = activeFilter.value

    private fun getFault(code: String, status: FaultStatus) {
        val cleanCode = code.trim().uppercase()
        
        // Don't re-fetch if status hasn't changed
        if (_faultMap.value[cleanCode]?.status == status) return

        faultsRepo.getFault(cleanCode)
            .applySchedulers()
            .subscribe({ fault ->
                fault.status = status
                _faultMap.update { it + (fault.code.uppercase() to fault) }
            }, { 
                Timber.w("Fault not found in DB: $cleanCode")
                val genericFault = Fault(
                    id = 0,
                    code = cleanCode,
                    title = "Unknown Error",
                    titleRu = "Невідома помилка",
                    description = "No description available in database for this code.",
                    descriptionRu = "Опис для цього коду відсутній у базі даних.",
                    status = status
                )
                _faultMap.update { current ->
                    if (!current.containsKey(cleanCode)) {
                        current + (cleanCode to genericFault)
                    } else {
                        val existing = current[cleanCode]
                        if (existing != null) {
                            existing.status = status
                            current + (cleanCode to existing)
                        } else current
                    }
                }
            })
            .addTo(disposables)
    }

    fun getFaults() {
        // We don't clear _faultMap here anymore because we want to see progress
        // and ObdService.currentFaults will be updated as new codes arrive
        obdReader.context.startService(Intent(obdReader.context, ObdService::class.java).apply {
            action = ObdService.ACTION_GET_FAULTS
        })
    }

    fun clearSavedFaults() {
        obdReader.context.startService(Intent(obdReader.context, ObdService::class.java).apply {
            action = ObdService.ACTION_CLEAR_FAULTS
        })
        _faultMap.value = emptyMap()
    }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }

    fun loadMockFaults() {
        _faultMap.update { 
            mockFaults.associateBy { it.code.uppercase() }
        }
    }

    companion object {
        val mockFaults = listOf(
            Fault(
                id = 1,
                code = "P0101",
                title = "Mass Air Flow Circuit Range/Performance",
                titleRu = "Датчик масової витрати повітря - діапазон/продуктивність",
                description = "The engine control module (ECM) detects that the mass air flow (MAF) sensor signal is not within a legal range.",
                descriptionRu = "Модуль керування двигуном (ECM) виявляє, що сигнал датчика масової витрати повітря (MAF) знаходиться поза межами допустимого діапазону.",
                status = FaultStatus.CONFIRMED
            ),
            Fault(
                id = 2,
                code = "B0001",
                title = "Driver Frontal Airbag Deployment Control",
                titleRu = "Керування розгортанням передньої подушки безпеки водія",
                description = "Issue with the driver's side airbag deployment system.",
                descriptionRu = "Проблема з системою розгортання подушки безпеки з боку водія.",
                status = FaultStatus.PENDING
            ),
            Fault(
                id = 3,
                code = "C0031",
                title = "Left Front Wheel Speed Sensor",
                titleRu = "Датчик швидкості лівого переднього колеса",
                description = "Incorrect signal from the left front wheel speed sensor.",
                descriptionRu = "Неправильний сигнал від датчика швидкості лівого переднього колеса.",
                status = FaultStatus.PERMANENT
            ),
            Fault(
                id = 4,
                code = "U0100",
                title = "Lost Communication With ECM/PCM A",
                titleRu = "Втрачено зв'язок з ECM/PCM A",
                description = "The data bus has lost communication with the engine control module.",
                descriptionRu = "Шина даних втратила зв'язок з модулем керування двигуном.",
                status = FaultStatus.HISTORY
            )
        )
    }
}
