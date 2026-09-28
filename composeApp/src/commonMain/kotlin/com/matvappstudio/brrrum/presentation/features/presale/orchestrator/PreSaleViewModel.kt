package com.matvappstudio.brrrum.presentation.features.presale.orchestrator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.obd.KmpObdReader
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_cold.ColdAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_motion.MotionAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_stationary.StationaryHotAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisType
import com.matvappstudio.brrrum.utils.PlatformUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PreSaleViewModel(
    private val obdReader: KmpObdReader,
    private val prefs: PrefsRepo,
    private val targetSessionId: Long?
) : ViewModel() {

    private val sessionId: Long = targetSessionId ?: PlatformUtils.currentTimeMillis()

    private val _currentStepIndex = MutableStateFlow(0)
    val currentStepIndex = _currentStepIndex.asStateFlow()

    private val _maxStepIndexReached = MutableStateFlow(0)
    val maxStepIndexReached = _maxStepIndexReached.asStateFlow()

    private val _isConnected = MutableStateFlow(obdReader.isConnected())
    val isConnected = _isConnected.asStateFlow()

    private val _reportData = MutableStateFlow(PreSaleReportData(sessionId = sessionId))
    val reportData = _reportData.asStateFlow()

    init {
        val existingSession = prefs.getPresaleSession(sessionId)
        if (existingSession != null) {
            _reportData.value = existingSession.reportData
            _currentStepIndex.value = existingSession.stepIndex
            _maxStepIndexReached.value = existingSession.maxStepIndexReached
        } else if (targetSessionId == null && prefs.hasPresaleSession) {
            prefs.presaleReportData?.let { savedData ->
                _reportData.value = savedData
            }
            _currentStepIndex.value = prefs.presaleStepIndex
            _maxStepIndexReached.value = prefs.presaleMaxStepIndex
        } else {
            _reportData.value = PreSaleReportData(sessionId = sessionId)
            autoSaveSession()
        }

        viewModelScope.launch {
            obdReader.events.collect { event ->
                when (event) {
                    is KmpObdReader.ObdEvent.Connected -> _isConnected.value = true
                    is KmpObdReader.ObdEvent.Disconnected -> _isConnected.value = false
                    else -> {}
                }
            }
        }
    }

    private fun autoSaveSession() {
        val session = PreSaleSessionData(
            sessionId = sessionId,
            reportData = _reportData.value,
            stepIndex = _currentStepIndex.value,
            maxStepIndexReached = _maxStepIndexReached.value,
            updatedAt = PlatformUtils.currentTimeMillis()
        )
        prefs.savePresaleSession(session)
    }

    fun updateVinData(data: VinReportData) {
        _reportData.update { it.copy(vinInfo = data) }
        autoSaveSession()
    }

    fun updateManualVinAnalysis(result: AnalysisResultData) {
        _reportData.update { it.copy(manualVinAnalysis = result) }
        autoSaveSession()
    }

    fun updateObdVinMatchAnalysis(result: AnalysisResultData) {
        _reportData.update { it.copy(obdVinMatchAnalysis = result) }
        autoSaveSession()
    }

    fun resetToVinScanKeepPhotos() {
        val photos = _reportData.value.visualPhotos
        _reportData.value = PreSaleReportData(
            sessionId = sessionId,
            visualPhotos = photos
        )
        _currentStepIndex.value = 0
        _maxStepIndexReached.value = 0
        autoSaveSession()
    }

    fun updatePhotos(photos: List<PhotoReportData>) {
        _reportData.update { it.copy(visualPhotos = photos) }
        autoSaveSession()
    }

    fun updateDtcData(data: DtcReportData) {
        _reportData.update { it.copy(dtcScan = data) }
        autoSaveSession()
    }

    fun updateMultiAnalysis(type: AnalysisType, result: AnalysisResultData) {
        _reportData.update { current ->
            val newMap = current.multiAnalysis + (type to result)
            current.copy(multiAnalysis = newMap)
        }
        autoSaveSession()
    }

    fun updateDynamicCold(type: ColdAnalysisType, result: AnalysisResultData) {
        _reportData.update { current ->
            val newMap = current.dynamicCold + (type to result)
            current.copy(dynamicCold = newMap)
        }
        autoSaveSession()
    }

    fun updateDynamicHotStationary(type: StationaryHotAnalysisType, result: AnalysisResultData) {
        _reportData.update { current ->
            val newMap = current.dynamicHotStationary + (type to result)
            current.copy(dynamicHotStationary = newMap)
        }
        autoSaveSession()
    }

    fun updateDynamicHotMotion(type: MotionAnalysisType, result: AnalysisResultData) {
        _reportData.update { current ->
            val newMap = current.dynamicHotMotion + (type to result)
            current.copy(dynamicHotMotion = newMap)
        }
        autoSaveSession()
    }

    fun nextStep() {
        if (_currentStepIndex.value < PreSaleStep.entries.size - 1) {
            val nextIdx = _currentStepIndex.value + 1
            _currentStepIndex.value = nextIdx
            _maxStepIndexReached.value = maxOf(_maxStepIndexReached.value, nextIdx)
            autoSaveSession()
        }
    }

    fun previousStep() {
        if (_currentStepIndex.value > 0) {
            _currentStepIndex.value -= 1
            autoSaveSession()
        }
    }

    fun cancelAndClearSession() {
        prefs.deletePresaleSession(sessionId)
    }

    fun getCurrentStep(): PreSaleStep {
        return PreSaleStep.fromGlobalIndex(_currentStepIndex.value)
    }
}
