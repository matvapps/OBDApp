package com.matvappstudio.brrrum.obd

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.dao.ChatDao
import com.matvappstudio.brrrum.data.db.app.entities.ChatMessage
import com.matvappstudio.brrrum.data.db.app.entities.MessageSender
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.data.local.session.ObdSessionManager
import com.matvappstudio.brrrum.domain.model.MonitorStatus
import com.matvappstudio.brrrum.domain.repository.ICarsRepo
import com.matvappstudio.brrrum.domain.util.IResourceManager
import com.matvappstudio.brrrum.obd.models.FaultStatus
import com.matvappstudio.brrrum.obd.models.PidObj
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ObdService : Service(), OnReceiveDataListener, OnReceiveFaultCodeListener {
    private val obdReader: OBDReader by inject()
    private val sessionManager: ObdSessionManager by inject()
    private val prefsRepo: PrefsRepo by inject()
    private val carsRepo: ICarsRepo by inject()
    private val chatDao: ChatDao by inject()
    private val resourceManager: IResourceManager by inject()
    
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var isForeground = false
    private var lastType: String? = null
    private var lastAddr: String? = null
    private var lastName: String? = null
    private var carChangeJob: Job? = null
    
    private val activeChartPids = mutableSetOf<String>()
    private val aiAgentPids = mutableSetOf<String>()

    companion object {
        private val _obdDataFlow = MutableSharedFlow<Pair<String, String>>(
            replay = 1,
            extraBufferCapacity = 64,
            onBufferOverflow = BufferOverflow.DROP_OLDEST
        )
        val obdDataFlow = _obdDataFlow.asSharedFlow()
        
        private val _voltageFlow = MutableSharedFlow<Float>(
            replay = 1,
            onBufferOverflow = BufferOverflow.DROP_OLDEST
        )
        val voltageFlow = _voltageFlow.asSharedFlow()

        private val _connectionFlow = MutableStateFlow<String?>(null)
        val connectionFlow = _connectionFlow.asStateFlow()

        private val _readyFlow = MutableSharedFlow<Boolean>(extraBufferCapacity = 1, replay = 1)
        val readyFlow = _readyFlow.asSharedFlow()

        private val _supportedPidsFlow = MutableStateFlow<List<String>>(emptyList())
        val supportedPidsFlow = _supportedPidsFlow.asStateFlow()

        private val _errorFlow = MutableSharedFlow<String>(extraBufferCapacity = 1)
        val errorFlow = _errorFlow.asSharedFlow()

        const val ACTION_CONNECT_BT = "ACTION_CONNECT_BT"
        const val ACTION_CONNECT_WIFI = "ACTION_CONNECT_WIFI"
        const val ACTION_DISCONNECT = "ACTION_DISCONNECT"
        const val ACTION_UPDATE_UNITS = "ACTION_UPDATE_UNITS"
        const val ACTION_UPDATE_STATIC_PIDS = "ACTION_UPDATE_STATIC_PIDS"
        const val ACTION_UPDATE_DYNAMIC_PIDS = "ACTION_UPDATE_DYNAMIC_PIDS"
        const val ACTION_UPDATE_CHART_PIDS = "ACTION_UPDATE_CHART_PIDS"
        const val ACTION_UPDATE_AI_PIDS = "ACTION_UPDATE_AI_PIDS"
        const val ACTION_GET_FAULTS = "ACTION_GET_FAULTS"
        const val ACTION_CLEAR_FAULTS = "ACTION_CLEAR_FAULTS"

        private val _faultFlow = MutableSharedFlow<Pair<String, FaultStatus>>(extraBufferCapacity = 16)
        val faultFlow = _faultFlow.asSharedFlow()

        private val _currentFaults = MutableStateFlow<Set<Pair<String, FaultStatus>>>(emptySet())
        val currentFaults: StateFlow<Set<Pair<String, FaultStatus>>> = _currentFaults.asStateFlow()

        private val _scanningStateFlow = MutableStateFlow(false)
        val scanningStateFlow = _scanningStateFlow.asStateFlow()

        private val _monitorStatusFlow = MutableStateFlow<MonitorStatus?>(null)
        val monitorStatusFlow = _monitorStatusFlow.asStateFlow()

        private val _commandSentFlow = MutableSharedFlow<String>(extraBufferCapacity = 1)
        val commandSentFlow = _commandSentFlow.asSharedFlow()
        
        const val EXTRA_ADDRESS = "EXTRA_ADDRESS"
        const val EXTRA_NAME = "EXTRA_NAME"
        const val EXTRA_PIDS = "EXTRA_PIDS"
    }

    override fun onCreate() {
        super.onCreate()
        serviceScope.launch {
            sessionManager.checkAndPrepareSession()
        }
        obdReader.addOnReceiveDataListener(this)
        obdReader.setOnReceiveFaultCodeListener(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("obd_service", getString(R.string.title_connection), NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        observeCarChanges()
    }

    private fun observeCarChanges() {
        carChangeJob?.cancel()
        carChangeJob = serviceScope.launch {
            prefsRepo.selectedCarIdFlow.collect { carId ->
                sessionManager.updateCarId(carId)
                if (obdReader.isConnected()) {
                    val carName = getCarName(carId)
                    insertSystemMessage(
                        resId = R.string.ai_agent_profile_changed,
                        formatArgs = listOf(carName)
                    )
                }
            }
        }
    }

    private suspend fun getCarName(carId: Long): String {
        return if (carId != -1L) {
            try {
                val car = carsRepo.getCarById(carId)
                    .firstElement()
                    .blockingGet()
                car?.name ?: resourceManager.getString(R.string.car_label_default)
            } catch (_: Exception) {
                resourceManager.getString(R.string.car_label_default)
            }
        } else {
            resourceManager.getString(R.string.default_car_profile)
        }
    }

    private fun insertSystemMessage(resId: Int, formatArgs: List<String>? = null) {
        serviceScope.launch {
            val now = System.currentTimeMillis()
            val lastMsg = chatDao.getLastMessage()
            
            if (lastMsg == null || !isSameDay(lastMsg.timestamp, now)) {
                val dateText = SimpleDateFormat("dd MMMM", Locale.getDefault()).format(Date(now))
                chatDao.insertMessage(ChatMessage(sender = MessageSender.SYSTEM, text = dateText))
            }
            
            chatDao.insertMessage(ChatMessage(
                sender = MessageSender.SYSTEM,
                resId = resId,
                formatArgs = formatArgs,
                timestamp = System.currentTimeMillis() + 10
            ))
        }
    }

    private fun isSameDay(t1: Long, t2: Long): Boolean {
        val cal1 = Calendar.getInstance().apply { timeInMillis = t1 }
        val cal2 = Calendar.getInstance().apply { timeInMillis = t2 }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        obdReader.isMetric = prefsRepo.isMetric
        when (intent?.action) {
            ACTION_CONNECT_BT -> {
                val addr = intent.getStringExtra(EXTRA_ADDRESS)
                val name = intent.getStringExtra(EXTRA_NAME) ?: "Device"
                lastType = "BT"
                lastAddr = addr
                lastName = name
                obdReader.connectToBtDevice(addr, name)
            }
            ACTION_CONNECT_WIFI -> {
                lastType = "WIFI"
                obdReader.connectToWifiDevice()
            }
            ACTION_DISCONNECT -> {
                obdReader.disconnect()
                _connectionFlow.value = null
                _supportedPidsFlow.value = emptyList()
                _currentFaults.value = emptySet()
                _monitorStatusFlow.value = null
                if (isForeground) {
                    stopForeground(true)
                    isForeground = false
                }
                stopSelf()
            }
            ACTION_UPDATE_UNITS -> {
                obdReader.isMetric = prefsRepo.isMetric
            }
            ACTION_UPDATE_STATIC_PIDS -> {
                val pids = intent.getStringArrayListExtra(EXTRA_PIDS) ?: arrayListOf()
                obdReader.setStaticPids(pids)
            }
            ACTION_UPDATE_DYNAMIC_PIDS -> {
                val pids = intent.getStringArrayListExtra(EXTRA_PIDS) ?: arrayListOf()
                obdReader.setVisiblePids(pids)
            }
            ACTION_UPDATE_CHART_PIDS -> {
                val pids = intent.getStringArrayListExtra(EXTRA_PIDS) ?: arrayListOf()
                activeChartPids.clear()
                activeChartPids.addAll(pids)
                syncExtraPids()
            }
            ACTION_UPDATE_AI_PIDS -> {
                val pids = intent.getStringArrayListExtra(EXTRA_PIDS) ?: arrayListOf()
                aiAgentPids.clear()
                aiAgentPids.addAll(pids)
                syncExtraPids()
            }
            ACTION_GET_FAULTS -> obdReader.getFaults()
            ACTION_CLEAR_FAULTS -> {
                _currentFaults.value = emptySet()
                obdReader.clearSavedFaults()
            }
        }
        return START_STICKY
    }

    private fun syncExtraPids() {
        val combined = (activeChartPids + aiAgentPids).distinct()
        val pidObjs = combined.map { code ->
            when {
                code == "ATRV" -> PidObj(pid = "ATRV", mode = "")
                code == "03" || code == "07" || code == "0A" -> PidObj(pid = "", mode = code)
                code.length >= 4 -> PidObj(pid = code.substring(2), mode = code.substring(0, 2))
                else -> PidObj(pid = code)
            }
        }
        obdReader.setAdditionalPidCommands(pidObjs)
    }

    override fun onReceiveData(pid: String, value: String, raw: String?) {
        val floatVal = value.toFloatOrNull() ?: 0f
        serviceScope.launch {
            // Timber.d("ObdService: onReceiveData $pid = $value")
            
            val shouldSave = prefsRepo.isHistoryEnabled || activeChartPids.contains(pid)
            sessionManager.addDataPoint(pid, floatVal, formatted = value, raw = raw, forceSave = shouldSave)
            
            _obdDataFlow.emit(pid to value)
        }
        sendBroadcast(Intent("com.matvappstudio.brrrum.OBD_DATA").apply {
            putExtra("PID", pid)
            putExtra("VALUE", value)
        })
    }

    override fun onReceiveVoltage(voltage: Float) {
        serviceScope.launch {
            _voltageFlow.emit(voltage)
        }
    }

    override fun onReceiveFaultCode(faultCode: String, status: FaultStatus) {
        serviceScope.launch {
            val entry = faultCode to status
            _currentFaults.update { it + entry }
            _faultFlow.emit(entry)
        }
    }

    override fun onFaultScanningStateChanged(isScanning: Boolean) {
        _scanningStateFlow.value = isScanning
    }

    override fun onSupportedPidsReceived(pids: List<String>) {
        _supportedPidsFlow.value = pids
    }

    override fun onMonitorStatusReceived(status: MonitorStatus) {
        _monitorStatusFlow.value = status
    }

    override fun onCommandSent(pid: String) {
        _commandSentFlow.tryEmit(pid)
    }

    @SuppressLint("ForegroundServiceType")
    override fun onConnected(deviceName: String) {
        _readyFlow.tryEmit(false)
        _currentFaults.value = emptySet()
        
        // Reset active PIDs lists on new connection
        activeChartPids.clear()
        aiAgentPids.clear()
        syncExtraPids()
        
        serviceScope.launch {
            sessionManager.startSession(prefsRepo.selectedCarId, lastType ?: "UNKNOWN")
            
            // Apply custom initialization strings if Professional Mode is enabled
            val selectedCarId = prefsRepo.selectedCarId
            val carName = getCarName(selectedCarId)
            var customInit: List<String>? = null
            
            if (selectedCarId != -1L) {
                val cars = carsRepo.getAllCars().firstElement().blockingGet() ?: emptyList()
                val car = cars.find { it.id == selectedCarId }
                if (car != null && car.isProfessionalMode && !car.initString.isNullOrBlank()) {
                    customInit = car.initString.split(";").map { it.trim() }.filter { it.isNotEmpty() }
                    Timber.d("ObdService: Professional Mode ON. Applying custom init: $customInit")
                }
            }
            
            insertSystemMessage(
                resId = R.string.ai_agent_connected_status,
                formatArgs = listOf(deviceName, carName)
            )
            
            obdReader.reset(customInit)
        }
        
        prefsRepo.lastConnectionType = lastType
        prefsRepo.lastProtocol = obdReader.protocolNum
        if (lastType == "BT") {
            prefsRepo.lastBtAddress = lastAddr
            prefsRepo.lastBtName = lastName
        }

        val notification = createNotification(getString(R.string.title_connected_to, deviceName))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE)
        } else {
            startForeground(1, notification)
        }
        isForeground = true
        _connectionFlow.value = deviceName
    }

    override fun onReady() {
        serviceScope.launch {
            _readyFlow.emit(true)
        }
    }

    override fun onDisconnected() {
        activeChartPids.clear()
        aiAgentPids.clear()
        syncExtraPids()
        
        serviceScope.launch {
            sessionManager.endSession()
        }
        if (isForeground) {
            updateNotification(getString(R.string.disconnected))
        }
        _connectionFlow.value = null
        insertSystemMessage(R.string.ai_agent_no_connection)
        serviceScope.launch { _readyFlow.emit(false) }
    }

    override fun onError(message: String) {
        _errorFlow.tryEmit(message)
        _connectionFlow.value = null
        serviceScope.launch { _readyFlow.emit(false) }
    }

    private fun createNotification(text: String): Notification = NotificationCompat.Builder(this, "obd_service")
        .setContentTitle(getString(R.string.title_connection))
        .setContentText(text)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .setOngoing(true)
        .setAutoCancel(false)
        .build()

    private fun updateNotification(text: String) {
        if (isForeground) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.notify(1, createNotification(text))
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
    override fun onDestroy() {
        obdReader.removeAddOnReceiveDataListener(this)
        serviceScope.launch {
            sessionManager.clearSession()
        }
        super.onDestroy()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        // If app is swiped away, we stop the service and clear session
        // This aligns with "session ends when app is closed completely"
        serviceScope.launch {
            sessionManager.clearSession()
            stopSelf()
        }
    }
}
