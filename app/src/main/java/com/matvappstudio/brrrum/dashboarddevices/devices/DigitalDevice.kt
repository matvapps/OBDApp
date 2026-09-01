package com.matvappstudio.brrrum.dashboarddevices.devices

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import com.matvappstudio.brrrum.dashboarddevices.base.DashboardPagerDevice
import com.matvappstudio.brrrum.dashboarddevices.base.DeviceSize
import com.matvappstudio.brrrum.dashboarddevices.base.DeviceType
import com.matvappstudio.brrrum.databinding.LayoutDigitalDeviceBinding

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
        binding.txtvValue.text = String.format("%.1f", 0f)
    }


    override var deviceSize: DeviceSize = DeviceSize.Mini()
    override var deviceUnit: String = ""
        set(value) {
            field = value
            binding.txtvUnit.text = value
        }
    override var title: String = ""
        set(value) {
            field = value
            binding.txtvTitle.text = title
        }

    override fun setValue(pid: String, value: Float) {
        if (deviceId != pid) return
        binding.txtvValue.text = String.format("%.1f", value)
    }


    override fun getDeviceSizes() = listOf(
        DeviceSize.Mini(context),
        DeviceSize.Small(context),
        DeviceSize.Medium(context)
    )


    override fun getDeviceType() = DeviceType.DIGITAL_DEVICE
    override fun reset() {
        binding.txtvValue.text = String.format("%.1f", 0f)
    }


}