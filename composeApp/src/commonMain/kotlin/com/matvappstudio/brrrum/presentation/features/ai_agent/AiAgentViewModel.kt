package com.matvappstudio.brrrum.presentation.features.ai_agent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ai_agent_analysis_error
import brrrum.composeapp.generated.resources.ai_agent_analysis_stopped
import brrrum.composeapp.generated.resources.ai_agent_connection_lost
import brrrum.composeapp.generated.resources.ai_agent_dtc_none_found
import brrrum.composeapp.generated.resources.ai_agent_dtc_none_found_short
import brrrum.composeapp.generated.resources.analysis_summary_dtc_codes
import brrrum.composeapp.generated.resources.analysis_summary_pids
import brrrum.composeapp.generated.resources.btn_start_over
import brrrum.composeapp.generated.resources.car_label_default
import brrrum.composeapp.generated.resources.ic_dvig
import brrrum.composeapp.generated.resources.ic_electro
import brrrum.composeapp.generated.resources.ic_kuzov
import brrrum.composeapp.generated.resources.ic_shasi
import brrrum.composeapp.generated.resources.ic_zaglush
import brrrum.composeapp.generated.resources.label_at_date
import brrrum.composeapp.generated.resources.label_chosen_car
import brrrum.composeapp.generated.resources.label_for_pids
import brrrum.composeapp.generated.resources.label_start_analysis
import brrrum.composeapp.generated.resources.label_with_dtc
import brrrum.composeapp.generated.resources.label_with_time
import brrrum.composeapp.generated.resources.msg_no_history_found_for_car
import brrrum.composeapp.generated.resources.msg_test_car_sessions_not_found
import brrrum.composeapp.generated.resources.no_data_available
import brrrum.composeapp.generated.resources.nothing_selected
import brrrum.composeapp.generated.resources.token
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
import com.matvappstudio.brrrum.domain.repository.MonetizationRepository
import com.matvappstudio.brrrum.domain.repository.PidsRepository
import com.matvappstudio.brrrum.obd.KmpObdReader
import com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.model.isLocalAnalysis
import com.matvappstudio.brrrum.presentation.features.ai_agent.helpers.AiAgentHistoryRestorer
import com.matvappstudio.brrrum.presentation.features.ai_agent.helpers.AiAgentSummaryFormatter
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.PreSaleReportData
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.PreSaleSessionData
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.VinReportData
import com.matvappstudio.brrrum.utils.DateTimeUtils
import com.matvappstudio.brrrum.utils.PidUtility
import com.matvappstudio.brrrum.utils.PlatformUtils
import com.matvappstudio.brrrum.utils.ResourceMapper
import com.matvappstudio.brrrum.utils.ToastManager
import com.matvappstudio.brrrum.utils.ToastType
import io.github.aakira.napier.Napier
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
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
    private val decisionTree: AiDecisionTree,
    private val monetizationRepository: MonetizationRepository
) : ViewModel() {

    private val _showTokenInfoDialog = MutableStateFlow(false)
    val showTokenInfoDialog: StateFlow<Boolean> = _showTokenInfoDialog.asStateFlow()

    private var pendingWorkflow: AnalysisWorkflow? = null
    private var pendingOption: ChatOption? = null
    private var pendingArgs: Triple<String?, List<String>?, Boolean>? = null
    private var pendingSessionId: Long? = null
    private var isConfirmedAfterTokenDialog = false

    fun confirmTokenInfoDialog(dontShowAgain: Boolean) {
        if (dontShowAgain) {
            prefsRepo.dontShowTokenInfo = true
        }
        _showTokenInfoDialog.value = false

        pendingArgs?.let { args ->
            val (wName, sIds, aStart) = args
            val sId = pendingSessionId
            pendingArgs = null
            pendingSessionId = null
            pendingWorkflow = null
            hasHandledArguments = false
            handleArguments(wName, sIds, aStart, false, sId)
            return
        }

        pendingOption?.let { option ->
            val opt = option
            pendingOption = null
            pendingWorkflow = null
            isConfirmedAfterTokenDialog = true
            onOptionSelected(opt)
            isConfirmedAfterTokenDialog = false
        } ?: pendingWorkflow?.let { workflow ->
            val wf = workflow
            pendingWorkflow = null
            executeConfirmedAnalysis(wf)
        }
    }

    fun cancelTokenInfoDialog() {
        _showTokenInfoDialog.value = false
        pendingOption = null
        pendingWorkflow = null
        pendingArgs = null
        pendingSessionId = null
    }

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
    private val transitionMutex = Mutex()
    private var isAnalysisStarted = false
    private var isEngineStartHandled = false
    private var isTempWarmupHandled = false
    private var currentAnalysisSessionId: Long = PlatformUtils.currentTimeMillis()
    private var currentAnalysisFilter: ((AnalysisWorkflow) -> Boolean)? = null

    fun showAnalysisList(isTest: Boolean) {
        currentAnalysisFilter = if (isTest) {
            { it.isLocalAnalysis() }
        } else {
            { !it.isLocalAnalysis() }
        }
        viewModelScope.launch {
            moveToStep(ChatStepId.LIST_ANALYSIS)
        }
    }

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

    private val _openPreSaleEvent = MutableSharedFlow<Long>(extraBufferCapacity = 1)
    val openPreSaleEvent = _openPreSaleEvent.asSharedFlow()

    fun startPreSaleAnalysis() {
        if (_isSubmitting.value) return
        val minPreSaleCost = 60
        if (!monetizationRepository.canAfford(minPreSaleCost)) {
            viewModelScope.launch {
                ToastManager.show(
                    "Недостатньо токенів (потрібно мінімум $minPreSaleCost)",
                    ToastType.WARNING,
                    drawableResource = Res.drawable.token
                )
            }
            return
        }
        _isSubmitting.value = true
        viewModelScope.launch {
            try {
                // Deduct 60 tokens immediately for base Pre-Sale
                monetizationRepository.deductTokens(minPreSaleCost, "Pre-Sale Analysis Base")

                val sessionId = PlatformUtils.currentTimeMillis()
                val initialReport = PreSaleReportData(sessionId = sessionId)
                prefsRepo.savePresaleSession(
                    PreSaleSessionData(
                        sessionId = sessionId,
                        reportData = initialReport,
                        stepIndex = 0,
                        maxStepIndexReached = 0,
                        updatedAt = PlatformUtils.currentTimeMillis()
                    )
                )

                insertMessage(
                    ChatMessage(
                        sender = MessageSender.AGENT,
                        status = MessageStatus.ANALYZING,
                        analysisType = AnalysisWorkflow.PRE_SALE,
                        analysisSessionId = sessionId,
                        title = "Pre-Sale Analysis",
                        progress = 0
                    )
                )

                _openPreSaleEvent.tryEmit(sessionId)
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    fun triggerVinScan() {
        viewModelScope.launch {
            _openVinScanEvent.emit(Unit)
        }
    }

    fun onVinScanned(data: VinReportData) {
        viewModelScope.launch {
            val jsonString = Json.encodeToString(VinReportData.serializer(), data)
            val details = buildString {
                append("VIN: ").append(data.vin)
                if (!data.brand.isNullOrBlank()) append("\nMake: ").append(data.brand)
                if (!data.model.isNullOrBlank()) append("\nModel: ").append(data.model)
                if (!data.year.isNullOrBlank()) append("\nYear: ").append(data.year)
                if (!data.fuelType.isNullOrBlank()) append("\nFuel: ").append(data.fuelType)
                if (!data.engineCapacity.isNullOrBlank()) append("\nEngine: ").append(data.engineCapacity)
                if (!data.power.isNullOrBlank()) append("\nPower: ").append(data.power)
            }
            insertMessage(
                ChatMessage(
                    sender = MessageSender.AGENT,
                    status = MessageStatus.COMPLETED,
                    analysisType = AnalysisWorkflow.VIN,
                    text = details,
                    fullAnalysis = jsonString,
                    stepId = null
                )
            )
            resetWorkflow()
            moveToStep(ChatStepId.LIST_ANALYSIS)
        }
    }

    private val _messageLimit = MutableStateFlow(20)

    @OptIn(ExperimentalCoroutinesApi::class)
    val chatMessages: StateFlow<List<ChatMessage>> = _messageLimit
        .flatMapLatest { limit ->
            chatDao.getMessagesWithLimit(limit)
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun loadMoreMessages() {
        viewModelScope.launch {
            val total = chatDao.getTotalMessageCount()
            val currentSize = chatMessages.value.size
            if (currentSize < total) {
                _messageLimit.value = (_messageLimit.value + 20).coerceAtMost(total)
            }
        }
    }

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
                    if (completedAnalysis.status == MessageStatus.COMPLETED && completedAnalysis.analysisType != null) {
                        val workflow = completedAnalysis.analysisType
                        viewModelScope.launch {
                            monetizationRepository.deductTokens(
                                workflow.tokenCost,
                                "Аналіз: ${getString(workflow.titleRes)}"
                            )
                        }
                    }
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

                        val activeWorkflow = currentWorkflow

                        if (pidCode == "010C") {
                            _liveRpm.value = numVal
                            Napier.d("AiAgentViewModel: OBD RPM received: $numVal, currentStep = $currentStepId, activeWorkflow = $activeWorkflow")
                            if (currentStepId == ChatStepId.START_ENGINE && activeWorkflow != null && numVal > 450f && !isEngineStartHandled) {
                                isEngineStartHandled = true
                                Napier.i("AiAgentViewModel: Engine start detected ($numVal RPM)! Moving to next step.")
                                viewModelScope.launch { moveToNextStep() }
                            }
                        } else if (pidCode == "0105") {
                            _liveCoolantTemp.value = numVal
                            Napier.d("AiAgentViewModel: OBD Temp received: $numVal, currentStep = $currentStepId, activeWorkflow = $activeWorkflow")
                            if (currentStepId == ChatStepId.WAIT_FOR_TEMP && activeWorkflow != null && numVal >= 70f && !isTempWarmupHandled) {
                                isTempWarmupHandled = true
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
                when (event) {
                    is KmpObdReader.ObdEvent.Disconnected -> {
                        val activeMsgs =
                            chatMessages.value.filter { it.status == MessageStatus.ANALYZING }
                        for (msg in activeMsgs) {
                            stopAnalysis(msg.id)
                        }
                        resetWorkflow()
                        moveToStep(ChatStepId.LIST_ANALYSIS)
                    }

                    is KmpObdReader.ObdEvent.ScanningState -> {
                        if (!event.isScanning) {
                            val current = _currentStep.value
                            if (current?.id == ChatStepId.DTC_FETCHING) {
                                showDtcSelection()
                            }
                        }
                    }

                    else -> {}
                }
            }
        }
    }

    private suspend fun showCarSelection() {
        moveToStep(ChatStepId.CAR_SELECTION)
        try {
            carsRepo.getAllCars().first().let { cars ->
                val defaultCar = prefsRepo.defaultCar ?: CarEntity.DEFAULT
                val otherCars = cars.filter { it.id != defaultCar.id }

                // 1. Show all cars instantly with isSupported = true so step opens without delay
                val initialOptions = mutableListOf<ChatOption>()
                initialOptions.add(
                    ChatOption(
                        id = defaultCar.id.toString(),
                        text = defaultCar.name,
                        textRes = if (defaultCar.isBaseCar()) Res.string.car_label_default else null,
                        style = ChatOptionStyle.Card,
                        car = defaultCar,
                        isSupported = true
                    )
                )

                for (car in otherCars) {
                    initialOptions.add(
                        ChatOption(
                            id = car.id.toString(),
                            text = car.name,
                            style = ChatOptionStyle.Card,
                            car = car,
                            isSupported = true
                        )
                    )
                }

                _currentStep.value = _currentStep.value?.copy(options = initialOptions)

                // 2. Check history in background and update support status smoothly
                viewModelScope.launch {
                    val updatedOptions = mutableListOf<ChatOption>()
                    val defaultHasHistory =
                        historyRepository.getSessionsForCar(defaultCar.id).first().isNotEmpty()
                    updatedOptions.add(
                        ChatOption(
                            id = defaultCar.id.toString(),
                            text = defaultCar.name,
                            textRes = if (defaultCar.isBaseCar()) Res.string.car_label_default else null,
                            style = ChatOptionStyle.Card,
                            car = defaultCar,
                            isSupported = defaultHasHistory
                        )
                    )

                    for (car in otherCars) {
                        val carHasHistory =
                            historyRepository.getSessionsForCar(car.id).first().isNotEmpty()
                        updatedOptions.add(
                            ChatOption(
                                id = car.id.toString(),
                                text = car.name,
                                style = ChatOptionStyle.Card,
                                car = car,
                                isSupported = carHasHistory
                            )
                        )
                    }

                    if (_currentStep.value?.id == ChatStepId.CAR_SELECTION) {
                        _currentStep.value = _currentStep.value?.copy(options = updatedOptions)
                    }
                }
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
                ChatOption(
                    id = session.id.toString(),
                    text = "$date $time",
                    style = ChatOptionStyle.Card
                )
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
                        val icon = when (fCode.getOrNull(0)?.toString()) {
                            "P" -> Res.drawable.ic_dvig
                            "B" -> Res.drawable.ic_kuzov
                            "C" -> Res.drawable.ic_shasi
                            "U" -> Res.drawable.ic_electro
                            else -> Res.drawable.ic_zaglush
                        }
                        SelectionItem(
                            id = fCode,
                            text = fCode,
                            isSupported = true,
                            iconDrawable = icon
                        )
                    }
                } else if (detectedFaults.isNotEmpty()) {
                    faultsMutex.withLock {
                        val list = detectedFaults.toList().map { dCode ->
                            val icon = when (dCode.getOrNull(0)?.toString()) {
                                "P" -> Res.drawable.ic_dvig
                                "B" -> Res.drawable.ic_kuzov
                                "C" -> Res.drawable.ic_shasi
                                "U" -> Res.drawable.ic_electro
                                else -> Res.drawable.ic_zaglush
                            }
                            SelectionItem(
                                id = dCode,
                                text = dCode,
                                isSupported = true,
                                iconDrawable = icon
                            )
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
                                    analysisType = null,
                                    stepId = ChatStepId.DTC_FETCHING,
                                    status = MessageStatus.COMPLETED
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
        val supportedPids =
            if (_isHistoryMode.value) sessionSupportedPids else obdReader.getSupportedPidCommands()
        _currentStep.value = decisionTree.getStep(
            current.id,
            currentWorkflow?.availableIntervals ?: emptyList(),
            supportedPids,
            historyMode = _isHistoryMode.value,
            analysisFilter = currentAnalysisFilter
        )
        if (current.id == ChatStepId.INPUT_DATA_SELECTION) {
            viewModelScope.launch { showInputDataSelection(skipMove = true) }
        }
    }

    private var hasHandledArguments = false

    fun handleArguments(
        workflowName: String?,
        selectedIds: List<String>?,
        autoStart: Boolean,
        goToSummary: Boolean = false,
        sessionId: Long? = null
    ) {
        if (hasHandledArguments) return

        if (!prefsRepo.dontShowTokenInfo && (workflowName != null || sessionId != null)) {
            val workflow = workflowName?.let {
                AnalysisWorkflow.fromId(it)
                    ?: runCatching { AnalysisWorkflow.valueOf(it) }.getOrNull()
            }
            pendingWorkflow = workflow ?: AnalysisWorkflow.DTC
            pendingArgs = Triple(workflowName, selectedIds, autoStart)
            pendingSessionId = sessionId
            _showTokenInfoDialog.value = true
            return
        }

        hasHandledArguments = true
        viewModelScope.launch {
            Napier.d("AiAgentViewModel: handleArguments: workflow=$workflowName, autoStart=$autoStart, goToSummary=$goToSummary, sessionId=$sessionId")
            if (sessionId != null) {
                _isHistoryMode.value = true
                currentAnalysisFilter = { !it.isLocalAnalysis() }
                selectedSessionId = sessionId

                val session = historyRepository.getSession(sessionId)
                val lang = prefsRepo.language
                val dateStr = session?.let {
                    "${
                        DateTimeUtils.formatDate(
                            it.startTime,
                            lang
                        )
                    } ${DateTimeUtils.formatTime(it.startTime, false, lang)}"
                } ?: ""
                val carName = resolveCarName() ?: "Car"

                insertMessage(
                    ChatMessage(
                        sender = MessageSender.USER,
                        text = getString(Res.string.label_chosen_car, carName),
                        stepId = ChatStepId.CAR_SELECTION
                    )
                )

                insertMessage(
                    ChatMessage(
                        sender = MessageSender.USER,
                        text = getString(Res.string.label_at_date, dateStr),
                        stepId = ChatStepId.SESSION_SELECTION
                    )
                )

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
                    val workflow =
                        AnalysisWorkflow.fromId(workflowName) ?: AnalysisWorkflow.valueOf(
                            workflowName
                        )
                    currentWorkflow = workflow
                    if (workflow.requiresDtc) {
                        selectedDtcs = selectedIds ?: emptyList()
                    } else {
                        selectedPids = selectedIds ?: emptyList()
                    }

                    if (sessionId != null) {
                        val workflowTitle = getString(workflow.titleRes)
                        insertMessage(
                            ChatMessage(
                                sender = MessageSender.USER,
                                text = getString(Res.string.label_start_analysis, workflowTitle),
                                stepId = ChatStepId.LIST_ANALYSIS
                            )
                        )

                        if (selectedIds != null && selectedIds.isNotEmpty()) {
                            val stepId =
                                if (workflow.requiresDtc) ChatStepId.DTC_SELECTION else ChatStepId.INPUT_DATA_SELECTION
                            val displayIds = if (workflow.requiresDtc) {
                                selectedIds.joinToString(", ")
                            } else {
                                AiAgentSummaryFormatter.formatPidNames(selectedIds, pidsRepo)
                            }
                            val selectionText = if (workflow.requiresDtc) {
                                getString(Res.string.label_with_dtc, displayIds)
                            } else {
                                getString(Res.string.label_for_pids, displayIds)
                            }

                            insertMessage(
                                ChatMessage(
                                    sender = MessageSender.USER,
                                    text = selectionText,
                                    selectedIds = selectedIds,
                                    stepId = stepId
                                )
                            )
                        }

                        updateAnalysisSummary()
                        val summaryText = _analysisSummary.value
                        if (summaryText.isNotBlank()) {
                            insertMessage(
                                ChatMessage(
                                    sender = MessageSender.AGENT,
                                    text = summaryText,
                                    resId = null,
                                    stepId = ChatStepId.CONFIRM_ANALYSIS,
                                    analysisType = currentWorkflow
                                )
                            )
                        }

                        startAnalysis(workflow, selectedIds, sessionId = sessionId)
                        moveToStep(ChatStepId.LIST_ANALYSIS, addPrompt = false)
                        _isLoading.value = false
                    } else if (autoStart) {
                        startAnalysis(workflow, selectedIds)
                        moveToStep(ChatStepId.LIST_ANALYSIS, addPrompt = false)
                    } else if (goToSummary) {
                        if (selectedIds != null) {
                            val stepId =
                                if (workflow.requiresDtc) ChatStepId.DTC_SELECTION else ChatStepId.INPUT_DATA_SELECTION
                            val displayIds = if (workflow.requiresDtc) {
                                selectedIds.joinToString(", ")
                            } else {
                                AiAgentSummaryFormatter.formatPidNames(selectedIds, pidsRepo)
                            }
                            val selectionText = if (workflow.requiresDtc) {
                                getString(Res.string.label_with_dtc, displayIds)
                            } else {
                                getString(Res.string.label_for_pids, displayIds)
                            }

                            insertMessage(
                                ChatMessage(
                                    sender = MessageSender.USER,
                                    text = selectionText,
                                    selectedIds = selectedIds,
                                    stepId = stepId
                                )
                            )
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

    private val historyRestorer by lazy {
        AiAgentHistoryRestorer(chatDao, decisionTree, obdReader)
    }

    private suspend fun restoreWorkflowFromMessages(messages: List<ChatMessage>) {
        historyRestorer.restoreWorkflowFromMessages(
            messages = messages,
            onSetStep = { _currentStep.value = it },
            onResetWorkflow = { resetWorkflow() },
            onUpdateContext = { ctx ->
                if (ctx.workflow != null) currentWorkflow = ctx.workflow
                if (ctx.interval != null) currentInterval = ctx.interval
                if (ctx.selectedPids.isNotEmpty()) selectedPids = ctx.selectedPids
                if (ctx.selectedDtcs.isNotEmpty()) selectedDtcs = ctx.selectedDtcs
                if (currentWorkflow != null) {
                    viewModelScope.launch { updateAnalysisSummary() }
                }
            },
            onShowDtcSelection = { showDtcSelection(skipMove = true) },
            onShowInputDataSelection = { viewModelScope.launch { showInputDataSelection(skipMove = true) } },
            onInsertMessage = { msg -> insertMessage(msg) }
        )
    }

    fun onOptionSelected(option: ChatOption) {
        if (_isSubmitting.value) return
        if (option.id == "btn_start_over") {
            startOver()
            return
        }

        val stepId = _currentStep.value?.id
        if (stepId == ChatStepId.LIST_ANALYSIS && !prefsRepo.dontShowTokenInfo && !isConfirmedAfterTokenDialog) {
            val workflow = AnalysisWorkflow.fromId(option.id.removePrefix("analysis_"))
            if (workflow != null) {
                if (!monetizationRepository.canAfford(workflow.tokenCost)) {
                    viewModelScope.launch {
                        ToastManager.show(
                            "Недостатньо токенів (потрібно ${workflow.tokenCost})",
                            ToastType.WARNING,
                            drawableResource = Res.drawable.token
                        )
                    }
                    return
                }
                pendingOption = option
                pendingWorkflow = workflow
                _showTokenInfoDialog.value = true
                return
            }
        }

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

                if (stepId == ChatStepId.LIST_ANALYSIS) {
                    val workflow = AnalysisWorkflow.fromId(option.id.removePrefix("analysis_"))
                    if (workflow != null) {
                        if (!monetizationRepository.canAfford(workflow.tokenCost)) {
                            _isSubmitting.value = false
                            ToastManager.show(
                                "Недостатньо токенів (потрібно ${workflow.tokenCost})",
                                ToastType.WARNING,
                                drawableResource = Res.drawable.token
                            )
                            return@launch
                        }
                        currentAnalysisSessionId = PlatformUtils.currentTimeMillis()
                    }
                }

                val userText = when (stepId) {
                    ChatStepId.LIST_ANALYSIS -> getString(
                        Res.string.label_start_analysis,
                        optionText
                    )

                    ChatStepId.CAR_SELECTION -> getString(Res.string.label_chosen_car, optionText)
                    ChatStepId.SESSION_SELECTION -> getString(Res.string.label_at_date, optionText)
                    ChatStepId.ANALYSIS_DURATION -> getString(
                        Res.string.label_with_time,
                        optionText
                    )

                    else -> optionText
                }
                val shouldInsertUserMessage = when (stepId) {
                    ChatStepId.PREPARE_TO_DRIVE,
                    ChatStepId.VIN_SCAN_PROMPT,
                    ChatStepId.START_ENGINE,
                    ChatStepId.WAIT_FOR_TEMP,
                    ChatStepId.ASK_ADD_DTC,
                    ChatStepId.ASK_ADD_FREEZE_FRAME -> false

                    else -> true
                }
                if (shouldInsertUserMessage) {
                    insertMessage(
                        ChatMessage(
                            sender = MessageSender.USER,
                            text = userText,
                            resId = if (userText == optionText) option.textRes else null,
                            optionId = option.id,
                            stepId = stepId
                        )
                    )
                }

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
                    currentAnalysisFilter = { !it.isLocalAnalysis() }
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
                        val wasHistoryMode = _isHistoryMode.value
                        val savedSessionId = selectedSessionId
                        val savedCarId = selectedCarId
                        val savedCarName = selectedCarName
                        val savedSupportedPids = sessionSupportedPids
                        val savedHistoryPids = sessionHistoryPids

                        resetWorkflow()

                        if (wasHistoryMode) {
                            _isHistoryMode.value = true
                            selectedSessionId = savedSessionId
                            selectedCarId = savedCarId
                            selectedCarName = savedCarName
                            sessionSupportedPids = savedSupportedPids
                            sessionHistoryPids = savedHistoryPids
                            currentAnalysisFilter = { !it.isLocalAnalysis() }
                        }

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
                            ToastManager.show(
                                getString(Res.string.msg_test_car_sessions_not_found),
                                ToastType.INFO
                            )
                            return@launch
                        }
                        val carId = option.id.toLongOrNull() ?: return@launch
                        val sessions = historyRepository.getSessionsForCar(carId).first()
                        if (sessions.isEmpty()) {
                            ToastManager.show(
                                getString(Res.string.msg_no_history_found_for_car),
                                ToastType.INFO
                            )
                        } else {
                            selectedCarId = carId
                            selectedCarName = optionText
                            showSessionSelection()
                        }
                    }

                    ChatStepId.SESSION_SELECTION -> {
                        _isHistoryMode.value = true
                        currentAnalysisFilter = { !it.isLocalAnalysis() }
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

                    _selectedDtcsWithFreeze.value =
                        selectedDtcs.filter { freezeSupported.contains(it) }.toSet()

                    if (_selectedDtcsWithFreeze.value.isNotEmpty()) {
                        moveToStep(ChatStepId.ASK_ADD_FREEZE_FRAME)
                        return@launch
                    }
                } else {
                    selectedPids =
                        selectedIds.map(String::trim).filter(String::isNotEmpty).distinct()
                }

                val resId =
                    if (currentStepId == ChatStepId.DTC_SELECTION) Res.string.analysis_summary_dtc_codes else Res.string.analysis_summary_pids
// ... (rest of the function)

                val normalizedIds =
                    if (currentStepId == ChatStepId.DTC_SELECTION) selectedDtcs else selectedPids
                if (normalizedIds.isEmpty()) {
                    ToastManager.show(getString(Res.string.nothing_selected), ToastType.INFO)
                    return@launch
                }
                insertMessage(
                    ChatMessage(
                        sender = MessageSender.USER,
                        text = if (currentStepId == ChatStepId.DTC_SELECTION) {
                            getString(Res.string.label_with_dtc, normalizedIds.joinToString(", "))
                        } else {
                            getString(
                                Res.string.label_for_pids,
                                AiAgentSummaryFormatter.formatPidNames(normalizedIds, pidsRepo)
                            )
                        },
                        selectedIds = normalizedIds,
                        stepId = currentStepId
                    )
                )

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
        transitionMutex.withLock {
            Napier.d("AiAgentViewModel: moveToNextStep called. workflowQueue = $workflowQueue, currentWorkflow = $currentWorkflow, isAnalysisStarted = $isAnalysisStarted")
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
                if (isAnalysisStarted || _currentStep.value?.id == ChatStepId.CONFIRM_ANALYSIS || currentWorkflow == AnalysisWorkflow.VIN) return@withLock
                val workflow = currentWorkflow
                Napier.d("AiAgentViewModel: workflow = $workflow, isLocal = ${workflow?.isLocalAnalysis()}")
                startConfirmedAnalysis(fromInternal = true)
            }
        }
    }

    private suspend fun showInputDataSelection(skipMove: Boolean = false) {
        try {
            pidsRepo.getPids().first().let { allPids ->
                val pidsToShow = if (_isHistoryMode.value) {
                    allPids.filter { it.pidCode in sessionHistoryPids }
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
                        isSupported = true,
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
            ChatStepId.START_ENGINE -> {
                isEngineStartHandled = false
                obdReader.setDynamicPids(listOf("010C"))
            }

            ChatStepId.WAIT_FOR_TEMP -> {
                isTempWarmupHandled = false
                _liveCoolantTemp.value = 0f
                obdReader.setDynamicPids(listOf("0105"))
            }

            else -> obdReader.setDynamicPids(emptyList())
        }

        val currentStepValue = _currentStep.value
        val supportedPids =
            if (_isHistoryMode.value) sessionSupportedPids else obdReader.getSupportedPidCommands()
        val step = decisionTree.getStep(
            stepId,
            currentWorkflow?.availableIntervals ?: emptyList(),
            supportedPids,
            historyMode = _isHistoryMode.value,
            analysisFilter = currentAnalysisFilter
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
        _isSubmitting.value = false

        if (stepId == ChatStepId.START_ENGINE && _liveRpm.value > 450f && currentWorkflow != null && !isEngineStartHandled) {
            isEngineStartHandled = true
            Napier.i("AiAgentViewModel: Engine already running (${_liveRpm.value} RPM) on entering START_ENGINE! Scheduling transition to next step.")
            viewModelScope.launch {
                delay(600)
                moveToNextStep()
            }
        }

        if (stepId == ChatStepId.WAIT_FOR_TEMP && _liveCoolantTemp.value >= 70f && currentWorkflow != null && !isTempWarmupHandled) {
            isTempWarmupHandled = true
            Napier.i("AiAgentViewModel: Engine already warm (${_liveCoolantTemp.value}°C) on entering WAIT_FOR_TEMP! Scheduling transition to next step.")
            viewModelScope.launch {
                delay(600)
                moveToNextStep()
            }
        }

        val skipPromptSteps = setOf(
            ChatStepId.LIST_ANALYSIS,
            ChatStepId.CAR_SELECTION,
            ChatStepId.SESSION_SELECTION,
            ChatStepId.ANALYSIS_DURATION,
            ChatStepId.DTC_SELECTION,
            ChatStepId.INPUT_DATA_SELECTION,
            ChatStepId.DTC_FETCHING
        )
        if (skipPromptSteps.contains(stepId)) return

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

        val messagesInCurrentFlow = chatDao.getAllMessages().first().takeWhile {
            it.stepId != ChatStepId.LIST_ANALYSIS && it.optionId != "btn_start_over"
        }
        val existingPrompt = messagesInCurrentFlow.firstOrNull {
            it.sender == MessageSender.AGENT && it.stepId == stepId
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
        isEngineStartHandled = false
        isTempWarmupHandled = false
        currentWorkflow = null
        currentInterval = null
        currentAnalysisFilter = null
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
            val interruptedMessage =
                messages.find { it.status == MessageStatus.ANALYZING } ?: return@launch

            val workflow = interruptedMessage.analysisType ?: return@launch
            val duration =
                if (interruptedMessage.duration > 0) interruptedMessage.duration else 10000L

            analysisLauncher.executeAnalysis(
                interruptedMessage.id,
                workflow,
                interruptedMessage.selectedIds,
                duration
            )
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
            val activeMsgs = chatMessages.value.filter { it.status == MessageStatus.ANALYZING }
            for (msg in activeMsgs) {
                stopAnalysis(msg.id)
            }
            currentAnalysisSessionId = PlatformUtils.currentTimeMillis()
            insertMessage(
                ChatMessage(
                    sender = MessageSender.SYSTEM,
                    text = "",
                    resId = Res.string.btn_start_over,
                    status = MessageStatus.COMPLETED,
                    analysisSessionId = currentAnalysisSessionId
                )
            )
            resetWorkflow()
            moveToStep(ChatStepId.LIST_ANALYSIS)
        }
    }

    fun getAnalysisSummary(): String {
        return _analysisSummary.value
    }

    private suspend fun updateAnalysisSummary() {
        _analysisSummary.value = AiAgentSummaryFormatter.formatSummary(
            workflow = currentWorkflow,
            selectedPids = selectedPids,
            selectedDtcs = selectedDtcs,
            currentInterval = currentInterval,
            isHistoryMode = _isHistoryMode.value,
            addFreezeDataRequested = addFreezeDataRequested,
            pidsRepo = pidsRepo
        )
    }

    fun startConfirmedAnalysis(fromInternal: Boolean = false) {
        if (!fromInternal && _isSubmitting.value) return
        if (!fromInternal && isAnalysisStarted) return
        if (!_isHistoryMode.value && !_isConnected.value) {
            viewModelScope.launch {
                ToastManager.show(getString(Res.string.ai_agent_connection_lost), ToastType.ERROR)
            }
            return
        }
        val workflow = currentWorkflow ?: AnalysisWorkflow.DTC

        if (!monetizationRepository.canAfford(workflow.tokenCost)) {
            viewModelScope.launch {
                ToastManager.show(
                    "Недостатньо токенів (потрібно ${workflow.tokenCost})",
                    ToastType.WARNING,
                    drawableResource = Res.drawable.token
                )
            }
            return
        }

        executeConfirmedAnalysis(workflow)
    }

    private fun executeConfirmedAnalysis(workflow: AnalysisWorkflow) {
        isAnalysisStarted = true
        val duration = currentInterval?.toMillis() ?: workflow.interval.toMillis()

        Napier.d("AiAgent: Starting analysis: $workflow, duration: $duration")
        _isSubmitting.value = true
        viewModelScope.launch {
            try {
                val allSelectedIds = (selectedPids + selectedDtcs).distinct()
                startAnalysis(
                    workflow,
                    allSelectedIds,
                    duration,
                    selectedSessionId,
                    addFreezeDataRequested
                )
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

    private fun startAnalysis(
        workflow: AnalysisWorkflow,
        selectedIds: List<String>? = null,
        customDuration: Long? = null,
        sessionId: Long? = null,
        includeFreeze: Boolean = false
    ) {
        viewModelScope.launch {
            _currentStep.value = null
            val idsToUse = selectedIds ?: (selectedPids + selectedDtcs).distinct()
            val duration =
                if (sessionId != null) 0L else (customDuration ?: workflow.interval.toMillis())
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
            analysisLauncher.executeAnalysis(
                agentMessageId,
                workflow,
                idsToUse,
                duration,
                sessionId,
                includeFreeze
            )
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
                chatDao.insertMessage(
                    msg.copy(
                        status = MessageStatus.FAILED,
                        text = getString(Res.string.ai_agent_analysis_stopped),
                        progress = 0,
                        remainingTime = 0
                    )
                )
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
                    ToastManager.show(
                        getString(Res.string.ai_agent_analysis_error),
                        ToastType.ERROR
                    )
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

        if (message.sender == MessageSender.AGENT) {
//            val recentMessages = chatDao.getAllMessages().first().take(1)
            val isDuplicate = false
//            recentMessages.any { existing ->
//                existing.sender == MessageSender.AGENT && (
//                    (message.stepId != null && existing.stepId == message.stepId) //||
////                    (message.resId != null && existing.resId == message.resId) //||
//                    /*(message.analysisType != null && existing.analysisType == message.analysisType && existing.status == message.status) ||*/
////                    (message.text.isNotBlank() && existing.text == message.text && (PlatformUtils.currentTimeMillis() - existing.timestamp < 5000))
//                )
//            }
//            if (isDuplicate) {
//                Napier.d("AiAgent: insertMessage rejected duplicate AGENT message (stepId=${message.stepId}, resId=${message.resId}, analysisType=${message.analysisType})")
//                return recentMessages.firstOrNull {
//                    (message.stepId != null && it.stepId == message.stepId) ||
//                    (message.resId != null && it.resId == message.resId) ||
//                    (message.analysisType != null && it.analysisType == message.analysisType) ||
//                    (message.text.isNotBlank() && it.text == message.text)
//                }?.id ?: 0L
//            }
        }

        val messageToInsert = if (message.analysisSessionId == 0L) {
            message.copy(analysisSessionId = currentAnalysisSessionId)
        } else {
            message
        }

        val now = PlatformUtils.currentTimeMillis()
        val timestamp = if (now <= lastMessageTimestamp) lastMessageTimestamp + 1 else now
        lastMessageTimestamp = timestamp

        val lastInDb = chatDao.getLastMessage()
        if (lastInDb == null || !isSameDay(lastInDb.timestamp, timestamp)) {
            val dateText = DateTimeUtils.formatDate(timestamp, prefsRepo.language)
            chatDao.insertMessage(
                ChatMessage(
                    sender = MessageSender.SYSTEM,
                    text = dateText,
                    timestamp = timestamp - 1,
                    analysisSessionId = currentAnalysisSessionId
                )
            )
        }

        return chatDao.insertMessage(messageToInsert.copy(timestamp = timestamp))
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
