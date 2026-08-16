package com.matvappstudio.obdapp.dashboarddevices.base

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import com.matvappstudio.obdapp.dashboarddevices.R
import com.matvappstudio.obdapp.dashboarddevices.devices.CombinedSpeedometer
import com.matvappstudio.obdapp.dashboarddevices.devices.DigitalDevice

enum class DeviceType(val value: Int) {
    CombinedSpeedometer(1),
    DigitalDevice(2);

    fun getText() = when (this) {
        CombinedSpeedometer -> "Speedometer"
        DigitalDevice -> "Digital device"
    }

    fun getImageResource() = when (this) {
        CombinedSpeedometer -> R.drawable.ic_speedometer
        DigitalDevice -> R.drawable.ac
    }

    fun getDeviceSizes() = when (this) {
        DigitalDevice -> listOf(
            DeviceSize(6, 6, "Mini"),
            DeviceSize(8, 8, "Medium"),
            DeviceSize(12, 12, "Big")
        )

        CombinedSpeedometer -> listOf(
            DeviceSize(18, 18, "Medium"),
            DeviceSize(28, 28, "Big")
        )
    }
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
    abstract var currentValue: Float
    abstract var deviceUnit: String
    abstract var deviceId: String
    abstract var title: String

    abstract fun getDeviceType(): DeviceType


    companion object {
//        fun getSizes(): List<DeviceSize> = emptyList()

        fun getDeviceByType(context: Context, type: DeviceType): DashboardPagerDevice {
            return when (type) {
                DeviceType.CombinedSpeedometer -> CombinedSpeedometer(context)
                DeviceType.DigitalDevice -> DigitalDevice(context)
            }
        }
    }

}