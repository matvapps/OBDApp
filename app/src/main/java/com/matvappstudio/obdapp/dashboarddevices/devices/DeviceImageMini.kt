package com.matvappstudio.obdapp.dashboarddevices.devices

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.dashboarddevices.base.DashboardPagerDevice
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceSize
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType
import com.matvappstudio.obdapp.databinding.LayoutDeviceImageMiniBinding
import com.matvappstudio.obdapp.utils.PidUtility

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

        binding.apply {
            txtvValue.text = String.format("%.1f", 0f)
            txtvValue.isEnabled = false
        }
    }

    override var deviceSize: DeviceSize = DeviceSize.Size6x6()

    override fun setValue(pid: String, value: Float) {
        if (deviceId != pid) return
        binding.apply {
            txtvValue.isEnabled = value != 0.0f
            txtvValue.text = String.format("%.1f", value)
        }
    }

    override var title: String = ""
        set(value) {
            field = value
        }

    override fun getDeviceSizes() = listOf(
        DeviceSize(4, 4, context.getString(R.string.device_size_standard_title))
    )

    override var deviceUnit: String = ""
        set(value) {
            field = value
            binding.txtvUnit.text = value
        }
    override var deviceId: String = ""
        set(value) {
            field = value
            deviceUnit = PidUtility.getDeviceDimenBy(context, deviceId)
            binding.img.setImageResource(PidUtility.getDeviceIconIdBy(deviceId))
        }

    override fun getDeviceType() = DeviceType.COMBINED_SPEEDOMETER
    override fun reset() {
        binding.txtvValue.text = String.format("%.1f", 0f)
        binding.txtvValue.isEnabled = false
    }
}