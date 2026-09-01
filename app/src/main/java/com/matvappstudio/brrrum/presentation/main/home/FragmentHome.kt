package com.matvappstudio.brrrum.presentation.main.home

import android.graphics.drawable.AnimatedVectorDrawable
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.matvappstudio.brrrum.Contract.Companion.CELL_COUNT
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.dashboarddevices.base.DashboardPagerDevice
import com.matvappstudio.brrrum.dashboarddevices.devices.ClockDevice
import com.matvappstudio.brrrum.dashboarddevices.devices.ConsumptionDevice
import com.matvappstudio.brrrum.dashboarddevices.devices.DeviceImageMini
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.databinding.FragmentHomeBinding
import com.matvappstudio.brrrum.presentation.base.BaseFragment
import com.matvappstudio.brrrum.presentation.base.startActivityWithFragment
import com.matvappstudio.brrrum.presentation.dialog.AppAlertDialog
import com.matvappstudio.brrrum.presentation.dialog.ButtonStyle
import com.matvappstudio.brrrum.presentation.dialog.DialogButton
import com.matvappstudio.brrrum.presentation.main.garage.add_car.AddCarFragment
import com.matvappstudio.brrrum.presentation.main.garage.add_car.AddCarFragment.Companion.ARG_CAR_ENTITY
import com.matvappstudio.brrrum.utils.addColorSpan
import com.matvappstudio.brrrum.utils.dpToPx
import com.matvappstudio.brrrum.utils.makeVisibleOrGone
import com.matvappstudio.brrrum.utils.setMarginTop
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber
import kotlin.time.Duration.Companion.milliseconds

class FragmentHome : BaseFragment<FragmentHomeBinding>() {

    override fun getViewBinding() = FragmentHomeBinding.inflate(layoutInflater)
    private val viewModel: HomeViewModel by viewModel()
    private val prefs: PrefsRepo by inject()

    override fun setUp() {
//        initDevices()
        observe()
        viewModel.loadSelectedCar()
    }

    override fun onResume() {
        super.onResume()
        updateUnits()
        initDevices()
        viewModel.loadSelectedCar()
    }

    private fun updateUnits() {
        val isMetric = prefs.isMetric
        binding.combinedSpeedometer.deviceUnit =
            if (isMetric) getString(R.string.units_km_h) else getString(
                R.string.units_mph
            )
        devices.forEach { device ->
            if (device is DeviceImageMini) {
                device.deviceUnit = com.matvappstudio.brrrum.utils.PidUtility.getDeviceDimenBy(
                    requireContext(),
                    device.deviceId,
                    isMetric
                )
            } else if (device is ConsumptionDevice) {
                device.isMetric = isMetric
                device.deviceUnit =
                    if (isMetric) getString(R.string.units_l_100km) else getString(R.string.units_mpg)
            }
        }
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
                        if (::voltDevice.isInitialized) {
                            voltDevice.setValue("ATRV", voltage)
                        }
                    }
                }
                launch {
                    combine(
                        viewModel.connectionState,
                        viewModel.isHistoryEnabled
                    ) { deviceName, isHistoryEnabled ->
                        deviceName to isHistoryEnabled
                    }.collect { (deviceName, isHistoryEnabled) ->
                        if (deviceName == null) {
                            binding.combinedSpeedometer.reset()
                            devices.forEach { it.reset() }
                        }

                        val color = ContextCompat.getColor(
                            requireContext(),
                            if (deviceName == null) R.color.colorRed else R.color.colorAccent
                        )

                        val isPro = viewModel.selectedCar.value?.isProfessionalMode ?: false

                        binding.layoutCarProfile.apply {
                            imgProfileStatus.setColorFilter(color)
                            txtvCarPro.makeVisibleOrGone(isPro)
                            txtvCarPro.isEnabled = deviceName != null

                            val showHistory = deviceName != null && isHistoryEnabled
                            imgWritingHistory.makeVisibleOrGone(showHistory)
                            if (showHistory) {
                                val drawable = imgWritingHistory.drawable
                                if (drawable is AnimatedVectorDrawable) {
                                    drawable.start()
                                }
                            }
                        }
                    }
                }
                launch {
                    viewModel.selectedCar.collect { car ->
                        car?.let {
                            binding.layoutCarProfile.apply {
                                txtvCarProfile.text =
                                    getString(R.string.home_car_profile_titile, it.name)
                                txtvCarPro.makeVisibleOrGone(car.isProfessionalMode)
                                root.setOnClickListener {
                                    startActivityWithFragment(
                                        AddCarFragment::class.java,
                                        title = getString(R.string.update_car_profile),
                                        bundle = bundleOf(ARG_CAR_ENTITY to car)
                                    )
                                }
                            }

                        }
                    }
                }
                launch {
                    viewModel.vinEvent.collectLatest { event ->
                        val dialogTag = "VinSuggestDialog"
                        if (childFragmentManager.findFragmentByTag(dialogTag) != null) return@collectLatest

                        Timber.d("handleVinReceived() -> vinEvent = $event")

                        val color = ContextCompat.getColor(requireContext(), R.color.colorAccent)

                        when (event) {
                            is VinEvent.SuggestChangeProfile -> {
                                AppAlertDialog.Builder()
                                    .setTitle(getString(R.string.dialog_title_vin_detected))
                                    .setSubtitle(
                                        getString(
                                            R.string.vin_detected_change_profile,
                                            event.car.name
                                        ).addColorSpan(event.car.name, color)
                                    )
                                    .addButton(DialogButton(getString(R.string.btn_change)) {
                                        viewModel.selectCar(
                                            event.car
                                        )
                                    })
                                    .addButton(
                                        DialogButton(
                                            getString(R.string.btn_no_thanks),
                                            ButtonStyle.ButtonStrokeAccent
                                        )
                                    )
                                    .build()
                                    .show(childFragmentManager, dialogTag)
                            }

                            is VinEvent.SuggestSaveVin -> {
                                AppAlertDialog.Builder()
                                    .setTitle(getString(R.string.dialog_title_vin_detected))
                                    .setSubtitle(
                                        getString(
                                            R.string.vin_detected_save_to_profile,
                                            event.car.name
                                        ).addColorSpan(event.car.name, color)
                                    )
                                    .addButton(DialogButton(getString(R.string.btn_save)) {
                                        viewModel.updateCarVin(
                                            event.car,
                                            event.vin
                                        )
                                    })
                                    .addButton(
                                        DialogButton(
                                            getString(R.string.btn_no_thanks),
                                            ButtonStyle.ButtonStrokeAccent
                                        )
                                    )
                                    .build()
                                    .show(childFragmentManager, dialogTag)
                            }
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
            if (longDeviceContainer.childCount > 0) return
            root.post {
                if (longDeviceContainer.childCount > 0) return@post
                val height = root.height
                val width = root.width
                if (height <= 0 || width <= 0) return@post

                Timber.d("speedometer deviceId = ${combinedSpeedometer.deviceId}")

                val multiplier = (width.toFloat() - 20.dpToPx) / height.toFloat()
                if (multiplier <= 0) return@post

                val xWidth = width / CELL_COUNT
                val cellDivisor = (CELL_COUNT / multiplier).toInt()
                if (cellDivisor <= 0) return@post

                val xHeight = height / cellDivisor

                longDeviceContainer.setMarginTop((xWidth * 0.72f).toInt())
                shortDeviceContainer.setMarginTop((xWidth * 0.25f).toInt())


                deviceClock = ClockDevice(requireContext()).apply {
                    layoutParams = LinearLayout.LayoutParams(xWidth * 9, xHeight * 4).apply {
                        weight = 1f
                    }

                }

                consumption = ConsumptionDevice(requireContext()).apply {
                    layoutParams = LinearLayout.LayoutParams(xWidth * 9, xHeight * 4).apply {
                        weight = 1f
                    }
                }

                voltDevice = DeviceImageMini(requireContext()).apply {
                    deviceId = "ATRV"
                    layoutParams = LinearLayout.LayoutParams((xWidth * 4.2).toInt(), xHeight * 4)
                }

                coolantTempDevice = DeviceImageMini(requireContext()).apply {
                    deviceId = "0105"
                    layoutParams = LinearLayout.LayoutParams((xWidth * 4.2).toInt(), xHeight * 4)
                }

                oilTempDevice = DeviceImageMini(requireContext()).apply {
                    deviceId = "015C"
                    layoutParams = LinearLayout.LayoutParams((xWidth * 4.2).toInt(), xHeight * 4)
                }


                tempDevice = DeviceImageMini(requireContext()).apply {
                    deviceId = "010F"
                    layoutParams = LinearLayout.LayoutParams((xWidth * 3.5).toInt(), xHeight * 4)
                }

                longDeviceContainer.addView(deviceClock)
                longDeviceContainer.addView(consumption)

                shortDeviceContainer.addView(voltDevice)
                shortDeviceContainer.addView(oilTempDevice)
                shortDeviceContainer.addView(coolantTempDevice)
                shortDeviceContainer.addView(tempDevice)

                devices = listOf(
                    deviceClock,
                    consumption,
                    voltDevice,
                    oilTempDevice,
                    tempDevice,
                    coolantTempDevice
                )

                updateUnits()

                lifecycleScope.launch {
                    if (viewModel.isFirstRun) {
                        delay(300.milliseconds)
                        combinedSpeedometer.startStartupAnimation()
                        consumption.startStartupAnimation()
                        viewModel.isFirstRun = false
                    }
                }
            }
        }
    }
}
