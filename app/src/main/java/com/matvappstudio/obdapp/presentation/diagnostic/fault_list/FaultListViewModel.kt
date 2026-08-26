package com.matvappstudio.obdapp.presentation.diagnostic.fault_list

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.obdapp.obd.OBDReader
import com.matvappstudio.obdapp.obd.ObdService
import com.matvappstudio.obdapp.obd.models.Fault
import com.matvappstudio.obdapp.obd.models.FaultStatus
import com.matvappstudio.obdapp.domain.repository.IFaultsRepo
import com.matvappstudio.obdapp.utils.RxExtensions.applySchedulers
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

    private val disposables = CompositeDisposable()
    private val _faultMap = MutableStateFlow<Map<String, Fault>>(emptyMap())
    private val activeFilter = MutableStateFlow(FaultListFragment.Filter.ALL)
    
    val faults = combine(_faultMap, activeFilter) { map, filter ->
        val list = map.values.toList()
        if (filter == FaultListFragment.Filter.ALL) list
        else list.filter { it.code.startsWith(filter.prefix, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val isLoading = ObdService.scanningStateFlow
    val isConnected = ObdService.connectionFlow.map { it != null }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        viewModelScope.launch {
            ObdService.currentFaults.collect { faultsSet ->
                faultsSet.forEach { (code, status) ->
                    getFault(code, status)
                }
            }
        }
    }

    fun setFilter(filter: FaultListFragment.Filter) {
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
}
