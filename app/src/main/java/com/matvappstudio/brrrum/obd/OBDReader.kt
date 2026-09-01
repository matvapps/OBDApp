package com.matvappstudio.brrrum.obd

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Message
import android.util.Log
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.obd.connect.BluetoothService
import com.matvappstudio.brrrum.obd.connect.WifiService
import com.matvappstudio.brrrum.obd.models.FaultStatus
import com.matvappstudio.brrrum.obd.models.PidObj
import com.matvappstudio.brrrum.utils.CustomToast
import timber.log.Timber

class OBDReader(val context: Context) {
    private val TAG = OBDReader::class.java.simpleName
    private val bluetoothAdapter: BluetoothAdapter? = context.getSystemService(BluetoothManager::class.java)?.adapter
    private var currentdevice: BluetoothDevice? = null
    var bluetoothService: BluetoothService? = null
    private var wifiService: WifiService? = null
    private var onReceiveFaultCodeListener: OnReceiveFaultCodeListener? = null
    private var dataReceiverListeners: MutableSet<OnReceiveDataListener> = LinkedHashSet()

    private var supportedPidCommands: MutableList<String> = mutableListOf()
    private var initializeCommands: MutableList<String> = mutableListOf("ATZ", "ATL0", "ATE1", "ATH1", "ATAT1", "ATSTFF", "ATI", "ATDP", "ATSP0")

    private val pidObjs: MutableList<PidObj> = mutableListOf()
    private var additionalPids: MutableList<PidObj> = mutableListOf()

    private val staticPids = mutableSetOf<String>()
    private val dynamicPids = mutableSetOf<String>()
    private val extraPids = mutableSetOf<String>()
    private var commandQueue = listOf<String>()
    private var queueIndex = 0

    var protocolNum: Int = 0
    var isMetric: Boolean = true
    private val VOLTAGE = "ATRV"
    private val SET_PROTOCOL = "ATSP"
    
    private var initialized = false
    private var tryconnect = false
    private var whichCommand = 0
    private var discoveryStep = 0
    private val discoveryPids = listOf("0100", "0120", "0140", "0160")
    private var connectcount = 0
    private var devicename: String? = null
    private var deviceprotocol: String? = null
    private var mConnectedDeviceName: String? = "Ecu"
    private var isConnectedToDevice = false
    private var lastSentCommand: String? = null

    private val faultModes = listOf("0101", "0102") // Only essential MIL info at startup
    private val fullFaultModes = listOf("0101", "0102", "03", "07", "0A")
    private var activeFaultModes = faultModes
    private var currentFaultStep = -1
    private val VIN_COMMAND = "0902"
    private var vinRequested = false

    private val waitingPids = mutableMapOf<String, Boolean>()
    private val pidFailureCount = mutableMapOf<String, Int>()
    private val unsupportedPids = mutableSetOf<String>()

    private val pollingWatchdog = object : Runnable {
        override fun run() {
            if (initialized && isConnected()) {
                lastSentCommand?.let { cmd ->
                    if (commandQueue.contains(cmd)) {
                        val failures = (pidFailureCount[cmd] ?: 0) + 1
                        pidFailureCount[cmd] = failures
                        if (failures >= 2) {
                            Timber.w("PID $cmd failed (timeout) 2 times. Marking as unsupported.")
                            unsupportedPids.add(cmd)
                            rebuildQueue()
                        }
                    }
                }
                Timber.w("Watchdog triggered: no response for 2s. Resuming loop...")
                advanceStateMachine()
            }
        }
    }

    @SuppressLint("HandlerLeak")
    private val wifiHandler = object : Handler() {
        override fun handleMessage(msg: Message) {
            when (msg.what) {
                MESSAGE_STATE_CHANGE -> if (msg.arg1 == WifiService.STATE_CONNECTED) onConnected()
                MESSAGE_READ -> analysMsg(msg)
                MESSAGE_DEVICE_NAME -> mConnectedDeviceName = msg.data.getString(DEVICE_NAME)
                MESSAGE_TOAST -> {
                    val error = msg.data.getString(ObdContract.CONNECTION_STATUS) ?: context.getString(R.string.connection_failed)
                    Timber.e("WiFi error message: $error")
                    dataReceiverListeners.forEach { it.onError(error) }
                }
            }
        }
    }

    @SuppressLint("HandlerLeak")
    private val btHandler = object : Handler() {
        override fun handleMessage(msg: Message) {
            when (msg.what) {
                MESSAGE_STATE_CHANGE -> if (msg.arg1 == BluetoothService.STATE_CONNECTED) onConnected()
                MESSAGE_READ -> analysMsg(msg)
                MESSAGE_DEVICE_NAME -> mConnectedDeviceName = msg.data.getString(DEVICE_NAME)
                MESSAGE_TOAST -> {
                    val error = msg.data.getString(ObdContract.CONNECTION_STATUS) ?: context.getString(R.string.connection_failed)
                    Timber.e("Bluetooth error message: $error")
                    dataReceiverListeners.forEach { it.onError(error) }
                }
            }
        }
    }

    init {
        bluetoothService = BluetoothService(context, btHandler)
        if (bluetoothAdapter == null) {
            CustomToast.showToast(context, context.getString(R.string.no_bt_connection))
        } else if (bluetoothService?.state == BluetoothService.STATE_NONE) {
            bluetoothService?.start()
        }
    }

    fun setStaticPids(pids: List<String>) {
        staticPids.clear()
        staticPids.addAll(pids)
        rebuildQueue()
    }

    fun setVisiblePids(pids: List<String>) {
        dynamicPids.clear()
        dynamicPids.addAll(pids)
        rebuildQueue()
    }

    fun setAdditionalPidCommands(pids: List<PidObj>) {
        additionalPids = pids.toMutableList()
        extraPids.clear()
        extraPids.addAll(pids.map { it.pidCode })
        rebuildQueue()
    }

    private fun rebuildQueue() {
        val newQueue = mutableListOf<String>()
        if (!staticPids.contains(VOLTAGE)) newQueue.add(VOLTAGE)
        
        // Filter out known unsupported PIDs
        newQueue.addAll(staticPids.filter { !unsupportedPids.contains(it) })
        newQueue.addAll(dynamicPids.filter { !unsupportedPids.contains(it) })
        newQueue.addAll(extraPids.filter { !unsupportedPids.contains(it) })
        
        commandQueue = newQueue.distinct()
        Timber.d("rebuildQueue: New command queue size = ${commandQueue.size}, pids = $commandQueue")
        if (queueIndex >= commandQueue.size) queueIndex = 0
    }

    fun addOnReceiveDataListener(listener: OnReceiveDataListener) {
        dataReceiverListeners.add(listener)
    }

    fun removeAddOnReceiveDataListener(listener: OnReceiveDataListener) {
        dataReceiverListeners.remove(listener)
    }

    fun setOnReceiveFaultCodeListener(listener: OnReceiveFaultCodeListener) {
        onReceiveFaultCodeListener = listener
    }

    fun connectToBtDevice(address: String?, name: String) {
        Timber.d("connectToBtDevice: address=$address, name=$name")
        tryconnect = true
        val device = bluetoothAdapter?.getRemoteDevice(address)
        try {
            bluetoothService?.connect(device)
            currentdevice = device
        } catch (e: Exception) {
            CustomToast.showToast(context, context.getString(R.string.cannot_connect_to_device))
        }
    }

    fun connectToWifiDevice() {
        Timber.d("connectToWifiDevice")
        tryconnect = true
        if (wifiService == null) wifiService = WifiService(context, wifiHandler)
        if (wifiService?.state == WifiService.STATE_NONE) wifiService?.connect()
    }

    fun disconnect() {
        btHandler.removeCallbacks(pollingWatchdog)
        btHandler.removeCallbacks(initializationTimeoutRunnable)
        bluetoothService?.stop()
        wifiService?.disconnect()
        dataReceiverListeners.forEach { it.onDisconnected() }
        initialized = false
    }

    fun isConnected() = (bluetoothService?.state == BluetoothService.STATE_CONNECTED || wifiService?.isConnected == true)

    fun reset(customCommands: List<String>? = null) {
        whichCommand = 0
        discoveryStep = 0
        initialized = false
        vinRequested = false
        activeFaultModes = faultModes
        unsupportedPids.clear()
        pidFailureCount.clear()
        
        if (customCommands != null) {
            initializeCommands = customCommands.toMutableList()
        } else {
            val baseCommands = mutableListOf("ATZ", "ATRV", "ATL0", "ATE1", "ATH1", "ATAT1", "ATSTFF", "ATI", "ATDP")
            val protoCmd = SET_PROTOCOL + protocolNum
            if (!baseCommands.contains(protoCmd)) baseCommands.add(protoCmd)
            initializeCommands = baseCommands
        }
        
        rebuildQueue()
        sendInitCommands()
    }

    fun getFaults() {
        currentFaultStep = 0
        activeFaultModes = fullFaultModes
        dataReceiverListeners.forEach { it.onFaultScanningStateChanged(true) }
        sendEcuMessage(activeFaultModes[currentFaultStep])
    }
    
    fun clearSavedFaults() = sendEcuMessage("04")

    fun sendEcuMessage(message: String) {
        btHandler.removeCallbacks(pollingWatchdog)
        if (initialized) {
            btHandler.postDelayed(pollingWatchdog, 2000)
        }
        
        lastSentCommand = message
        Timber.d("sendEcuMessage: Sending -> $message")
        
        // Only strip suffixes from virtual PIDs (e.g., 0114S -> 0114)
        // Standard PIDs (4 hex digits) and AT commands should be preserved.
        // We only strip if the character is a non-hex suffix (G-Z) and length > 4.
        val cleanMessage = if (message.length > 4 && message.last() in 'G'..'Z') {
            message.dropLast(1)
        } else {
            message
        }

        if (!initializeCommands.contains(message) && !fullFaultModes.contains(message) &&
            message != "04" && !commandQueue.contains(message) && message != VOLTAGE &&
            !discoveryPids.contains(message) && message != VIN_COMMAND
        ) return

        if (!initializeCommands.contains(message)) {
            waitingPids[message] = true
        }

        val fullMsg = cleanMessage + "\r"
        Timber.d("sendEcuMessage: Sending -> $fullMsg")
        try {
            if (wifiService?.isConnected == true) wifiService?.write(fullMsg.toByteArray())
            else if (bluetoothService?.state == BluetoothService.STATE_CONNECTED) bluetoothService?.write(fullMsg.toByteArray())
        } catch (e: Exception) {
            Timber.e(e)
        }
    }

    private fun analysMsg(msg: Message) {
        btHandler.removeCallbacks(pollingWatchdog)
        val rawMsg = msg.obj.toString()
        Timber.d("analysMsg: raw='$rawMsg'")

        // Перевірка на критичні помилки шини ELM327
        if (rawMsg.contains("BUS ERROR", true) ||
            rawMsg.contains("CAN ERROR", true) ||
            rawMsg.contains("UNABLE TO CONNECT", true)
        ) {

            Timber.e("OBD critical error: $rawMsg")
            dataReceiverListeners.forEach { it.onError(rawMsg.trim()) }

            if (initialized) {
                btHandler.postDelayed({ sendNextCommand() }, 1000)
            }
            return
        }

        val isNoData = rawMsg.contains("NO DATA", true) || rawMsg.contains("?", true)
        if (isNoData) {
            lastSentCommand?.let { cmd ->
                if (commandQueue.contains(cmd)) {
                    val failures = (pidFailureCount[cmd] ?: 0) + 1
                    pidFailureCount[cmd] = failures
                    if (failures >= 2) {
                        Timber.w("PID $cmd returned NO DATA/? 2 times. Marking as unsupported.")
                        unsupportedPids.add(cmd)
                        rebuildQueue()
                    }
                }
            }
        }

        generateVolt(rawMsg)
        val tmpmsg = clearMsg(msg)
        getElmInfo(tmpmsg)

        if (!initialized) {
            if (whichCommand == initializeCommands.size) {
                initialized = true
                btHandler.removeCallbacks(initializationTimeoutRunnable)
                whichCommand = 0
                dataReceiverListeners.forEach { it.onReady() }

                // Auto-trigger fault scanning on first ready
                currentFaultStep = 0
                activeFaultModes = faultModes
                dataReceiverListeners.forEach { it.onFaultScanningStateChanged(true) }
                sendEcuMessage(activeFaultModes[currentFaultStep])
            } else {
                sendInitCommands()
            }
        } else {
            if (!isNoData) {
                checkPids(tmpmsg)
                if (currentFaultStep != -1) {
                    getFaultInfo(tmpmsg)
                }
                try {
                    analysPIDS(tmpmsg)
                } catch (e: Exception) {
                    Log.e(TAG, "analysPIDS error", e)
                }
            }

            // State Machine for Sequential Commands (Faults -> VIN -> Discovery -> Polling)
            advanceStateMachine()
        }
    }

    private fun advanceStateMachine() {
        if (currentFaultStep != -1) {
            if (currentFaultStep < activeFaultModes.size - 1) {
                currentFaultStep++
                sendEcuMessage(activeFaultModes[currentFaultStep])
            } else {
                dataReceiverListeners.forEach { it.onFaultScanningStateChanged(false) }
                currentFaultStep = -1
                advanceStateMachine() // Move to VIN
            }
        } else if (!vinRequested) {
            vinRequested = true
            sendEcuMessage(VIN_COMMAND)
        } else if (discoveryStep < discoveryPids.size) {
            val cmd = discoveryPids[discoveryStep]
            discoveryStep++
            sendEcuMessage(cmd)
        } else {
            sendNextCommand()
        }
    }

    private fun sendNextCommand() {
        if (!initialized || !isConnected()) return
        
        if (commandQueue.isEmpty()) {
            sendEcuMessage(VOLTAGE)
            return
        }

        if (queueIndex >= commandQueue.size) queueIndex = 0
        var cmd = commandQueue[queueIndex]
        
        // Skip unsupported PIDs if they somehow stayed in queue
        var skipCount = 0
        while (unsupportedPids.contains(cmd) && skipCount < commandQueue.size) {
            queueIndex = (queueIndex + 1) % commandQueue.size
            cmd = commandQueue[queueIndex]
            skipCount++
        }
        
        queueIndex = (queueIndex + 1) % commandQueue.size
        
        dataReceiverListeners.forEach { it.onCommandSent(cmd) }
        sendEcuMessage(cmd)
    }

    private fun clearMsg(msg: Message): String {
        val raw = msg.obj.toString()

        if (raw.contains("BUS INIT", true)) {
            Timber.d("ELM is initializing bus...")
        }

        return raw
            .replace("null", "")
            .replace("\\s".toRegex(), "")
            .replace("\\d:".toRegex(), "") // Remove line prefixes 0:, 1:, etc.
            .replace(">".toRegex(), "")
            .replace("SEARCHING...".toRegex(), "")
            .replace("OK".toRegex(), "")
            .replace("STOPPED".toRegex(), "")
            .replace("ATZ|ATI|ATDP|ATL0|ATE1|ATH1|ATAT1|ATSTFF|ATSP\\d".toRegex(RegexOption.IGNORE_CASE), "")
    }

    private fun generateVolt(msg: String) {
        if (msg.contains("RV", ignoreCase = true) || (msg.contains(".") && msg.contains("V"))) {
            val voltText = msg.replace(("[^\\d.]").toRegex(), "")
            if (voltText.isNotEmpty()) {
                waitingPids[VOLTAGE] = false
                dataReceiverListeners.forEach { it.onReceiveVoltage(voltText.toFloatOrNull() ?: 0f) }
            }
        }
    }

    private fun getElmInfo(tmpmsg: String) {
        if (tmpmsg.contains("ELM", true)) devicename = tmpmsg
        if (tmpmsg.contains("SAE", true) || tmpmsg.contains("ISO", true) || tmpmsg.contains("AUTO", true)) deviceprotocol = tmpmsg
    }

    private val initializationTimeoutRunnable: Runnable = object : Runnable {
        override fun run() {
            if (!initialized && isConnected()) {
                Timber.w("Skip command due to timeout: index=${whichCommand - 1}")
                if (whichCommand < initializeCommands.size) {
                    sendInitCommands()
                } else {
                    initialized = true
                    btHandler.removeCallbacks(this)
                    whichCommand = 0
                    dataReceiverListeners.forEach { it.onReady() }
                    sendNextCommand()
                }
            }
        }
    }

    private fun sendInitCommands() {
        if (initializeCommands.isEmpty() || whichCommand >= initializeCommands.size) return
        
        btHandler.removeCallbacks(initializationTimeoutRunnable)
        btHandler.postDelayed(initializationTimeoutRunnable, 10000)

        val cmd = initializeCommands[whichCommand]
        if (cmd == "ATZ") {
            btHandler.removeCallbacks(initializationTimeoutRunnable)
            btHandler.postDelayed(initializationTimeoutRunnable, 15000)
        }

        sendEcuMessage(cmd)
        whichCommand++
    }

    private fun analysPIDS(data: String) {
        val cleanData = data.replace("\\s".toRegex(), "").uppercase()
        if (cleanData.isEmpty()) return
        
        Timber.v("analysPIDS processing: $cleanData")

        val matches = Regex("4[19][0-9A-F]{2}").findAll(cleanData).toList()
        if (matches.isEmpty()) {
            return
        }

        val combinedResults = mutableMapOf<String, StringBuilder>()

        matches.forEachIndexed { index, match ->
            val start = match.range.first
            val header = match.value
            val modeDigit = header.substring(1, 2)
            val pidHex = header.substring(2, 4)
            val pidStr = "0${modeDigit}${pidHex}"

            val end = if (index + 1 < matches.size) matches[index + 1].range.first else cleanData.length
            val payload = cleanData.substring(start + 4, end)

            combinedResults.getOrPut(pidStr) { StringBuilder() }.append(payload)
        }

        combinedResults.forEach { (pidStr, fullPayloadBuilder) ->
            var fullPayload = fullPayloadBuilder.toString()
            waitingPids[pidStr] = false

            if (pidStr == "0902") {
                val parts = fullPayloadBuilder.toString().split("(?=7E[8-F]|18DAF1)".toRegex())
                fullPayload = decodeVinPayload(parts)
            }

            if (pidStr == "0101") {
                val bytes = fullPayload.chunked(2).filter { it.length == 2 }.mapNotNull { it.toIntOrNull(16) }
                if (bytes.size >= 4) {
                    val status = MonitorStatusParser.parse(bytes[0], bytes[1], bytes[2], bytes[3])
                    dataReceiverListeners.forEach { it.onMonitorStatusReceived(status) }
                }
            }

            getAllPidsByCode(pidStr).forEach { pidObj ->
                val bytes = fullPayload.chunked(2).filter { it.length == 2 }.mapNotNull { it.toIntOrNull(16) }
                val a = bytes.getOrNull(0) ?: 0
                val b = bytes.getOrNull(1) ?: 0
                val c = bytes.getOrNull(2) ?: 0
                val d = bytes.getOrNull(3) ?: 0

                val value = if (pidStr == "0902") {
                    fullPayload
                } else {
                    pidObj.getValue(a, b, c, d, isMetric, fullPayload)
                }
                
                Timber.d("analysPIDS: found ${pidObj.pidCode}, value=$value")
                dataReceiverListeners.forEach { it.onReceiveData(pidObj.pidCode, value, fullPayload) }
            }
        }
    }

    private fun decodeVinPayload(parts: List<String>): String {
        val sb = StringBuilder()

        parts.forEach { part ->
            val clean = part.replace(">", "").replace("\\s".toRegex(), "")
            if (clean.isEmpty()) return@forEach

            val payload = when {
                clean.startsWith("4902") -> clean.substring(6) // після 4902XX
                clean.matches("^2[0-9A-F].*".toRegex()) -> clean.substring(2) // continuation frame (PCI)
                clean.startsWith("7E8") -> clean.substring(5) // CAN header + PCI
                clean.startsWith("18DAF1") -> clean.substring(10) // Extended CAN header + PCI
                else -> clean
            }

            for (i in payload.indices step 2) {
                if (i + 2 <= payload.length) {
                    val hexByte = payload.substring(i, i + 2)
                    try {
                        val decimal = hexByte.toInt(16)
                        if (decimal in 0x30..0x39 || decimal in 0x41..0x5A) {
                            sb.append(decimal.toChar())
                        }
                    } catch (_: Exception) { }
                }
            }
        }

        return sb.toString()
    }


    fun getPidByCode(code: String): PidObj? {
        return pidObjs.find { it.pidCode.equals(code, ignoreCase = true) } 
            ?: additionalPids.find { it.pidCode.equals(code, ignoreCase = true) }
    }

    fun getAllPidsByCode(code: String): List<PidObj> {
        val baseCode = if (code.length > 4 && code.last() in 'G'..'Z') code.dropLast(1) else code
        val result = mutableListOf<PidObj>()
        
        // Try exact match first
        pidObjs.find { it.pidCode.equals(baseCode, ignoreCase = true) }?.let { result.add(it) }
        additionalPids.find { it.pidCode.equals(baseCode, ignoreCase = true) }?.let { result.add(it) }

        if (result.isEmpty()) {
            pidObjs.filter { it.pidCode.startsWith(baseCode, ignoreCase = true) }.forEach { result.add(it) }
            additionalPids.filter { it.pidCode.startsWith(baseCode, ignoreCase = true) }.forEach { result.add(it) }
        }
        
        return result.distinctBy { it.pidCode }
    }

    fun getFaultInfo(data: String) {
        // Mode 03/07/0A responses: starts with 43, 47, or 4A
        val faultMatches = Regex("4[37A]").findAll(data)
        faultMatches.forEach { match ->
            val marker = match.value
            val status = when (marker) {
                "43" -> FaultStatus.CONFIRMED
                "47" -> FaultStatus.PENDING
                "4A" -> FaultStatus.PERMANENT
                else -> FaultStatus.CONFIRMED
            }

            val start = match.range.first
            if (data.length >= start + 4) {
                // пропускаємо маркер (2 символи) + байт довжини (ще 2 символи)
                val dtcsPart = data.substring(start + 4)
                // залишаємо тільки HEX
                val cleanDtcs = dtcsPart.replace("[^0-9A-F]".toRegex(), "")
                val codes = mutableListOf<String>()
                cleanDtcs.chunked(4).forEach { hex ->
                    if (hex.length == 4 && hex != "0000") {
                        val code = getFaultCodeFrom(hex)
                        codes.add(code)
                        onReceiveFaultCodeListener?.onReceiveFaultCode(code, status)
                    }
                }

                // Map 43->03, 47->07, 4A->0A
                val pidStr = marker.replace("4", "0")
                if (codes.isNotEmpty()) {
                    val formatted = codes.joinToString(", ")
                    dataReceiverListeners.forEach { it.onReceiveData(pidStr, formatted, cleanDtcs) }
                }
            }
        }

        // Mode 0102 (Freeze Frame)
        if (data.contains("4102")) {
            val idx = data.indexOf("4102")
            if (data.length >= idx + 8) {
                val hex = data.substring(idx + 4, idx + 8)
                if (hex != "0000") {
                    onReceiveFaultCodeListener?.onReceiveFaultCode(getFaultCodeFrom(hex), FaultStatus.PENDING)
                }
            }
        }

        // Mode 0101 for MIL status
        if (data.contains("4101")) {
            val idx = data.indexOf("4101")
            if (data.length >= idx + 6) {
                val a = data.substring(idx + 4, idx + 6).toInt(16)
                Timber.d("MIL Status: ${(a and 0x80) != 0}, DTC Count: ${a and 0x7F}")
            }
        }
    }

    private fun getFaultCodeFrom(hex: String): String {
        val normalized = hex.padStart(4, '0') // гарантуємо довжину 4
        if (normalized.startsWith("P") || normalized.startsWith("B") ||
            normalized.startsWith("C") || normalized.startsWith("U")) {
            return normalized
        }

        val firstByte = normalized.substring(0, 2).toInt(16)
        val type = when (firstByte shr 6) {
            0 -> "P"
            1 -> "C"
            2 -> "B"
            3 -> "U"
            else -> "P"
        }
        val secondDigit = (firstByte shr 4) and 0x3
        val thirdDigit = Integer.toHexString(firstByte and 0x0F).uppercase()
        val lastTwoDigits = normalized.substring(2)
        
        return "$type$secondDigit$thirdDigit$lastTwoDigits"
    }

    private fun checkPids(tmpmsg: String) {
        if (tmpmsg.contains("41")) {
            val idx = tmpmsg.indexOf("41")
            if (listOf("0100", "0120", "0140", "0160").any { tmpmsg.contains(it) }) {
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
                val binary = Integer.toBinaryString(hex2decimal(hex)).padStart(32, '0')
                for (i in 1..binary.length) if (binary[i - 1] == '1') supportedPidCommands.add(String.format("01%02X", i))
            }
        }
        if (buf.indexOf("4120").also { index = it } != -1) {
            val hex = if (buf.length >= index + 12) buf.substring(index + 4, index + 12) else ""
            if (hex.length == 8) {
                val binary = Integer.toBinaryString(hex2decimal(hex)).padStart(32, '0')
                for (i in 1..binary.length) if (binary[i - 1] == '1') supportedPidCommands.add(String.format("01%02X", i + 32))
            }
        }
        if (buf.indexOf("4140").also { index = it } != -1) {
            val hex = if (buf.length >= index + 12) buf.substring(index + 4, index + 12) else ""
            if (hex.length == 8) {
                val binary = Integer.toBinaryString(hex2decimal(hex)).padStart(32, '0')
                for (i in 1..binary.length) if (binary[i - 1] == '1') supportedPidCommands.add(String.format("01%02X", i + 64))
            }
        }
        if (buf.indexOf("4160").also { index = it } != -1) {
            val hex = if (buf.length >= index + 12) buf.substring(index + 4, index + 12) else ""
            if (hex.length == 8) {
                val binary = Integer.toBinaryString(hex2decimal(hex)).padStart(32, '0')
                for (i in 1..binary.length) if (binary[i - 1] == '1') supportedPidCommands.add(String.format("01%02X", i + 96))
            }
        }
        supportedPidCommands = supportedPidCommands.distinct().toMutableList()
        dataReceiverListeners.forEach { it.onSupportedPidsReceived(supportedPidCommands) }
    }

    private fun onConnected() {
        Timber.d("onConnected: $mConnectedDeviceName")
        isConnectedToDevice = true
//        CustomToast.showToast(context, context.getString(R.string.connected_to, mConnectedDeviceName ?: "Ecu"))
        dataReceiverListeners.forEach { it.onConnected(mConnectedDeviceName ?: "Ecu") }
    }

    fun setDefaultPidCommands(pids: List<PidObj>) {
        pidObjs.clear()
        pidObjs.addAll(pids)
    }

    fun setSupportedPids(supportedPids: MutableList<String>) { supportedPidCommands = supportedPids }
    fun getSupportedPidCommands() = supportedPidCommands
    fun setInitializeCommands(commands: MutableList<String>) { reset(); initializeCommands = commands }

    companion object {
        const val MESSAGE_STATE_CHANGE = 1
        const val MESSAGE_READ = 2
        const val MESSAGE_WRITE = 3
        const val MESSAGE_DEVICE_NAME = 4
        const val MESSAGE_TOAST = 5
        private const val DEVICE_NAME = "device_name"
        private const val TOAST = "toast"
        fun hex2decimal(s: String): Int = try {
            s.toLong(16).toInt()
        } catch (e: Exception) {
            0
        }
    }
}

abstract class ObdDataReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {}
}
