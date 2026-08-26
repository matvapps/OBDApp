package com.matvappstudio.obdapp.dashboarddevices.devices

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import com.matvappstudio.obdapp.Contract.Companion.CELL_COUNT
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.dashboarddevices.base.ComplexDashboardPagerDevice
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceSize
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceSize.Size6x6
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType
import com.matvappstudio.obdapp.databinding.LayoutCombinedSpeedometerBinding

open class CombinedSpeedometer : ComplexDashboardPagerDevice {

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)

    private var binding: LayoutCombinedSpeedometerBinding

    private var isRpmMode = false
    private var lastSpeedValue = 0f
    private var lastRpmValue = 0f

    @SuppressLint("ClickableViewAccessibility")
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        binding = LayoutCombinedSpeedometerBinding.inflate(LayoutInflater.from(context), this, true)

        binding.apply {
            reset()
            speedometer.isClickable = false
            speedometer.isFocusable = false
            tachometer.isClickable = false
            tachometer.isFocusable = false
        }

        setOnClickListener {
            toggleMode()
        }
    }

    private fun toggleMode() {
        isRpmMode = !isRpmMode
        updateModeUI()
    }

    private fun updateModeUI() {
        binding.speedometer.apply {
            if (isRpmMode) {
                gaugeTitle = context.getString(R.string.gauge_rpm_title)
                setUnit(context.getString(R.string.gauge_rpm_unit))
                setValueTextOverride(lastRpmValue.toInt().toString())
            } else {
                gaugeTitle = context.getString(R.string.gauge_speed_title)
                setUnit(deviceUnit)
                setValueTextOverride(null)
            }
        }
    }

    override var deviceSize: DeviceSize = Size6x6()

    override var deviceUnit: String = ""
        set(value) {
            field = value
            if (!isRpmMode) {
                binding.speedometer.setUnit(value)
            }
        }

    override fun setValue(pid: String, value: Float) {
        if (pid == "010D") {
            lastSpeedValue = value
            binding.speedometer.moveTo(value)
        } else if (pid == "010C") {
            lastRpmValue = value
            binding.tachometer.moveTo(value)
            if (isRpmMode) {
                binding.speedometer.setValueTextOverride(value.toInt().toString())
            }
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
        "010D",
        "010C"
    )

    override fun getDeviceType() = DeviceType.COMBINED_SPEEDOMETER
    override fun reset() {
        binding.speedometer.moveTo(0f)
        binding.tachometer.moveTo(0f)
        lastSpeedValue = 0f
        lastRpmValue = 0f
    }

    fun startStartupAnimation() {
        val speedMax = binding.speedometer.maxSpeed
        val tachoMax = binding.tachometer.maxSpeed

        binding.speedometer.moveTo(speedMax, 1200)
        binding.tachometer.moveTo(tachoMax, 1200)

        postDelayed({
            binding.speedometer.moveTo(0f, 1000)
            binding.tachometer.moveTo(0f, 1000)
        }, 1300)
    }
}
