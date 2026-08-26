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

enum class DeviceType(val value: Int) {
    COMBINED_SPEEDOMETER(1),
    DIGITAL_DEVICE(2),
    DEVICE_IMAGE_MINI(3),
    DIGITAL_CLOCK(4),
    LAMP_DEVICE(5),
    CONSUMPTION_DEVICE(6),
    GAUGE_DEVICE(7),
    LINEAR_GAUGE_DEVICE(8),
    MONITOR_STATUS(9);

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
    }

    fun getDeviceSizes(context: Context) =
        DashboardPagerDevice.getDeviceByType(context, this).getDeviceSizes()
}

open class DeviceSize(val width: Int, val height: Int, val title: String = "") {
    class Size2x2 : DeviceSize(2, 2)
    class Size4x4 : DeviceSize(4, 4)
    class Size6x6 : DeviceSize(6, 6)
    class Size8x8 : DeviceSize(8, 8)
    class Size10x10 : DeviceSize(10, 10)
    class Size12x12 : DeviceSize(12, 12)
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
            }
        }
    }

}