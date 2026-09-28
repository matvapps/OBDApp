package com.matvappstudio.brrrum.presentation.features.ai_agent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ai_agent_analysis_error
import brrrum.composeapp.generated.resources.ai_agent_analysis_interrupted
import brrrum.composeapp.generated.resources.ai_agent_analysis_stopped
import brrrum.composeapp.generated.resources.ai_agent_connection_lost
import brrrum.composeapp.generated.resources.ai_agent_dtc_none_found
import brrrum.composeapp.generated.resources.ai_agent_dtc_none_found_short
import brrrum.composeapp.generated.resources.analysis_summary_all_sensors
import brrrum.composeapp.generated.resources.analysis_summary_dtc_codes
import brrrum.composeapp.generated.resources.analysis_summary_pids
import brrrum.composeapp.generated.resources.analysis_summary_with_time
import brrrum.composeapp.generated.resources.btn_start_over
import brrrum.composeapp.generated.resources.car_label_default
import brrrum.composeapp.generated.resources.duration_min_format
import brrrum.composeapp.generated.resources.duration_sec_format
import brrrum.composeapp.generated.resources.ic_dvig
import brrrum.composeapp.generated.resources.ic_electro
import brrrum.composeapp.generated.resources.ic_kuzov
import brrrum.composeapp.generated.resources.ic_shasi
import brrrum.composeapp.generated.resources.ic_zaglush
import brrrum.composeapp.generated.resources.label_at_date
import brrrum.composeapp.generated.resources.label_chosen_car
import brrrum.composeapp.generated.resources.label_for_pids
import brrrum.composeapp.generated.resources.label_freeze_frame_included
import brrrum.composeapp.generated.resources.label_history
import brrrum.composeapp.generated.resources.label_start_analysis
import brrrum.composeapp.generated.resources.label_with_dtc
import brrrum.composeapp.generated.resources.label_with_time
import brrrum.composeapp.generated.resources.msg_no_history_found_for_car
import brrrum.composeapp.generated.resources.msg_test_car_sessions_not_found
import brrrum.composeapp.generated.resources.no_data_available
import brrrum.composeapp.generated.resources.nothing_selected
import com.matvappstudio.brrrum.data.local.db.dao.ChatDao
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.domain.model.AnalysisInterval
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.model.CarEntity
import com.matvappstudio.brrrum.domain.model.ChatMessage
import com.matvappstudio.brrrum.domain.model.ChatOption
import com.matvappstudio.brrrum.domain.model.ChatOptionStyle
import com.matvappstudio.brrrum.domain.model.ChatStep
import com.matvappstudio.brrrum.domain.model.ChatStepId
import com.matvappstudio.brrrum.domain.model.MessageSender
import com.matvappstudio.brrrum.domain.model.MessageStatus
import com.matvappstudio.brrrum.domain.model.SelectionItem
import com.matvappstudio.brrrum.domain.repository.CarsRepository
import com.matvappstudio.brrrum.domain.repository.FaultsRepository
import com.matvappstudio.brrrum.domain.repository.HistoryRepository
import com.matvappstudio.brrrum.domain.repository.PidsRepository
import com.matvappstudio.brrrum.obd.KmpObdReader
import com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.model.isLocalAnalysis
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.VinReportData
import com.matvappstudio.brrrum.utils.DateTimeUtils
import com.matvappstudio.brrrum.utils.PidUtility
import com.matvappstudio.brrrum.utils.PlatformUtils
import com.matvappstudio.brrrum.utils.ResourceMapper
import com.matvappstudio.brrrum.utils.ToastManager
import com.matvappstudio.brrrum.utils.ToastType
import io.github.aakira.napier.Napier
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.jetbrains.compose.resources.getString

class AiAgentViewModel(
    private val chatDao: ChatDao,
    private val obdReader: KmpObdReader,
    private val faultsRepo: FaultsRepository,
    private val pidsRepo: PidsRepository,
    private val carsRepo: CarsRepository,
    private val historyRepository: HistoryRepository,
    private val prefsRepo: PrefsRepo,
    private val analysisLauncher: AnalysisLauncher,
    private val decisionTree: AiDecisionTree
) : ViewModel() {

    private val _currentStep = MutableStateFlow<ChatStep?>(null)
    val currentStep = _currentStep.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting = _isSubmitting.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected = _isConnected.asStateFlow()

    private var selectedPids: List<String> = emptyList()
    private var selectedDtcs: List<String> = emptyList()
    private val _selectedDtcsWithFreeze = MutableStateFlow<Set<String>>(emptySet())
    val selectedDtcsWithFreeze = _selectedDtcsWithFreeze.asStateFlow()
    
    private var addFreezeDataRequested: Boolean = false
    private var currentInterval: AnalysisInterval? = null

    private val _isHistoryMode = MutableStateFlow(false)
    val isHistoryMode = _isHistoryMode.asStateFlow()

    private var selectedCarId: Long? = null
    private var selectedCarName: String? = null
    private var selectedSessionId: Long? = null
    private var selectedSessionDate: String? = null
    private var sessionSupportedPids: List<String> = emptyList()
    private var sessionHistoryPids: Set<String> = emptySet()

    private val _liveRpm = MutableStateFlow(0f)
    val isEngineRunning: StateFlow<Boolean> = _liveRpm
        .map { it > 450f }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val _liveCoolantTemp = MutableStateFlow(0f)
    val liveCoolantTemp: StateFlow<Float> = _liveCoolantTemp.asStateFlow()

    private val _analysisSummary = MutableStateFlow("")
    val analysisSummary = _analysisSummary.asStateFlow()
    
    private var currentWorkflow: AnalysisWorkflow? = null
    private val workflowQueue = mutableListOf<ChatStepId>()
    private val stepStack = mutableListOf<ChatStepId>()
    private var isTransitioningStep = false
    private var isAnalysisStarted = false

    private val detectedFaults = mutableSetOf<String>()
    private val faultsMutex = Mutex()
    private var lastFetchedFaults: List<SelectionItem> = emptyList()
    
    private var lastMessageTimestamp: Long = 0
    private val _isBackVisible = MutableStateFlow(false)
    val isBackVisible = _isBackVisible.asStateFlow()

    private val _scrollToMessageId = MutableSharedFlow<Long>(replay = 0)
    val scrollToMessageId = _scrollToMessageId.asSharedFlow()

    private val _openVinScanEvent = MutableSharedFlow<Unit>(replay = 0)
    val openVinScanEvent = _openVinScanEvent.asSharedFlow()

    fun triggerVinScan() {
        viewModelScope.launch {
            _openVinScanEvent.emit(Unit)
        }
    }

    fun onVinScanned(data: VinReportData) {
        viewModelScope.launch {
            val details = buildString {
                append("VIN: ").append(data.vin)
                if (!data.brand.isNullOrBlank()) append("\nMake: ").append(data.brand)
                if (!data.model.isNullOrBlank()) append("\nModel: ").append(data.model)
                if (!data.year.isNullOrBlank()) append("\nYear: ").append(data.year)
            }
            insertMessage(
                ChatMessage(
                    sender = MessageSender.AGENT,
                    status = MessageStatus.COMPLETED,
                    analysisType = AnalysisWorkflow.VIN,
                    text = details,
                    stepId = ChatStepId.LIST_ANALYSIS
                )
            )
        }
    }

    val chatMessages: StateFlow<List<ChatMessage>> = chatDao.getAllMessages()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val hasHistory: StateFlow<Boolean> = historyRepository.hasAnyHistory()
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    init {
        viewModelScope.launch {
            try {
                _isLoading.value = false
                val messages = chatDao.getAllMessages().first()
                restoreWorkflowFromMessages(messages)
                
                // Immediately check for supported PIDs if already connected
                if (obdReader.isConnected()) {
                    refreshDecisionTree()
                }

            } catch (e: Exception) {
                _isLoading.value = false
                if (_currentStep.value == null) {
                    moveToStep(ChatStepId.LIST_ANALYSIS)
                }
            }
        }

        observeObd()
        observeConnection()
        observeSupportedPids()
        observeAnalysisCompletion()
    }

    private fun observeAnalysisCompletion() {
        viewModelScope.launch {
            var activeAnalysisId: Long? = null

            chatMessages.collect { messages ->
                val activeAnalysis = messages.firstOrNull {
                    it.sender == MessageSender.AGENT && it.status == MessageStatus.ANALYZING &&
                        it.analysisType != null
                }

                if (activeAnalysis != null) {
                    activeAnalysisId = activeAnalysis.id
                    return@collect
                }

                val completedAnalysis = activeAnalysisId?.let { id ->
                    messages.firstOrNull {
                        it.id == id &&
                            it.sender == MessageSender.AGENT &&
                            (it.status == MessageStatus.COMPLETED || it.status == MessageStatus.FAILED)
                    }
                }

                if (completedAnalysis != null &&
                    _currentStep.value?.id != ChatStepId.CONFIRM_ANALYSIS
                ) {
                    resetWorkflow()
                    moveToStep(ChatStepId.LIST_ANALYSIS, addPrompt = false)
                }

                activeAnalysisId = null
            }
        }
    }

    private fun observeObd() {
        viewModelScope.launch {
            obdReader.data.collect { data ->
                when (data) {
                    is KmpObdReader.ObdData.Faults -> {
                        val codes = data.codes.map { it.first }
                        faultsMutex.withLock {
                            detectedFaults.addAll(codes)
                        }
                    }
                    is KmpObdReader.ObdData.SupportedPids -> {
                        refreshDecisionTree()
                    }
                    is KmpObdReader.ObdData.PidValue -> {
                        val currentStepId = _currentStep.value?.id
                        val numVal = data.value.replace(Regex("[^0-9.-]"), "").toFloatOrNull() ?: 0f
                        val rawPid = data.pid.uppercase()
                        val pidCode = if (rawPid.length == 2) "01$rawPid" else rawPid

                        if (pidCode == "010C") {
                            _liveRpm.value = numVal
                            Napier.d("AiAgentViewModel: OBD RPM received: $numVal, currentStep = $currentStepId")
                            if (currentStepId == ChatStepId.START_ENGINE && numVal > 450f) {
                                Napier.i("AiAgentViewModel: Engine start detected ($numVal RPM)! Moving to next step.")
                                viewModelScope.launch { moveToNextStep() }
                            }
                        } else if (pidCode == "0105") {
                            _liveCoolantTemp.value = numVal
                            Napier.d("AiAgentViewModel: OBD Temp received: $numVal, currentStep = $currentStepId")
                            if (currentStepId == ChatStepId.WAIT_FOR_TEMP && numVal >= 70f) {
                                Napier.i("AiAgentViewModel: Engine warmed up ($numVal°C)! Moving to next step.")
                                viewModelScope.launch { moveToNextStep() }
                            }
                        }
                    }
                    else -> {}
                }
            }
        }

        viewModelScope.launch {
            obdReader.events.collect { event ->
                if (event is KmpObdReader.ObdEvent.ScanningState && !event.isScanning) {
                    val current = _currentStep.value
                    if (current?.id == ChatStepId.DTC_FETCHING) {
                        showDtcSelection()
                    }
                }
            }
        }
    }

    private suspend fun showCarSelection() {
        try {
            carsRepo.getAllCars().first().let { cars ->
            val options = mutableListOf<ChatOption>()
//            // Always add Test Car
//            options.add(ChatOption(id = "test_car", text = "Test Car", style = ChatOptionStyle.Card))
            
            // Add Default Car
            val defaultCar = prefsRepo.defaultCar ?: CarEntity.DEFAULT
            options.add(ChatOption(
                id = defaultCar.id.toString(), 
                text = defaultCar.name, 
                textRes = if (defaultCar.isBaseCar()) Res.string.car_label_default else null,
                style = ChatOptionStyle.Card
            ))

            options.addAll(cars.map { car ->
                ChatOption(id = car.id.toString(), text = car.name, style = ChatOptionStyle.Card)
            })
            
            moveToStep(ChatStepId.CAR_SELECTION)
                _currentStep.value = _currentStep.value?.copy(options = options)
            }
        } catch (e: Exception) {
            Napier.e("AiAgentViewModel: Failed to load car selection", e)
            ToastManager.show(getString(Res.string.ai_agent_analysis_error), ToastType.ERROR)
        }
    }

    private suspend fun showSessionSelection() {
        val carId = selectedCarId ?: return
        val lang = prefsRepo.language
        historyRepository.getSessionsForCar(carId).first().let { sessions ->
            val options = sessions.map { session ->
                val date = DateTimeUtils.formatDate(session.startTime, lang)
                val time = DateTimeUtils.formatTime(session.startTime, false, lang)
                ChatOption(id = session.id.toString(), text = "$date $time", style = ChatOptionStyle.Card)
            }
            moveToStep(ChatStepId.SESSION_SELECTION)
            _currentStep.value = _currentStep.value?.copy(options = options)
        }
    }

    private fun showDtcSelection(skipMove: Boolean = false) {
        viewModelScope.launch {
            try {
                val items = if (_isHistoryMode.value) {
                val sessionId = selectedSessionId ?: return@launch
                historyRepository.getFaultsForSession(sessionId).first().map { faultItem ->
                    val fCode = faultItem.code
                    val icon = when(fCode.getOrNull(0)?.toString()) {
                        "P" -> Res.drawable.ic_dvig
                        "B" -> Res.drawable.ic_kuzov
                        "C" -> Res.drawable.ic_shasi
                        "U" -> Res.drawable.ic_electro
                        else -> Res.drawable.ic_zaglush
                    }
                    SelectionItem(id = fCode, text = fCode, isSupported = true, iconDrawable = icon)
                }
            } else if (detectedFaults.isNotEmpty()) {
                faultsMutex.withLock {
                    val list = detectedFaults.toList().map { dCode ->
                        val icon = when(dCode.getOrNull(0)?.toString()) {
                            "P" -> Res.drawable.ic_dvig
                            "B" -> Res.drawable.ic_kuzov
                            "C" -> Res.drawable.ic_shasi
                            "U" -> Res.drawable.ic_electro
                            else -> Res.drawable.ic_zaglush
                        }
                        SelectionItem(id = dCode, text = dCode, isSupported = true, iconDrawable = icon)
                    }
                    detectedFaults.clear()
                    list
                }
            } else {
                emptyList()
            }
            
            lastFetchedFaults = items
            if (items.isEmpty()) {
                if (!skipMove) {
                    val noneText = getString(Res.string.ai_agent_dtc_none_found)
                    if (currentWorkflow == AnalysisWorkflow.DTC) {
                        val formattedText = "[RATING: PERFECT] $noneText"
                        insertMessage(
                            ChatMessage(
                                sender = MessageSender.AGENT,
                                text = formattedText,
                                resId = Res.string.ai_agent_dtc_none_found,
                                analysisType = currentWorkflow,
                                status = MessageStatus.COMPLETED
                            )
                        )
                        resetWorkflow()
                        moveToStep(ChatStepId.LIST_ANALYSIS)
                    } else {
                        insertMessage(
                            ChatMessage(
                                sender = MessageSender.AGENT,
                                text = noneText,
                                resId = Res.string.ai_agent_dtc_none_found_short,
                                analysisType = currentWorkflow,
                                status = MessageStatus.SENT
                            )
                        )
                        selectedDtcs = emptyList()
                        moveToNextStep()
                    }
                }
                return@launch
            }
            if (!skipMove) moveToStep(ChatStepId.DTC_SELECTION)
            val current = _currentStep.value
                _currentStep.value = current?.copy(selectionItems = items)
            } catch (e: Exception) {
                Napier.e("AiAgentViewModel: Failed to load DTC selection", e)
                ToastManager.show(getString(Res.string.ai_agent_analysis_error), ToastType.ERROR)
                if (!skipMove) {
                    resetWorkflow()
                    moveToStep(ChatStepId.LIST_ANALYSIS)
                }
            }
        }
    }

    private fun observeSupportedPids() {
        viewModelScope.launch {
            // Simplified for now, observing changes in supported PIDs if KmpObdReader provides it
            // For now, we refresh when we think it's needed
        }
    }

    private fun observeConnection() {
        viewModelScope.launch {
            obdReader.connectionState.collect { deviceName ->
                val isNowConnected = deviceName != null
                if (isNowConnected) {
                    refreshDecisionTree()
                }
                _isConnected.value = isNowConnected
            }
        }
    }



    fun refreshDecisionTree() {
        val current = _currentStep.value ?: return
        val supportedPids = if (_isHistoryMode.value) sessionSupportedPids else obdReader.getSupportedPidCommands()
        _currentStep.value = decisionTree.getStep(
            current.id,
            currentWorkflow?.availableIntervals ?: emptyList(),
            supportedPids,
            historyMode = _isHistoryMode.value
        )
        if (current.id == ChatStepId.INPUT_DATA_SELECTION) {
            viewModelScope.launch { showInputDataSelection(skipMove = true) }
        }
    }

    fun handleArguments(workflowName: String?, selectedIds: List<String>?, autoStart: Boolean, goToSummary: Boolean = false, sessionId: Long? = null) {
        viewModelScope.launch {
            Napier.d("AiAgentViewModel: handleArguments: workflow=$workflowName, autoStart=$autoStart, goToSummary=$goToSummary, sessionId=$sessionId")
            if (sessionId != null) {
                _isHistoryMode.value = true
                selectedSessionId = sessionId
                // Fetch PIDs for this session to know what's supported
                historyRepository.getPidCountsForSession(sessionId).first().let { counts ->
                    sessionHistoryPids = counts.map { it.pid }.toSet()
                    sessionSupportedPids = sessionHistoryPids.toMutableList()
                    if (historyRepository.getFaultsForSession(sessionId).first().isNotEmpty()) {
                        sessionSupportedPids = sessionSupportedPids + listOf("0101", "01A6")
                    }
                }
            }

            if (workflowName != null) {
                try {
                    val workflow = AnalysisWorkflow.fromId(workflowName) ?: AnalysisWorkflow.valueOf(workflowName)
                    currentWorkflow = workflow
                    if (workflow.requiresDtc) {
                        selectedDtcs = selectedIds ?: emptyList()
                    } else {
                        selectedPids = selectedIds ?: emptyList()
                    }

                    if (autoStart) {
                        startAnalysis(workflow, selectedIds)
                                moveToStep(ChatStepId.LIST_ANALYSIS, addPrompt = false)
                    } else if (goToSummary) {
                        if (selectedIds != null) {
                            val stepId = if (workflow.requiresDtc) ChatStepId.DTC_SELECTION else ChatStepId.INPUT_DATA_SELECTION
                            val displayIds = if (workflow.requiresDtc) {
                                selectedIds.joinToString(", ")
                            } else {
                                formatPidNames(selectedIds)
                            }
                            val selectionText = if (workflow.requiresDtc) {
                                getString(Res.string.label_with_dtc, displayIds)
                            } else {
                                getString(Res.string.label_for_pids, displayIds)
                            }
                            
                            insertMessage(ChatMessage(
                                sender = MessageSender.USER,
                                text = selectionText,
                                selectedIds = selectedIds,
                                stepId = stepId
                            ))
                        }
                        updateAnalysisSummary()
                        moveToStep(ChatStepId.CONFIRM_ANALYSIS)
                        // Force update state flow immediately
                        _isLoading.value = false
                    }
                } catch (e: Exception) {
                    Napier.e("AiAgentViewModel: Failed to handle arguments", e)
                }
            }
        }
    }

    private suspend fun restoreWorkflowFromMessages(messages: List<ChatMessage>) {
        if (messages.isEmpty()) {
            moveToStep(ChatStepId.LIST_ANALYSIS)
            return
        }

        val latestAnalysis = messages.firstOrNull {
            it.sender == MessageSender.AGENT && it.analysisType != null
        }
        if (latestAnalysis != null && (latestAnalysis.status == MessageStatus.COMPLETED || latestAnalysis.status == MessageStatus.FAILED)) {
            // An analysis in this session has already finished. Do not restore setup forms.
            resetWorkflow()
            moveToStep(ChatStepId.LIST_ANALYSIS)
            return
        }

        val interrupted = messages.firstOrNull {
            it.sender == MessageSender.AGENT &&
                it.status == MessageStatus.ANALYZING &&
                it.analysisType != null
        }
        if (interrupted != null) {
            // An analysis has already been submitted. It must not restore the
            // setup form when the user re-enters the agent.
            resetWorkflow()
            moveToStep(ChatStepId.LIST_ANALYSIS)
            return
        }

        val latestResetOrAnalysisTimestamp = messages.firstOrNull {
            (it.sender == MessageSender.USER && it.optionId == "btn_start_over") ||
                (it.sender == MessageSender.AGENT && it.analysisType != null)
        }?.timestamp

        reconstructWorkflowContext(messages)
        val latestPrompt = messages.firstOrNull {
            it.sender == MessageSender.AGENT &&
                it.status == MessageStatus.SENT &&
                it.stepId != null &&
                (latestResetOrAnalysisTimestamp == null ||
                    it.timestamp > latestResetOrAnalysisTimestamp)
        }
        if (latestPrompt != null && latestPrompt.stepId != ChatStepId.LIST_ANALYSIS) {
            restoreStep(latestPrompt)
        } else {
            resetWorkflow()
            moveToStep(ChatStepId.LIST_ANALYSIS)
        }
    }

    private suspend fun reconstructWorkflowContext(
        messages: List<ChatMessage>,
        stopAtMessageId: Long? = null
    ) {
        val chronological = messages.asReversed()
        val stopIndex = chronological.indexOfLast {
            (it.sender == MessageSender.USER && (it.optionId == "btn_start_over" || it.optionId?.startsWith("analysis_") == true)) ||
                (it.sender == MessageSender.AGENT &&
                    it.analysisType != null &&
                    it.id != stopAtMessageId)
        }
        val sessionMessages = chronological.drop(stopIndex + 1)

        Napier.d("AiAgentViewModel: Reconstructing context from ${sessionMessages.size} messages")

        sessionMessages.forEach { msg ->
            // Restore workflow from message if present (saved in Agent messages)
            msg.analysisType?.let { 
                currentWorkflow = it
                if (currentInterval == null) currentInterval = it.interval
            }

            // Restore from option selection (user clicked a button)
            if (msg.optionId?.startsWith("analysis_") == true) {
                currentWorkflow = AnalysisWorkflow.fromId(msg.optionId.removePrefix("analysis_"))
                currentInterval = currentWorkflow?.interval
            }

            // Restore selections
            when (msg.stepId) {
                ChatStepId.DTC_SELECTION -> selectedDtcs = msg.selectedIds ?: emptyList()
                ChatStepId.INPUT_DATA_SELECTION -> selectedPids = msg.selectedIds ?: emptyList()
                ChatStepId.ANALYSIS_DURATION -> {
                    msg.optionId?.let { optId ->
                        AnalysisInterval.fromId(optId)?.let { currentInterval = it }
                    }
                }
                ChatStepId.LIST_ANALYSIS -> {
                    if (msg.status == MessageStatus.ANALYZING && msg.analysisType != null) {
                        currentWorkflow = msg.analysisType
                        if (msg.analysisType.requiresDtc) {
                            selectedDtcs = msg.selectedIds.orEmpty()
                        } else {
                            selectedPids = msg.selectedIds.orEmpty()
                        }
                    }
                }
                else -> {}
            }
        }

        if (currentWorkflow != null) {
            updateAnalysisSummary()
        }
    }

    private fun restoreInterruptedAnalysis(message: ChatMessage) {
        currentWorkflow = message.analysisType
        if (message.analysisType?.requiresDtc == true) {
            selectedDtcs = message.selectedIds.orEmpty()
        } else {
            selectedPids = message.selectedIds.orEmpty()
        }
        currentInterval = message.analysisType?.interval
        _currentStep.value = decisionTree.getStep(ChatStepId.INTERRUPTED_ANALYSIS)
        _isBackVisible.value = false
        viewModelScope.launch {
            val messages = chatDao.getAllMessages().first()
            val hasPrompt = messages.any {
                it.sender == MessageSender.AGENT &&
                    it.status == MessageStatus.SENT &&
                    it.stepId == ChatStepId.INTERRUPTED_ANALYSIS
            }
            if (!hasPrompt) {
                insertMessage(
                    ChatMessage(
                        sender = MessageSender.AGENT,
                        resId = Res.string.ai_agent_analysis_interrupted,
                        stepId = ChatStepId.INTERRUPTED_ANALYSIS,
                        analysisType = message.analysisType
                    )
                )
            }
        }
    }

    private fun restoreStep(lastMessage: ChatMessage) {
        if (lastMessage.status == MessageStatus.ANALYZING) {
            restoreInterruptedAnalysis(lastMessage)
            return
        }

        val stepId = lastMessage.stepId
        if (lastMessage.sender == MessageSender.AGENT && stepId != null) {
            _currentStep.value = decisionTree.getStep(
                stepId, 
                currentWorkflow?.availableIntervals ?: emptyList(),
                obdReader.getSupportedPidCommands()
            )
            
            // Trigger data loading for specific steps
            when (stepId) {
                ChatStepId.DTC_SELECTION -> showDtcSelection(skipMove = true)
                ChatStepId.INPUT_DATA_SELECTION -> viewModelScope.launch { showInputDataSelection(skipMove = true) }
                else -> {}
            }
            return
        }
        
        _currentStep.value = decisionTree.getStep(
            ChatStepId.LIST_ANALYSIS,
            supportedPids = obdReader.getSupportedPidCommands()
        )
    }

    fun onOptionSelected(option: ChatOption) {
        if (_isSubmitting.value) return
        Napier.d("AiAgent: Option selected: ${option.id} (${option.text})")
        _isSubmitting.value = true
        viewModelScope.launch {
            try {
                val optionText = resolveOptionText(option)
                if (optionText.isBlank() && option.textRes == null) {
                    ToastManager.show(getString(Res.string.nothing_selected), ToastType.INFO)
                    return@launch
                }
                val stepId = _currentStep.value?.id
                val userText = when (stepId) {
                    ChatStepId.LIST_ANALYSIS -> getString(Res.string.label_start_analysis, optionText)
                    ChatStepId.CAR_SELECTION -> getString(Res.string.label_chosen_car, optionText)
                    ChatStepId.SESSION_SELECTION -> getString(Res.string.label_at_date, optionText)
                    ChatStepId.ANALYSIS_DURATION -> getString(Res.string.label_with_time, optionText)
                    else -> optionText
                }
                insertMessage(ChatMessage(
                    sender = MessageSender.USER, 
                    text = userText,
                    resId = if (userText == optionText) option.textRes else null,
                    optionId = option.id,
                    stepId = stepId
                ))

            if (option.id == "btn_continue_analysis") {
                continueInterruptedAnalysis()
                return@launch
            }

            if (option.id == "btn_start_analysis") {
                startConfirmedAnalysis()
                return@launch
            }

            if (option.id == "btn_start_over" || option.nextStepId == ChatStepId.LIST_ANALYSIS) {
                resetWorkflow()
                moveToStep(ChatStepId.LIST_ANALYSIS)
                return@launch
            }

            if (option.id == "btn_analyze_history") {
                _isHistoryMode.value = true
                showCarSelection()
                return@launch
            }

            if (option.id == "btn_yes" && _currentStep.value?.id == ChatStepId.ASK_ADD_DTC) {
                if (_isHistoryMode.value) {
                    showDtcSelection()
                } else {
                    // Start scan for live mode
                    moveToStep(ChatStepId.DTC_FETCHING)
                    faultsMutex.withLock { detectedFaults.clear() }
                    lastFetchedFaults = emptyList()
                    obdReader.startFaultScan()
                }
                return@launch
            }

            if (option.id == "btn_scan_vin") {
                triggerVinScan()
                return@launch
            }

            if (option.id == "btn_continue_temp" || option.id == "btn_lets_go" || option.id == "btn_continue_engine") {
                moveToNextStep()
                return@launch
            }

            if (option.id == "btn_yes" && _currentStep.value?.id == ChatStepId.ASK_ADD_FREEZE_FRAME) {
                addFreezeDataRequested = true
                moveToNextStep()
                return@launch
            }
            if (option.id == "btn_no" && _currentStep.value?.id == ChatStepId.ASK_ADD_FREEZE_FRAME) {
                addFreezeDataRequested = false
                moveToNextStep()
                return@launch
            }

            if (option.id == "btn_no" && _currentStep.value?.id == ChatStepId.ASK_ADD_DTC) {
                selectedDtcs = emptyList()
                moveToNextStep()
                return@launch
            }

            if (_currentStep.value?.id == ChatStepId.LIST_ANALYSIS) {
                val workflow = AnalysisWorkflow.fromId(option.id.removePrefix("analysis_"))
                if (workflow != null) {
                    resetWorkflow()
                    currentWorkflow = workflow
                    currentInterval = workflow.interval
                    workflowQueue.clear()
                    workflowQueue.addAll(workflow.requiredSteps)
                    
                    if (_isHistoryMode.value) {
                        // History doesn't need duration selection
                        workflowQueue.remove(ChatStepId.ANALYSIS_DURATION)
                        // If it needs DTC fetching, in history we just go to selection
                        if (workflowQueue.contains(ChatStepId.DTC_FETCHING)) {
                            val index = workflowQueue.indexOf(ChatStepId.DTC_FETCHING)
                            workflowQueue[index] = ChatStepId.DTC_SELECTION
                        }
                    }
                    
                    moveToNextStep()
                    return@launch
                }
            }

                when (_currentStep.value?.id) {
                ChatStepId.CAR_SELECTION -> {
                    if (option.id == "test_car") {
                        ToastManager.show(getString(Res.string.msg_test_car_sessions_not_found), ToastType.INFO)
                        return@launch
                    }
                    val carId = option.id.toLongOrNull() ?: return@launch
                    val sessions = historyRepository.getSessionsForCar(carId).first()
                    if (sessions.isEmpty()) {
                        ToastManager.show(getString(Res.string.msg_no_history_found_for_car), ToastType.INFO)
                    } else {
                        selectedCarId = carId
                        selectedCarName = optionText
                        showSessionSelection()
                    }
                }
                ChatStepId.SESSION_SELECTION -> {
                    selectedSessionId = option.id.toLongOrNull()
                    selectedSessionDate = optionText
                    selectedSessionId?.let { id ->
                        try {
                            val counts = historyRepository.getPidCountsForSession(id).first()
                            sessionHistoryPids = counts.map { it.pid }.toSet()
                            val pids = sessionHistoryPids.toMutableList()
                            // If we have faults in this session, add virtual PIDs for DTC support
                            val faults = historyRepository.getFaultsForSession(id).first()
                            if (faults.isNotEmpty()) {
                                pids.add("0101")
                                pids.add("01A6")
                            }
                            sessionSupportedPids = pids
                        } catch (e: Exception) {
                            sessionSupportedPids = emptyList()
                        }
                    }
                    moveToStep(ChatStepId.LIST_ANALYSIS)
                }
                ChatStepId.ANALYSIS_DURATION -> {
                    val interval = AnalysisInterval.fromId(option.id)
                    if (interval != null) {
                        currentInterval = interval
                        updateAnalysisSummary()
                    }
                    moveToStep(ChatStepId.CONFIRM_ANALYSIS)
                }
                else -> {
                    option.nextStepId?.let { moveToStep(it) }
                }
                }
            } catch (e: Exception) {
                Napier.e("AiAgent: Failed to process option ${option.id}", e)
                ToastManager.show(getString(Res.string.ai_agent_analysis_error), ToastType.ERROR)
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    fun onSelectionConfirmed(selectedIds: List<String>) {
        if (_isSubmitting.value) return
        _isSubmitting.value = true
        viewModelScope.launch {
            try {
                val currentStepId = _currentStep.value?.id ?: return@launch
                if (selectedIds.isEmpty()) {
                    ToastManager.show(getString(Res.string.nothing_selected), ToastType.INFO)
                    return@launch
                }
            
            if (currentStepId == ChatStepId.DTC_SELECTION) {
                selectedDtcs = selectedIds.mapNotNull { value ->
                    value.trim().uppercase().takeIf { it.matches(Regex("[PCBU][0-9A-F]{4}")) }
                }.distinct()
                val freezeSupported = if (_isHistoryMode.value) {
                    val sessionId = selectedSessionId
                    if (sessionId != null) {
                        historyRepository.getFaultsForSession(sessionId).first()
                            .filter { it.freezeFrameData != null }
                            .map { it.code.uppercase() }
                            .toSet()
                    } else emptySet()
                } else {
                    obdReader.freezeFrameDtcs.map { it.uppercase() }.toSet()
                }
                
                _selectedDtcsWithFreeze.value = selectedDtcs.filter { freezeSupported.contains(it) }.toSet()
                
                if (_selectedDtcsWithFreeze.value.isNotEmpty()) {
                    moveToStep(ChatStepId.ASK_ADD_FREEZE_FRAME)
                    return@launch
                }
            } else {
                selectedPids = selectedIds.map(String::trim).filter(String::isNotEmpty).distinct()
            }

            val resId = if (currentStepId == ChatStepId.DTC_SELECTION) Res.string.analysis_summary_dtc_codes else Res.string.analysis_summary_pids
// ... (rest of the function)

            val normalizedIds = if (currentStepId == ChatStepId.DTC_SELECTION) selectedDtcs else selectedPids
            if (normalizedIds.isEmpty()) {
                ToastManager.show(getString(Res.string.nothing_selected), ToastType.INFO)
                return@launch
            }
            insertMessage(ChatMessage(
                sender = MessageSender.USER,
                text = if (currentStepId == ChatStepId.DTC_SELECTION) {
                    getString(Res.string.label_with_dtc, normalizedIds.joinToString(", "))
                } else {
                    getString(Res.string.label_for_pids, formatPidNames(normalizedIds))
                },
                selectedIds = normalizedIds,
                stepId = currentStepId
            ))

            updateAnalysisSummary()
                moveToNextStep()
            } catch (e: Exception) {
                Napier.e("AiAgent: Failed to confirm selection", e)
                ToastManager.show(getString(Res.string.ai_agent_analysis_error), ToastType.ERROR)
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    private suspend fun moveToNextStep() {
        Napier.d("AiAgentViewModel: moveToNextStep called. workflowQueue = $workflowQueue, currentWorkflow = $currentWorkflow, isAnalysisStarted = $isAnalysisStarted, isTransitioningStep = $isTransitioningStep")
        if (isTransitioningStep) return
        isTransitioningStep = true
        try {
            val nextId = workflowQueue.removeFirstOrNull()
            Napier.d("AiAgentViewModel: nextId = $nextId")
            if (nextId != null) {
                when (nextId) {
                    ChatStepId.DTC_FETCHING -> {
                        if (_isHistoryMode.value) {
                            showDtcSelection()
                        } else {
                            moveToStep(ChatStepId.DTC_FETCHING)
                            faultsMutex.withLock { detectedFaults.clear() }
                            obdReader.startFaultScan()
                        }
                    }
                    ChatStepId.DTC_SELECTION -> showDtcSelection()
                    ChatStepId.INPUT_DATA_SELECTION -> showInputDataSelection()
                    ChatStepId.START_ENGINE -> {
                        moveToStep(ChatStepId.START_ENGINE)
                    }
                    ChatStepId.WAIT_FOR_TEMP -> {
                        moveToStep(ChatStepId.WAIT_FOR_TEMP)
                    }
                    else -> moveToStep(nextId)
                }
            } else {
                Napier.d("AiAgentViewModel: Queue is empty. isAnalysisStarted = $isAnalysisStarted, currentWorkflow = $currentWorkflow")
                if (isAnalysisStarted || _currentStep.value?.id == ChatStepId.CONFIRM_ANALYSIS) return
                val workflow = currentWorkflow
                Napier.d("AiAgentViewModel: workflow = $workflow, isLocal = ${workflow?.isLocalAnalysis()}")
                moveToStep(ChatStepId.CONFIRM_ANALYSIS)
            }
        } finally {
            isTransitioningStep = false
        }
    }

    private suspend fun showInputDataSelection(skipMove: Boolean = false) {
        val availablePids = if (_isHistoryMode.value) {
            sessionHistoryPids
        } else {
            obdReader.getSupportedPidCommands().toSet()
        }
        try {
            pidsRepo.getPids().first().let { allPids ->
            val pidsToShow = if (_isHistoryMode.value) {
                allPids.filter { it.pidCode in availablePids }
            } else {
                allPids
            }
            val selectionItems = pidsToShow.map { pid ->
                val pidDimension = pid.getUnitLabel(true)
                val title = (if (pid.name.isNullOrBlank()) pid.shortName else pid.name) +
                        (if (pidDimension.isNotBlank()) " ($pidDimension)" else "")
                SelectionItem(
                    id = pid.pidCode, 
                    text = title, 
                    isSupported = _isHistoryMode.value || pid.pidCode in availablePids,
                    iconDrawable = PidUtility.getDeviceIconBy(pid.pidCode)
                )
            }.sortedByDescending { it.isSupported }
            
            if (!skipMove) moveToStep(ChatStepId.INPUT_DATA_SELECTION)
                if (selectionItems.isEmpty()) {
                    ToastManager.show(getString(Res.string.no_data_available), ToastType.ERROR)
                    if (!skipMove) {
                        resetWorkflow()
                        moveToStep(ChatStepId.LIST_ANALYSIS)
                    }
                } else {
                    _currentStep.value = _currentStep.value?.copy(selectionItems = selectionItems)
                }
            }
        } catch (e: Exception) {
            Napier.e("AiAgentViewModel: Failed to load PID selection", e)
            ToastManager.show(getString(Res.string.ai_agent_analysis_error), ToastType.ERROR)
        }
    }

    private suspend fun moveToStep(
        stepId: ChatStepId,
        addToHistory: Boolean = true,
        addPrompt: Boolean = true
    ) {
        when (stepId) {
            ChatStepId.START_ENGINE -> obdReader.setDynamicPids(listOf("010C"))
            ChatStepId.WAIT_FOR_TEMP -> obdReader.setDynamicPids(listOf("0105"))
            else -> obdReader.setDynamicPids(emptyList())
        }

        val currentStepValue = _currentStep.value
        val supportedPids = if (_isHistoryMode.value) sessionSupportedPids else obdReader.getSupportedPidCommands()
        val step = decisionTree.getStep(
            stepId, 
            currentWorkflow?.availableIntervals ?: emptyList(),
            supportedPids,
            historyMode = _isHistoryMode.value
        )
        val currentId = currentStepValue?.id

        if (stepId == ChatStepId.LIST_ANALYSIS && !_isHistoryMode.value) {
            stepStack.clear()
        } else if (addToHistory && currentStepValue != null && currentId != null) {
            if (currentStepValue.isInteractive && currentId != stepId && stepStack.lastOrNull() != currentId) {
                stepStack.add(currentId)
            }
        }
        
        _isBackVisible.value = stepStack.isNotEmpty() || _isHistoryMode.value
        _currentStep.value = step

        if (stepId == ChatStepId.LIST_ANALYSIS) return

        if (!addPrompt) return

        if (stepId == ChatStepId.CONFIRM_ANALYSIS) {
            updateAnalysisSummary()
            val summaryText = _analysisSummary.value
            if (summaryText.isNotBlank()) {
                insertMessage(
                    ChatMessage(
                        sender = MessageSender.AGENT,
                        text = summaryText,
                        resId = null,
                        stepId = stepId,
                        analysisType = currentWorkflow
                    )
                )
            }
            viewModelScope.launch {
                delay(300)
                startConfirmedAnalysis(fromInternal = true)
            }
            return
        }

        val messageRes = if (stepId == ChatStepId.LIST_ANALYSIS) {
            null
        } else {
            step.messageRes
        }

        val fallbackText = if (messageRes == null) {
            step.message
        } else {
            ""
        }
        if (messageRes == null && fallbackText.isBlank()) return

        val existingPrompt = chatDao.getAllMessages().first().firstOrNull {
            it.sender == MessageSender.AGENT &&
                it.status == MessageStatus.SENT &&
                it.stepId == stepId &&
                it.resId?.key == messageRes?.key &&
                (messageRes != null || it.text == fallbackText)
        }
        if (existingPrompt != null) return

        insertMessage(
            ChatMessage(
                sender = MessageSender.AGENT,
                text = fallbackText,
                resId = messageRes,
                stepId = stepId,
                analysisType = null
            )
        )
    }

    private fun resetWorkflow() {
        obdReader.setDynamicPids(emptyList())
        isAnalysisStarted = false
        currentWorkflow = null
        currentInterval = null
        selectedPids = emptyList()
        selectedDtcs = emptyList()
        workflowQueue.clear()
        stepStack.clear()
        _isBackVisible.value = false
        _analysisSummary.value = ""
        _isHistoryMode.value = false
        selectedCarId = null
        selectedCarName = null
        selectedSessionId = null
        selectedSessionDate = null
        sessionSupportedPids = emptyList()
        sessionHistoryPids = emptySet()
    }

    private fun continueInterruptedAnalysis() {
        viewModelScope.launch {
            val messages = chatMessages.value
            val interruptedMessage = messages.find { it.status == MessageStatus.ANALYZING } ?: return@launch

            val workflow = interruptedMessage.analysisType ?: return@launch
            val duration = if (interruptedMessage.duration > 0) interruptedMessage.duration else 10000L

            analysisLauncher.executeAnalysis(interruptedMessage.id, workflow, interruptedMessage.selectedIds, duration)
            moveToStep(ChatStepId.LIST_ANALYSIS, addPrompt = false)
        }
    }

    private var lastBackClickTime: Long = 0

    fun goBack() {
        val now = PlatformUtils.currentTimeMillis()
        if (now - lastBackClickTime < 700) return
        lastBackClickTime = now

        if (stepStack.isNotEmpty()) {
            val prevStepId = stepStack.removeAt(stepStack.size - 1)
            // If we are in history mode and going back to the root, reset it
            if (prevStepId == ChatStepId.LIST_ANALYSIS && _isHistoryMode.value) {
                resetWorkflow()
            }
            viewModelScope.launch {
                moveToStep(prevStepId, addToHistory = false)
            }
        } else if (_isHistoryMode.value) {
            resetWorkflow()
            viewModelScope.launch {
                moveToStep(ChatStepId.LIST_ANALYSIS)
            }
        }
    }

    fun startOver() {
        if (_isSubmitting.value) return
        viewModelScope.launch {
//            chatDao.clearHistory()
            resetWorkflow()
            insertMessage(
                ChatMessage(
                    sender = MessageSender.USER,
                    text = getString(Res.string.btn_start_over),
                    optionId = "btn_start_over"
                )
            )
            moveToStep(ChatStepId.LIST_ANALYSIS)
        }
    }

    fun getAnalysisSummary(): String {
        return _analysisSummary.value
    }

    private suspend fun updateAnalysisSummary() {
        val workflow = currentWorkflow ?: AnalysisWorkflow.DTC
        val title = (if (_isHistoryMode.value) getString(Res.string.label_history) else "") + getString(workflow.titleRes)

        val sb = StringBuilder()
        val analysisLabel = "Analysis"
        sb.append("$analysisLabel: $title\n")

        if (workflow != AnalysisWorkflow.DTC) {
            val sensorLabel = getString(Res.string.analysis_summary_pids)
            val pidsToDisplay = if (selectedPids.isNotEmpty()) selectedPids else workflow.requiredPids
            val params = if ((workflow == AnalysisWorkflow.FULL || pidsToDisplay.isEmpty()) && selectedPids.isEmpty()) {
                getString(Res.string.analysis_summary_all_sensors)
            } else {
                formatPidNames(pidsToDisplay)
            }
            sb.append("$sensorLabel: $params\n")
            
            val currentInt = currentInterval
            val timeStr = if (_isHistoryMode.value) "" else if (currentInt != null && currentInt != AnalysisInterval.IMMEDIATELY) {
                getDurationText(currentInt)
            } else if (workflow.interval != AnalysisInterval.IMMEDIATELY) {
                getDurationText(workflow.interval)
            } else ""
            
            if (timeStr.isNotEmpty()) {
                sb.append(getString(Res.string.analysis_summary_with_time, timeStr) + "\n")
            }
        }

        if (workflow == AnalysisWorkflow.DTC || selectedDtcs.isNotEmpty()) {
            val dtcLabel = getString(Res.string.analysis_summary_dtc_codes)
            val dtcs = if (selectedDtcs.isNotEmpty()) selectedDtcs.joinToString(", ") else getString(Res.string.analysis_summary_all_sensors)
            sb.append("$dtcLabel: $dtcs\n")
            if (addFreezeDataRequested) {
                sb.append(getString(Res.string.label_freeze_frame_included) + "\n")
            }
        }

        _analysisSummary.value = sb.toString().trim()
    }

    private suspend fun formatPidNames(pidIds: List<String>): String {
        val pidMap = pidsRepo.getPids().first().associateBy { it.pidCode }
        return pidIds.joinToString(", ") { pidId ->
            val normalizedId = if (pidId.length == 2) "01$pidId" else pidId
            val pid = pidMap[normalizedId] ?: pidMap[pidId]
            pid?.shortName?.takeIf { it.isNotBlank() }
                ?: pid?.name?.takeIf { it.isNotBlank() }
                ?: pidId
        }
    }



    private suspend fun getDurationText(interval: AnalysisInterval): String {
        val seconds = interval.toMillis() / 1000
        return if (seconds >= 60) {
            getString(Res.string.duration_min_format, (seconds / 60).toInt())
        } else {
            getString(Res.string.duration_sec_format, seconds.toInt())
        }
    }

    fun startConfirmedAnalysis(fromInternal: Boolean = false) {
        if (!fromInternal && _isSubmitting.value) return
        if (isAnalysisStarted) return
        if (!_isHistoryMode.value && !_isConnected.value) {
            viewModelScope.launch {
                ToastManager.show(getString(Res.string.ai_agent_connection_lost), ToastType.ERROR)
            }
            return
        }
        isAnalysisStarted = true
        val workflow = currentWorkflow ?: AnalysisWorkflow.DTC
        val duration = currentInterval?.toMillis() ?: workflow.interval.toMillis()
        
        Napier.d("AiAgent: Starting analysis: $workflow, duration: $duration")
        _isSubmitting.value = true
        viewModelScope.launch {
            try {
                val allSelectedIds = (selectedPids + selectedDtcs).distinct()
                startAnalysis(workflow, allSelectedIds, duration, selectedSessionId, addFreezeDataRequested)
            } catch (e: Exception) {
                isAnalysisStarted = false
                Napier.e("AiAgent: Failed to start analysis", e)
                ToastManager.show(getString(Res.string.ai_agent_analysis_error), ToastType.ERROR)
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    private suspend fun resolveCarName(): String? {
        if (!selectedCarName.isNullOrBlank()) return selectedCarName
        val carId = prefsRepo.selectedCarId
        val car = if (carId != -1L) {
            carsRepo.getCarById(carId).first()
        } else {
            prefsRepo.defaultCar
        }
        return car?.name?.takeIf { it.isNotBlank() }
            ?: car?.let { if (it.make.isNotBlank() || it.model.isNotBlank()) "${it.make} ${it.model}".trim() else null }
    }

    private fun startAnalysis(workflow: AnalysisWorkflow, selectedIds: List<String>? = null, customDuration: Long? = null, sessionId: Long? = null, includeFreeze: Boolean = false) {
        viewModelScope.launch {
            _currentStep.value = null
            val idsToUse = selectedIds ?: (selectedPids + selectedDtcs).distinct()
            val duration = if (sessionId != null) 0L else (customDuration ?: workflow.interval.toMillis())
            val carName = resolveCarName()
            
            val agentMessageId = insertMessage(
                ChatMessage(
                    sender = MessageSender.AGENT,
                    status = MessageStatus.ANALYZING,
                    selectedIds = idsToUse,
                    analysisType = workflow,
                    stepId = null,
                    duration = duration,
                    carName = carName
                )
            )
            analysisLauncher.executeAnalysis(agentMessageId, workflow, idsToUse, duration, sessionId, includeFreeze)
            selectedPids = emptyList()
            selectedDtcs = emptyList()
            addFreezeDataRequested = false
        }
    }

    fun stopAnalysis(messageId: Long) {
        viewModelScope.launch {
            analysisLauncher.stopAnalysis(messageId)
            val msg = chatDao.getMessageById(messageId)
            if (msg != null) {
                chatDao.insertMessage(msg.copy(
                    status = MessageStatus.FAILED,
                    text = getString(Res.string.ai_agent_analysis_stopped),
                    progress = 0,
                    remainingTime = 0
                ))
            }
        }
    }

    fun retryAnalysis(messageId: Long) {
        if (_isSubmitting.value) return
        _isSubmitting.value = true
        viewModelScope.launch {
            try {
                val failed = chatDao.getMessageById(messageId)
                val workflow = failed?.analysisType
                if (failed == null || failed.status != MessageStatus.FAILED || workflow == null) {
                    ToastManager.show(getString(Res.string.ai_agent_analysis_error), ToastType.ERROR)
                    return@launch
                }
                val retryId = insertMessage(
                    ChatMessage(
                        sender = MessageSender.AGENT,
                        status = MessageStatus.ANALYZING,
                        selectedIds = failed.selectedIds,
                        analysisType = workflow,
                        stepId = ChatStepId.LIST_ANALYSIS,
                        duration = failed.duration.takeIf { it > 0 } ?: workflow.interval.toMillis()
                    )
                )
                analysisLauncher.executeAnalysis(
                    retryId,
                    workflow,
                    failed.selectedIds,
                    failed.duration.takeIf { it > 0 } ?: workflow.interval.toMillis()
                )
            } catch (e: Exception) {
                Napier.e("AiAgent: Failed to retry analysis", e)
                ToastManager.show(getString(Res.string.ai_agent_analysis_error), ToastType.ERROR)
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    fun selectedIdsForStep(stepId: ChatStepId): List<String> {
        return when (stepId) {
            ChatStepId.DTC_SELECTION -> selectedDtcs
            ChatStepId.INPUT_DATA_SELECTION -> selectedPids
            else -> emptyList()
        }
    }

    private suspend fun insertMessage(message: ChatMessage): Long {
        Napier.d("AiAgent: insertMessage called with sender=${message.sender}, text='${message.text}', resId=${message.resId}, stepId=${message.stepId}, analysisType=${message.analysisType}")
        if (
            (message.sender == MessageSender.USER || message.sender == MessageSender.AGENT) &&
            message.text.isBlank() &&
            message.resId == null &&
            message.selectedIds.isNullOrEmpty() &&
            message.analysisType == null
        ) {
            Napier.d("AiAgent: insertMessage rejected empty message from ${message.sender}")
            return 0L
        }

        val now = PlatformUtils.currentTimeMillis()
        val timestamp = if (now <= lastMessageTimestamp) lastMessageTimestamp + 1 else now
        lastMessageTimestamp = timestamp

        val lastInDb = chatDao.getLastMessage()
        if (lastInDb == null || !isSameDay(lastInDb.timestamp, timestamp)) {
            val dateText = DateTimeUtils.formatDate(timestamp, prefsRepo.language)
            chatDao.insertMessage(ChatMessage(sender = MessageSender.SYSTEM, text = dateText, timestamp = timestamp - 1))
        }

        return chatDao.insertMessage(message.copy(timestamp = timestamp))
    }

    private fun isSameDay(t1: Long, t2: Long): Boolean {
        return DateTimeUtils.formatDate(t1, "en") == DateTimeUtils.formatDate(t2, "en")
    }

    private suspend fun resolveOptionText(option: ChatOption): String {
        if (option.text.isNotBlank()) return option.text.trim()
        option.textRes?.let { return getString(it) }
        ResourceMapper.fromKey(option.id)?.let { return getString(it) }
        return ""
    }

    fun clearHistory() {
        viewModelScope.launch {
            chatDao.clearHistory()
            resetWorkflow()
            moveToStep(ChatStepId.LIST_ANALYSIS)
        }
    }
}
