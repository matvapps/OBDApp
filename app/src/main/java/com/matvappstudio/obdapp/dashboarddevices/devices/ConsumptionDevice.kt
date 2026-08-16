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
import com.matvappstudio.obdapp.obd.models.PID
import timber.log.Timber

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
        if (maf == 0f || speed == 0f) return

        Timber.d("calcConsumption() -> maf = $maf, speed = $speed")
        val litresInSecond = maf * (1f / 14.7f) * (1f / 750f) // Fuel consumption in L/s
        Timber.d("calcConsumption() -> $litresInSecond l/s")
        val kmPerSecond = speed * (1f / 3600f) // Speed in Km/s
        Timber.d("calcConsumption() -> $kmPerSecond km/s")


        val litresPerKm = litresInSecond / kmPerSecond // L/Km

        val progress = (litresPerKm * 100) / 20f

        val newProgress = binding.progressBar.max * progress
        binding.progressBar.progress = newProgress.toInt()
        binding.txtvTextValue.text = String.format("%.2f", litresPerKm * 100)

        Timber.d("calcConsumption = $litresPerKm")
        Timber.d("calcConsumption = ${litresPerKm * 100}")


    }


    override fun setValue(pid: String, value: Float) {
        if (pid == PID.VEHICLE_SPEED.command) {
            this.speed = value
            if (waitForSpeed) {
                calcConsumption(maf, speed)
            } else {
                waitForMaf = true
            }

            waitForSpeed = false

        } else if (pid == PID.MAF_AIR_FLOW.command) {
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

    override fun getDeviceSizes() =
        listOf(
            DeviceSize(8, 4, context.getString(R.string.device_size_medium_title)),
            DeviceSize(12, 6, context.getString(R.string.device_size_big_title))
        )

    override fun getUsedPids() = listOf(
        PID.VEHICLE_SPEED.command,
        PID.MAF_AIR_FLOW.command
    )

    override fun getDeviceType() = DeviceType.COMBINED_SPEEDOMETER
    override fun reset() {
        binding.apply {
            progressBar.progress = 0
            txtvTextValue.text = "0.0"
        }
    }


}