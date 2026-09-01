package com.matvappstudio.brrrum.obd

/**
 * Created by Alexandr.
 */
interface OnReceiveDataListener {
    fun onReceiveData(pid: String, value: String, raw: String? = null)
    fun onReceiveVoltage(voltage: Float)
    fun onConnected(deviceName: String)
    fun onReady()
    fun onDisconnected()
    fun onError(message: String)
    fun onFaultScanningStateChanged(isScanning: Boolean) {}
    fun onSupportedPidsReceived(pids: List<String>) {}
    fun onMonitorStatusReceived(status: com.matvappstudio.brrrum.domain.model.MonitorStatus) {}
    fun onCommandSent(pid: String) {}
}