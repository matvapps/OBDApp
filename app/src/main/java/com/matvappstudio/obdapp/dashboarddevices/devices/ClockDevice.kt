package com.matvappstudio.obdapp.dashboarddevices.devices

import android.annotation.SuppressLint
import android.content.Context
import android.icu.util.Calendar
import android.util.AttributeSet
import android.view.LayoutInflater
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.dashboarddevices.base.DashboardPagerDevice
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceSize
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType
import com.matvappstudio.obdapp.databinding.LayoutDeviceClockBinding
import java.text.DateFormat
import java.text.DateFormat.getDateInstance

class ClockDevice : DashboardPagerDevice {

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)

    private var binding: LayoutDeviceClockBinding

    @SuppressLint("ClickableViewAccessibility")
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        binding = LayoutDeviceClockBinding.inflate(LayoutInflater.from(context), this, true)

        binding.apply {
            val calendar = Calendar.getInstance()
            txtvDate.text = getDateInstance(DateFormat.MEDIUM).format(calendar.time)
        }
    }


    override var deviceSize: DeviceSize = DeviceSize.Size4x4()
    override var deviceUnit: String = ""
    override var deviceId: String = ""
    override var title: String = ""


    override fun getDeviceSizes() = listOf(
        DeviceSize(4, 4, context.getString(R.string.device_size_mini_title)),
        DeviceSize(8, 4, context.getString(R.string.device_size_medium_title)),
    )


    override fun getDeviceType() = DeviceType.DIGITAL_DEVICE
    override fun reset() {}

}