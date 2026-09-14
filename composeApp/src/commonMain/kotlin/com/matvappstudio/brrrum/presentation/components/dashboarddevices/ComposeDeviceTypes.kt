package com.matvappstudio.brrrum.presentation.components.dashboarddevices

import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.clock_device_title
import brrrum.composeapp.generated.resources.consumption_device_title
import brrrum.composeapp.generated.resources.device_size_big_title
import brrrum.composeapp.generated.resources.device_size_full_long_title
import brrrum.composeapp.generated.resources.device_size_full_title
import brrrum.composeapp.generated.resources.device_size_medium_title
import brrrum.composeapp.generated.resources.device_size_mini_title
import brrrum.composeapp.generated.resources.device_size_small_title
import brrrum.composeapp.generated.resources.device_size_standard_title
import brrrum.composeapp.generated.resources.digital_device_title
import brrrum.composeapp.generated.resources.gauge_device_title
import brrrum.composeapp.generated.resources.ic_digital
import brrrum.composeapp.generated.resources.ic_dd_diagnostics
import brrrum.composeapp.generated.resources.ic_file
import brrrum.composeapp.generated.resources.ic_fuel
import brrrum.composeapp.generated.resources.ic_lamp_indicator
import brrrum.composeapp.generated.resources.ic_linear_gauge
import brrrum.composeapp.generated.resources.ic_mini_digital
import brrrum.composeapp.generated.resources.ic_pid_sets
import brrrum.composeapp.generated.resources.ic_speed
import brrrum.composeapp.generated.resources.ic_speedometer
import brrrum.composeapp.generated.resources.lamp_indicator_device_title
import brrrum.composeapp.generated.resources.linear_gauge
import brrrum.composeapp.generated.resources.mini_digital_device__title
import brrrum.composeapp.generated.resources.monitor_status_device_title
import brrrum.composeapp.generated.resources.speedometer_device_title
import brrrum.composeapp.generated.resources.self_tests_title
import brrrum.composeapp.generated.resources.title_pid_monitor
import com.matvappstudio.brrrum.dashboarddevices.base.DeviceType
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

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
    MULTI_PID(10),
    SELF_TESTS(11);

    fun getTextRes(): StringResource = when (this) {
        COMBINED_SPEEDOMETER -> Res.string.speedometer_device_title
        DIGITAL_DEVICE -> Res.string.digital_device_title
        DEVICE_IMAGE_MINI -> Res.string.mini_digital_device__title
        DIGITAL_CLOCK -> Res.string.clock_device_title
        LAMP_DEVICE -> Res.string.lamp_indicator_device_title
        CONSUMPTION_DEVICE -> Res.string.consumption_device_title
        GAUGE_DEVICE -> Res.string.gauge_device_title
        LINEAR_GAUGE_DEVICE -> Res.string.linear_gauge
        MONITOR_STATUS -> Res.string.monitor_status_device_title
        MULTI_PID -> Res.string.title_pid_monitor
        SELF_TESTS -> Res.string.self_tests_title
    }

    fun getImageResource(): DrawableResource = when (this) {
        COMBINED_SPEEDOMETER -> Res.drawable.ic_speed
        DIGITAL_DEVICE -> Res.drawable.ic_digital
        DEVICE_IMAGE_MINI -> Res.drawable.ic_mini_digital
        DIGITAL_CLOCK -> Res.drawable.ic_speedometer
        LAMP_DEVICE -> Res.drawable.ic_lamp_indicator
        CONSUMPTION_DEVICE -> Res.drawable.ic_fuel
        GAUGE_DEVICE -> Res.drawable.ic_speedometer
        LINEAR_GAUGE_DEVICE -> Res.drawable.ic_linear_gauge
        MONITOR_STATUS -> Res.drawable.ic_file
        MULTI_PID -> Res.drawable.ic_pid_sets
        SELF_TESTS -> Res.drawable.ic_dd_diagnostics
    }
}

fun ComposeDeviceType.toLegacyType(): DeviceType = when (this) {
    ComposeDeviceType.COMBINED_SPEEDOMETER -> DeviceType.COMBINED_SPEEDOMETER
    ComposeDeviceType.DIGITAL_DEVICE -> DeviceType.DIGITAL_DEVICE
    ComposeDeviceType.DEVICE_IMAGE_MINI -> DeviceType.DEVICE_IMAGE_MINI
    ComposeDeviceType.DIGITAL_CLOCK -> DeviceType.DIGITAL_CLOCK
    ComposeDeviceType.LAMP_DEVICE -> DeviceType.LAMP_DEVICE
    ComposeDeviceType.CONSUMPTION_DEVICE -> DeviceType.CONSUMPTION_DEVICE
    ComposeDeviceType.GAUGE_DEVICE -> DeviceType.GAUGE_DEVICE
    ComposeDeviceType.LINEAR_GAUGE_DEVICE -> DeviceType.LINEAR_GAUGE_DEVICE
    ComposeDeviceType.MONITOR_STATUS -> DeviceType.MONITOR_STATUS
    ComposeDeviceType.MULTI_PID -> DeviceType.MULTI_PID
    ComposeDeviceType.SELF_TESTS -> DeviceType.SELF_TESTS
}

/**
 * Compose-native version of device sizes.
 */
sealed class ComposeDeviceSize(val width: Int, val height: Int, val titleRes: StringResource) {
    data object Mini : ComposeDeviceSize(4, 4, Res.string.device_size_mini_title)
    data object Small : ComposeDeviceSize(6, 6, Res.string.device_size_small_title)
    data object Medium : ComposeDeviceSize(9, 9, Res.string.device_size_medium_title)
    data object Large : ComposeDeviceSize(12, 12, Res.string.device_size_big_title)
    data object Full : ComposeDeviceSize(18, 18, Res.string.device_size_full_title)
    data object FullLong : ComposeDeviceSize(18, 25, Res.string.device_size_full_long_title)
    
    data object WideMini : ComposeDeviceSize(6, 4, Res.string.device_size_mini_title)
    data object WideSmall : ComposeDeviceSize(9, 5, Res.string.device_size_standard_title)
    data object WideMedium : ComposeDeviceSize(12, 6, Res.string.device_size_medium_title)
    data object WideFull : ComposeDeviceSize(18, 10, Res.string.device_size_big_title)
}
