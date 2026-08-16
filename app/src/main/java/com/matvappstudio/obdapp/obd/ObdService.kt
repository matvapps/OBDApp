package com.matvappstudio.obdapp.obd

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
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import org.koin.android.ext.android.inject

class ObdService : Service(), OnReceiveDataListener, OnReceiveFaultCodeListener {
    private val obdReader: OBDReader by inject()
    
    companion object {
        private val _obdDataFlow = MutableSharedFlow<Pair<String, String>>(extraBufferCapacity = 64)
        val obdDataFlow = _obdDataFlow.asSharedFlow()
        
        private val _voltageFlow = MutableSharedFlow<Float>(extraBufferCapacity = 1)
        val voltageFlow = _voltageFlow.asSharedFlow()

        private val _connectionFlow = MutableSharedFlow<String?>(extraBufferCapacity = 1, replay = 1)
        val connectionFlow = _connectionFlow.asSharedFlow()

        const val ACTION_CONNECT_BT = "ACTION_CONNECT_BT"
        const val ACTION_CONNECT_WIFI = "ACTION_CONNECT_WIFI"
        const val ACTION_DISCONNECT = "ACTION_DISCONNECT"
        const val ACTION_UPDATE_DYNAMIC_PIDS = "ACTION_UPDATE_DYNAMIC_PIDS"
        const val ACTION_GET_FAULTS = "ACTION_GET_FAULTS"
        const val ACTION_CLEAR_FAULTS = "ACTION_CLEAR_FAULTS"

        private val _faultFlow = MutableSharedFlow<String>(extraBufferCapacity = 16)
        val faultFlow = _faultFlow.asSharedFlow()
        
        const val EXTRA_ADDRESS = "EXTRA_ADDRESS"
        const val EXTRA_NAME = "EXTRA_NAME"
        const val EXTRA_PIDS = "EXTRA_PIDS"
    }

    override fun onCreate() {
        super.onCreate()
        obdReader.addOnReceiveDataListener(this)
        obdReader.setOnReceiveFaultCodeListener(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("obd_service", "OBD Service", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(1, createNotification("OBD Service started"), ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE)
        } else {
            startForeground(1, createNotification("OBD Service started"))
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CONNECT_BT -> obdReader.connectToBtDevice(intent.getStringExtra(EXTRA_ADDRESS), intent.getStringExtra(EXTRA_NAME) ?: "Device")
            ACTION_CONNECT_WIFI -> obdReader.connectToWifiDevice()
            ACTION_DISCONNECT -> {
                obdReader.disconnect()
                stopForeground(true)
                stopSelf()
            }
            ACTION_UPDATE_DYNAMIC_PIDS -> {
                val pids = intent.getStringArrayListExtra(EXTRA_PIDS) ?: arrayListOf()
                obdReader.setVisiblePids(pids)
            }
            ACTION_GET_FAULTS -> obdReader.getFaults()
            ACTION_CLEAR_FAULTS -> obdReader.clearSavedFaults()
        }
        return START_STICKY
    }

    override fun onReceiveData(pid: String, value: String) {
        _obdDataFlow.tryEmit(pid to value)
        sendBroadcast(Intent("com.matvappstudio.obdapp.OBD_DATA").apply {
            putExtra("PID", pid)
            putExtra("VALUE", value)
        })
    }

    override fun onReceiveVoltage(voltage: Float) {
        _voltageFlow.tryEmit(voltage)
    }

    override fun onReceiveFaultCode(faultCode: String) {
        _faultFlow.tryEmit(faultCode)
    }

    override fun onConnected(deviceName: String) {
        updateNotification("Connected to $deviceName")
        _connectionFlow.tryEmit(deviceName)
    }

    override fun onDisconnected() {
        updateNotification("Disconnected")
        _connectionFlow.tryEmit(null)
    }

    private fun createNotification(text: String): Notification = NotificationCompat.Builder(this, "obd_service")
        .setContentTitle("OBDII Reader")
        .setContentText(text)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .build()

    private fun updateNotification(text: String) {
        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(1, createNotification(text))
    }

    override fun onBind(intent: Intent?): IBinder? = null
    override fun onDestroy() {
        obdReader.removeAddOnReceiveDataListener(this)
        super.onDestroy()
    }
}
