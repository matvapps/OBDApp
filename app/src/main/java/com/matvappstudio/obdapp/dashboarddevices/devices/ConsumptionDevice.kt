package com.matvappstudio.obdapp.dashboarddevices.devices

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.dashboarddevices.base.ComplexDashboardPagerDevice
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceSize
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType
import com.matvappstudio.obdapp.databinding.LayoutConsumptionBinding
import java.util.Locale

class ConsumptionDevice : ComplexDashboardPagerDevice {

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)

    private var binding: LayoutConsumptionBinding

    @SuppressLint("ClickableViewAccessibility")
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        binding = LayoutConsumptionBinding.inflate(LayoutInflater.from(context), this, true)

        binding.apply {
            reset()
        }

    }

    override var deviceSize: DeviceSize = DeviceSize.Size6x6()

    var isMetric: Boolean = true

    // Natural gas: 17.2
    //Gasoline: 14.7
    //Propane: 15.5
    //Ethanol: 9
    //Methanol: 6.4
    //Hydrogen: 34
    //Diesel: 14.6
    private var maf = 0.0f
    private var speed = 0.0f

    private var waitForMaf = false
    private var waitForSpeed = false


    // MAF(g/s) * 1/14.7 * 1L/750g = Fuel Consumption in L/s Units
    //Speed (V) is in KPH (Km/hr) so V(Km/hr) * (1hr/3600s) = v KPS(Km/s)
    //so FC(L/s) / v (Km/s) = L/Km
    // F = V / (MAF/14.7) = l/100km

    // 750g - weight of 1L gasoline


    private fun calcConsumption(maf: Float, speed: Float) {
        if (maf <= 0f) {
            binding.txtvTextValue.text = "0.00"
            binding.progressBar.progress = 0
            return
        }

        // Convert back to metric for base calculation if they were imperial
        val mMaf = if (isMetric) maf.toDouble() else maf.toDouble() / 0.132277
        val mSpeed = if (isMetric) speed.toDouble() else speed.toDouble() / 0.621371

        val airFuelRatio = 14.7 
        val gasolineDensity = 750.0 // g/L
        
        val litresPerHour = (mMaf * 3600.0) / (airFuelRatio * gasolineDensity)

        if (mSpeed < 1.0) {
            // Stationary: L/h or gal/h
            val displayValue = if (isMetric) litresPerHour else litresPerHour * 0.264172
            binding.txtvUnit.text = if (isMetric) "l/h" else "gal/h"
            binding.txtvTextValue.text = String.format(Locale.US, "%.2f", displayValue)
            binding.progressBar.progress = ((displayValue / 5.0) * binding.progressBar.max).toInt().coerceIn(0, binding.progressBar.max)
        } else {
            // Moving: L/100km or MPG
            val litresPer100km = (litresPerHour / mSpeed) * 100.0
            val displayValue = if (isMetric) litresPer100km else 235.215 / litresPer100km
            
            binding.txtvUnit.text = deviceUnit // Restore original unit (l/100km or mpg)
            binding.txtvTextValue.text = String.format(Locale.US, "%.2f", displayValue)
            
            val progressVal = if (isMetric) litresPer100km else 235.215 / displayValue
            val progress = (progressVal / 20.0).coerceIn(0.0, 1.0)
            binding.progressBar.progress = (binding.progressBar.max * progress).toInt()
        }
    }


    override fun setValue(pid: String, value: Float) {
        if (pid == "010D") {
            this.speed = value
            if (waitForSpeed) {
                calcConsumption(maf, speed)
            } else {
                waitForMaf = true
            }

            waitForSpeed = false

        } else if (pid == "0110") {
            this.maf = value
            if (waitForMaf) {
                calcConsumption(maf, speed)
            } else {
                waitForSpeed = true
            }

            waitForMaf = false
        }
    }

    override var title: String = ""
        set(value) {
            field = value
        }

    override var deviceUnit: String = "l/100km"
        set(value) {
            field = value
            binding.txtvUnit.text = value
        }

    override fun getDeviceSizes() =
        listOf(
            DeviceSize(8, 4, context.getString(R.string.device_size_medium_title)),
            DeviceSize(12, 6, context.getString(R.string.device_size_big_title))
        )

    override fun getUsedPids() = listOf(
        "010D",
        "0110"
    )

    override fun getDeviceType() = DeviceType.COMBINED_SPEEDOMETER
    override fun reset() {
        binding.apply {
            progressBar.progress = 0
            txtvTextValue.text = "0.0"
        }
    }

    fun startStartupAnimation() {
        val animator = android.animation.ValueAnimator.ofInt(0, binding.progressBar.max)
        animator.duration = 1200
        animator.interpolator = android.view.animation.DecelerateInterpolator()
        animator.addUpdateListener { animation ->
            binding.progressBar.progress = animation.animatedValue as Int
        }
        animator.addListener(object : android.animation.AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: android.animation.Animator) {
                val backAnimator = android.animation.ValueAnimator.ofInt(binding.progressBar.max, 0)
                backAnimator.duration = 1000
                backAnimator.interpolator = android.view.animation.AccelerateInterpolator()
                backAnimator.addUpdateListener { anim ->
                    binding.progressBar.progress = anim.animatedValue as Int
                }
                backAnimator.start()
            }
        })
        animator.start()
    }
}
