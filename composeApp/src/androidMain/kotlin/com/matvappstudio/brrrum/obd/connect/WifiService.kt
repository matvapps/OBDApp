package com.matvappstudio.brrrum.obd.connect

import android.content.Context
import android.net.wifi.WifiManager
import android.os.Bundle
import android.os.Handler
import com.matvappstudio.brrrum.obd.ObdContract
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket

class WifiService(private val mContext: Context, private val mWIFIHandler: Handler) {
    companion object {
        const val STATE_NONE = 0
        const val STATE_LISTEN = 1
        const val STATE_CONNECTING = 2
        const val STATE_CONNECTED = 3

        const val MESSAGE_STATE_CHANGE = 1
        const val MESSAGE_READ = 2
        const val MESSAGE_WRITE = 3
        const val MESSAGE_DEVICE_NAME = 4
        const val MESSAGE_TOAST = 5
    }

    private var mSocket: Socket? = null
    private var mConnecting = false
    private var wifiLock: WifiManager.WifiLock? = null
    var state = STATE_NONE
        private set(value) {
            field = value
            mWIFIHandler.obtainMessage(MESSAGE_STATE_CHANGE, value, -1).sendToTarget()
        }

    private var outStream: OutputStream? = null
    private var inStream: InputStream? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var connectJob: Job? = null
    private var readJob: Job? = null

    fun connect(): Boolean {
        if (mConnecting || isConnected) return false
        state = STATE_CONNECTING
        val wifi = mContext.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        if (wifiLock == null) {
            wifiLock = wifi.createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "HighPerf wifi lock")
        }
        if (wifiLock?.isHeld == false) wifiLock?.acquire()
        
        mConnecting = true
        startConnectionLoop()
        return true
    }

    private fun startConnectionLoop() {
        connectJob?.cancel()
        connectJob = scope.launch {
            val sharedPrefs = mContext.getSharedPreferences("brrrum_prefs", Context.MODE_PRIVATE)
            val ip = sharedPrefs.getString("key_wifi_ip", "192.168.0.10") ?: "192.168.0.10"
            val port = sharedPrefs.getInt("key_wifi_port", 35000)

            while (isActive && mConnecting && !isConnected) {
                try {
                    val socket = Socket()
                    socket.connect(InetSocketAddress(ip, port), 5000)
                    mSocket = socket
                    inStream = socket.getInputStream()
                    outStream = socket.getOutputStream()
                    state = STATE_CONNECTED
                    mConnecting = false
                    
                    val msg = mWIFIHandler.obtainMessage(MESSAGE_DEVICE_NAME)
                    val bundle = Bundle()
                    bundle.putString(ObdContract.DEVICE_NAME, "WiFi OBD")
                    msg.data = bundle
                    mWIFIHandler.sendMessage(msg)
                    
                    startReading()
                } catch (e: IOException) {
                    connectionFailed()
                    if (!mConnecting) break
                    delay(10000)
                }
            }
        }
    }

    private fun startReading() {
        readJob?.cancel()
        readJob = scope.launch {
            val input = inStream ?: return@launch
            val res = StringBuilder()
            try {
                while (isActive && isConnected) {
                    val b = input.read()
                    if (b == -1) break
                    val c = b.toChar()
                    if (c == '>') {
                        val rawData = res.toString().trim()
                        mWIFIHandler.obtainMessage(MESSAGE_READ, rawData.length, -1, rawData).sendToTarget()
                        res.setLength(0)
                    } else {
                        res.append(c)
                    }
                }
            } catch (e: Exception) {
            } finally {
                if (state != STATE_NONE) connectionLost()
            }
        }
    }

    fun disconnect() {
        if (wifiLock?.isHeld == true) wifiLock?.release()
        mConnecting = false
        connectJob?.cancel()
        readJob?.cancel()
        scope.launch {
            try {
                mSocket?.close()
            } finally {
                mSocket = null
                inStream = null
                outStream = null
                state = STATE_NONE
            }
        }
    }

    val isConnected: Boolean get() = mSocket?.isConnected == true

    fun write(buffer: ByteArray?) {
        if (state != STATE_CONNECTED || buffer == null) return
        scope.launch {
            try {
                outStream?.write(buffer)
                outStream?.flush()
                mWIFIHandler.obtainMessage(MESSAGE_WRITE, -1, -1, buffer).sendToTarget()
            } catch (e: Exception) {
                connectionLost()
            }
        }
    }

    private fun connectionFailed() {
        val msg = mWIFIHandler.obtainMessage(MESSAGE_TOAST)
        val bundle = Bundle()
        bundle.putString(ObdContract.CONNECTION_STATUS, ObdContract.ConnectionStatus.WIFI_CONNECTION_FAILED.value)
        msg.data = bundle
        mWIFIHandler.sendMessage(msg)
        state = STATE_NONE
    }

    private fun connectionLost() {
        if (state == STATE_NONE) return
        val msg = mWIFIHandler.obtainMessage(MESSAGE_TOAST)
        val bundle = Bundle()
        bundle.putString(ObdContract.CONNECTION_STATUS, ObdContract.ConnectionStatus.CONNECTION_LOST.value)
        msg.data = bundle
        mWIFIHandler.sendMessage(msg)
        state = STATE_NONE
    }
}
