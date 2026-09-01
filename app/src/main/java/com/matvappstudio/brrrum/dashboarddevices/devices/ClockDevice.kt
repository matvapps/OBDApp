package com.matvappstudio.brrrum.dashboarddevices.devices

import android.annotation.SuppressLint
import android.content.Context
import android.icu.util.Calendar
import android.util.AttributeSet
import android.view.LayoutInflater
import com.matvappstudio.brrrum.dashboarddevices.base.DashboardPagerDevice
import com.matvappstudio.brrrum.dashboarddevices.base.DeviceSize
import com.matvappstudio.brrrum.dashboarddevices.base.DeviceType
import com.matvappstudio.brrrum.databinding.LayoutDeviceClockBinding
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


    override var deviceSize: DeviceSize = DeviceSize.Mini()
    override var deviceUnit: String = ""
    override var deviceId: String = ""
    override var title: String = ""


    override fun getDeviceSizes() = listOf(
        DeviceSize.Mini(context),
        DeviceSize.WideSmall(context)
    )


    override fun getDeviceType() = DeviceType.DIGITAL_DEVICE
    override fun reset() {}

}