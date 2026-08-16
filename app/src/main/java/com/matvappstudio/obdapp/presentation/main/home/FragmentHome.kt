package com.matvappstudio.obdapp.presentation.main.home

import android.widget.LinearLayout
import com.matvappstudio.obdapp.Contract.Companion.CELL_COUNT
import com.matvappstudio.obdapp.dashboarddevices.base.DashboardPagerDevice
import com.matvappstudio.obdapp.dashboarddevices.devices.ClockDevice
import com.matvappstudio.obdapp.dashboarddevices.devices.ConsumptionDevice
import com.matvappstudio.obdapp.dashboarddevices.devices.DeviceImageMini
import com.matvappstudio.obdapp.databinding.FragmentHomeBinding
import com.matvappstudio.obdapp.obd.OnReceiveDataListener
import com.matvappstudio.obdapp.obd.models.PID
import com.matvappstudio.obdapp.presentation.base.BaseFragment
import com.matvappstudio.obdapp.utils.dpToPx
import com.matvappstudio.obdapp.utils.setMarginTop
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.matvappstudio.obdapp.presentation.main.home.HomeViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber

class FragmentHome : BaseFragment<FragmentHomeBinding>() {

    override fun getViewBinding() = FragmentHomeBinding.inflate(layoutInflater)
    private val viewModel: HomeViewModel by viewModel()

    override fun setUp() {
        initDevices()
        observe()
    }

    private fun observe() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.obdData.collect { (pid, value) ->
                        binding.combinedSpeedometer.setValue(pid, value.toFloatOrNull() ?: 0f)
                        devices.forEach { it.setValue(pid, value.toFloatOrNull() ?: 0f) }
                    }
                }
                launch {
                    viewModel.voltageData.collect { voltage ->
                        voltDevice.setValue(PID.VOLTAGE.command, voltage)
                    }
                }
                launch {
                    viewModel.connectionState.collect { deviceName ->
                        if (deviceName == null) {
                            binding.combinedSpeedometer.reset()
                            devices.forEach { it.reset() }
                        }
                    }
                }
            }
        }
    }

    private lateinit var deviceClock: ClockDevice
    private lateinit var voltDevice: DeviceImageMini
    private lateinit var oilTempDevice: DeviceImageMini
    private lateinit var coolantTempDevice: DeviceImageMini
    private lateinit var tempDevice: DeviceImageMini
    private lateinit var consumption: ConsumptionDevice

    private var devices: List<DashboardPagerDevice> = emptyList()

    private fun initDevices() {
        binding.apply {
            root.post {
                val height = root.height
                val width = root.width

                Timber.d("speedometer deviceId = ${combinedSpeedometer.deviceId}")

                val multiplier = (width.toFloat() - 20.dpToPx) / height.toFloat()

                val xWidth = width / CELL_COUNT
                val xHeight = height / (CELL_COUNT / multiplier).toInt()

                longDeviceContainer.setMarginTop((xWidth * 0.72f).toInt())
                shortDeviceContainer.setMarginTop((xWidth * 0.25f).toInt())


                deviceClock = ClockDevice(requireContext()).apply {
                    layoutParams = LinearLayout.LayoutParams(xWidth * 8, xHeight * 4).apply {
                        weight = 1f
                    }

                }

                consumption = ConsumptionDevice(requireContext()).apply {
                    layoutParams = LinearLayout.LayoutParams(xWidth * 8, xHeight * 4).apply {
                        weight = 1f
                    }
                }

                voltDevice = DeviceImageMini(requireContext()).apply {
                    deviceId = PID.VOLTAGE.command
                    layoutParams = LinearLayout.LayoutParams((xWidth * 3.5).toInt(), xHeight * 4)
                }

                coolantTempDevice = DeviceImageMini(requireContext()).apply {
                    deviceId = PID.ENGINE_COOLANT_TEMP.command
                    layoutParams = LinearLayout.LayoutParams((xWidth * 3.5).toInt(), xHeight * 4)
                }

                oilTempDevice = DeviceImageMini(requireContext()).apply {
                    deviceId = PID.ENGINE_OIL_TEMP.command
                    layoutParams = LinearLayout.LayoutParams((xWidth * 3.5).toInt(), xHeight * 4)
                }


                tempDevice = DeviceImageMini(requireContext()).apply {
                    deviceId = PID.INTAKE_AIR_TEMP.command
                    layoutParams = LinearLayout.LayoutParams((xWidth * 3.5).toInt(), xHeight * 4)
                }


                longDeviceContainer.addView(deviceClock)
                longDeviceContainer.addView(consumption)

                shortDeviceContainer.addView(voltDevice)
                shortDeviceContainer.addView(oilTempDevice)
                shortDeviceContainer.addView(tempDevice)
                shortDeviceContainer.addView(coolantTempDevice)

                devices = listOf(
                    deviceClock,
                    consumption,
                    voltDevice,
                    oilTempDevice,
                    tempDevice,
                    coolantTempDevice
                )
            }
        }
    }
}
