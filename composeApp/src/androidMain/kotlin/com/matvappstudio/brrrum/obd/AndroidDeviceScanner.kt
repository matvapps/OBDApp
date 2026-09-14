package com.matvappstudio.brrrum.obd

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.wifi.WifiManager
import com.matvappstudio.brrrum.obd.models.ConnectableDevice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AndroidDeviceScanner(private val context: Context) : DeviceScanner {

    private val _foundDevices = MutableStateFlow<List<ConnectableDevice>>(emptyList())
    override val foundDevices = _foundDevices.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    override val isScanning = _isScanning.asStateFlow()

    private var currentType: ConnectableDevice.DeviceType? = null

    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager.adapter
    private val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager

    private val deviceReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                BluetoothDevice.ACTION_FOUND -> {
                    val device: BluetoothDevice? = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    device?.let {
                        addDevice(
                            ConnectableDevice(
                                name = it.name ?: "Unknown",
                                address = it.address,
                                type = ConnectableDevice.DeviceType.BLUETOOTH,
                                isPaired = it.bondState == BluetoothDevice.BOND_BONDED
                            )
                        )
                    }
                }
                BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                    _isScanning.value = false
                }
                WifiManager.SCAN_RESULTS_AVAILABLE_ACTION -> {
                    val results = wifiManager.scanResults
                    results.forEach { result ->
                        addDevice(
                            ConnectableDevice(
                                name = result.SSID,
                                address = result.BSSID, // Or just use SSID for connection logic later
                                type = ConnectableDevice.DeviceType.WIFI
                            )
                        )
                    }
                    _isScanning.value = false
                }
            }
        }
    }

    private val obdRegex = Regex("(?i)\\b(OBDII|OBD2|ELM327|OBDLink|Veepeak|BAFX|BlueDriver|WiFi[_-]?OBD|v-link|Viecar|Carista)\\b")

    private fun addDevice(device: ConnectableDevice) {
        val current = _foundDevices.value.toMutableList()
        if (current.none { it.address == device.address }) {
            current.add(device)
            // Sort by OBD relevance, then by paired status, then by name
            _foundDevices.value = current.sortedWith(
                compareByDescending<ConnectableDevice> { obdRegex.containsMatchIn(it.name) }
                    .thenByDescending { it.isPaired }
                    .thenBy { it.name }
            )
        }
    }

    @SuppressLint("MissingPermission")
    override fun startScan(type: ConnectableDevice.DeviceType) {
        stopScan()
        _foundDevices.value = emptyList()
        currentType = type
        _isScanning.value = true

        val filter = IntentFilter()
        if (type == ConnectableDevice.DeviceType.BLUETOOTH) {
            filter.addAction(BluetoothDevice.ACTION_FOUND)
            filter.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
            
            // Add already paired devices
            bluetoothAdapter?.bondedDevices?.forEach {
                addDevice(
                    ConnectableDevice(
                        name = it.name ?: "Unknown",
                        address = it.address,
                        type = ConnectableDevice.DeviceType.BLUETOOTH,
                        isPaired = true
                    )
                )
            }
            bluetoothAdapter?.startDiscovery()
        } else {
            filter.addAction(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION)
            wifiManager.startScan()
        }
        context.registerReceiver(deviceReceiver, filter)
    }

    @SuppressLint("MissingPermission")
    override fun stopScan() {
        if (_isScanning.value) {
            if (currentType == ConnectableDevice.DeviceType.BLUETOOTH) {
                bluetoothAdapter?.cancelDiscovery()
            }
            try {
                context.unregisterReceiver(deviceReceiver)
            } catch (e: Exception) {
                // Ignore if not registered
            }
            _isScanning.value = false
        }
    }
}
