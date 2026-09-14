package com.matvappstudio.brrrum.domain.repository

import com.matvappstudio.brrrum.domain.model.MonitorStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface ObdRepository {
    val connectionState: StateFlow<String?>
    val obdDataFlow: Flow<Pair<String, String>>
    val voltageFlow: Flow<Float>
    val readyFlow: Flow<Boolean>
    val supportedPidsFlow: StateFlow<List<String>>
    val errorFlow: Flow<String>
    val monitorStatusFlow: StateFlow<MonitorStatus?>
    val scanningStateFlow: StateFlow<Boolean>

    suspend fun connectBt(address: String, name: String)
    suspend fun connectWifi()
    suspend fun disconnect()
    
    fun isConnected(): Boolean
    fun getFaults()
    fun clearFaults()
}
