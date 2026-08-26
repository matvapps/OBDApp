package com.matvappstudio.obdapp.dashboarddevices.devices

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.dashboarddevices.base.DashboardPagerDevice
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceSize
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceSize.Size8x8
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType
import com.matvappstudio.obdapp.databinding.LayoutGaugeDeviceBinding
import com.matvappstudio.obdapp.utils.PidUtility

class GaugeDevice : DashboardPagerDevice {

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)

    private var binding: LayoutGaugeDeviceBinding

    @SuppressLint("ClickableViewAccessibility")
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        binding = LayoutGaugeDeviceBinding.inflate(LayoutInflater.from(context), this, true)
        binding.gauge.setUseMultiColorGradient(true)
        binding.gauge.setSpeedAt(0f)
    }


    override var deviceSize: DeviceSize = Size8x8()
    override var deviceUnit: String = ""
        set(value) {
            field = value
            binding.gauge.unit = value
        }
    override var deviceId: String = ""
        set(value) {
            field = value
            PidUtility.getPidObj(value)?.let {
                binding.gauge.setMinMaxSpeed(it.minValue.toFloat(), it.maxValue.toFloat())
            } ?: run {
                binding.gauge.setMinMaxSpeed(0f, 100f)
            }
        }
    override var title: String = ""
        set(value) {
            field = value
            binding.gauge.setGaugeTitle(value)
        }

    override fun setValue(pid: String, value: Float) {
        if (deviceId != pid) return
        binding.gauge.moveTo(value)
    }


    override fun getDeviceSizes() = listOf(
        DeviceSize(6, 6, context.getString(R.string.device_size_mini_title)),
        DeviceSize(8, 8, context.getString(R.string.device_size_medium_title)),
        DeviceSize(12, 12, context.getString(R.string.device_size_big_title))
    )


    override fun getDeviceType() = DeviceType.GAUGE_DEVICE
    override fun reset() {
        binding.gauge.setSpeedAt(0f)
    }


}
