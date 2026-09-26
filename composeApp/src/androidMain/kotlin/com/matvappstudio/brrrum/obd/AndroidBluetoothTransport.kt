package com.matvappstudio.brrrum.obd

import android.bluetooth.BluetoothManager
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.Message
import com.matvappstudio.brrrum.obd.connect.BluetoothService
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AndroidBluetoothTransport(
    private val context: Context,
    private val deviceAddress: String
) : ObdTransport {

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Idle)
    override val connectionState = _connectionState.asStateFlow()

    private val dataChannel = Channel<String>(capacity = 64, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    private var lastDeviceName: String = "Bluetooth Device"

    private val handler = object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            when (msg.what) {
                1 -> { // MESSAGE_STATE_CHANGE
                    val stateInt = msg.arg1
                    _connectionState.value = when (stateInt) {
                        BluetoothService.STATE_CONNECTED -> ConnectionState.Connected(lastDeviceName, "Bluetooth")
                        BluetoothService.STATE_CONNECTING -> ConnectionState.Connecting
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
                4 -> { // MESSAGE_DEVICE_NAME
                    lastDeviceName = msg.data.getString(ObdContract.DEVICE_NAME) ?: "Bluetooth Device"
                }
                5 -> { // MESSAGE_TOAST
                    _connectionState.value = ConnectionState.Error("Bluetooth error")
                }
            }
        }
    }

    private var bluetoothService: BluetoothService? = BluetoothService(context, handler)

    override suspend fun connect(address: String?): Boolean {
        return try {
            val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
            val adapter = bluetoothManager.adapter ?: return false
            val addr = address ?: deviceAddress
            if (addr.isBlank()) return false

            val device = adapter.getRemoteDevice(addr)
            _connectionState.value = ConnectionState.Connecting
            bluetoothService?.connect(device)
            true
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.Error("Invalid address or BT error")
            false
        }
    }

    override suspend fun disconnect() {
        bluetoothService?.stop()
        _connectionState.value = ConnectionState.Idle
    }

    override suspend fun write(command: String): Boolean {
        val bytes = (command + "\r").toByteArray()
        bluetoothService?.write(bytes)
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
        return bluetoothService?.state == BluetoothService.STATE_CONNECTED
    }
}
