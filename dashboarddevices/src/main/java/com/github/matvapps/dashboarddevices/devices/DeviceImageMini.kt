package com.matvappstudio.obdapp.dashboarddevices.devices

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import com.matvappstudio.obdapp.dashboarddevices.base.DashboardPagerDevice
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceSize
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType
import com.matvappstudio.obdapp.databinding.LayoutDeviceImageMiniBinding

class DeviceImageMini : DashboardPagerDevice {

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)

    private var binding: LayoutDeviceImageMiniBinding

    @SuppressLint("ClickableViewAccessibility")
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        binding = LayoutDeviceImageMiniBinding.inflate(LayoutInflater.from(context), this, true)
    }

    override var deviceSize: DeviceSize = DeviceSize.Size6x6()
    override var currentValue: Float = 0.0f
        set(value) {
            field = value
            binding.apply {
                txtvValue.isEnabled = currentValue != 0.0f
                txtvValue.text = String.format("%.1f", currentValue)
            }
        }
    override var title: String = ""
        set(value) {
            field = value

        }
    override var deviceUnit: String = ""
    override var deviceId: String = ""

    override fun getDeviceType() = DeviceType.CombinedSpeedometer
}