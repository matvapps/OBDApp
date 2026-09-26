package com.matvappstudio.brrrum.obd

import android.content.Context
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest

class AndroidObdTransport(private val context: Context) : ObdTransport {
    private val _delegate = MutableStateFlow<ObdTransport?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    override val connectionState: Flow<ConnectionState> = _delegate.flatMapLatest { 
        it?.connectionState ?: emptyFlow()
    }

    override suspend fun connect(address: String?): Boolean {
        // Simple heuristic: if it looks like a MAC address, it's Bluetooth.
        // Otherwise, assume WiFi (or use the one that was set up)
        val isBluetooth = address?.contains(":") == true
        
        val transport = if (isBluetooth) {
            AndroidBluetoothTransport(context, address!!)
        } else {
            AndroidWifiTransport(context)
        }
        
        _delegate.value = transport
        KmpObdService.start(context)
        
        val success = transport.connect(address)
        if (!success) {
            KmpObdService.stop(context)
        }
        return success
    }

    override suspend fun disconnect() {
        _delegate.value?.disconnect()
        _delegate.value = null
        KmpObdService.stop(context)
    }

    override suspend fun write(command: String): Boolean {
        return _delegate.value?.write(command) ?: false
    }

    override suspend fun read(): String? {
        return _delegate.value?.read()
    }

    override fun flush() {
        _delegate.value?.flush()
    }

    override fun isConnected(): Boolean {
        return _delegate.value?.isConnected() ?: false
    }
}

