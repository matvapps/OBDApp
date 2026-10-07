package com.matvappstudio.brrrum.presentation.features.ai_agent

import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ai_agent_analysis_error
import brrrum.composeapp.generated.resources.ai_agent_analysis_stopped
import brrrum.composeapp.generated.resources.ai_agent_connection_lost
import brrrum.composeapp.generated.resources.analysis_ai_thinking
import brrrum.composeapp.generated.resources.analysis_collecting_data
import brrrum.composeapp.generated.resources.analysis_completed_success
import brrrum.composeapp.generated.resources.eval_anti_scam_no_recent_reset
import brrrum.composeapp.generated.resources.eval_anti_scam_recent_reset
import brrrum.composeapp.generated.resources.eval_anti_scam_reset_now
import brrrum.composeapp.generated.resources.eval_anti_scam_skipped
import brrrum.composeapp.generated.resources.eval_atmospheric_aligned
import brrrum.composeapp.generated.resources.eval_atmospheric_error
import brrrum.composeapp.generated.resources.eval_atmospheric_skipped
import brrrum.composeapp.generated.resources.eval_atmospheric_small_diff
import brrrum.composeapp.generated.resources.eval_battery_critical
import brrrum.composeapp.generated.resources.eval_battery_excellent
import brrrum.composeapp.generated.resources.eval_battery_low
import brrrum.composeapp.generated.resources.eval_battery_timeout
import brrrum.composeapp.generated.resources.eval_can_limited
import brrrum.composeapp.generated.resources.eval_can_stable
import brrrum.composeapp.generated.resources.eval_catalyst_error
import brrrum.composeapp.generated.resources.eval_catalyst_skipped
import brrrum.composeapp.generated.resources.eval_catalyst_success
import brrrum.composeapp.generated.resources.eval_catalyst_warning
import brrrum.composeapp.generated.resources.eval_dpf_error
import brrrum.composeapp.generated.resources.eval_dpf_skipped
import brrrum.composeapp.generated.resources.eval_dpf_success
import brrrum.composeapp.generated.resources.eval_dpf_warning
import brrrum.composeapp.generated.resources.eval_generator_critical
import brrrum.composeapp.generated.resources.eval_generator_ok
import brrrum.composeapp.generated.resources.eval_generator_significant
import brrrum.composeapp.generated.resources.eval_idle_critical_high
import brrrum.composeapp.generated.resources.eval_idle_high
import brrrum.composeapp.generated.resources.eval_idle_low
import brrrum.composeapp.generated.resources.eval_idle_ok
import brrrum.composeapp.generated.resources.eval_idle_small_fluctuation
import brrrum.composeapp.generated.resources.eval_idle_stable
import brrrum.composeapp.generated.resources.eval_idle_unstable
import brrrum.composeapp.generated.resources.eval_knock_detected
import brrrum.composeapp.generated.resources.eval_knock_none
import brrrum.composeapp.generated.resources.eval_knock_ok
import brrrum.composeapp.generated.resources.eval_knock_skipped
import brrrum.composeapp.generated.resources.eval_motion_boost_ok
import brrrum.composeapp.generated.resources.eval_motion_misfire_ok
import brrrum.composeapp.generated.resources.eval_motion_skipped
import brrrum.composeapp.generated.resources.eval_motion_success
import brrrum.composeapp.generated.resources.eval_motion_transmission_ok
import brrrum.composeapp.generated.resources.eval_motion_trims_ok
import brrrum.composeapp.generated.resources.eval_motion_trims_warning
import brrrum.composeapp.generated.resources.eval_secondary_air_error
import brrrum.composeapp.generated.resources.eval_secondary_air_inactive
import brrrum.composeapp.generated.resources.eval_secondary_air_ok
import brrrum.composeapp.generated.resources.eval_secondary_air_skipped
import brrrum.composeapp.generated.resources.eval_step_load_error
import brrrum.composeapp.generated.resources.eval_step_load_failed
import brrrum.composeapp.generated.resources.eval_step_load_success
import brrrum.composeapp.generated.resources.eval_step_load_warning
import brrrum.composeapp.generated.resources.eval_throttle_critical
import brrrum.composeapp.generated.resources.eval_throttle_moderate
import brrrum.composeapp.generated.resources.eval_throttle_ok
import brrrum.composeapp.generated.resources.eval_throttle_perfect
import com.matvappstudio.brrrum.data.local.db.dao.ChatDao
import com.matvappstudio.brrrum.data.local.db.dao.HistoryDao
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.data.remote.api.KmpGeminiRepo
import com.matvappstudio.brrrum.domain.model.AnalysisDataPointEntity
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.model.MessageStatus
import com.matvappstudio.brrrum.domain.model.ObdDataPointEntity
import com.matvappstudio.brrrum.domain.repository.CarsRepository
import com.matvappstudio.brrrum.domain.repository.FaultsRepository
import com.matvappstudio.brrrum.domain.repository.PidsRepository
import com.matvappstudio.brrrum.obd.KmpObdReader
import com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.model.isLocalAnalysis
import com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.runner.LocalAnalysisRunner
import com.matvappstudio.brrrum.presentation.features.ai_agent.manager.AiAgentAnalysisPromptManager
import com.matvappstudio.brrrum.presentation.features.ai_agent.manager.AiAgentHtmlChartProcessor
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisStatus
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.AnalysisResultData
import com.matvappstudio.brrrum.utils.PlatformUtils
import com.matvappstudio.brrrum.utils.ToastManager
import com.matvappstudio.brrrum.utils.ToastType
import com.matvappstudio.brrrum.utils.analytics.AnalyticsManager
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

class KmpAnalysisManager(
    private val obdReader: KmpObdReader,
    private val chatDao: ChatDao,
    private val historyDao: HistoryDao,
    private val geminiRepo: KmpGeminiRepo,
    private val pidsRepo: PidsRepository,
    private val carsRepo: CarsRepository,
    private val progressReporter: AnalysisProgressReporter,
    private val prefs: PrefsRepo,
    private val faultsRepo: FaultsRepository,
    private val localAnalysisRunner: LocalAnalysisRunner = LocalAnalysisRunner(obdReader),
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
) : AnalysisLauncher {

    private val activeJobs = mutableMapOf<Long, Job>()
    
    private val _activeAnalysisProgress = MutableStateFlow<Map<Long, Float>>(emptyMap())
    override val activeAnalysisProgress: StateFlow<List<Float>> = _activeAnalysisProgress
        .map { it.values.toList() }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    override fun executeAnalysis(
        messageId: Long, 
        workflow: AnalysisWorkflow, 
        selectedIds: List<String>?, 
        duration: Long,
        sessionId: Long?,
        includeFreezeFrame: Boolean
    ) {
        Napier.d("AnalysisManager: Executing $workflow (id: $messageId, duration: $duration ms, sessionId: $sessionId, includeFreeze: $includeFreezeFrame)")
        stopAnalysis(messageId)
        AnalyticsManager.logAnalysisOrTestStarted(workflow.name, !workflow.isLocalAnalysis())
        val job = scope.launch {
            try {
                if (workflow.isLocalAnalysis()) {
                    try {
                        val localResult = localAnalysisRunner.runLocalAnalysis(workflow)
                        val resolvedMsg = resolveEvaluatorMessage(localResult) ?: getString(Res.string.analysis_completed_success)
                        val ratingTag = when (localResult.status) {
                            AnalysisStatus.COMPLETED_ERROR -> "[RATING: CRITICAL] "
                            AnalysisStatus.COMPLETED_WARNING -> "[RATING: WARNING] "
                            AnalysisStatus.COMPLETED_SUCCESS -> "[RATING: PERFECT] "
                            else -> ""
                        }
                        val finalMsg = if (resolvedMsg.startsWith("[RATING:")) resolvedMsg else "$ratingTag$resolvedMsg"
                        chatDao.updateMessage(messageId, finalMsg, null, MessageStatus.COMPLETED)
                        chatDao.updateAnalysisProgress(messageId, 100, 0)
                        AnalyticsManager.logTestCompleted(workflow.name, localResult.status.name)
                    } finally {
                        obdReader.setExtraPids(emptyList())
                        obdReader.setDynamicPids(emptyList())
                    }
                    return@launch
                }

                if (sessionId == null) {
                    Napier.d("AnalysisManager: Starting live data collection...")
                    // If DTC workflow or FULL, start fault scan
                    if (workflow.requiresDtc) {
                        obdReader.startFaultScan()
                    }
                    collectData(messageId, workflow, selectedIds, duration, includeFreezeFrame)
                } else {
                    Napier.d("AnalysisManager: Loading data from history session $sessionId...")
                    loadFromHistory(messageId, workflow, selectedIds, sessionId, includeFreezeFrame)
                }
                
                val rawData = historyDao.getPointsForAnalysis(messageId)
                Napier.d("AnalysisManager: Data collected. Points count: ${rawData.size}")
                
                val pidMap = pidsRepo.getPids().first().associateBy { it.pidCode }
                val dataString = AnalysisDataFormatter.format(rawData, pidMap)
                Napier.v("AnalysisManager: Optimized data: $dataString")
                
                val carId = prefs.selectedCarId
                val car = if (carId != -1L) carsRepo.getCarById(carId).first() else null
                
                val aiThinkingMsg = getString(Res.string.analysis_ai_thinking)
                chatDao.updateMessage(messageId, aiThinkingMsg, null, MessageStatus.ANALYZING)
                chatDao.updateAnalysisProgress(messageId, 100, 0)
                _activeAnalysisProgress.update { it + (messageId to 1f) }
                progressReporter.showProgress(messageId, getString(workflow.titleRes), 100, aiThinkingMsg)

                val dtcCodes = mutableSetOf<String>()
                rawData.filter { it.pid == "DTC" }.forEach { dtcCodes.add(it.value) }
                rawData.filter { it.pid.startsWith("FREEZE_") }.forEach { dtcCodes.add(it.pid.removePrefix("FREEZE_")) }
                selectedIds.orEmpty().forEach { id ->
                    val clean = id.trim().uppercase()
                    if (clean.matches(Regex("[PCBU][0-9A-F]{4}"))) {
                        dtcCodes.add(clean)
                    }
                }
                val knownFaults = if (dtcCodes.isNotEmpty()) faultsRepo.getFaults(dtcCodes.toList()) else emptyList()

                val prompt = AiAgentAnalysisPromptManager.buildAnalysisPrompt(
                    workflow = workflow,
                    car = car,
                    rawData = rawData,
                    pidMap = pidMap,
                    knownFaults = knownFaults,
                    userLanguage = prefs.language,
                    selectedIds = selectedIds
                )
                
                when (val result = geminiRepo.analyze(prompt)) {
                    is KmpGeminiRepo.AnalysisResult.Success -> {
                        val resultText = AiAgentHtmlChartProcessor.processHtmlWithCharts(result.text, rawData, pidMap)
                        val finalSelectedIds = if (workflow.requiresDtc && workflow != AnalysisWorkflow.FULL) {
                            val codes = rawData.filter { it.pid == "DTC" }.map { it.value }.distinct()
                            if (codes.isEmpty()) selectedIds ?: emptyList() else codes
                        } else {
                            val allIds = selectedIds ?: rawData.map { if (it.pid == "DTC") it.value else it.pid }.distinct()
                            allIds.map { id -> pidMap[id]?.shortName ?: pidMap[id]?.name ?: id }
                        }
                        completeAnalysis(messageId, resultText, finalSelectedIds, car?.let { "${it.make} ${it.model}" })
                        progressReporter.showCompleted(messageId, getString(workflow.titleRes))
                        ToastManager.show(getString(Res.string.analysis_completed_success), ToastType.SUCCESS)
                        AnalyticsManager.logAnalysisCompleted(workflow.name, resultText.take(100), result.usageMetadata)
                    }
                    is KmpGeminiRepo.AnalysisResult.Failure -> {
                        Napier.e("AnalysisManager: Gemini analysis failed: ${result.error}")
                        val errorMsg = getString(Res.string.ai_agent_analysis_error)
                        failAnalysis(messageId, car?.let { "${it.make} ${it.model}" }, errorMsg)
                        progressReporter.showFailed(messageId, getString(workflow.titleRes), errorMsg)
                        AnalyticsManager.logAnalysisFailed(workflow.name, result.error.toString())
                    }
                }
            } catch (e: CancellationException) {
                failAnalysis(messageId, null, getString(Res.string.ai_agent_analysis_stopped))
                progressReporter.hideProgress(messageId)
                AnalyticsManager.logAnalysisInterrupted(workflow.name, e.message ?: "User cancelled")
            } catch (e: Exception) {
                val errorMsg = getString(Res.string.ai_agent_analysis_error)
                failAnalysis(messageId, null, errorMsg)
                progressReporter.showFailed(messageId, "Analysis", errorMsg)
                AnalyticsManager.logAnalysisFailed(workflow.name, e.message ?: "Unknown error")
            } finally {
                obdReader.setAdditionalPidCommands(emptyList())
            }
        }
        activeJobs[messageId] = job
    }

    private suspend fun loadFromHistory(messageId: Long, workflow: AnalysisWorkflow, selectedIds: List<String>?, sessionId: Long, includeFreezeFrame: Boolean) {
        val selectedDtcCodes = selectedIds.orEmpty().mapNotNull(::normalizeDtcCode).distinct()
        val pidsToLoad = when (workflow) {
            AnalysisWorkflow.INPUT_DATA -> selectedIds.orEmpty().filter { normalizeDtcCode(it) == null }
            else -> workflow.requiredPids
        }

        val tempPoints = historyDao.getTemporaryPointsForSession(sessionId).first()
        val isCurrentActiveSession = tempPoints.isNotEmpty()

        val allPoints = mutableListOf<AnalysisDataPointEntity>()
        if (workflow == AnalysisWorkflow.FULL) {
            val sessionPoints = if (isCurrentActiveSession) {
                tempPoints.map {
                    ObdDataPointEntity(
                        id = it.id,
                        sessionId = it.sessionId,
                        carId = it.carId,
                        pid = it.pid,
                        value = it.value,
                        formattedValue = it.formattedValue,
                        rawValue = it.rawValue,
                        timestamp = it.timestamp
                    )
                }
            } else {
                historyDao.getPointsForSession(sessionId).first()
            }
            allPoints.addAll(
                sessionPoints.map {
                    AnalysisDataPointEntity(
                        analysisId = messageId,
                        pid = it.pid,
                        value = it.value.toString(),
                        timestamp = it.timestamp
                    )
                }
            )
        } else {
            pidsToLoad.forEach { pid ->
                val fullPid = if (pid.length == 2) "01$pid" else pid
                val points = if (isCurrentActiveSession) {
                    historyDao.getTemporaryPointsForSessionAndPid(sessionId, fullPid).first().map {
                        ObdDataPointEntity(
                            id = it.id,
                            sessionId = it.sessionId,
                            carId = it.carId,
                            pid = it.pid,
                            value = it.value,
                            formattedValue = it.formattedValue,
                            rawValue = it.rawValue,
                            timestamp = it.timestamp
                        )
                    }
                } else {
                    historyDao.getPointsForSessionAndPid(sessionId, fullPid).first()
                }
                allPoints.addAll(points.map {
                    AnalysisDataPointEntity(analysisId = messageId, pid = pid, value = it.value.toString(), timestamp = it.timestamp)
                })
            }
        }

        if (workflow.requiresDtc || workflow == AnalysisWorkflow.FULL || selectedDtcCodes.isNotEmpty()) {
            val faults = historyDao.getFaultsForSession(sessionId).first()
            faults.forEach { fault ->
                val faultCode = normalizeDtcCode(fault.code) ?: return@forEach
                if (selectedDtcCodes.isEmpty() || faultCode in selectedDtcCodes) {
                    allPoints.add(AnalysisDataPointEntity(analysisId = messageId, pid = "DTC", value = faultCode, timestamp = fault.timestamp))
                    if (includeFreezeFrame && fault.freezeFrameData != null) {
                        val freezeStr = fault.freezeFrameData.entries.joinToString(",") { "${it.key}=${it.value}" }
                        allPoints.add(AnalysisDataPointEntity(analysisId = messageId, pid = "FREEZE_$faultCode", value = freezeStr, timestamp = fault.timestamp))
                    }
                }
            }
        }
        allPoints.forEach { historyDao.insertAnalysisPoint(it) }
        chatDao.updateProgress(messageId, 100)
    }

    override fun stopAnalysis(messageId: Long) {
        activeJobs[messageId]?.cancel()
        activeJobs.remove(messageId)
        _activeAnalysisProgress.update { it - messageId }
        progressReporter.hideProgress(messageId)
    }

    private suspend fun collectData(messageId: Long, workflow: AnalysisWorkflow, selectedIds: List<String>?, duration: Long, includeFreezeFrame: Boolean) = coroutineScope {
        val selectedDtcCodes = selectedIds.orEmpty().mapNotNull(::normalizeDtcCode).distinct()
        val allPids = pidsRepo.getPids().first()
        val supportedPids = obdReader.getSupportedPidCommands()
        val pidsToPollCodes = when (workflow) {
            AnalysisWorkflow.INPUT_DATA -> selectedIds.orEmpty().filter { normalizeDtcCode(it) == null }
            AnalysisWorkflow.FULL -> allPids.map { it.pidCode }.filter { supportedPids.contains(it) }
            else -> workflow.requiredPids
        }
        val pidsToPoll = allPids.filter { pidsToPollCodes.contains(it.pidCode) }
        if (pidsToPoll.isNotEmpty()) obdReader.setAdditionalPidCommands(pidsToPoll)
        
        if ((workflow.requiresDtc || selectedDtcCodes.isNotEmpty()) && selectedDtcCodes.isNotEmpty()) {
            selectedDtcCodes.forEach { code ->
                historyDao.insertAnalysisPoint(AnalysisDataPointEntity(analysisId = messageId, pid = "DTC", value = code, timestamp = PlatformUtils.currentTimeMillis()))
            }
        }
        
        val collectionTitle = getString(workflow.titleRes)
        val finalCollectingMsg = getString(Res.string.analysis_collecting_data)

        if (includeFreezeFrame && selectedDtcCodes.isNotEmpty()) {
            val freezeCodes = selectedDtcCodes.filter { code ->
                obdReader.freezeFrameDtcs.any { it.equals(code, ignoreCase = true) }
            }
            if (freezeCodes.isNotEmpty()) {
                chatDao.updateAnalysisProgress(messageId, -1, -1)
                _activeAnalysisProgress.update { it + (messageId to -1f) }
                progressReporter.showProgress(messageId, collectionTitle, -1, "Collecting Freeze Frame data...")
                freezeCodes.forEach { code ->
                    obdReader.startFreezeFrameScan(code)
                    val result = obdReader.data.first { it is KmpObdReader.ObdData.FreezeFrameData && it.dtc == code } as KmpObdReader.ObdData.FreezeFrameData
                    val freezeStr = result.pids.entries.joinToString(",") { "${it.key}=${it.value}" }
                    historyDao.insertAnalysisPoint(AnalysisDataPointEntity(analysisId = messageId, pid = "FREEZE_$code", value = freezeStr, timestamp = PlatformUtils.currentTimeMillis()))
                }
            }
        }

        val dataCollectionJob = obdReader.data.onEach { data ->
            when (data) {
                is KmpObdReader.ObdData.PidValue -> {
                    if (pidsToPollCodes.contains(data.pid)) {
                        historyDao.insertAnalysisPoint(AnalysisDataPointEntity(analysisId = messageId, pid = data.pid, value = data.value, timestamp = PlatformUtils.currentTimeMillis()))
                    }
                }
                is KmpObdReader.ObdData.Faults -> {
                    if (workflow.requiresDtc) {
                        data.codes.forEach { (code, _) ->
                            val normalizedCode = normalizeDtcCode(code) ?: return@forEach
                            if (selectedDtcCodes.isNotEmpty() && normalizedCode in selectedDtcCodes) {
                                historyDao.insertAnalysisPoint(AnalysisDataPointEntity(analysisId = messageId, pid = "DTC", value = normalizedCode, timestamp = PlatformUtils.currentTimeMillis()))
                            }
                        }
                    }
                }
                else -> {}
            }
        }.launchIn(this@coroutineScope)

        chatDao.updateMessage(messageId, finalCollectingMsg, null, MessageStatus.ANALYZING)
        if (duration > 0) {
            val totalSteps = (duration / 1000).toInt().coerceAtLeast(1)
            for (i in 1..totalSteps) {
                if (!obdReader.isConnected()) {
                    failAnalysis(messageId, null, getString(Res.string.ai_agent_connection_lost))
                    dataCollectionJob.cancel()
                    throw CancellationException("Connection lost")
                }
                delay(1000)
                val progress = (i * 99) / totalSteps
                chatDao.updateAnalysisProgress(messageId, progress, (duration - (i * 1000)).coerceAtLeast(0))
                _activeAnalysisProgress.update { it + (messageId to progress / 100f) }
                progressReporter.showProgress(messageId, collectionTitle, progress, finalCollectingMsg)
            }
        } else {
            chatDao.updateAnalysisProgress(messageId, -1, -1)
            _activeAnalysisProgress.update { it + (messageId to -1f) }
            progressReporter.showProgress(messageId, collectionTitle, -1, finalCollectingMsg)
            delay(2000) 
        }
        dataCollectionJob.cancel()
    }

    private suspend fun completeAnalysis(messageId: Long, resultText: String, selectedIds: List<String>? = null, carName: String? = null) {
        val msg = chatDao.getMessageById(messageId)
        if (msg != null) {
            chatDao.insertMessage(msg.copy(id = messageId, status = MessageStatus.COMPLETED, fullAnalysis = resultText, progress = 100, remainingTime = 0, selectedIds = selectedIds, carName = carName))
        }
        activeJobs.remove(messageId)
        _activeAnalysisProgress.update { it - messageId }
    }

    private suspend fun failAnalysis(messageId: Long, carName: String? = null, errorText: String? = null) {
        val msg = chatDao.getMessageById(messageId)
        if (msg != null) {
            val fallbackError = getString(Res.string.ai_agent_analysis_error)
            val finalError = errorText?.takeIf { it.isNotBlank() } ?: fallbackError
            chatDao.insertMessage(msg.copy(id = messageId, status = MessageStatus.FAILED, text = finalError, progress = 0, remainingTime = 0, carName = carName))
        }
        activeJobs.remove(messageId)
        _activeAnalysisProgress.update { it - messageId }
    }

    private fun normalizeDtcCode(value: String): String? {
        val normalized = value.trim().uppercase()
        return normalized.takeIf { it.matches(Regex("[PCBU][0-9A-F]{4}")) }
    }

    private suspend fun resolveEvaluatorMessage(res: AnalysisResultData): String? {
        return when (res.messageKey) {
            "eval_anti_scam_skipped" -> getString(Res.string.eval_anti_scam_skipped)
            "eval_anti_scam_reset_now" -> getString(Res.string.eval_anti_scam_reset_now)
            "eval_anti_scam_recent_reset" -> getString(Res.string.eval_anti_scam_recent_reset, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_anti_scam_no_recent_reset" -> getString(Res.string.eval_anti_scam_no_recent_reset, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_battery_excellent" -> getString(Res.string.eval_battery_excellent, res.formatArgs.getOrNull(0) ?: "")
            "eval_battery_low" -> getString(Res.string.eval_battery_low, res.formatArgs.getOrNull(0) ?: "")
            "eval_battery_critical" -> getString(Res.string.eval_battery_critical, res.formatArgs.getOrNull(0) ?: "")
            "eval_battery_timeout" -> getString(Res.string.eval_battery_timeout)
            "eval_atmospheric_skipped" -> getString(Res.string.eval_atmospheric_skipped)
            "eval_atmospheric_aligned" -> getString(Res.string.eval_atmospheric_aligned, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_atmospheric_small_diff" -> getString(Res.string.eval_atmospheric_small_diff, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_atmospheric_error" -> getString(Res.string.eval_atmospheric_error, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_can_stable" -> getString(Res.string.eval_can_stable, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_can_limited" -> getString(Res.string.eval_can_limited, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_secondary_air_skipped" -> getString(Res.string.eval_secondary_air_skipped)
            "eval_secondary_air_inactive" -> getString(Res.string.eval_secondary_air_inactive)
            "eval_secondary_air_error" -> getString(Res.string.eval_secondary_air_error)
            "eval_secondary_air_ok" -> getString(Res.string.eval_secondary_air_ok)
            "eval_throttle_ok" -> getString(Res.string.eval_throttle_ok)
            "eval_throttle_critical" -> getString(Res.string.eval_throttle_critical, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_throttle_moderate" -> getString(Res.string.eval_throttle_moderate, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_throttle_perfect" -> getString(Res.string.eval_throttle_perfect, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_generator_critical" -> getString(Res.string.eval_generator_critical, res.formatArgs.getOrNull(0) ?: "")
            "eval_generator_significant" -> getString(Res.string.eval_generator_significant, res.formatArgs.getOrNull(0) ?: "", res.formatArgs.getOrNull(1) ?: "")
            "eval_generator_ok" -> getString(Res.string.eval_generator_ok, res.formatArgs.getOrNull(0) ?: "")
            "eval_idle_ok" -> getString(Res.string.eval_idle_ok)
            "eval_idle_critical_high" -> getString(Res.string.eval_idle_critical_high, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_idle_high" -> getString(Res.string.eval_idle_high, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_idle_low" -> getString(Res.string.eval_idle_low, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_idle_unstable" -> getString(Res.string.eval_idle_unstable, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0, res.formatArgs.getOrNull(1)?.toIntOrNull() ?: 0)
            "eval_idle_small_fluctuation" -> getString(Res.string.eval_idle_small_fluctuation, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0, res.formatArgs.getOrNull(1)?.toIntOrNull() ?: 0)
            "eval_idle_stable" -> getString(Res.string.eval_idle_stable, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0, res.formatArgs.getOrNull(1)?.toIntOrNull() ?: 0)
            "eval_catalyst_skipped" -> getString(Res.string.eval_catalyst_skipped)
            "eval_catalyst_success" -> getString(Res.string.eval_catalyst_success)
            "eval_catalyst_warning" -> getString(Res.string.eval_catalyst_warning)
            "eval_catalyst_error" -> getString(Res.string.eval_catalyst_error)
            "eval_knock_skipped" -> getString(Res.string.eval_knock_skipped)
            "eval_knock_ok" -> getString(Res.string.eval_knock_ok)
            "eval_knock_detected" -> getString(Res.string.eval_knock_detected, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_knock_none" -> getString(Res.string.eval_knock_none, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_step_load_failed" -> getString(Res.string.eval_step_load_failed)
            "eval_step_load_success" -> getString(Res.string.eval_step_load_success, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_step_load_warning" -> getString(Res.string.eval_step_load_warning, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_step_load_error" -> getString(Res.string.eval_step_load_error, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_dpf_skipped" -> getString(Res.string.eval_dpf_skipped)
            "eval_dpf_success" -> getString(Res.string.eval_dpf_success, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_dpf_warning" -> getString(Res.string.eval_dpf_warning, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_dpf_error" -> getString(Res.string.eval_dpf_error, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_motion_skipped" -> getString(Res.string.eval_motion_skipped)
            "eval_motion_transmission_ok" -> getString(Res.string.eval_motion_transmission_ok)
            "eval_motion_boost_ok" -> getString(Res.string.eval_motion_boost_ok, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_motion_trims_ok" -> getString(Res.string.eval_motion_trims_ok, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_motion_trims_warning" -> getString(Res.string.eval_motion_trims_warning, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
            "eval_motion_misfire_ok" -> getString(Res.string.eval_motion_misfire_ok)
            "eval_motion_success" -> getString(Res.string.eval_motion_success)
            else -> null
        }
    }
}
