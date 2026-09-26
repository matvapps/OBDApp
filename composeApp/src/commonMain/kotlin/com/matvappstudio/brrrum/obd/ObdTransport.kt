package com.matvappstudio.brrrum.obd

import kotlinx.coroutines.flow.Flow

interface ObdTransport {
    val connectionState: Flow<ConnectionState>
    
    suspend fun connect(address: String? = null): Boolean
    suspend fun disconnect()
    
    suspend fun write(command: String): Boolean
    suspend fun read(): String?
    fun flush() {}
    
    fun isConnected(): Boolean
}

sealed class ConnectionState {
    data object Idle : ConnectionState()
    data object Connecting : ConnectionState()
    data class Connected(val deviceName: String, val type: String = "Bluetooth") : ConnectionState()
    data class Error(val message: String) : ConnectionState()
}
