package com.matvappstudio.brrrum.presentation.features.presale.dtc

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.no_description_str
import com.matvappstudio.brrrum.domain.repository.FaultsRepository
import com.matvappstudio.brrrum.obd.KmpObdReader
import com.matvappstudio.brrrum.obd.models.Fault
import com.matvappstudio.brrrum.obd.models.FaultStatus
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.DtcReportData
import com.matvappstudio.brrrum.utils.PlatformUtils
import io.github.aakira.napier.Napier
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

class DtcStaticAnalysisViewModel(
    private val obdReader: KmpObdReader,
    private val faultsRepository: FaultsRepository,
    private val onAnalysisComplete: (DtcReportData) -> Unit
) : ViewModel() {

    private val _faults = MutableStateFlow<List<Fault>>(emptyList())
    val faults = _faults.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning = _isScanning.asStateFlow()

    // Tracking which DTCs are currently waiting for Freeze Frame data
    private val _pendingFreezeFrames = MutableStateFlow<Set<String>>(emptySet())
    val pendingFreezeFrames = _pendingFreezeFrames.asStateFlow()

    // Map of DTC to its Freeze Frame PIDs
    private val _freezeFrameData = MutableStateFlow<Map<String, Map<String, String>>>(emptyMap())
    val freezeFrameData = _freezeFrameData.asStateFlow()

    private val _isScanFinished = MutableStateFlow(false)
    val isComplete = combine(_isScanFinished, _faults) { finished, faults ->
        finished && (faults.isEmpty() || faults.all { it.title.isNotBlank() })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        observeObdData()
        startAnalysis()
    }

    private fun observeObdData() {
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
                            _pendingFreezeFrames.update { it + codes }
                        }
                    }
                    is KmpObdReader.ObdData.FreezeFrameData -> {
                        _freezeFrameData.update { it + (data.dtc.uppercase() to data.pids) }
                        _pendingFreezeFrames.update { it - data.dtc.uppercase() }
                    }
                    else -> {}
                }
            }
        }

        viewModelScope.launch {
            obdReader.events.collect { event ->
                if (event is KmpObdReader.ObdEvent.ScanningState) {
                    _isScanning.value = event.isScanning
                    if (!event.isScanning) {
                        startFreezeFrameSequence()
                    }
                }
            }
        }
    }

    private fun startAnalysis() {
        _isScanFinished.value = false
        _faults.value = emptyList()
        _pendingFreezeFrames.value = emptySet()
        _freezeFrameData.value = emptyMap()
        obdReader.startFaultScan()
    }

    private fun startFreezeFrameSequence() {
        viewModelScope.launch {
            delay(400) // Wait for fault repo to finish fetching details
            
            // Get freeze frame DTCs reported by OBD (0102 / freezeFrameDtcs)
            val obdFreezeDtcs = obdReader.freezeFrameDtcs.map { it.uppercase() }.toSet()
            val detectedFaultCodes = _faults.value.map { it.code.uppercase() }.toSet()
            
            // Only query freeze frames for faults that actually have freeze frames in obdReader.freezeFrameDtcs or _pendingFreezeFrames
            val targetDtcs = (obdFreezeDtcs + _pendingFreezeFrames.value).intersect(detectedFaultCodes).toList()

            if (targetDtcs.isEmpty()) {
                _isScanFinished.value = true
                onAnalysisComplete(DtcReportData.fromFaults(_faults.value, _freezeFrameData.value))
                return@launch
            }

            _pendingFreezeFrames.value = targetDtcs.toSet()

            targetDtcs.forEach { dtc ->
                Napier.d("DtcStaticAnalysis: Requesting Freeze Frame specifically for fault $dtc")
                obdReader.startFreezeFrameScan(dtc)
                
                val startTime = PlatformUtils.currentTimeMillis()
                while (_pendingFreezeFrames.value.contains(dtc) && PlatformUtils.currentTimeMillis() - startTime < 6000) {
                    delay(100)
                }
                _pendingFreezeFrames.update { it - dtc }
            }
            
            _isScanFinished.value = true
            onAnalysisComplete(DtcReportData.fromFaults(_faults.value, _freezeFrameData.value))
        }
    }

    private fun fetchFault(code: String, status: FaultStatus) {
        val cleanCode = code.trim().uppercase()
        if (_faults.value.any { it.code == cleanCode }) return

        val placeholderFault = Fault(
            id = 0,
            code = cleanCode,
            title = "",
            titleRu = "",
            description = "",
            descriptionRu = "",
            status = status
        )
        _faults.update { (it + placeholderFault).distinctBy { f -> f.code } }

        viewModelScope.launch {
            val fault = faultsRepository.getFault(cleanCode)
            val finalFault = fault?.copy(status = status) ?: Fault(
                id = 0,
                code = cleanCode,
                title = cleanCode,
                titleRu = "",
                description = getString(Res.string.no_description_str),
                descriptionRu = "",
                status = status
            )
            
            _faults.update { list ->
                list.map { if (it.code == cleanCode) finalFault else it }
            }
        }
    }
}
