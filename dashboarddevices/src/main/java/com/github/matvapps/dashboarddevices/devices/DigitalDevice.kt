package com.matvappstudio.obdapp.dashboarddevices.devices

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import com.matvappstudio.obdapp.dashboarddevices.base.DashboardPagerDevice
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceSize
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceSize.*
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType
import com.matvappstudio.obdapp.databinding.LayoutDigitalDeviceBinding

class DigitalDevice : DashboardPagerDevice {

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)

    private var binding: LayoutDigitalDeviceBinding

    @SuppressLint("ClickableViewAccessibility")
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        binding = LayoutDigitalDeviceBinding.inflate(LayoutInflater.from(context), this, true)
    }


    override var deviceSize: DeviceSize = Size4x4()
    override var currentValue: Float = 0.0f
        set(value) {
            field = value
            binding.txtvValue.text = String.format("%.1f", value)
        }
    override var deviceUnit: String = ""
        set(value) {
            field = value
            binding.txtvUnit.text = value
        }
    override var deviceId: String = ""
    override var title: String = ""
        set(value) {
            field = value
            binding.txtvTitle.text = title
        }


    override fun getDeviceType() = DeviceType.DigitalDevice


}