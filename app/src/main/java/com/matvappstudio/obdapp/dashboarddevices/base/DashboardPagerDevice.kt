package com.matvappstudio.obdapp.dashboarddevices.base

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType.COMBINED_SPEEDOMETER
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType.CONSUMPTION_DEVICE
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType.DEVICE_IMAGE_MINI
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType.DIGITAL_CLOCK
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType.DIGITAL_DEVICE
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType.GAUGE_DEVICE
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType.LAMP_DEVICE
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType.LINEAR_GAUGE_DEVICE
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType.MONITOR_STATUS
import com.matvappstudio.obdapp.dashboarddevices.devices.ClockDevice
import com.matvappstudio.obdapp.dashboarddevices.devices.CombinedSpeedometer
import com.matvappstudio.obdapp.dashboarddevices.devices.ConsumptionDevice
import com.matvappstudio.obdapp.dashboarddevices.devices.DeviceImageMini
import com.matvappstudio.obdapp.dashboarddevices.devices.DigitalDevice
import com.matvappstudio.obdapp.dashboarddevices.devices.GaugeDevice
import com.matvappstudio.obdapp.dashboarddevices.devices.LampDevice
import com.matvappstudio.obdapp.dashboarddevices.devices.LinearGaugeDevice
import com.matvappstudio.obdapp.dashboarddevices.devices.MonitorStatusDevice
import com.matvappstudio.obdapp.dashboarddevices.devices.MultiPidDevice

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

    fun getDeviceSizes(context: Context) =
        DashboardPagerDevice.getDeviceByType(context, this).getDeviceSizes()
}

sealed class DeviceSize(val width: Int, val height: Int, val title: String = "") {
    class Mini(context: Context? = null) : DeviceSize(4, 4, context?.getString(R.string.device_size_mini_title) ?: "Mini")
    class Small(context: Context? = null) : DeviceSize(6, 6, context?.getString(R.string.device_size_small_title) ?: "Small")
    class Medium(context: Context? = null) : DeviceSize(9, 9, context?.getString(R.string.device_size_medium_title) ?: "Medium")
    class Large(context: Context? = null) : DeviceSize(12, 12, context?.getString(R.string.device_size_big_title) ?: "Large")
    class Full(context: Context? = null) : DeviceSize(18, 18, context?.getString(R.string.device_size_full_title) ?: "Full")
    class FullLong(context: Context? = null) : DeviceSize(18, 25, context?.getString(R.string.device_size_full_long_title) ?: "Full")

    class WideMini(context: Context? = null) : DeviceSize(6, 4, context?.getString(R.string.device_size_mini_title) ?: "Wide Mini")
    class WideSmall(context: Context? = null) : DeviceSize(9, 5, context?.getString(R.string.device_size_standard_title) ?: "Wide Small")
    class WideMedium(context: Context? = null) : DeviceSize(12, 6, context?.getString(R.string.device_size_medium_title) ?: "Wide Medium")
    class WideFull(context: Context? = null) : DeviceSize(18, 10, context?.getString(R.string.device_size_big_title) ?: "Wide Full")
}

abstract class DashboardPagerDevice : FrameLayout {

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)

    @SuppressLint("ClickableViewAccessibility")
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    )

    abstract var deviceSize: DeviceSize
    abstract var deviceUnit: String
    open var deviceId: String = ""
    abstract var title: String

    open fun setValue(pid: String, value: Float) {

    }

    open fun setValue(pid: String, value: String) {
        // Default implementation for numeric widgets: convert to float and call numeric version
        setValue(pid, value.toFloatOrNull() ?: 0f)
    }

    abstract fun getDeviceSizes(): List<DeviceSize>
    abstract fun getDeviceType(): DeviceType
    abstract fun reset()


    companion object {
        fun getDeviceByType(context: Context, type: DeviceType): DashboardPagerDevice {
            return when (type) {
                COMBINED_SPEEDOMETER -> CombinedSpeedometer(context)
                DIGITAL_DEVICE -> DigitalDevice(context)
                DEVICE_IMAGE_MINI -> DeviceImageMini(context)
                DIGITAL_CLOCK -> ClockDevice(context)
                LAMP_DEVICE -> LampDevice(context)
                CONSUMPTION_DEVICE -> ConsumptionDevice(context)
                GAUGE_DEVICE -> GaugeDevice(context)
                LINEAR_GAUGE_DEVICE -> LinearGaugeDevice(context)
                MONITOR_STATUS -> MonitorStatusDevice(context)
                DeviceType.MULTI_PID -> MultiPidDevice(context)
            }
        }
    }

}