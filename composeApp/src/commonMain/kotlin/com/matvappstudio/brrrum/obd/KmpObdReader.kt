package com.matvappstudio.brrrum.obd

import com.matvappstudio.brrrum.domain.model.MonitorStatus
import com.matvappstudio.brrrum.obd.models.FaultStatus
import com.matvappstudio.brrrum.obd.models.PidObj
import com.matvappstudio.brrrum.presentation.Contract
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class KmpObdReader(
    private val transport: ObdTransport,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
) {
    sealed class ObdData {
        data class PidValue(val pid: String, val value: String, val raw: String? = null) : ObdData()
        data class Voltage(val voltage: Float) : ObdData()
        data class Monitor(val status: MonitorStatus, val raw: String? = null) : ObdData()
        data class Faults(val codes: List<Pair<String, FaultStatus>>) : ObdData()
        data class Vin(val vin: String, val raw: String? = null) : ObdData()
        data class SupportedPids(val pids: List<String>) : ObdData()
        data class FreezeFrameData(val dtc: String, val pids: Map<String, String>) : ObdData()
        data class SelfTests(val results: List<SelfTestResult>, val raw: String) : ObdData()
    }

    sealed class ObdEvent {
        data object Connecting : ObdEvent()
        data class Connected(val deviceName: String, val type: String) : ObdEvent()
        data object Ready : ObdEvent()
        data object Disconnected : ObdEvent()
        data class ScanningState(val isScanning: Boolean) : ObdEvent()
        data class Error(val message: String) : ObdEvent()
    }

    private var allPidObjs: List<PidObj> = emptyList()
    private val supportedPidCommands = mutableSetOf<String>()

    private val _data = MutableSharedFlow<ObdData>(extraBufferCapacity = 64)
    val data = _data.asSharedFlow()

    private val _events = MutableSharedFlow<ObdEvent>(extraBufferCapacity = 16)
    val events = _events.asSharedFlow()

    private val _connectionState = MutableStateFlow<String?>(null)
    val connectionState = _connectionState.asStateFlow()

    private val _monitorStatus = MutableStateFlow<MonitorStatus?>(null)
    val monitorStatus = _monitorStatus.asStateFlow()

    private val _vin = MutableStateFlow<String?>(null)
    val vin = _vin.asStateFlow()

    private var watchdogJob: Job? = null
    
    private val staticPids = mutableListOf<String>()
    private val dynamicPids = mutableListOf<String>()
    private val extraPids = mutableListOf<String>()
    private var additionalPids: List<PidObj> = emptyList()
    private var queueIndex = 0
    private var commandQueue = listOf<String>()


    private val unsupportedPids = mutableSetOf<String>()
    private val pidFailureCount = mutableMapOf<String, Int>()
    
    var isMetric = true
    var protocolNum = 0
    private var initialized = false
    private var isProAdapter = false
    private var supportsGroupedCommands = true
    val isGroupedCommandsSupported: Boolean get() = supportsGroupedCommands
    private var groupedCommandFailures = 0
    private var lastSentCommand: String? = null
    private var globalCycleCount = 0
    private var selfTestScanning = false
    
    private var currentFaultStep = -1
    private val faultModes = listOf("0101", "0102", "020200")
    private val fullFaultModes = listOf("0101", "0102", "020200", "03", "07", "0A")
    private var activeFaultModes = faultModes
    
    private var vinRequested = false
    private var discoveryStep = 0
    private val discoveryPids = listOf("0100", "0101", "0120", "0140", "0160")
    
    private val waitingPids = mutableMapOf<String, Boolean>()
    private var whichCommand = 0
    private var initializeCommands = mutableListOf<String>()
    private val VOLTAGE = "ATRV"
    private val VIN_COMMAND = "0902"
    private var deviceName: String? = null
    private var deviceProtocol: String? = null

    init {
        observeTransport()
    }

    fun setDefaultPidCommands(pids: List<PidObj>) {
        this.allPidObjs = pids
    }

    private fun observeTransport() {
        scope.launch {
            transport.connectionState.collect { state ->
                when (state) {
                    is ConnectionState.Connecting -> {
                        _events.emit(ObdEvent.Connecting)
                    }
                    is ConnectionState.Connected -> {
                        _connectionState.value = state.deviceName
                        _events.emit(ObdEvent.Connected(state.deviceName, state.type))
                        reset()
                    }
                    is ConnectionState.Idle -> {
                        _connectionState.value = null
                        _monitorStatus.value = null
                        _vin.value = null
                        _events.emit(ObdEvent.Disconnected)
                        stopPolling()
                        initialized = false
                    }
                    is ConnectionState.Error -> {
                        _connectionState.value = null
                        _monitorStatus.value = null
                        _vin.value = null
                        _events.emit(ObdEvent.Error(state.message))
                        stopPolling()
                        initialized = false
                    }
                }
            }
        }

        scope.launch {
            while (isActive) {
                if (transport.isConnected()) {
                    val rawMsg = transport.read()
                    if (rawMsg != null) {
                        Napier.d("KmpObdReader received: $rawMsg")
                        analyzeMsg(rawMsg)
                    }
                }
                delay(20)
            }
        }
    }

    suspend fun reset(customCommands: List<String>? = null) {
        whichCommand = 0
        discoveryStep = 0
        initialized = false
        isProAdapter = false
        vinRequested = false
        supportsGroupedCommands = true
        groupedCommandFailures = 0
        activeFaultModes = faultModes
        unsupportedPids.clear()
        pidFailureCount.clear()
        supportedPidCommands.clear()
        _monitorStatus.value = null
        _vin.value = null
        
        if (customCommands != null) {
            initializeCommands = customCommands.toMutableList()
        } else {
            // ATI is moved earlier to detect Pro features and optimize subsequent commands
            val baseCommands = Contract.DEFAULT_OBD_INIT_COMMANDS.toMutableList()
            val protoCmd = "ATSP$protocolNum"
            if (!baseCommands.contains(protoCmd)) baseCommands.add(protoCmd)
            initializeCommands = baseCommands
        }
        
        rebuildQueue()
        sendInitCommands()
    }

    private fun isGroupedCommand(cmd: String): Boolean {
        return cmd.startsWith("01 ") && cmd.contains(" ")
    }

    private fun disableGroupedCommands(reason: String) {
        if (supportsGroupedCommands) {
            supportsGroupedCommands = false
            Napier.w("Disabling grouped commands: $reason. Switching to single PID commands.")
            rebuildQueue()
        }
    }

    private fun checkProtocolForGroupedSupport(protocolStr: String) {
        val upper = protocolStr.uppercase()
        val isCanProtocol = upper.contains("CAN") || upper.contains("15765")
        if (!isCanProtocol && (upper.contains("ISO") || upper.contains("SAE") || upper.contains("KWP") || upper.contains("PWM") || upper.contains("VPW"))) {
            disableGroupedCommands("Non-CAN protocol detected: $protocolStr")
        }
    }

    private fun handleCommandFailure(cmd: String) {
        if (isGroupedCommand(cmd)) {
            if (supportsGroupedCommands) {
                groupedCommandFailures++
                Napier.w("Grouped command failed ($groupedCommandFailures): $cmd")
                if (groupedCommandFailures >= 2) {
                    disableGroupedCommands("Grouped command failed $groupedCommandFailures times: $cmd")
                }
            }
        } else {
            if (supportedPidCommands.contains(cmd)) {
                Napier.w("Command $cmd failed, but it is in supportedPidCommands so not blacklisting.")
                return
            }
            val failures = (pidFailureCount[cmd] ?: 0) + 1
            pidFailureCount[cmd] = failures
            if (failures >= 2) {
                unsupportedPids.add(cmd)
                rebuildQueue()
            }
        }
    }

    private fun rebuildQueue() {
        val rawPids = mutableListOf<String>()
        rawPids.addAll(staticPids.filter { !unsupportedPids.contains(it) })
        rawPids.addAll(dynamicPids.filter { !unsupportedPids.contains(it) })
        rawPids.addAll(extraPids.filter { !unsupportedPids.contains(it) })
        
        // Завжди додаємо системні PID, якщо вони не в основних списках
        if (!rawPids.contains(VOLTAGE)) rawPids.add(VOLTAGE)
        if (!rawPids.contains("0101")) rawPids.add("0101")
        
        val distinctPids = rawPids.distinct()

        val finalQueue = mutableListOf<String>()
        
        // Фільтруємо PID за пріоритетом на поточний цикл
        val duePids = distinctPids.filter { pidCode ->
            val priority = when {
                pidCode == VOLTAGE -> 10
                pidCode == "0101" -> 10
                else -> {
                    val pidObj = allPidObjs.find { it.pidCode == pidCode }
                    pidObj?.priority ?: 1
                }
            }
            globalCycleCount % priority == 0
        }

        val combinablePids = duePids.filter { it.startsWith("01") && it.length == 4 && it != "0101" }
        val otherPids = duePids.filter { !it.startsWith("01") || it.length != 4 || it == "0101" }

        finalQueue.addAll(otherPids)

        if (supportsGroupedCommands) {
            // Групуємо Mode 01 команди. 4 — це безпечний ліміт для більшості ELM327 на CAN-шині.
            combinablePids.chunked(4).forEach { group ->
                if (group.size == 1) {
                    finalQueue.add(group.first())
                } else {
                    val sb = StringBuilder("01")
                    group.forEach { pid ->
                        sb.append(" ")
                        sb.append(pid.substring(2, 4))
                    }
                    finalQueue.add(sb.toString())
                }
            }
        } else {
            // Якщо адаптер/авто не підтримує групові команди — відправляємо по одній команді
            finalQueue.addAll(combinablePids)
        }

        commandQueue = finalQueue.distinct()
        if (queueIndex >= commandQueue.size) queueIndex = 0
        
        Napier.d("rebuildQueue: Cycle=$globalCycleCount, Visible=${distinctPids.size}, Due=${duePids.size}, Groups=${commandQueue.size}, supportsGrouped=$supportsGroupedCommands")
    }

    private suspend fun sendInitCommands() {
        if (initializeCommands.isEmpty() || whichCommand >= initializeCommands.size) return
        
        val cmd = initializeCommands[whichCommand]
        writeCommand(cmd)
        whichCommand++
        
        val baseDelay = if (isProAdapter) 150L else 400L
        if (cmd == "ATZ") delay(1000) else delay(baseDelay)
    }

    private fun stopPolling() {
        watchdogJob?.cancel()
    }

    private fun startWatchdog(cmd: String) {
        watchdogJob?.cancel()
        watchdogJob = scope.launch {
            delay(2000)
            if (isActive && waitingPids[cmd] == true) {
                if (cmd == "06" && selfTestScanning) {
                    selfTestScanning = false
                    _events.emit(ObdEvent.ScanningState(false))
                }
                handleCommandFailure(cmd)
                Napier.w("Watchdog triggered for command: $cmd")
                advanceStateMachine()
            }
        }
    }

    private suspend fun writeCommand(cmd: String) {
        watchdogJob?.cancel()
        transport.flush()
        waitingPids[cmd] = true
        
        if (initialized) {
            startWatchdog(cmd)
        }
        
        lastSentCommand = cmd
        val cleanCmd = if (cmd.length > 4 && cmd.last() in 'G'..'Z') cmd.dropLast(1) else cmd
        Napier.d("KmpObdReader sent: $cleanCmd")
        transport.write(cleanCmd)
    }

    private suspend fun sendNextCommand() {
        if (!initialized || !isConnected() || isFreezeFrameScanning || currentFaultStep != -1 || selfTestScanning) return
        
        if (queueIndex >= commandQueue.size) {
            queueIndex = 0
            globalCycleCount++
            // Оновлюємо чергу на початку кожного нового циклу для врахування пріоритетів
            rebuildQueue()
        }

        if (commandQueue.isEmpty()) {
            writeCommand(VOLTAGE)
            return
        }

        val cmd = commandQueue[queueIndex]
        queueIndex++
        writeCommand(cmd)
    }

    fun setStaticPids(pids: List<String>) {
        staticPids.clear()
        staticPids.addAll(pids)
        rebuildQueue()
    }

    fun setDynamicPids(pids: List<String>) {
        dynamicPids.clear()
        dynamicPids.addAll(pids)
        if (pids.isNotEmpty()) {
            if (currentFaultStep != -1 || isFreezeFrameScanning || selfTestScanning) {
                Napier.d("setDynamicPids: Resetting active scan flags to resume dynamic PID polling")
                currentFaultStep = -1
                isFreezeFrameScanning = false
                selfTestScanning = false
                scope.launch { _events.emit(ObdEvent.ScanningState(false)) }
            }
        }
        rebuildQueue()
    }

    fun setExtraPids(pids: List<String>) {
        extraPids.clear()
        extraPids.addAll(pids)
        rebuildQueue()
    }

    fun setAdditionalPidCommands(pids: List<PidObj>) {
        additionalPids = pids
        extraPids.clear()
        extraPids.addAll(pids.map { it.pidCode })
        rebuildQueue()
    }

    private suspend fun analyzeMsg(rawMsg: String) {
        watchdogJob?.cancel()
        
        if (rawMsg.contains("BUS ERROR", true) || rawMsg.contains("CAN ERROR", true) || 
            rawMsg.contains("UNABLE TO CONNECT", true)) {
            _events.emit(ObdEvent.Error(rawMsg.trim()))
            if (initialized) {
                lastSentCommand?.let { handleCommandFailure(it) }
                delay(1000)
                advanceStateMachine()
            }
            return
        }

        val isNoData = rawMsg.contains("NO DATA", true) || rawMsg.contains("?", true)
        if (isNoData) {
            lastSentCommand?.let { cmd ->
                handleCommandFailure(cmd)
            }
        }

        generateVolt(rawMsg)
        
        // Reassemble multi-frame responses before clearing
        val payloads = reassemblePayloads(rawMsg)
        val tmpmsg = clearMsg(rawMsg)
        getElmInfo(tmpmsg)

        if (!initialized) {
            if (whichCommand == initializeCommands.size) {
                initialized = true
                whichCommand = 0
                _events.emit(ObdEvent.Ready)
                
                // Instead of auto-scanning, we move straight to VIN/Discovery/Polling
                advanceStateMachine()
            } else {
                sendInitCommands()
            }
        } else {
            if (!isNoData) {
                checkPids(tmpmsg)
                payloads.forEach { payload ->
                    if (currentFaultStep != -1) {
                        getFaultInfo(payload)
                    }
                    try {
                        analysPIDS(payload)
                    } catch (e: Exception) {}
                }
            }

            advanceStateMachine()
        }
    }

    private fun reassemblePayloads(rawMsg: String): List<String> {
        val lines = rawMsg.split("\r", "\n", ">")
            .map { it.trim() }
            .filter { it.isNotEmpty() && it != "SEARCHING..." && it != "STOPPED" && it != "OK" }

        val combinedHex = StringBuilder()
        for (i in lines.indices) {
            val line = lines[i]
            val dataPart = if (line.contains(":")) line.substringAfter(":") else line
            val hexOnly = dataPart.replace(Regex("[^0-9A-F]"), "")

            // Перевіряємо чи поточний рядок є заголовком довжини CAN кадру від ELM327 (наприклад "013").
            // Заголовок довжини — це короткий гекс-рядок без двокрапки, після якого йде перший кадр з "0:"
            val nextLine = lines.getOrNull(i + 1)
            val isLengthHeader = !line.contains(":") && hexOnly.length <= 3 &&
                nextLine != null && (nextLine.startsWith("0:") || nextLine.contains("0:"))

            if (!isLengthHeader) {
                combinedHex.append(hexOnly)
            }
        }
        
        val result = combinedHex.toString().uppercase()
        Napier.d("reassemblePayloads: final concatenated hex=$result")
        return if (result.isNotEmpty()) listOf(result) else emptyList()
    }

    private suspend fun advanceStateMachine() {
        Napier.d("advanceStateMachine: faultStep=$currentFaultStep, vinRequested=$vinRequested, discoveryStep=$discoveryStep")
        if (currentFaultStep != -1) {
            val dtcDelay = if (isProAdapter) 200L else 800L
            delay(dtcDelay) // Longer delay between DTC scan steps for reliability
            if (currentFaultStep < activeFaultModes.size - 1) {
                currentFaultStep++
                writeCommand(activeFaultModes[currentFaultStep])
            } else {
                _events.emit(ObdEvent.ScanningState(false))
                currentFaultStep = -1
                advanceStateMachine() 
            }
        } else if (!vinRequested) {
            vinRequested = true
            writeCommand(VIN_COMMAND)
        } else if (discoveryStep < discoveryPids.size) {
            val cmd = discoveryPids[discoveryStep]
            discoveryStep++
            writeCommand(cmd)
        } else {
            sendNextCommand()
        }
    }

    private fun generateVolt(msg: String) {
        val clean = msg.replace(">", "").trim().uppercase()
        if (clean.isEmpty()) return
        
        // Voltage is typically "12.6" or "12.6V". It contains a period and is short.
        val valueStr = if (clean.endsWith("V")) clean.dropLast(1) else clean
        
        if (valueStr.contains(".") && valueStr.replace(".", "").all { it.isDigit() } && valueStr.length < 6) {
            val volt = valueStr.toFloatOrNull()
            if (volt != null) {
                val vData = ObdData.Voltage(volt)
                Napier.d("KmpObdReader: parsed voltage: $volt")
                scope.launch { _data.emit(vData) }
                waitingPids[VOLTAGE] = false
            }
        }
    }

    private fun getElmInfo(tmpmsg: String) {
        if (tmpmsg.contains("ELM", true)) {
            deviceName = tmpmsg
        }
        
        if (tmpmsg.contains("STN", true) || tmpmsg.contains("vLinker", true) || 
            tmpmsg.contains("OBDLink", true) || tmpmsg.contains("UniCarScan", true)) {
            isProAdapter = true
            deviceName = tmpmsg
            
            // Optimization: If we just detected a Pro adapter during init, 
            // upgrade ATAT1 to ATAT2 in the remaining commands list
            val atat1Index = initializeCommands.indexOf("ATAT1")
            if (atat1Index != -1 && atat1Index >= whichCommand) {
                initializeCommands[atat1Index] = "ATAT2"
            }
        }

        if (tmpmsg.contains("SAE", true) || tmpmsg.contains("ISO", true) || tmpmsg.contains("AUTO", true)) {
            deviceProtocol = tmpmsg
            checkProtocolForGroupedSupport(tmpmsg)
        }
    }

    private fun checkPids(tmpmsg: String) {
        val markers = listOf("4100", "4120", "4140", "4160")
        markers.forEach { marker ->
            if (tmpmsg.contains(marker)) {
                val idx = tmpmsg.indexOf(marker)
                setSupportedPidCommands(tmpmsg.substring(idx))
            }
        }
    }

    private fun setSupportedPidCommands(buffer: String) {
        val buf = buffer.replace(Regex("[\t >]"), "")
        var index: Int
        if (buf.indexOf("4100").also { index = it } != -1) {
            val hex = if (buf.length >= index + 12) buf.substring(index + 4, index + 12) else ""
            if (hex.length == 8) {
                val binary = hex.toLong(16).toString(2).padStart(32, '0')
                for (i in 1..binary.length) if (binary[i - 1] == '1') supportedPidCommands.add("01" + i.toString(16).padStart(2, '0').uppercase())
            }
        }
        if (buf.indexOf("4120").also { index = it } != -1) {
            val hex = if (buf.length >= index + 12) buf.substring(index + 4, index + 12) else ""
            if (hex.length == 8) {
                val binary = hex.toLong(16).toString(2).padStart(32, '0')
                for (i in 1..binary.length) if (binary[i - 1] == '1') supportedPidCommands.add("01" + (i + 32).toString(16).padStart(2, '0').uppercase())
            }
        }
        if (buf.indexOf("4140").also { index = it } != -1) {
            val hex = if (buf.length >= index + 12) buf.substring(index + 4, index + 12) else ""
            if (hex.length == 8) {
                val binary = hex.toLong(16).toString(2).padStart(32, '0')
                for (i in 1..binary.length) if (binary[i - 1] == '1') supportedPidCommands.add("01" + (i + 64).toString(16).padStart(2, '0').uppercase())
            }
        }
        if (buf.indexOf("4160").also { index = it } != -1) {
            val hex = if (buf.length >= index + 12) buf.substring(index + 4, index + 12) else ""
            if (hex.length == 8) {
                val binary = hex.toLong(16).toString(2).padStart(32, '0')
                for (i in 1..binary.length) if (binary[i - 1] == '1') supportedPidCommands.add("01" + (i + 96).toString(16).padStart(2, '0').uppercase())
            }
        }
        _data.tryEmit(ObdData.SupportedPids(supportedPidCommands.toList()))
        Napier.d("KmpObdReader emitting: SupportedPids(${supportedPidCommands.size})")
    }

    private fun analysPIDS(data: String) {
        val cleanData = data.replace("\\s".toRegex(), "").uppercase()
        if (cleanData.isEmpty()) return

        val lastCmd = lastSentCommand ?: ""

        // Clear watchdog for the command itself
        if (lastCmd.isNotEmpty()) {
            waitingPids[lastCmd] = false
        }

        // 1. System Handling: Mode 09 (VIN) - Priority 1
        if (cleanData.contains("4902")) {
            val decodedVin = ObdResponseDecoder.decodeVinPayload(listOf(cleanData))
            if (decodedVin.isNotEmpty()) {
                _vin.value = decodedVin
                val vinData = ObdData.Vin(decodedVin, cleanData)
                Napier.d("KmpObdReader: VIN decoded: '$decodedVin'")
                scope.launch { _data.emit(vinData) }
                waitingPids[VIN_COMMAND] = false
                return
            }
        }

        // 2. System Handling: Supported PIDs (Bitmaps)
        val bitmapMarkers = listOf("4100", "4120", "4140", "4160", "4180", "41A0", "41C0")
        if (bitmapMarkers.any { cleanData.contains(it) }) {
            Napier.d("analysPIDS: Bitmap detected in $cleanData")
            checkPids(cleanData)
            return
        }

        // 3. System Handling: Mode 06 (Self Tests)
        if (lastCmd == "06" || cleanData.startsWith("46")) {
            if (selfTestScanning) {
                selfTestScanning = false
                val results = if (cleanData.length > 10) Mode06Decoder.decode(cleanData) else emptyList()
                val tests = ObdData.SelfTests(results, cleanData)
                val state = ObdEvent.ScanningState(false)
                Napier.d("KmpObdReader emitting: $tests")
                scope.launch { _data.emit(tests) }
                scope.launch { _events.emit(state) }
            }
            waitingPids["06"] = false
            return
        }

        // 4. Regular PIDs and Freeze Frame PID processing
        val isMode02 = lastCmd.startsWith("02")
        val modeDigit = if (isMode02) "2" else "1"
        val responseMarker = "4$modeDigit"

        val startIndex = cleanData.indexOf(responseMarker)
        if (startIndex == -1) return

        // Extract PIDs from the request command (e.g., "01 0C 0D" -> ["0C", "0D"])
        val requestedPidHexes = if (lastCmd.contains(" ")) {
            lastCmd.split(" ").filter { it.length == 2 && it != "01" && it != "02" }
        } else if (lastCmd.length >= 4) {
            listOf(lastCmd.substring(2, 4))
        } else {
            emptyList()
        }
        
        var searchFrom = startIndex + 2 
        
        // Single PID fallback (e.g., 0101 or 010C)
        if (requestedPidHexes.isEmpty()) {
            val possiblePid = if (cleanData.length >= startIndex + 4) cleanData.substring(startIndex + 2, startIndex + 4) else ""
            if (possiblePid == "01" || (lastCmd.length >= 4 && lastCmd.substring(2, 4) == possiblePid)) {
                val pidStr = "0${modeDigit}${possiblePid}"
                val pidObjs = getAllPidsByCode(pidStr)
                if (pidObjs.isNotEmpty()) {
                    val dataStartOffset = if (isMode02) 4 else 2
                    val actualDataStart = startIndex + 2 + dataStartOffset
                    
                    val dataCharsCount = pidObjs.first().expectedDataLength * 2
                    val payload = if (cleanData.length >= actualDataStart + dataCharsCount) 
                        cleanData.substring(actualDataStart, actualDataStart + dataCharsCount) 
                    else cleanData.substring(actualDataStart)
                    
                    processPidPayload(pidStr, pidObjs, payload)
                    waitingPids[pidStr] = false
                    return
                }
            }
        }

        var foundPidCount = 0
        // Multi-PID sequential search
        for (pidHex in requestedPidHexes) {
            val foundIndex = cleanData.indexOf(pidHex, searchFrom)
            if (foundIndex == -1) continue

            val pidStr = "0${modeDigit}${pidHex}"
            val pidObjs = getAllPidsByCode(pidStr)
            if (pidObjs.isEmpty()) {
                searchFrom = foundIndex + 2
                continue
            }

            val dataStartOffset = if (isMode02) 4 else 2
            val actualDataStart = foundIndex + dataStartOffset
            
            val dataCharsCount = pidObjs.first().expectedDataLength * 2
            val payload = if (actualDataStart + dataCharsCount <= cleanData.length) {
                cleanData.substring(actualDataStart, actualDataStart + dataCharsCount)
            } else {
                cleanData.substring(actualDataStart)
            }

            processPidPayload(pidStr, pidObjs, payload)
            waitingPids[pidStr] = false
            searchFrom = actualDataStart + payload.length
            foundPidCount++
        }

        lastSentCommand?.let { lastCmd ->
            if (isGroupedCommand(lastCmd)) {
                if (foundPidCount == requestedPidHexes.size) {
                    groupedCommandFailures = 0
                } else {
                    Napier.w("Grouped command $lastCmd requested ${requestedPidHexes.size} PIDs but received $foundPidCount")
                    handleCommandFailure(lastCmd)
                }
            }
        }
    }

    private fun processPidPayload(pidStr: String, pidObjs: List<PidObj>, payloadPart: String) {
        val bytes = payloadPart.chunked(2).mapNotNull { it.toIntOrNull(16) }
        Napier.d("processPidPayload: pid=$pidStr, payload=$payloadPart, bytes=$bytes")

        if (pidStr == "0101") {
            if (bytes.size >= 4) {
                val status = MonitorStatusParser.parse(bytes[0], bytes[1], bytes[2], bytes[3])
                _monitorStatus.value = status
                val mData = ObdData.Monitor(status, payloadPart)
                Napier.d("KmpObdReader emitting: $mData")
                scope.launch { _data.emit(mData) }
            }
        } else {
            pidObjs.forEach { pidObj ->
                val a = bytes.getOrNull(0) ?: 0
                val b = bytes.getOrNull(1) ?: 0
                val c = bytes.getOrNull(2) ?: 0
                val d = bytes.getOrNull(3) ?: 0

                val value = pidObj.getValue(a, b, c, d, isMetric, payloadPart)
                
                if (!pidStr.startsWith("02")) {
                    val pValue = ObdData.PidValue(pidObj.pidCode, value, payloadPart)
                    Napier.d("KmpObdReader emitting: $pValue")
                    scope.launch { _data.emit(pValue) }
                } else if (isFreezeFrameScanning) {
                    freezeFrameDataMap[pidObj.name ?: pidObj.pidCode] = value + (pidObj.units?.let { " $it" } ?: "")
                }
            }
        }
    }

    private fun getFaultInfo(payload: String) {
        val codes = mutableListOf<Pair<String, FaultStatus>>()
        
        // Find markers anywhere in the payload to handle joined responses
        val markers = listOf("43", "47", "4A", "4102", "4202")
        
        markers.forEach { marker ->
            var index = payload.indexOf(marker)
            while (index != -1) {
                val sub = payload.substring(index)
                
                when {
                    sub.startsWith("43") || sub.startsWith("47") || sub.startsWith("4A") -> {
                        val status = when (sub.substring(0, 2)) {
                            "43" -> FaultStatus.CONFIRMED
                            "47" -> FaultStatus.PENDING
                            "4A" -> FaultStatus.PERMANENT
                            else -> FaultStatus.CONFIRMED
                        }
                        
                        // Try to parse with count byte
                        val count = if (sub.length >= 4) sub.substring(2, 4).toIntOrNull(16) ?: 0 else 0
                        if (count > 0 && count < 100 && sub.length >= 4 + count * 4) {
                            val dtcData = sub.substring(4)
                            for (i in 0 until count) {
                                val hex = dtcData.substring(i * 4, (i * 4) + 4)
                                if (hex != "0000" && hex.matches(Regex("[0-9A-F]{4}"))) {
                                    codes.add(ObdResponseDecoder.decodeFaultCode(hex) to status)
                                }
                            }
                        } else if (sub.length >= 6) {
                            // Try to parse as raw DTC list (no count)
                            sub.substring(2).chunked(4).forEach { hex ->
                                if (hex.length == 4 && hex != "0000" && hex.matches(Regex("[0-9A-F]{4}"))) {
                                    codes.add(ObdResponseDecoder.decodeFaultCode(hex) to status)
                                }
                            }
                        }
                    }
                    sub.startsWith("4102") && sub.length >= 8 -> {
                        val hex = sub.substring(4, 8)
                        if (hex != "0000" && hex.matches(Regex("[0-9A-F]{4}"))) {
                            val dtc = ObdResponseDecoder.decodeFaultCode(hex)
                            codes.add(dtc to FaultStatus.PENDING)
                            freezeFrameDtcsInternal.add(dtc)
                            _data.tryEmit(ObdData.PidValue("0102", dtc, sub.substring(0, 8)))
                        }
                    }
                    sub.startsWith("4202") && sub.length >= 10 -> {
                        val hex = sub.substring(6, 10)
                        if (hex != "0000" && hex.matches(Regex("[0-9A-F]{4}"))) {
                            val dtc = ObdResponseDecoder.decodeFaultCode(hex)
                            codes.add(dtc to FaultStatus.PENDING)
                            freezeFrameDtcsInternal.add(dtc)
                            _data.tryEmit(ObdData.PidValue("0102", dtc, sub.substring(0, 10)))
                        }
                    }
                }
                
                index = payload.indexOf(marker, index + 2)
            }
        }
        
        if (codes.isNotEmpty()) {
            _data.tryEmit(ObdData.Faults(codes.distinct()))
        }
    }

    fun getAllPidsByCode(code: String): List<PidObj> {
        var baseCode = if (code.length > 4 && code.last() in 'G'..'Z') code.dropLast(1) else code
        
        // If it's a Service 02 PID, try to find it as Service 01 if Service 02 not defined
        val isService02 = baseCode.startsWith("02")
        val altCode = if (isService02) "01" + baseCode.substring(2) else null

        val result = mutableListOf<PidObj>()
        
        allPidObjs.find { it.pidCode.equals(baseCode, ignoreCase = true) }?.let { result.add(it) }
        additionalPids.find { it.pidCode.equals(baseCode, ignoreCase = true) }?.let { result.add(it) }

        if (result.isEmpty() && altCode != null) {
            allPidObjs.find { it.pidCode.equals(altCode, ignoreCase = true) }?.let { result.add(it) }
            additionalPids.find { it.pidCode.equals(altCode, ignoreCase = true) }?.let { result.add(it) }
        }

        if (result.isEmpty()) {
            allPidObjs.filter { it.pidCode.startsWith(baseCode, ignoreCase = true) }.forEach { result.add(it) }
            additionalPids.filter { it.pidCode.startsWith(baseCode, ignoreCase = true) }.forEach { result.add(it) }
        }
        
        return result.distinctBy { it.pidCode }
    }

    fun connect(address: String? = null) {
        scope.launch { transport.connect(address) }
    }

    fun disconnect() {
        scope.launch {
            stopPolling()
            transport.disconnect()
            _connectionState.value = null
            _monitorStatus.value = null
            _vin.value = null
            _events.emit(ObdEvent.Disconnected)
            initialized = false
        }
    }

    fun isConnected() = transport.isConnected()

    fun getSupportedPidCommands(): List<String> = supportedPidCommands.toList()

    val freezeFrameDtcs: Set<String>
        get() = freezeFrameDtcsInternal.toSet()

    private val freezeFrameDtcsInternal = mutableSetOf<String>()

    fun startFaultScan() {
        scope.launch {
            currentFaultStep = 0
            activeFaultModes = fullFaultModes
            _events.emit(ObdEvent.ScanningState(true))
            writeCommand(activeFaultModes[currentFaultStep])
        }
    }

    fun startSelfTests() {
        scope.launch {
            if (!initialized || !isConnected()) {
                _events.emit(ObdEvent.Error("OBD adapter is not ready"))
                return@launch
            }
            selfTestScanning = true
            _events.emit(ObdEvent.ScanningState(true))
            writeCommand("06")
        }
    }

    fun clearSavedFaults() {
        scope.launch { 
            writeCommand("04")
            // Immediate local reset for UI responsiveness
            _monitorStatus.value = _monitorStatus.value?.copy(isMilOn = false, dtcCount = 0)
            _data.emit(ObdData.Faults(emptyList()))
            
            // Re-check monitor status after a short delay to confirm with ECU
            delay(1000)
            writeCommand("0101")
        }
    }

    private val freezeFrameDataMap = mutableMapOf<String, String>()
    private var isFreezeFrameScanning = false
    private var freezeFrameDtc: String? = null

    fun startFreezeFrameScan(dtc: String) {
        scope.launch {
            freezeFrameDtc = dtc
            freezeFrameDataMap.clear()
            isFreezeFrameScanning = true
            _events.emit(ObdEvent.ScanningState(true))
            
            // Query all supported PIDs in Mode 02
            supportedPidCommands.filter { it.startsWith("01") }.forEach { pid01 ->
                val pid02 = "02" + pid01.substring(2) + "00" // Mode 02, PID, Frame 00
                writeCommand(pid02)
                delay(150) // Give some time for each command
            }
            
            isFreezeFrameScanning = false
            _events.emit(ObdEvent.ScanningState(false))
            
            val dtcCode = freezeFrameDtc ?: return@launch
            _data.emit(ObdData.FreezeFrameData(dtcCode, freezeFrameDataMap.toMap()))
        }
    }

    private fun clearMsg(raw: String): String {
        return raw
            .replace("null", "")
            .replace("\\s".toRegex(), "")
            .replace("[0-9A-F]+:".toRegex(), "") // Видаляє ELM327 заголовки (0130:, 1: тощо)
            .replace(">".toRegex(), "")
            .replace("SEARCHING...".toRegex(), "")
            .replace("OK".toRegex(), "")
            .replace("STOPPED".toRegex(), "")
            .replace("ATZ|ATI|ATRV|ATDP|ATL0|ATE[01]|ATH[01]|ATAT\\d|ATST[0-9A-F]{2}|ATSP\\d".toRegex(RegexOption.IGNORE_CASE), "")
            .uppercase()
    }
}
