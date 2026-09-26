package com.matvappstudio.brrrum.obd

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.Message
import com.matvappstudio.brrrum.obd.connect.WifiService
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AndroidWifiTransport(
    private val context: Context
) : ObdTransport {

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Idle)
    override val connectionState = _connectionState.asStateFlow()

    private val dataChannel = Channel<String>(capacity = 64, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    private val handler = object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            when (msg.what) {
                1 -> { // MESSAGE_STATE_CHANGE
                    val stateInt = msg.arg1
                    _connectionState.value = when (stateInt) {
                        WifiService.STATE_CONNECTED -> ConnectionState.Connected("WiFi OBD", "Wifi")
                        WifiService.STATE_CONNECTING -> ConnectionState.Connecting
                        else -> {
                            if (_connectionState.value is ConnectionState.Error) _connectionState.value
                            else ConnectionState.Idle
                        }
                    }
                }
                2 -> { // MESSAGE_READ
                    val readMessage = msg.obj as String
                    dataChannel.trySend(readMessage)
                }
                5 -> { // MESSAGE_TOAST
                    _connectionState.value = ConnectionState.Error("WiFi error")
                }
            }
        }
    }

    private var wifiService: WifiService? = WifiService(context, handler)

    override suspend fun connect(address: String?): Boolean {
        _connectionState.value = ConnectionState.Connecting
        wifiService?.connect()
        return true
    }

    override suspend fun disconnect() {
        wifiService?.disconnect()
        _connectionState.value = ConnectionState.Idle
    }

    override suspend fun write(command: String): Boolean {
        val bytes = (command + "\r").toByteArray()
        wifiService?.write(bytes)
        return true
    }

    override suspend fun read(): String? {
        return dataChannel.tryReceive().getOrNull()
    }

    override fun flush() {
        while (dataChannel.tryReceive().isSuccess) {
            // Drain stale responses
        }
    }

    override fun isConnected(): Boolean {
        return wifiService?.state == WifiService.STATE_CONNECTED
    }
}
