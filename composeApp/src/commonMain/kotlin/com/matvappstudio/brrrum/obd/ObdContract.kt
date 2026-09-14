package com.matvappstudio.brrrum.obd

object ObdContract {
    const val CONNECTION_STATUS = "connection_status"
    const val DEVICE_NAME = "device_name"

    enum class ConnectionStatus(val value: String) {
        UNABLE_TO_CONNECT("unable_to_connect"),
        CONNECTION_LOST("connection_lost"),
        WIFI_CONNECTION_FAILED("wifi_connection_failed"),
        BT_CONNECTION_FAILED("bt_connection_failed");

        companion object {
            fun fromValue(value: String): ConnectionStatus? {
                return values().find { it.value == value }
            }
        }
    }
}
