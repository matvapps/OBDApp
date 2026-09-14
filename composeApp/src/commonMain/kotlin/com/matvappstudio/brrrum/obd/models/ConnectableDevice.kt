package com.matvappstudio.brrrum.obd.models

data class ConnectableDevice(
    val name: String,
    val address: String,
    val type: DeviceType,
    val isPaired: Boolean = false
) {
    enum class DeviceType {
        BLUETOOTH, WIFI
    }
}