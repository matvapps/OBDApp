package com.matvappstudio.obdapp.obd

/**
 * Created by Alexandr.
 */
interface OnReceiveDataListener {
    fun onReceiveData(pid: String, value: String)
    fun onReceiveVoltage(voltage: Float)
    fun onConnected(deviceName: String)
    fun onReady()
    fun onDisconnected()
    fun onError(message: String)
    fun onFaultScanningStateChanged(isScanning: Boolean) {}
    fun onSupportedPidsReceived(pids: List<String>) {}
    fun onMonitorStatusReceived(status: com.matvappstudio.obdapp.domain.model.MonitorStatus) {}
    fun onCommandSent(pid: String) {}
}