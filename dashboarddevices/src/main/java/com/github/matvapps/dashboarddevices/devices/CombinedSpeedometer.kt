package com.matvappstudio.obdapp.dashboarddevices.devices

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import com.matvappstudio.obdapp.dashboarddevices.base.DashboardPagerDevice
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceSize
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceSize.*
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType
import com.matvappstudio.obdapp.databinding.LayoutCombinedSpeedometerBinding

open class CombinedSpeedometer : DashboardPagerDevice {

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)

    private var binding: LayoutCombinedSpeedometerBinding

    @SuppressLint("ClickableViewAccessibility")
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        binding = LayoutCombinedSpeedometerBinding.inflate(LayoutInflater.from(context), this, true)
    }

    override var deviceSize: DeviceSize = Size6x6()
    override var currentValue: Float = 0.0f
        set(value) {
            field = value
            binding.speedometer.setSpeedAt(value)
        }
    override var title: String = ""
        set(value) {
            field = value

        }
    override var deviceUnit: String = ""
    override var deviceId: String = ""

    override fun getDeviceType() = DeviceType.CombinedSpeedometer


}