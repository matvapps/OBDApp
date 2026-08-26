package com.matvappstudio.obdapp.presentation.aiagent

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.data.db.app.dao.ChatDao
import com.matvappstudio.obdapp.data.db.app.entities.ChatMessage
import com.matvappstudio.obdapp.data.db.app.entities.MessageSender
import com.matvappstudio.obdapp.data.db.app.entities.MessageStatus
import com.matvappstudio.obdapp.data.local.prefs.PrefsRepo
import com.matvappstudio.obdapp.data.workers.AnalysisWorker
import com.matvappstudio.obdapp.domain.model.AnalysisInterval
import com.matvappstudio.obdapp.domain.model.AnalysisWorkflow
import com.matvappstudio.obdapp.domain.model.ChatOption
import com.matvappstudio.obdapp.domain.model.ChatStep
import com.matvappstudio.obdapp.domain.model.ChatStepId
import com.matvappstudio.obdapp.domain.model.SelectionItem
import com.matvappstudio.obdapp.domain.repository.ICarsRepo
import com.matvappstudio.obdapp.domain.repository.IFaultsRepo
import com.matvappstudio.obdapp.domain.repository.IPidsRepo
import com.matvappstudio.obdapp.domain.util.IResourceManager
import com.matvappstudio.obdapp.obd.OBDReader
import com.matvappstudio.obdapp.obd.ObdService
import com.matvappstudio.obdapp.utils.PidUtility
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import io.reactivex.schedulers.Schedulers
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.LinkedList
import java.util.Locale
import java.util.Queue

class AiAgentViewModel(
    private val chatDao: ChatDao,
    private val obdReader: OBDReader,
    private val faultsRepo: IFaultsRepo,
    private val pidsRepo: IPidsRepo,
    private val carsRepo: ICarsRepo,
    private val prefsRepo: PrefsRepo,
    private val workManager: WorkManager,
    private val resourceManager: IResourceManager,
    private val decisionTree: AiDecisionTree
) : ViewModel() {

    companion object {
        const val isInAITestMode = false
    }

    private val disposables = CompositeDisposable()
    
    private val _currentStep = MutableStateFlow<ChatStep?>(null)
    val currentStep = _currentStep.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected = _isConnected.asStateFlow()

    private var tempSelectedIds: List<String> = emptyList()
    private var lastConnectionInfo: String? = null
    private var currentInterval: AnalysisInterval? = null
    
    private var currentWorkflow: AnalysisWorkflow? = null
    private val workflowQueue: Queue<ChatStepId> = LinkedList()
    private val stepStack = mutableListOf<ChatStepId>()

    private val _isBackVisible = MutableStateFlow(false)
    val isBackVisible = _isBackVisible.asStateFlow()

    private val _scrollToMessageId = MutableSharedFlow<Long>(replay = 0)
    val scrollToMessageId = _scrollToMessageId.asSharedFlow()

    val chatMessages: StateFlow<List<ChatMessage>> = chatDao.getAllMessages()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        viewModelScope.launch {
            try {
                // Initial load from DAO is handled by chatMessages flow
                _isLoading.value = false
            } catch (_: Exception) {
                _isLoading.value = false
            }
        }

        observeFaults()
        observeConnection()
        observeSupportedPids()
    }

    fun handleArguments(arguments: Bundle?) {
        viewModelScope.launch {
            val workflowName = arguments?.getString(AiAgentFragment.EXTRA_WORKFLOW)
            val selectedIds = arguments?.getStringArrayList(AiAgentFragment.EXTRA_SELECTED_IDS)
            val autoStart = arguments?.getBoolean(AiAgentFragment.EXTRA_AUTO_START) ?: false

            if (autoStart && workflowName != null) {
                val workflow = AnalysisWorkflow.valueOf(workflowName)
                startAnalysis(workflow, selectedIds)
                moveToStep(ChatStepId.LIST_ANALYSIS)
            } else {
                val lastMessage = chatDao.getLastMessage()
                if (lastMessage == null) {
                    moveToStep(ChatStepId.LIST_ANALYSIS)
                } else {
                    restoreStep(lastMessage)
                }
            }
        }
    }

    private fun observeSupportedPids() {
        viewModelScope.launch {
            ObdService.supportedPidsFlow.collect {
                refreshDecisionTree()
            }
        }
    }

    private fun observeConnection() {
        viewModelScope.launch {
            combine(
                ObdService.connectionFlow,
                prefsRepo.selectedCarIdFlow
            ) { deviceName, _ -> deviceName }.collect { deviceName ->
                _isConnected.value = deviceName != null
                updateConnectionStatusMessage(deviceName)
                refreshDecisionTree()
            }
        }
    }

    private suspend fun getCarName(carId: Long): String = withContext(Dispatchers.IO) {
        if (carId != -1L) {
            try {
                val car = carsRepo.getCarById(carId)
                    .subscribeOn(Schedulers.io())
                    .firstElement()
                    .blockingGet()
                car?.name ?: resourceManager.getString(R.string.car_profile_default)
            } catch (_: Exception) {
                resourceManager.getString(R.string.car_profile_default)
            }
        } else {
            resourceManager.getString(R.string.default_car_profile)
        }
    }

    private fun updateConnectionStatusMessage(deviceName: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            val carId = prefsRepo.selectedCarId
            val carName = getCarName(carId)

            val infoText = if (deviceName != null) {
                resourceManager.getString(R.string.ai_agent_connected_status, deviceName, carName)
            } else {
                resourceManager.getString(R.string.ai_agent_no_connection)
            }

            val lastMsg = chatDao.getLastMessage()
            
            if (lastMsg?.sender == MessageSender.SYSTEM && (lastMsg.text == infoText || 
                (lastMsg.resId == R.string.ai_agent_connected_status && lastMsg.formatArgs?.firstOrNull() == deviceName) ||
                (lastMsg.resId == R.string.ai_agent_no_connection && deviceName == null))) {
                lastConnectionInfo = infoText
                return@launch
            }

            if (infoText != lastConnectionInfo) {
                lastConnectionInfo = infoText
                if (deviceName != null) {
                    insertMessage(ChatMessage(
                        sender = MessageSender.SYSTEM, 
                        resId = R.string.ai_agent_connected_status,
                        formatArgs = listOf(deviceName, carName),
                        text = infoText // fallback
                    ))
                } else {
                    insertMessage(ChatMessage(
                        sender = MessageSender.SYSTEM, 
                        resId = R.string.ai_agent_no_connection,
                        text = infoText // fallback
                    ))
                }
            }
        }
    }

    private fun observeFaults() {
        viewModelScope.launch {
            ObdService.scanningStateFlow.collect { isScanning ->
                if (!isScanning && _currentStep.value?.id == ChatStepId.DTC_FETCHING) {
                    showDtcSelection()
                }
            }
        }
    }

    private fun showDtcSelection() {
        viewModelScope.launch {
            val faults = ObdService.currentFaults.value
            if (faults.isEmpty()) {
                insertMessage(ChatMessage(sender = MessageSender.AGENT, text = resourceManager.getString(R.string.ai_agent_dtc_none_found)))
                resetWorkflow()
                moveToStep(ChatStepId.LIST_ANALYSIS)
                return@launch
            }

            val selectionItems = faults.map { (code, status) ->
                val icon = when(code.getOrNull(0)?.toString()) {
                    "P" -> R.drawable.ic_dvig
                    "B" -> R.drawable.ic_kuzov
                    "C" -> R.drawable.ic_shasi
                    "U" -> R.drawable.ic_electro
                    else -> R.drawable.ic_zaglush
                }
                
                SelectionItem(code, code, iconRes = icon, color = status.colorRes)
            }

            moveToStep(ChatStepId.DTC_SELECTION)
            _currentStep.value = _currentStep.value?.copy(selectionItems = selectionItems)
        }
    }

    fun refreshDecisionTree() {
        _currentStep.value?.id?.let { id ->
            _currentStep.value = decisionTree.getStep(
                id, 
                currentWorkflow?.availableIntervals ?: emptyList(),
                obdReader.getSupportedPidCommands()
            )
        }
    }

    private fun restoreStep(lastMessage: ChatMessage) {
        if (lastMessage.status == MessageStatus.ANALYZING) {
            _currentStep.value = decisionTree.getStep(ChatStepId.INTERRUPTED_ANALYSIS)
            return
        }

        if (lastMessage.sender == MessageSender.AGENT && lastMessage.stepId != null) {
            _currentStep.value = decisionTree.getStep(
                lastMessage.stepId, 
                currentWorkflow?.availableIntervals ?: emptyList(),
                obdReader.getSupportedPidCommands()
            )
            return
        }
        
        if (lastMessage.sender == MessageSender.USER) {
            // Restore from history if needed, but for now simple fallback
            _currentStep.value = decisionTree.getStep(
                ChatStepId.LIST_ANALYSIS,
                supportedPids = obdReader.getSupportedPidCommands()
            )
            return
        }

        _currentStep.value = decisionTree.getStep(
            ChatStepId.LIST_ANALYSIS,
            supportedPids = obdReader.getSupportedPidCommands()
        )
    }

    fun onOptionSelected(option: ChatOption) {
        viewModelScope.launch {
            insertMessage(ChatMessage(
                sender = MessageSender.USER, 
                text = option.text,
                optionId = option.id,
                stepId = _currentStep.value?.id
            ))

            if (option.id == "btn_continue_analysis") {
                continueInterruptedAnalysis()
                return@launch
            }

            if (option.id == "btn_start_over" || option.nextStepId == ChatStepId.LIST_ANALYSIS) {
                resetWorkflow()
                moveToStep(ChatStepId.LIST_ANALYSIS)
                return@launch
            }

            // 1. Initial selection from List of Analysis
            if (_currentStep.value?.id == ChatStepId.LIST_ANALYSIS) {
                val workflow = AnalysisWorkflow.fromId(option.id.removePrefix("analysis_"))
                if (workflow != null) {
                    currentWorkflow = workflow
                    currentInterval = workflow.interval
                    workflowQueue.clear()
                    workflowQueue.addAll(workflow.requiredSteps)
                    moveToNextStep()
                }
                return@launch
            }

            // 2. Specialized step handling
            when (_currentStep.value?.id) {
                ChatStepId.ANALYSIS_DURATION -> {
                    val interval = AnalysisInterval.fromId(option.id)
                    if (interval != null) {
                        currentInterval = interval
                    }
                    val workflow = currentWorkflow ?: return@launch
                    startAnalysis(workflow, customDuration = currentInterval?.toMillis())
                    resetWorkflow()
                    moveToStep(ChatStepId.LIST_ANALYSIS)
                }
                else -> {
                    option.nextStepId?.let { moveToStep(it) }
                }
            }
        }
    }

    private fun startDtcFetching() {
        viewModelScope.launch {
            obdReader.context.startService(Intent(obdReader.context, ObdService::class.java).apply {
                action = ObdService.ACTION_GET_FAULTS
            })
        }
    }

    private fun showInputDataSelection() {
        pidsRepo.getPids()
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({ allPids ->
                val supportedPids = obdReader.getSupportedPidCommands()
                val selectionItems = allPids.map { pid ->
                    SelectionItem(
                        id = pid.pidCode, 
                        text = pid.name ?: pid.pidCode, 
                        isSupported = supportedPids.contains(pid.pidCode),
                        iconRes = PidUtility.getDeviceIconIdBy(pid.pidCode)
                    )
                }.sortedByDescending { it.isSupported }

                viewModelScope.launch {
                    _currentStep.value = decisionTree.getStep(ChatStepId.INPUT_DATA_SELECTION).copy(selectionItems = selectionItems)
                }
            }, {
                Timber.e(it)
            })
            .addTo(disposables)
    }

    fun onSelectionConfirmed(selectedIds: List<String>) {
        viewModelScope.launch {
            val currentStepId = _currentStep.value?.id ?: return@launch
            tempSelectedIds = selectedIds
            
            insertMessage(ChatMessage(
                sender = MessageSender.USER, 
                selectedIds = selectedIds,
                stepId = currentStepId
            ))
            
            if (currentStepId == ChatStepId.DTC_SELECTION) {
                val workflow = currentWorkflow ?: AnalysisWorkflow.DTC
                startAnalysis(workflow, selectedIds)
                resetWorkflow()
                moveToStep(ChatStepId.LIST_ANALYSIS)
            } else {
                moveToNextStep()
            }
        }
    }

    private fun moveToNextStep() {
        val nextId = workflowQueue.poll()
        if (nextId != null) {
            viewModelScope.launch {
                moveToStep(nextId)
                if (nextId == ChatStepId.DTC_FETCHING) {
                    startDtcFetching()
                } else if (nextId == ChatStepId.INPUT_DATA_SELECTION) {
                    showInputDataSelection()
                }
            }
        } else {
            // No more steps - start analysis
            val workflow = currentWorkflow ?: return
            startAnalysis(workflow)
            resetWorkflow()
            viewModelScope.launch { moveToStep(ChatStepId.LIST_ANALYSIS) }
        }
    }

    private suspend fun moveToStep(stepId: ChatStepId, addToHistory: Boolean = true) {
        val currentStepValue = _currentStep.value
        val step = decisionTree.getStep(
            stepId, 
            currentWorkflow?.availableIntervals ?: emptyList(),
            obdReader.getSupportedPidCommands()
        )
        val currentId = currentStepValue?.id

        if (stepId == ChatStepId.LIST_ANALYSIS) {
            stepStack.clear()
        } else if (addToHistory && currentStepValue != null && currentId != null) {
            // Only add to stack if the step we are LEAVING was interactive
            if (currentStepValue.isInteractive && currentId != stepId && stepStack.lastOrNull() != currentId) {
                stepStack.add(currentId)
            }
        }
        
        _isBackVisible.value = stepStack.isNotEmpty()
        _currentStep.value = step

        val messages = chatDao.getAllMessages().first()
        val isChatEmpty = messages.none { it.sender == MessageSender.AGENT || it.sender == MessageSender.USER }

        val messageText = if (stepId == ChatStepId.LIST_ANALYSIS) {
            if (isChatEmpty) step.message else resourceManager.getString(R.string.ai_agent_whats_next)
        } else {
            step.message
        }

        val lastMsg = messages.firstOrNull()
        if (lastMsg?.sender == MessageSender.AGENT && lastMsg.stepId == stepId && lastMsg.text == messageText) {
            return
        }

        insertMessage(
            ChatMessage(
                sender = MessageSender.AGENT,
                text = messageText,
                options = step.options.map { it.text },
                stepId = stepId
            )
        )
    }

    private fun resetWorkflow() {
        currentWorkflow = null
        currentInterval = null
        workflowQueue.clear()
        tempSelectedIds = emptyList()
    }

    private fun continueInterruptedAnalysis() {
        viewModelScope.launch {
            val messages = chatDao.getAllMessages().first()
            val interruptedMessage = messages.find { it.status == MessageStatus.ANALYZING } ?: return@launch

            val workflow = interruptedMessage.analysisType ?: getWorkflowFromTitle(interruptedMessage.title) ?: return@launch
            val duration = if (interruptedMessage.duration > 0) interruptedMessage.duration else 10000L

            executeAnalysis(interruptedMessage.id, workflow, interruptedMessage.selectedIds, duration)
            moveToStep(ChatStepId.LIST_ANALYSIS)
        }
    }

    private fun getWorkflowFromTitle(title: String?): AnalysisWorkflow? {
        if (title == null) return null
        return when (title) {
            resourceManager.getString(R.string.analysis_dtc) -> AnalysisWorkflow.DTC
            resourceManager.getString(R.string.analysis_input_data) -> AnalysisWorkflow.INPUT_DATA
            resourceManager.getString(R.string.analysis_full) -> AnalysisWorkflow.FULL
            resourceManager.getString(R.string.analysis_fuel_consumption) -> AnalysisWorkflow.FUEL_CONSUMPTION
            resourceManager.getString(R.string.analysis_cooling_system) -> AnalysisWorkflow.COOLING_SYSTEM
            resourceManager.getString(R.string.analysis_o2_sensor) -> AnalysisWorkflow.O2_SENSOR
            resourceManager.getString(R.string.analysis_fuel_system) -> AnalysisWorkflow.FUEL_SYSTEM
            resourceManager.getString(R.string.analysis_ignition_system) -> AnalysisWorkflow.IGNITION_SYSTEM
            resourceManager.getString(R.string.analysis_engine_performance) -> AnalysisWorkflow.ENGINE_PERFORMANCE
            resourceManager.getString(R.string.analysis_egr_system) -> AnalysisWorkflow.EGR_SYSTEM
            resourceManager.getString(R.string.analysis_fuel_trims) -> AnalysisWorkflow.FUEL_TRIMS
            else -> null
        }
    }

    fun goBack() {
        if (stepStack.isNotEmpty()) {
            val prevStepId = stepStack.removeAt(stepStack.size - 1)
            viewModelScope.launch {
                moveToStep(prevStepId, addToHistory = false)
                // If we go back, we might need to restore the queue state, 
                // but for now simple jump back is enough as workflow state is kept
            }
        }
    }

    fun isBackVisible(): Boolean = stepStack.isNotEmpty()

    private fun startAnalysis(workflow: AnalysisWorkflow, selectedIds: List<String>? = null, customDuration: Long? = null) {
        viewModelScope.launch {
            val title = resourceManager.getString(workflow.titleRes)
            
            val idsToUse = selectedIds ?: tempSelectedIds
            val duration = customDuration ?: workflow.interval.toMillis()
            
            val agentMessageId = insertMessage(
                ChatMessage(
                    sender = MessageSender.AGENT,
                    status = MessageStatus.ANALYZING,
                    title = title,
                    selectedIds = idsToUse,
                    analysisType = workflow,
                    stepId = ChatStepId.LIST_ANALYSIS,
                    duration = duration
                )
            )
            executeAnalysis(agentMessageId, workflow, idsToUse, duration)
            tempSelectedIds = emptyList()
        }
    }

    private fun executeAnalysis(messageId: Long, workflow: AnalysisWorkflow, selectedIds: List<String>? = null, duration: Long) {
        val workRequest = OneTimeWorkRequestBuilder<AnalysisWorker>()
            .addTag("analysis_$messageId")
            .setInputData(
                workDataOf(
                    "message_id" to messageId,
                    "workflow" to workflow.name,
                    "duration" to duration,
                    "selected_ids" to selectedIds?.toTypedArray()
                )
            )
            .build()

        workManager.enqueue(workRequest)
    }

    fun stopAnalysis(messageId: Long) {
        viewModelScope.launch {
            workManager.cancelAllWorkByTag("analysis_$messageId")
            val msg = chatDao.getMessageById(messageId)
            if (msg != null) {
                chatDao.insertMessage(msg.copy(
                    status = MessageStatus.FAILED,
                    resId = R.string.ai_agent_analysis_stopped,
                    progress = 0,
                    remainingTime = 0
                ))
            }
        }
    }

    fun handleScrollToMessage(messageId: Long) {
        viewModelScope.launch {
            _scrollToMessageId.emit(messageId)
        }
    }

    private suspend fun insertMessage(message: ChatMessage): Long {
        val lastMessage = chatDao.getLastMessage()
        val now = System.currentTimeMillis()

        if (lastMessage == null || !isSameDay(lastMessage.timestamp, now)) {
            val dateText = SimpleDateFormat("dd MMMM", Locale.getDefault()).format(Date(now))
            chatDao.insertMessage(ChatMessage(sender = MessageSender.SYSTEM, text = dateText))
        }

        return chatDao.insertMessage(message.copy(timestamp = System.currentTimeMillis() + 10))
    }

    private fun isSameDay(t1: Long, t2: Long): Boolean {
        val cal1 = Calendar.getInstance().apply { timeInMillis = t1 }
        val cal2 = Calendar.getInstance().apply { timeInMillis = t2 }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    fun clearHistory() {
        viewModelScope.launch {
            chatDao.clearHistory()
            resetWorkflow()
            moveToStep(ChatStepId.LIST_ANALYSIS)
        }
    }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }
}
