package com.matvappstudio.obdapp.obd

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
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.data.local.prefs.PrefsRepo
import com.matvappstudio.obdapp.data.local.session.ObdSessionManager
import com.matvappstudio.obdapp.domain.model.MonitorStatus
import com.matvappstudio.obdapp.domain.repository.ICarsRepo
import com.matvappstudio.obdapp.obd.models.FaultStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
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

class ObdService : Service(), OnReceiveDataListener, OnReceiveFaultCodeListener {
    private val obdReader: OBDReader by inject()
    private val sessionManager: ObdSessionManager by inject()
    private val prefsRepo: PrefsRepo by inject()
    private val carsRepo: ICarsRepo by inject()
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var isForeground = false
    private var lastType: String? = null
    private var lastAddr: String? = null
    private var lastName: String? = null
    
    companion object {
        private val _obdDataFlow = MutableSharedFlow<Pair<String, String>>(
            replay = 1,
            onBufferOverflow = BufferOverflow.DROP_OLDEST
        )
        val obdDataFlow = _obdDataFlow.asSharedFlow()
        
        private val _voltageFlow = MutableSharedFlow<Float>(
            replay = 1,
            onBufferOverflow = BufferOverflow.DROP_OLDEST
        )
        val voltageFlow = _voltageFlow.asSharedFlow()

        private val _connectionFlow = MutableSharedFlow<String?>(extraBufferCapacity = 1, replay = 1)
        val connectionFlow = _connectionFlow.asSharedFlow()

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
                _connectionFlow.tryEmit(null)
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
            ACTION_GET_FAULTS -> obdReader.getFaults()
            ACTION_CLEAR_FAULTS -> {
                _currentFaults.value = emptySet()
                obdReader.clearSavedFaults()
            }
        }
        return START_STICKY
    }

    override fun onReceiveData(pid: String, value: String) {
        val floatVal = value.toFloatOrNull() ?: 0f
        serviceScope.launch {
            Timber.d("ObdService: onReceiveData $pid = $value")
            sessionManager.addDataPoint(pid, floatVal)
            _obdDataFlow.emit(pid to value)
        }
        sendBroadcast(Intent("com.matvappstudio.obdapp.OBD_DATA").apply {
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

    @SuppressLint("ForegroundServiceType")
    override fun onConnected(deviceName: String) {
        _readyFlow.tryEmit(false)
        _currentFaults.value = emptySet()
        serviceScope.launch {
            sessionManager.clearSession()
            
            // Apply custom initialization strings if Professional Mode is enabled
            val selectedCarId = prefsRepo.selectedCarId
            var customInit: List<String>? = null
            
            if (selectedCarId != -1L) {
                val cars = carsRepo.getAllCars().firstElement().blockingGet() ?: emptyList()
                val car = cars.find { it.id == selectedCarId }
                if (car != null && car.isProfessionalMode && !car.initString.isNullOrBlank()) {
                    customInit = car.initString.split(";").map { it.trim() }.filter { it.isNotEmpty() }
                    Timber.d("ObdService: Professional Mode ON. Applying custom init: $customInit")
                }
            }
            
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
        _connectionFlow.tryEmit(deviceName)
    }

    override fun onReady() {
        serviceScope.launch {
            _readyFlow.emit(true)
        }
    }

    override fun onDisconnected() {
        if (isForeground) {
            updateNotification(getString(R.string.disconnected))
        }
        _connectionFlow.tryEmit(null)
        serviceScope.launch { _readyFlow.emit(false) }
    }

    override fun onError(message: String) {
        _errorFlow.tryEmit(message)
        _connectionFlow.tryEmit(null)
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
