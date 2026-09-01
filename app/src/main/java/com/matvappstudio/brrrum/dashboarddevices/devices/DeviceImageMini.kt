package com.matvappstudio.brrrum.dashboarddevices.devices

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import com.matvappstudio.brrrum.dashboarddevices.base.DashboardPagerDevice
import com.matvappstudio.brrrum.dashboarddevices.base.DeviceSize
import com.matvappstudio.brrrum.dashboarddevices.base.DeviceType
import com.matvappstudio.brrrum.databinding.LayoutDeviceImageMiniBinding
import com.matvappstudio.brrrum.utils.PidUtility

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

    override var deviceSize: DeviceSize = DeviceSize.Mini()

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
        DeviceSize.Mini(context)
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