package com.matvappstudio.brrrum.obd.connect

import android.content.Context
import android.net.wifi.WifiManager
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.widget.Toast
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.obd.OBDReader
import com.matvappstudio.brrrum.obd.ObdContract
import com.matvappstudio.brrrum.utils.CustomToast.showToast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber.Forest.d
import timber.log.Timber.Forest.e
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket

class WifiService(private val mContext: Context, private val mWIFIHandler: Handler) {
    private var mSocket: Socket? = null
    private var mConnecting = false
    private var wifiLock: WifiManager.WifiLock? = null
    private var mState = STATE_NONE

    var outStream: OutputStream? = null
    var inStream: InputStream? = null

    private var serverIpAddress = "192.168.0.10"
    private var serverPort = 35000
    private var deviceName = "Elm327"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var connectJob: Job? = null
    private var readJob: Job? = null

    @get:Synchronized
    @set:Synchronized
    var state: Int
        get() = mState
        private set(value) {
            d("setState() $mState -> $value")
            mState = value
            // Give the new state to the Handler so the UI Activity can update
            mWIFIHandler.obtainMessage(OBDReader.MESSAGE_STATE_CHANGE, value, -1).sendToTarget()
        }

    fun connect(): Boolean {
        if (mConnecting || isConnected) return false
        state = STATE_CONNECTING

        val wifi = mContext.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        if (wifiLock == null) {
            this.wifiLock = wifi.createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "HighPerf wifi lock")
        }

        if (wifiLock != null && !wifiLock!!.isHeld) {
            wifiLock!!.acquire()
        }

        if (!wifi.isWifiEnabled) {
            e("WiFi is disabled")
            connectionFailed()
            return false
        }

        val wifiInfo = wifi.connectionInfo
        val name = wifiInfo.ssid
        d("Attempting WiFi connection. Current SSID: $name")

        mConnecting = true
        if (name != null) {
            deviceName = name.replace("\"", "")
        }

        startConnectionLoop()
        return true
    }

    private fun startConnectionLoop() {
        connectJob?.cancel()
        connectJob = scope.launch {
            val prefs = PrefsRepo(mContext)
            serverIpAddress = prefs.wifiIp
            serverPort = prefs.wifiPort

            while (isActive && mConnecting && !isConnected) {
                try {
                    val socket = Socket()
                    socket.connect(InetSocketAddress(serverIpAddress, serverPort), 5000)
                    socket.keepAlive = true
                    mSocket = socket

                    inStream = socket.getInputStream()
                    outStream = socket.getOutputStream()

                    state = STATE_CONNECTED
                    mConnecting = false

                    // Send the name of the connected device back to the UI Activity
                    val msg = mWIFIHandler.obtainMessage(OBDReader.MESSAGE_DEVICE_NAME)
                    val bundle = Bundle()
                    bundle.putString(ObdContract.DEVICE_NAME, deviceName)
                    msg.data = bundle
                    mWIFIHandler.sendMessage(msg)

                    withContext(Dispatchers.Main) {
                        showToast(mContext, "Connected to device", null, Toast.LENGTH_SHORT)
                    }

                    startReading()
                } catch (e: IOException) {
                    e("WiFi connection error: $e")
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
                        mWIFIHandler.obtainMessage(OBDReader.MESSAGE_READ, rawData.length, -1, rawData).sendToTarget()
                        res.setLength(0)
                    } else {
                        res.append(c)
                    }
                }
            } catch (e: Exception) {
                e("Read error: $e")
            } finally {
                if (mState != STATE_NONE) connectionLost()
            }
        }
    }

    fun disconnect() {
        if (wifiLock != null && wifiLock!!.isHeld) wifiLock!!.release()

        mConnecting = false
        connectJob?.cancel()
        readJob?.cancel()
        
        scope.launch {
            try {
                mSocket?.close()
            } catch (e: Exception) {
                Log.d(TAG, "disconnect: " + Log.getStackTraceString(e))
            } finally {
                mSocket = null
                inStream = null
                outStream = null
                state = STATE_NONE
            }
        }
    }

    val isConnected: Boolean
        get() = (mSocket != null && mSocket!!.isConnected)

    fun write(buffer: ByteArray?) {
        if (state != STATE_CONNECTED || buffer == null) return
        scope.launch {
            try {
                outStream?.write(buffer)
                outStream?.flush()
                d("WiFi write: " + String(buffer).trim())
                mWIFIHandler.obtainMessage(OBDReader.MESSAGE_WRITE, -1, -1, buffer).sendToTarget()
            } catch (e: Exception) {
                e.printStackTrace()
                connectionLost()
            }
        }
    }

    private fun connectionFailed() {
        val msg = mWIFIHandler.obtainMessage(OBDReader.MESSAGE_TOAST)
        val bundle = Bundle()
        bundle.putString(
            ObdContract.CONNECTION_STATUS,
            ObdContract.ConnectionStatus.WIFI_CONNECTION_FAILED.getValue()
        )
        msg.data = bundle
        mWIFIHandler.sendMessage(msg)
        state = STATE_NONE
    }

    private fun connectionLost() {
        if (mState == STATE_NONE) return
        val msg = mWIFIHandler.obtainMessage(OBDReader.MESSAGE_TOAST)
        val bundle = Bundle()
        bundle.putString(
            ObdContract.CONNECTION_STATUS,
            ObdContract.ConnectionStatus.CONNECTION_LOST.getValue()
        )
        msg.data = bundle
        mWIFIHandler.sendMessage(msg)
        state = STATE_NONE
    }

    companion object {
        const val STATE_NONE: Int = 0
        const val STATE_LISTEN: Int = 1
        const val STATE_CONNECTING: Int = 2
        const val STATE_CONNECTED: Int = 3
        private const val TAG = "OBDWifiManager"
    }
}
