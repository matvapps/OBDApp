package com.matvappstudio.obdapp.presentation.connect.connection

import android.Manifest
import android.graphics.drawable.Animatable2
import android.graphics.drawable.AnimatedVectorDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.databinding.FragmentConnectionBinding
import com.matvappstudio.obdapp.presentation.base.BaseFragment
import com.matvappstudio.obdapp.presentation.connect.choose_device.ChooseBluetoothDeviceDialog
import com.matvappstudio.obdapp.presentation.connect.choose_device.ChooseWifiDeviceDialog
import com.matvappstudio.obdapp.presentation.connect.choose_type.ChooseConnectionTypeDialog
import com.matvappstudio.obdapp.presentation.connect.choose_type.ConnectionType
import com.matvappstudio.obdapp.presentation.connect.connection.FragmentConnection.Status.ERROR
import com.matvappstudio.obdapp.presentation.connect.connection.FragmentConnection.Status.INIT
import com.matvappstudio.obdapp.presentation.connect.connection.FragmentConnection.Status.LOADING
import com.matvappstudio.obdapp.presentation.connect.connection.FragmentConnection.Status.SUCCESS
import com.matvappstudio.obdapp.utils.CustomToast
import com.matvappstudio.obdapp.utils.VibrationUtils.VibrationPattern.CONNECTION_FAILURE
import com.matvappstudio.obdapp.utils.VibrationUtils.VibrationPattern.CONNECTION_SUCCESS
import com.matvappstudio.obdapp.utils.VibrationUtils.vibrate
import com.matvappstudio.obdapp.utils.makeGone
import com.matvappstudio.obdapp.utils.makeInvisible
import com.matvappstudio.obdapp.utils.makeVisible
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber
import kotlin.time.Duration.Companion.milliseconds

class FragmentConnection : BaseFragment<FragmentConnectionBinding>() {

    private val viewModel: ConnectionViewModel by viewModel()
    override fun getViewBinding() = FragmentConnectionBinding.inflate(layoutInflater)
    private var isConnectionRequested = false
    private var currentType: ConnectionType? = null

    override fun setUp() {
        binding.apply {
            observe()
            ChooseConnectionTypeDialog(onSelected = { type ->
                currentType = type
                when (type) {
                    ConnectionType.BLUETOOTH -> requestEnableBluetooth()
                    ConnectionType.WIFI -> showWifiDevices()
                }
            }, onCancel = {
                getBaseActivity()?.goBack()
            }).show(childFragmentManager)

            btnTryAgain.setOnClickListener {
                initView(LOADING)
                if (currentType == ConnectionType.BLUETOOTH) requestEnableBluetooth()
                else showWifiDevices()
            }
        }
    }

    private fun observe() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.connectionState.collect { deviceName ->
                        if (deviceName != null) {
                            initView(INIT)
                            binding.txtvTitle.text = getString(R.string.connected_to, deviceName)
                        }
                    }
                }
                launch {
                    viewModel.readyState.collect { isReady ->
                        if (isReady) {
                            isConnectionRequested = false
                            toggleCarAnim()
                            initView(SUCCESS)
                        }
                    }
                }
                launch {
                    viewModel.errorState.collect { error ->
                        Timber.d("Received error: $error, requested: $isConnectionRequested")
                        if (isConnectionRequested) {
                            isConnectionRequested = false
                            initView(ERROR)
                        }
                    }
                }
            }
        }
    }

    private enum class Status {
        ERROR, LOADING, INIT, SUCCESS
    }

    private fun initView(status: Status) {
        if (context == null) return
        binding.apply {
            val isBt = currentType == ConnectionType.BLUETOOTH
            
            if (status == ERROR) {
                btnTryAgain.makeVisible()
                image.setImageResource(if (isBt) R.drawable.ic_bt_connection_big_failed else R.drawable.ic_wifi_connection_disabled)
                txvSubtitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorAccentSecondary))
            } else {
                btnTryAgain.makeGone()
                image.setImageResource(if (isBt) R.drawable.ic_bt_connection_big else R.drawable.ic_wifi_connection)
                txvSubtitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorAccent))
            }

            when (status) {
                ERROR -> {
                    requireContext().vibrate(CONNECTION_FAILURE)
                    txtvTitle.text = getString(R.string.text_oops)
                    txvSubtitle.text = getString(R.string.failed_to_connect)
                    imgCarAnim.setBackgroundResource(R.drawable.car_error_anim)
                    (imgCarAnim.background as AnimatedVectorDrawable).start()
                }
                LOADING -> {
                    txtvTitle.text = getString(R.string.connecting)
                    txvSubtitle.text = getString(R.string.please_wait_until_the_connection_is_completed)
                    imgCarAnim.setBackgroundResource(R.drawable.car_loading_anim)
                    toggleCarAnim()
                }
                INIT -> {
                    txtvTitle.text = getString(R.string.please_wait)
                    txvSubtitle.text = getString(R.string.subtitle_initializing_ecu_protocols)
                    imgCarAnim.setBackgroundResource(R.drawable.car_loading_anim)
                }
                SUCCESS -> {
                    requireContext().vibrate(CONNECTION_SUCCESS)
                    lifecycleScope.launch {
                        delay(500.milliseconds)
                        getBaseActivity()?.goBack()
                    }
                    txvSubtitle.makeInvisible()
                    txtvTitle.text = getString(R.string.connected)
                    imgCarAnim.setBackgroundResource(R.drawable.car_connect_done)
                }
            }
        }
    }

    private fun showWifiDevices() {
        ChooseWifiDeviceDialog(
            selectListener = { scanResult ->
                isConnectionRequested = true
                initView(LOADING)
                viewModel.connectToWifi()
            },
            onCancelListener = {
                getBaseActivity()?.goBack()
            }).show(childFragmentManager)
    }

    private fun showDevices() {
        ChooseBluetoothDeviceDialog(
            selectListener = { device ->
                isConnectionRequested = true
                initView(LOADING)
                viewModel.connectToDevice(device)
            },
            onCancelListener = {
                getBaseActivity()?.goBack()
            }).show(childFragmentManager)
    }

    val requestConnectPermission: ActivityResultLauncher<Array<String>> =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            Timber.d("Permissions: $permissions")
            if (permissions.values.all { it }) {
                showDevices()
            } else {
                CustomToast.showToast(requireContext(), getString(R.string.permissions_required))
                requireActivity().finish()
            }
        }


    private fun requestEnableBluetooth() {
        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.BLUETOOTH_SCAN)
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            permissions.add(Manifest.permission.BLUETOOTH)
            permissions.add(Manifest.permission.BLUETOOTH_ADMIN)
        }
        permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        permissions.add(Manifest.permission.ACCESS_COARSE_LOCATION)

        requestConnectPermission.launch(permissions.toTypedArray())
    }

    private fun toggleCarAnim() {
        binding.apply {
            val anim = imgCarAnim.background as? AnimatedVectorDrawable ?: return@apply

            if (anim.isRunning) {
                anim.stop()
            } else {
                anim.start()
            }

            anim.registerAnimationCallback(object : Animatable2.AnimationCallback() {
                override fun onAnimationEnd(drawable: Drawable) {
                    if (isVisible && !anim.isRunning) {
                        handler.postDelayed({ if (isVisible) anim.start() }, 500)
                    }
                }
            })
        }
    }
}
