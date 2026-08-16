package com.matvappstudio.obdapp.dashboarddevices.devices

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import com.matvappstudio.obdapp.Contract.Companion.CELL_COUNT
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.dashboarddevices.base.ComplexDashboardPagerDevice
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceSize
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceSize.*
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType
import com.matvappstudio.obdapp.databinding.LayoutCombinedSpeedometerBinding
import com.matvappstudio.obdapp.obd.models.PID

open class CombinedSpeedometer : ComplexDashboardPagerDevice {

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)

    private var binding: LayoutCombinedSpeedometerBinding

    @SuppressLint("ClickableViewAccessibility")
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        binding = LayoutCombinedSpeedometerBinding.inflate(LayoutInflater.from(context), this, true)

        binding.apply {
            reset()
        }

    }

    override var deviceSize: DeviceSize = Size6x6()
//    override var deviceId: String
//        get() = getUsedPids().joinToString("|")
//        set(value) {}

    override fun setValue(pid: String, value: Float) {
        if (pid == PID.VEHICLE_SPEED.command) {
            binding.speedometer.moveTo(value)
        } else if (pid == PID.ENGINE_RPM.command) {
            binding.tachometer.moveTo(value)
        }
    }

    override var title: String = ""
        set(value) {
            field = value

        }

    override fun getDeviceSizes() =
        listOf(
            DeviceSize(10, 10, context.getString(R.string.device_size_medium_title)),
            DeviceSize(CELL_COUNT, CELL_COUNT, context.getString(R.string.device_size_big_title))
        )

    override fun getUsedPids() = listOf(
        PID.VEHICLE_SPEED.command,
        PID.ENGINE_RPM.command
    )

    override fun getDeviceType() = DeviceType.COMBINED_SPEEDOMETER
    override fun reset() {
        binding.speedometer.moveTo(0f)
        binding.tachometer.moveTo(0f)
    }


}