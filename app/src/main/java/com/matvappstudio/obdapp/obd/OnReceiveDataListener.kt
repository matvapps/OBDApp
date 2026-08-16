package com.matvappstudio.obdapp.obd

/**
 * Created by Alexandr.
 */
interface OnReceiveDataListener {
    fun onReceiveData(pid: String, value: String)
    fun onReceiveVoltage(voltage: Float)
    fun onConnected(deviceName: String)
    fun onDisconnected()
}