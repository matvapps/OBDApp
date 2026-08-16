package com.matvappstudio.obdapp.dashboarddevices.base

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType.*
import com.matvappstudio.obdapp.dashboarddevices.devices.ClockDevice
import com.matvappstudio.obdapp.dashboarddevices.devices.CombinedSpeedometer
import com.matvappstudio.obdapp.dashboarddevices.devices.ConsumptionDevice
import com.matvappstudio.obdapp.dashboarddevices.devices.DeviceImageMini
import com.matvappstudio.obdapp.dashboarddevices.devices.DigitalDevice
import com.matvappstudio.obdapp.dashboarddevices.devices.LampDevice

enum class DeviceType(val value: Int) {
    COMBINED_SPEEDOMETER(1),
    DIGITAL_DEVICE(2),
    DEVICE_IMAGE_MINI(3),
    DIGITAL_CLOCK(4),
    LAMP_DEVICE(5),
    CONSUMPTION_DEVCE(6);

    fun getTextRes() = when (this) {
        COMBINED_SPEEDOMETER -> R.string.speedometer_device_title
        DIGITAL_DEVICE -> R.string.digital_device_title
        DEVICE_IMAGE_MINI -> R.string.mini_digital_device__title
        DIGITAL_CLOCK -> R.string.clock_device_title
        LAMP_DEVICE -> R.string.lamp_indicator_device_title
        CONSUMPTION_DEVCE -> R.string.consumption_device_title
    }

    fun getImageResource() = when (this) {
        COMBINED_SPEEDOMETER -> R.drawable.ic_speed
        DIGITAL_DEVICE -> R.drawable.ac
        DEVICE_IMAGE_MINI -> R.drawable.ac
        DIGITAL_CLOCK -> R.drawable.ic_speedometer
        LAMP_DEVICE -> R.drawable.ic_zaglush
        CONSUMPTION_DEVCE -> R.drawable.ic_fuel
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
    abstract var deviceId: String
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
                CONSUMPTION_DEVCE -> ConsumptionDevice(context)
            }
        }
    }

}