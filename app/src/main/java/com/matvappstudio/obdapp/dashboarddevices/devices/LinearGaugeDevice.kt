package com.matvappstudio.obdapp.dashboarddevices.devices

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.dashboarddevices.base.DashboardPagerDevice
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceSize
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType
import com.matvappstudio.obdapp.databinding.LayoutLinearGaugeBinding
import com.matvappstudio.obdapp.utils.PidUtility

class LinearGaugeDevice : DashboardPagerDevice {

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)

    private var binding: LayoutLinearGaugeBinding

    @SuppressLint("ClickableViewAccessibility")
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        binding = LayoutLinearGaugeBinding.inflate(LayoutInflater.from(context), this, true)



        binding.apply {
            reset()
        }

    }

    override var deviceSize: DeviceSize = DeviceSize.Size6x6()
    var isMetric: Boolean = true
    private var minValue: Float = 0f
    private var maxValue: Float = 100f

    override fun setValue(pid: String, value: Float) {
        if (deviceId != pid) return
        binding.txtvTextValue.text = String.format("%.1f", value)
        
        val progress = if (maxValue > minValue) {
            ((value - minValue) / (maxValue - minValue) * binding.progressBar.max).toInt()
        } else {
            0
        }
        binding.progressBar.progress = progress.coerceIn(0, binding.progressBar.max)
    }

    override var deviceId: String = ""
        set(value) {
            field = value
            PidUtility.getPidObj(value)?.let {
                minValue = it.minValue.toFloat()
                maxValue = it.maxValue.toFloat()
            }
        }

    override var title: String = ""
        set(value) {
            field = value
            binding.txtvTitle.text = title
        }

    override var deviceUnit: String = ""
        set(value) {
            field = value
            binding.txtvUnit.text = value
        }

    override fun getDeviceSizes() =
        listOf(
            DeviceSize(6, 6, context.getString(R.string.device_size_mini_title)),
            DeviceSize(10, 6, context.getString(R.string.device_size_medium_title)),
            DeviceSize(18, 10, context.getString(R.string.device_size_big_title))
        )

    override fun getDeviceType() = DeviceType.COMBINED_SPEEDOMETER
    override fun reset() {
        binding.apply {
            progressBar.progress = 0
            txtvTextValue.text = "0.0"
        }
    }

}
