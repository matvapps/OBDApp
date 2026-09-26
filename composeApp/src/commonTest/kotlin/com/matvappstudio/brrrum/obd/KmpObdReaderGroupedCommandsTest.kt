package com.matvappstudio.brrrum.obd

import com.matvappstudio.brrrum.obd.models.PidObj
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertTrue

class KmpObdReaderGroupedCommandsTest {

    private class FakeObdTransport : ObdTransport {
        private val _state = MutableStateFlow<ConnectionState>(ConnectionState.Idle)
        override val connectionState: StateFlow<ConnectionState> = _state.asStateFlow()

        val writtenCommands = mutableListOf<String>()
        var readResponse: String? = null

        override suspend fun connect(address: String?): Boolean {
            _state.value = ConnectionState.Connected("FakeELM", "Bluetooth")
            return true
        }

        override suspend fun disconnect() {
            _state.value = ConnectionState.Idle
        }

        override suspend fun write(command: String): Boolean {
            writtenCommands.add(command)
            return true
        }

        override suspend fun read(): String? {
            val res = readResponse
            readResponse = null
            return res
        }

        override fun isConnected(): Boolean = _state.value is ConnectionState.Connected
    }

    @Test
    fun defaultsToSupportingGroupedCommands() = runBlocking {
        val transport = FakeObdTransport()
        val reader = KmpObdReader(transport)

        assertTrue(reader.isGroupedCommandsSupported)
    }

    @Test
    fun resetsGroupedCommandState() = runBlocking {
        val transport = FakeObdTransport()
        val reader = KmpObdReader(transport)

        reader.setDefaultPidCommands(
            listOf(
                PidObj(pid = "0C", name = "RPM", equation = "A", units = "rpm"),
                PidObj(pid = "0D", name = "Speed", equation = "A", units = "km/h"),
            )
        )
        reader.setStaticPids(listOf("010C", "010D"))

        reader.reset()
        assertTrue(reader.isGroupedCommandsSupported)
    }
}
