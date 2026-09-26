package com.matvappstudio.brrrum.presentation.features.fault_list

import brrrum.composeapp.generated.resources.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.domain.repository.FaultsRepository
import com.matvappstudio.brrrum.obd.KmpObdReader
import com.matvappstudio.brrrum.obd.models.Fault
import com.matvappstudio.brrrum.obd.models.FaultStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.StringResource

class FaultListViewModel(
    private val obdReader: KmpObdReader,
    private val faultsRepository: FaultsRepository
) : ViewModel() {

    enum class Filter(val id: Int, val titleRes: StringResource, val prefix: String) {
        ALL(-1, Res.string.filter_all, ""),
        POWERTRAIN(0, Res.string.filter_powertrain, "P"),
        BODY(1, Res.string.filter_body, "B"),
        CHASSIS(2, Res.string.filter_chassis, "C"),
        NETWORK(3, Res.string.filter_network, "U");

        companion object {
            fun fromInt(id: Int) = entries.firstOrNull { it.id == id } ?: ALL
        }
    }

    private val _faultMap = MutableStateFlow<Map<String, Fault>>(emptyMap())
    private val _freezeFrameDtcs = MutableStateFlow<Set<String>>(emptySet())
    private val _isScanPerformed = MutableStateFlow(false)
    val isScanPerformed = _isScanPerformed.asStateFlow()

    private val _activeFilter = MutableStateFlow(Filter.ALL)
    val activeFilter = _activeFilter.asStateFlow()

    val faults = combine(_faultMap, _activeFilter, _freezeFrameDtcs) { map, filter, freezeDtcs ->
        val list = map.values.map { 
            it.copy().apply { 
                status = it.status
                hasFreezeFrame = freezeDtcs.contains(it.code.uppercase())
            }
        }
        if (filter == Filter.ALL) list
        else list.filter { it.code.startsWith(filter.prefix, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val hasAnyFaults = _faultMap.map { it.isNotEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val isLoading = MutableStateFlow(false)
    val isConnected = obdReader.connectionState.map { it != null }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        viewModelScope.launch {
            obdReader.data.collect { data ->
                when (data) {
                    is KmpObdReader.ObdData.Faults -> {
                        data.codes.forEach { (code, status) ->
                            fetchFault(code, status)
                        }
                    }
                    is KmpObdReader.ObdData.PidValue -> {
                        if (data.pid == "0102") {
                            val codes = data.value.split(",").map { it.trim().uppercase() }
                            _freezeFrameDtcs.update { it + codes }
                        }
                    }
                    else -> {}
                }
            }
        }

        viewModelScope.launch {
            obdReader.events.collect { event ->
                if (event is KmpObdReader.ObdEvent.ScanningState) {
                    isLoading.value = event.isScanning
                }
            }
        }
    }

    fun setFilter(filter: Filter) {
        _activeFilter.value = filter
    }

    fun getFilter() = _activeFilter.value

    private fun fetchFault(code: String, status: FaultStatus) {
        val cleanCode = code.trim().uppercase()
        if (_faultMap.value[cleanCode]?.status == status) return

        val placeholderFault = Fault(
            id = 0,
            code = cleanCode,
            title = "",
            titleRu = "",
            description = "",
            descriptionRu = "",
            status = status
        )
        _faultMap.update { it + (cleanCode to placeholderFault) }

        viewModelScope.launch {
            val fault = faultsRepository.getFault(cleanCode)
            if (fault != null) {
                fault.status = status
                _faultMap.update { it + (fault.code.uppercase() to fault) }
            } else {
                val genericFault = Fault(
                    id = 0,
                    code = cleanCode,
                    title = cleanCode,
                    titleRu = "",
                    description = getString(Res.string.no_description_str),
                    descriptionRu = "",
                    status = status
                )
                _faultMap.update { it + (cleanCode to genericFault) }
            }
        }
    }

    fun getFaults() {
        _freezeFrameDtcs.value = emptySet()
        _isScanPerformed.value = true
        obdReader.startFaultScan()
    }

    fun clearSavedFaults() {
        viewModelScope.launch {
            obdReader.clearSavedFaults()
            faultsRepository.clearSavedFaults()
            _faultMap.value = emptyMap()
            _freezeFrameDtcs.value = emptySet()
        }
    }
}
