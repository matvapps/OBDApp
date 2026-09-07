package com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices

import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.dashboarddevices.base.DeviceSize
import com.matvappstudio.brrrum.dashboarddevices.base.DeviceType

/**
 * Compose-native versions of device types to avoid direct dependency on legacy View classes.
 */
enum class ComposeDeviceType(val value: Int) {
    COMBINED_SPEEDOMETER(1),
    DIGITAL_DEVICE(2),
    DEVICE_IMAGE_MINI(3),
    DIGITAL_CLOCK(4),
    LAMP_DEVICE(5),
    CONSUMPTION_DEVICE(6),
    GAUGE_DEVICE(7),
    LINEAR_GAUGE_DEVICE(8),
    MONITOR_STATUS(9),
    MULTI_PID(10);

    fun getTextRes() = when (this) {
        COMBINED_SPEEDOMETER -> R.string.speedometer_device_title
        DIGITAL_DEVICE -> R.string.digital_device_title
        DEVICE_IMAGE_MINI -> R.string.mini_digital_device__title
        DIGITAL_CLOCK -> R.string.clock_device_title
        LAMP_DEVICE -> R.string.lamp_indicator_device_title
        CONSUMPTION_DEVICE -> R.string.consumption_device_title
        GAUGE_DEVICE -> R.string.gauge_device_title
        LINEAR_GAUGE_DEVICE -> R.string.linear_gauge
        MONITOR_STATUS -> R.string.monitor_status_device_title
        MULTI_PID -> R.string.title_pid_monitor
    }

    fun getImageResource() = when (this) {
        COMBINED_SPEEDOMETER -> R.drawable.ic_speed
        DIGITAL_DEVICE -> R.drawable.ic_digital
        DEVICE_IMAGE_MINI -> R.drawable.ic_mini_digital
        DIGITAL_CLOCK -> R.drawable.ic_speedometer
        LAMP_DEVICE -> R.drawable.ic_lamp_indicator
        CONSUMPTION_DEVICE -> R.drawable.ic_fuel
        GAUGE_DEVICE -> R.drawable.ic_speedometer
        LINEAR_GAUGE_DEVICE -> R.drawable.ic_linear_gauge
        MONITOR_STATUS -> R.drawable.ic_file
        MULTI_PID -> R.drawable.ic_pid_sets
    }
}

/**
 * Compose-native version of device sizes.
 */
sealed class ComposeDeviceSize(val width: Int, val height: Int, val titleRes: Int) {
    object Mini : ComposeDeviceSize(4, 4, R.string.device_size_mini_title)
    object Small : ComposeDeviceSize(6, 6, R.string.device_size_small_title)
    object Medium : ComposeDeviceSize(9, 9, R.string.device_size_medium_title)
    object Large : ComposeDeviceSize(12, 12, R.string.device_size_big_title)
    object Full : ComposeDeviceSize(18, 18, R.string.device_size_full_title)
    object FullLong : ComposeDeviceSize(18, 25, R.string.device_size_full_long_title)
    
    object WideMini : ComposeDeviceSize(6, 4, R.string.device_size_mini_title)
    object WideSmall : ComposeDeviceSize(9, 5, R.string.device_size_standard_title)
    object WideMedium : ComposeDeviceSize(12, 6, R.string.device_size_medium_title)
    object WideFull : ComposeDeviceSize(18, 10, R.string.device_size_big_title)
}

/**
 * Mapping functions to bridge Compose types with legacy DB-compatible types.
 */
fun DeviceType.toComposeType(): ComposeDeviceType {
    return ComposeDeviceType.values().first { it.value == this.value }
}

fun ComposeDeviceType.toLegacyType(): DeviceType {
    return DeviceType.values().first { it.value == this.value }
}

fun DeviceSize.toComposeSize(): ComposeDeviceSize {
    return when {
        this is DeviceSize.Mini -> ComposeDeviceSize.Mini
        this is DeviceSize.Small -> ComposeDeviceSize.Small
        this is DeviceSize.Medium -> ComposeDeviceSize.Medium
        this is DeviceSize.Large -> ComposeDeviceSize.Large
        this is DeviceSize.Full -> ComposeDeviceSize.Full
        this is DeviceSize.FullLong -> ComposeDeviceSize.FullLong
        this is DeviceSize.WideMini -> ComposeDeviceSize.WideMini
        this is DeviceSize.WideSmall -> ComposeDeviceSize.WideSmall
        this is DeviceSize.WideMedium -> ComposeDeviceSize.WideMedium
        this is DeviceSize.WideFull -> ComposeDeviceSize.WideFull
        else -> ComposeDeviceSize.Small // Default fallback
    }
}
