package com.matvappstudio.obdapp.presentation.diagnostic.fault_list

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.obdapp.obd.OBDReader
import com.matvappstudio.obdapp.obd.ObdService
import com.matvappstudio.obdapp.obd.models.Fault
import com.matvappstudio.obdapp.repo.faults.IFaultsRepo
import com.matvappstudio.obdapp.utils.RxExtensions.applySchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

class FaultListViewModel(
    private val obdReader: OBDReader,
    private val faultsRepo: IFaultsRepo
) : ViewModel() {

    private val disposables = CompositeDisposable()
    private val _faults = MutableStateFlow<List<Fault>>(emptyList())
    val faults = _faults.asStateFlow()

    init {
        viewModelScope.launch {
            ObdService.faultFlow.collect { code ->
                getFault(code)
            }
        }
    }

    private fun getFault(code: String) {
        faultsRepo.getFault(code)
            .applySchedulers()
            .subscribe({ fault ->
                val currentList = _faults.value.toMutableList()
                if (currentList.none { it.code == fault.code }) {
                    currentList.add(fault)
                    _faults.value = currentList
                }
            }, { Timber.e(it) })
            .addTo(disposables)
    }

    fun getFaults() {
        obdReader.context.startService(Intent(obdReader.context, ObdService::class.java).apply {
            action = ObdService.ACTION_GET_FAULTS
        })
    }

    fun clearSavedFaults() {
        obdReader.context.startService(Intent(obdReader.context, ObdService::class.java).apply {
            action = ObdService.ACTION_CLEAR_FAULTS
        })
        _faults.value = emptyList()
    }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }
}
