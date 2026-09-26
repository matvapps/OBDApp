package com.matvappstudio.brrrum.presentation.features.presale.check_temp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.obd.KmpObdReader
import io.github.aakira.napier.Napier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CheckTempViewModel(
    private val obdReader: KmpObdReader,
    val targetTemp: Float = 80f,
) : ViewModel() {

    private val _currentTemp = MutableStateFlow<Float?>(null)
    val currentTemp = _currentTemp.asStateFlow()

    private val _isWarmedUp = MutableStateFlow(value = false)
    val isWarmedUp = _isWarmedUp.asStateFlow()

    init {
        startMonitoring()
    }

    private fun startMonitoring() {
        obdReader.setDynamicPids(listOf("0105"))

        viewModelScope.launch {
            obdReader.data.collect { data ->
                if ((data is KmpObdReader.ObdData.PidValue) && (data.pid == "0105")) {
                    val temp = data.value.replace(Regex("[^0-9.-]"), "").toFloatOrNull()
                    if (temp != null) {
                        _currentTemp.value = temp
                        val warmed = temp >= targetTemp
                        _isWarmedUp.value = warmed
                        Napier.i("CheckTempViewModel: Coolant temp = $temp°C (Target: $targetTemp°C, WarmedUp: $warmed)")
                    }
                }
            }
        }
    }

    fun setTempForTesting(temp: Float) {
        _currentTemp.value = temp
        _isWarmedUp.value = temp >= targetTemp
    }

    override fun onCleared() {
        super.onCleared()
        obdReader.setDynamicPids(emptyList())
    }
}
