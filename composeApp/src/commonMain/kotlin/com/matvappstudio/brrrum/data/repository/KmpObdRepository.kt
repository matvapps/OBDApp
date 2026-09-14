package com.matvappstudio.brrrum.data.repository

import com.matvappstudio.brrrum.domain.model.MonitorStatus
import com.matvappstudio.brrrum.domain.repository.ObdRepository
import com.matvappstudio.brrrum.obd.KmpObdReader
import com.matvappstudio.brrrum.obd.ObdTransport
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class KmpObdRepository(
    private val reader: KmpObdReader,
    private val btTransportFactory: (String) -> ObdTransport,
    private val wifiTransport: ObdTransport,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
) : ObdRepository {

    private val _connectionState = MutableStateFlow<String?>(null)
    override val connectionState = _connectionState.asStateFlow()

    override val obdDataFlow = reader.data.filterIsInstance<KmpObdReader.ObdData.PidValue>()
        .map { it.pid to it.value }
    
    override val voltageFlow = reader.data.filterIsInstance<KmpObdReader.ObdData.Voltage>()
        .map { it.voltage }

    private val _readyFlow = MutableSharedFlow<Boolean>(replay = 1)
    override val readyFlow = _readyFlow.asSharedFlow()

    private val _supportedPidsFlow = MutableStateFlow<List<String>>(emptyList())
    override val supportedPidsFlow = _supportedPidsFlow.asStateFlow()

    override val errorFlow = reader.events.filterIsInstance<KmpObdReader.ObdEvent.Error>()
        .map { it.message }

    private val _monitorStatusFlow = MutableStateFlow<MonitorStatus?>(null)
    override val monitorStatusFlow = _monitorStatusFlow.asStateFlow()

    private val _scanningStateFlow = MutableStateFlow(false)
    override val scanningStateFlow = _scanningStateFlow.asStateFlow()

    init {
        scope.launch {
            reader.events.collect { event ->
                when (event) {
                    is KmpObdReader.ObdEvent.Connected -> {
                        _connectionState.value = "Connected" // Should get real name from transport
                    }
                    is KmpObdReader.ObdEvent.Ready -> {
                        _readyFlow.emit(true)
                    }
                    is KmpObdReader.ObdEvent.Disconnected -> {
                        _connectionState.value = null
                        _readyFlow.emit(false)
                    }
                    else -> {}
                }
            }
        }
        
        scope.launch {
            reader.data.filterIsInstance<KmpObdReader.ObdData.Monitor>().collect {
                _monitorStatusFlow.value = it.status
            }
        }
    }

    override suspend fun connectBt(address: String, name: String) {
        // Here we might need to switch transport in the reader
        // For simplicity, let's assume reader uses the provided transport
        reader.connect()
    }

    override suspend fun connectWifi() {
        reader.connect()
    }

    override suspend fun disconnect() {
        reader.disconnect()
    }

    override fun isConnected(): Boolean = connectionState.value != null

    override fun getFaults() {
        // reader.getFaults()
    }

    override fun clearFaults() {
        // reader.clearFaults()
    }
}
