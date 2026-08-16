package com.matvappstudio.obdapp.dashboarddevices.devices

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.dashboarddevices.base.DashboardPagerDevice
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceSize
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType
import com.matvappstudio.obdapp.databinding.LayoutLampDeviceBinding

class LampDevice : DashboardPagerDevice {

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)

    private var binding: LayoutLampDeviceBinding

    @SuppressLint("ClickableViewAccessibility")
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        binding = LayoutLampDeviceBinding.inflate(LayoutInflater.from(context), this, true)

        binding.apply {
            indicator.isSelected = false
            txtvTitle.text = title
        }
    }


    override var deviceSize: DeviceSize = DeviceSize.Size4x4()
    override var deviceUnit: String = ""
    override var deviceId: String = ""
    override var title: String = ""
        set(value) {
            field = value
            binding.txtvTitle.text = title
        }


    override fun getDeviceSizes() = listOf(
        DeviceSize(4, 4, context.getString(R.string.device_size_mini_title)),
        DeviceSize(6, 6, context.getString(R.string.device_size_medium_title)),
        DeviceSize(8, 8, context.getString(R.string.device_size_big_title))
    )

    override fun setValue(pid: String, value: Float) {
        if (deviceId != pid) return
        binding.indicator.isSelected = value != 0.0f
    }


    override fun getDeviceType() = DeviceType.DIGITAL_DEVICE
    override fun reset() {
        binding.indicator.isSelected = false
    }

}