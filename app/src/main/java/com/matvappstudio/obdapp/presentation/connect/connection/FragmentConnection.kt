package com.matvappstudio.obdapp.presentation.connect.connection

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Animatable2
import android.graphics.drawable.AnimatedVectorDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.databinding.FragmentConnectionBinding
import com.matvappstudio.obdapp.obd.OnReceiveDataListener
import com.matvappstudio.obdapp.presentation.base.BaseActivity
import com.matvappstudio.obdapp.presentation.base.BaseFragment
import com.matvappstudio.obdapp.presentation.connect.choose_device.ChooseBluetoothDeviceDialog
import com.matvappstudio.obdapp.presentation.connect.connection.FragmentConnection.Status.ERROR
import com.matvappstudio.obdapp.presentation.connect.connection.FragmentConnection.Status.LOADING
import com.matvappstudio.obdapp.presentation.connect.connection.FragmentConnection.Status.SUCCESS
import com.matvappstudio.obdapp.utils.makeGone
import com.matvappstudio.obdapp.utils.makeVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.matvappstudio.obdapp.presentation.connect.connection.ConnectionViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber
import java.util.ArrayList

class FragmentConnection : BaseFragment<FragmentConnectionBinding>() {

    private val viewModel: ConnectionViewModel by viewModel()
    override fun getViewBinding() = FragmentConnectionBinding.inflate(layoutInflater)
    private var isConnectionRequested = false

    override fun setUp() {
        binding.apply {
            observe()
            requestEnableBluetooth()
            handler.postDelayed({ isConnectionRequested = true }, 1500)
            initView(LOADING)

            btnTryAgain.setOnClickListener {
                initView(LOADING)
                requestEnableBluetooth()
            }
        }
    }

    private fun observe() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.connectionState.collect { deviceName ->
                    if (deviceName != null) {
                        isConnectionRequested = false
                        toggleCarAnim()
                        initView(SUCCESS)
                        binding.txtvTitle.text = getString(R.string.connected_to, deviceName)
                    } else {
                        if (isConnectionRequested) {
                            initView(LOADING)
                        } else {
                            initView(ERROR)
                        }
                    }
                }
            }
        }
    }


    private enum class Status {
        ERROR, LOADING, SUCCESS
    }

    private fun initView(status: Status) {
        if (context == null) return
        binding.apply {

            if (status == ERROR) {
                btnTryAgain.makeVisible()
                image.setImageResource(R.drawable.ic_bt_connection_big_failed)
                txvSubtitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorAccentSecondary))
            } else {
                btnTryAgain.makeGone()
                image.setImageResource(R.drawable.ic_bt_connection_big)
                txvSubtitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorAccent))
            }
            when (status) {
                ERROR -> {
                    txtvTitle.text = getString(R.string.text_oops)
                    txvSubtitle.text = getString(R.string.failed_to_connect)
                    imgCarAnim.setBackgroundResource(R.drawable.car_error_anim)
                    (imgCarAnim.background as AnimatedVectorDrawable).start()
                }
                LOADING -> {
                    txtvTitle.text = getString(R.string.connecting)
                    txvSubtitle.text =
                        getString(R.string.please_wait_until_the_connection_is_completed)
                    imgCarAnim.setBackgroundResource(R.drawable.car_loading_anim)
                    toggleCarAnim()
                }
                SUCCESS -> {
                    txtvTitle.text = getString(R.string.connected)
                    imgCarAnim.setBackgroundResource(R.drawable.car_connect_done)
                }
            }
        }
    }

    private fun showDevices() {
        ChooseBluetoothDeviceDialog(
            selectListener = { device ->
                viewModel.connectToDevice(device)
            },
            onCancelListener = {
                (requireActivity() as BaseActivity<*>).goBack()
            }).show(childFragmentManager)
    }

    val requestConnectPermission: ActivityResultLauncher<Array<String>> =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            Timber.d("" + permissions.map { "${it.key}, granted = ${it.value}" })
            if (permissions.values.all { it }) {
                showDevices()
            }
        }


    private fun requestEnableBluetooth() {

        val permissions = mutableSetOf(
            Manifest.permission.BLUETOOTH,
            Manifest.permission.BLUETOOTH_ADMIN,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ).toTypedArray()

        requestConnectPermission.launch(permissions)
    }


//    private var resultLauncher =
//        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
//            if (result.resultCode == Activity.RESULT_OK) {
//                val data: Intent? = result.data
//                showDevices()
//            }
//        }

    private fun toggleCarAnim() {
        binding.apply {
            val anim = imgCarAnim.background as AnimatedVectorDrawable

            val stoppedProgrammatically = if (anim.isRunning) {
                anim.stop()
                true
            } else {
                anim.start()
                false
            }


            anim.registerAnimationCallback(object : Animatable2.AnimationCallback() {
                override fun onAnimationEnd(drawable: Drawable) {
                    if (!stoppedProgrammatically)
                        handler.postDelayed({ anim.start() }, 500)
                }
            })


        }
    }


}