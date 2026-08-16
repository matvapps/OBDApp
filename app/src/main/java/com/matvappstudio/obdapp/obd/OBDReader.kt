package com.matvappstudio.obdapp.obd

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Message
import android.util.Log
import android.widget.Toast
import com.matvappstudio.obdapp.obd.connect.BluetoothService
import com.matvappstudio.obdapp.obd.connect.WifiService
import com.matvappstudio.obdapp.obd.models.PID
import com.matvappstudio.obdapp.obd.models.PidObj
import timber.log.Timber

class OBDReader(val context: Context) {
    private val TAG = OBDReader::class.java.simpleName
    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var currentdevice: BluetoothDevice? = null
    var bluetoothService: BluetoothService? = null
    private var wifiService: WifiService? = null
    private var onReceiveFaultCodeListener: OnReceiveFaultCodeListener? = null
    private var dataReceiverListeners: MutableList<OnReceiveDataListener> = mutableListOf()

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
    private val VOLTAGE = "ATRV"
    private val RESET = "ATZ"
    private val SET_PROTOCOL = "ATSP"
    
    private var initialized = false
    private var tryconnect = false
    private var whichCommand = 0
    private var connectcount = 0
    private var devicename: String? = null
    private var deviceprotocol: String? = null
    private var mConnectedDeviceName: String? = "Ecu"
    private var isConnectedToDevice = false

    private val waitingMap: MutableMap<String, Int> = mutableMapOf()
    private val waitingPids = mutableMapOf<String, Boolean>()

    @SuppressLint("HandlerLeak")
    private val wifiHandler = object : Handler() {
        override fun handleMessage(msg: Message) {
            when (msg.what) {
                MESSAGE_STATE_CHANGE -> if (msg.arg1 == WifiService.STATE_CONNECTED) onConnected()
                MESSAGE_READ -> analysMsg(msg)
                MESSAGE_DEVICE_NAME -> mConnectedDeviceName = msg.data.getString(DEVICE_NAME)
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
            }
        }
    }

    init {
        bluetoothService = BluetoothService(context, btHandler)
        if (bluetoothAdapter == null) {
            Toast.makeText(context, "No bluetooth connection", Toast.LENGTH_SHORT).show()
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
        newQueue.addAll(staticPids)
        newQueue.addAll(dynamicPids)
        newQueue.addAll(extraPids)
        commandQueue = newQueue.distinct()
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
        tryconnect = true
        val device = bluetoothAdapter?.getRemoteDevice(address)
        try {
            bluetoothService?.connect(device)
            currentdevice = device
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot connect to $name", Toast.LENGTH_SHORT).show()
        }
    }

    fun connectToWifiDevice() {
        tryconnect = true
        if (wifiService == null) wifiService = WifiService(context, wifiHandler)
        if (wifiService?.state == WifiService.STATE_NONE) wifiService?.connect()
    }

    fun disconnect() {
        bluetoothService?.stop()
        wifiService?.disconnect()
        dataReceiverListeners.forEach { it.onDisconnected() }
        initialized = false
    }

    fun isConnected() = (bluetoothService?.state == BluetoothService.STATE_CONNECTED || wifiService?.isConnected == true)

    fun reset() {
        whichCommand = 0
        initialized = false
        sendEcuMessage(RESET)
    }

    fun getFaults() = sendEcuMessage(PID.SAVED_TROUBLE_CODES.command)
    fun clearSavedFaults() = sendEcuMessage(PID.CLEAN_SAVED_TROUBLE_CODES.command)

    fun sendEcuMessage(message: String) {
        if (!initializeCommands.contains(message) && message != PID.SAVED_TROUBLE_CODES.command &&
            message != PID.CLEAN_SAVED_TROUBLE_CODES.command && !commandQueue.contains(message) && message != VOLTAGE
        ) return

        if (!initializeCommands.contains(message)) {
            if (waitingPids[message] == true) {
                val count = (waitingMap[message] ?: 0) + 1
                waitingMap[message] = count
                if (count < 5) return
            }
            waitingMap[message] = 0
            waitingPids[message] = true
        }

        val fullMsg = message + "\r"
        try {
            if (wifiService?.isConnected == true) wifiService?.write(fullMsg.toByteArray())
            else if (bluetoothService?.state == BluetoothService.STATE_CONNECTED) bluetoothService?.write(fullMsg.toByteArray())
        } catch (e: Exception) {
            Timber.e(e)
        }
    }

    private fun analysMsg(msg: Message) {
        val tmpmsg = clearMsg(msg)
        generateVolt(tmpmsg)
        getElmInfo(tmpmsg)
        if (!initialized) {
            sendInitCommands()
        } else {
            checkPids(tmpmsg)
            getFaultInfo(tmpmsg)
            try {
                analysPIDS(tmpmsg)
            } catch (e: Exception) {
                Log.e(TAG, "analysPIDS error", e)
            }
            sendNextCommand()
        }
    }

    private fun sendNextCommand() {
        if (!initialized || commandQueue.isEmpty()) return
        if (queueIndex >= commandQueue.size) queueIndex = 0
        sendEcuMessage(commandQueue[queueIndex])
        queueIndex = (queueIndex + 1) % commandQueue.size
    }

    private fun clearMsg(msg: Message): String {
        return msg.obj.toString()
            .replace("null", "")
            .replace("\\s".toRegex(), "")
            .replace(">".toRegex(), "")
            .replace("SEARCHING...".toRegex(), "")
            .replace("ATZ|ATI|ATDP|ATRV".toRegex(RegexOption.IGNORE_CASE), "")
    }

    private fun generateVolt(msg: String) {
        if (msg.contains("RV")) {
            val voltText = msg.replace(("[^\\d.]").toRegex(), "")
            waitingPids[VOLTAGE] = false
            dataReceiverListeners.forEach { it.onReceiveVoltage(voltText.toFloatOrNull() ?: 0f) }
        }
    }

    private fun getElmInfo(tmpmsg: String) {
        if (tmpmsg.contains("ELM", true)) devicename = tmpmsg
        if (tmpmsg.contains("SAE", true) || tmpmsg.contains("ISO", true) || tmpmsg.contains("AUTO", true)) deviceprotocol = tmpmsg
    }

    private fun sendInitCommands() {
        if (initializeCommands.isEmpty()) return
        if (!initializeCommands.last().contains(SET_PROTOCOL)) initializeCommands.add(SET_PROTOCOL + protocolNum)
        sendEcuMessage(initializeCommands[whichCommand])
        if (whichCommand == initializeCommands.size - 1) {
            initialized = true
            whichCommand = 0
            sendNextCommand()
        } else whichCommand++
    }

    private fun analysPIDS(data: String) {
        if (!data.matches("^[0-9A-F]+$".toRegex())) return
        val index = data.indexOf("41")
        if (index == -1) return
        val tmp = data.substring(index)
        if (tmp.length < 6) return
        val pid = tmp.substring(2, 4).toInt(16)
        val a = tmp.substring(4, 6).toInt(16)
        val b = if (tmp.length >= 8) tmp.substring(6, 8).toInt(16) else 0
        val c = if (tmp.length >= 10) tmp.substring(8, 10).toInt(16) else 0
        val d = if (tmp.length >= 12) tmp.substring(10, 12).toInt(16) else 0
        calculateEcuValues(pid, a, b, c, d)
    }

    private fun calculateEcuValues(pidDec: Int, A: Int, B: Int, C: Int, D: Int) {
        val pidStr = String.format("01%02X", pidDec)
        waitingPids[pidStr] = false
        getPidByCode(pidStr)?.let { pidObj ->
            dataReceiverListeners.forEach { it.onReceiveData(pidObj.pidCode, pidObj.getValue(A, B, C, D)) }
        }
    }

    fun getPidByCode(code: String): PidObj? {
        return pidObjs.find { it.pidCode == code } ?: additionalPids.find { it.pidCode == code }
    }

    fun getFaultInfo(str: String) {
        if (!str.contains("43")) return
        try {
            val bytes = getFaultBytesFrom(str.substring(str.indexOf("43") + 2))
            bytes.filter { it.isNotEmpty() }.forEach {
                onReceiveFaultCodeListener?.onReceiveFaultCode(getFaultCodeFrom(it))
            }
            waitingPids[PID.SAVED_TROUBLE_CODES.command] = false
        } catch (e: Exception) { Timber.e(e) }
    }

    private fun getFaultBytesFrom(str: String): List<String> {
        val formatted = str.trim().filter { it.isLetterOrDigit() }.split("43").filter { it.isNotEmpty() }
            .map { if (it.length >= 10) it.substring(0, 10) else it }.map { it.substring(2) }.toMutableList()
        formatted.firstOrNull { it.length >= 4 }?.let {
            val idx = formatted.indexOf(it)
            formatted[idx] = it.substring(0, 4)
            formatted.add(it.substring(4))
        }
        return formatted
    }

    private fun getFaultCodeFrom(hex: String): String {
        val bin = Integer.parseInt(hex.first().toString(), 16).toString(2).padStart(4, '0')
        val type = when (bin.substring(0, 2).toInt(2)) {
            0 -> "P"; 1 -> "C"; 2 -> "B"; else -> "U"
        }
        return type + bin.substring(2).toInt(2) + hex.substring(1)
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
        var buf = buffer.replace(Regex("[\t >]"), "")
        var index: Int
        if (buf.indexOf("4100").also { index = it } == 0) {
            val binary = Integer.toBinaryString(hex2decimal(buf.substring(index + 4, index + 12)))
            for (i in 1..binary.length) if (binary[i - 1] == '1') supportedPidCommands.add(PidObj.PIDS[i])
        } else if (buf.indexOf("4120").also { index = it } == 0) {
            val binary = Integer.toBinaryString(hex2decimal(buf.substring(index + 4, index + 12)))
            for (i in 1..binary.length) if (binary[i - 1] == '1') supportedPidCommands.add(PidObj.PIDS[i + 32])
        }
        supportedPidCommands = supportedPidCommands.distinct().toMutableList()
    }

    private fun onConnected() {
        isConnectedToDevice = true
        Toast.makeText(context, "Connected to $mConnectedDeviceName", Toast.LENGTH_SHORT).show()
        dataReceiverListeners.forEach { it.onConnected(mConnectedDeviceName ?: "Ecu") }
        reset()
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
        fun hex2decimal(s: String): Int = s.uppercase().toInt(16)
    }
}

abstract class ObdDataReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {}
}
