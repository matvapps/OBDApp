package com.matvappstudio.brrrum.dashboarddevices.base

import kotlinx.serialization.Serializable

@Serializable
enum class DeviceType(val value: Int) {
    COMBINED_SPEEDOMETER(1),
    DIGITAL_DEVICE(2),
    DEVICE_IMAGE_MINI(3),
    DIGITAL_CLOCK(4),
    LAMP_DEVICE(5),
    CONSUMPTION_DEVICE(6),
    GAUGE_DEVICE(7),
    LINEAR_GAUGE_DEVICE(8),
    MONITOR_STATUS(9),
    MULTI_PID(10),
    SELF_TESTS(11);

    fun getDeviceSizes(): List<DeviceSize> = when (this) {
        COMBINED_SPEEDOMETER -> listOf(
            DeviceSize.Medium(),
            DeviceSize.Full()
        )

        DIGITAL_DEVICE -> listOf(
            DeviceSize.Mini(),
            DeviceSize.Small(),
            DeviceSize.Medium()
        )

        DEVICE_IMAGE_MINI -> listOf(
            DeviceSize.Mini(),
//            DeviceSize.Small()
        )

        DIGITAL_CLOCK -> listOf(
            DeviceSize.Small(),
            DeviceSize.Medium()
        )

        LAMP_DEVICE -> listOf(
            DeviceSize.Mini(),
            DeviceSize.Small(),
            DeviceSize.Medium()
        )

        CONSUMPTION_DEVICE -> listOf(
            DeviceSize.WideMini(),
            DeviceSize.WideSmall(),
            DeviceSize.WideMedium()
        )

        GAUGE_DEVICE -> listOf(
            DeviceSize.Small(),
            DeviceSize.Medium(),
            DeviceSize.Large()
        )

        LINEAR_GAUGE_DEVICE -> listOf(
            DeviceSize.WideMini(),
            DeviceSize.WideSmall(),
            DeviceSize.WideMedium()
        )

        MONITOR_STATUS -> listOf(DeviceSize.Medium(), DeviceSize.Large())
        MULTI_PID -> listOf(DeviceSize.Full(), DeviceSize.FullLong())
        SELF_TESTS -> listOf(DeviceSize.Full(), DeviceSize.FullLong())
    }

    fun getInitialDeviceId(): String = when (this) {
        COMBINED_SPEEDOMETER -> "010D|010C"
        CONSUMPTION_DEVICE -> "010D|0110"
        MONITOR_STATUS -> "0101"
        else -> ""
    }
}
