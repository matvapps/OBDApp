package com.matvappstudio.obdapp.presentation.connect.choose_device

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import androidx.core.content.ContextCompat
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.databinding.DialogBluetoothDevicesBinding
import com.matvappstudio.obdapp.presentation.base.BaseBottomSheetDialog
import com.matvappstudio.obdapp.utils.adapter.RecyclerViewUtils.setUpSimple
import com.matvappstudio.obdapp.utils.adapter.SRAdapter

class ChooseBluetoothDeviceDialog(
    val selectListener: (BluetoothDevice) -> Unit,
    var onCancelListener: () -> Unit = {}
) : BaseBottomSheetDialog<DialogBluetoothDevicesBinding>() {
    override fun getViewBinding() = DialogBluetoothDevicesBinding.inflate(layoutInflater)
    override fun getDialogTag() = ChooseBluetoothDeviceDialog::class.simpleName

    private lateinit var btAdapter: BluetoothAdapter
    private lateinit var usedDeviceAdapter: SRAdapter<Pair<Boolean, BluetoothDevice>>
    private lateinit var newDeviceAdapter: SRAdapter<Pair<Boolean, BluetoothDevice>>
    private var pairingPin: String? = null

    override fun setUp() {
        binding.apply {
            usedDeviceAdapter = recyclerUsedDevices.setUpSimple(
                R.layout.item_bt_device,
                BtDeviceViewHolder::class.java,
                onClickListener = { onSelect(it.second) }
            )

            newDeviceAdapter = recyclerFoundDevices.setUpSimple(
                R.layout.item_bt_device,
                BtDeviceViewHolder::class.java,
                onClickListener = { onSelect(it.second) }
            )

            initBluetoothAdapter()
            doDiscovery()
        }
    }

    @SuppressLint("MissingPermission")
    private fun onSelect(device: BluetoothDevice) {
        if (device.bondState == BluetoothDevice.BOND_BONDED) {
            selectListener(device)
            onCancelListener = {}
            dismissDialog()
        } else {
            BluetoothPairingDialog(device) { dev, pin ->
                pairingPin = pin
                dev.createBond()
            }.show(childFragmentManager)
        }
    }

    @SuppressLint("MissingPermission")
    private fun initBluetoothAdapter() {
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
            addAction(BluetoothDevice.ACTION_PAIRING_REQUEST)
            addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
        }
        ContextCompat.registerReceiver(
            requireActivity(),
            btReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        val bluetoothManager = requireActivity().getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        btAdapter = bluetoothManager.adapter

        val pairedDevices: Set<BluetoothDevice> = btAdapter.bondedDevices
        usedDeviceAdapter.setItems(pairedDevices.map { Pair(false, it) }.toMutableList())
    }

    @SuppressLint("MissingPermission")
    private fun doDiscovery() {
        if (btAdapter.isDiscovering) {
            btAdapter.cancelDiscovery()
        }
        btAdapter.startDiscovery()
    }

    @SuppressLint("MissingPermission")
    override fun onDestroy() {
        super.onDestroy()
        if (::btAdapter.isInitialized) btAdapter.cancelDiscovery()
        try {
            requireActivity().unregisterReceiver(btReceiver)
        } catch (e: Exception) {}
    }

    override fun onCancel(dialog: android.content.DialogInterface) {
        super.onCancel(dialog)
        onCancelListener()
    }

    private val btReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                BluetoothDevice.ACTION_FOUND -> {
                    val device: BluetoothDevice? = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    device?.let {
                        if (it.bondState != BluetoothDevice.BOND_BONDED) {
                            newDeviceAdapter.addObject(0, Pair(true, it))
                            usedDeviceAdapter.getItems()?.indexOfFirst { p -> 
                                p.second.address == it.address 
                            }?.let { i ->
                                usedDeviceAdapter.updateObject(i, Pair(true, it))
                            }
                        }
                    }
                }
                BluetoothDevice.ACTION_PAIRING_REQUEST -> {
                    val device: BluetoothDevice? = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    pairingPin?.let { pin ->
                        device?.setPin(pin.toByteArray())
                        abortBroadcast()
                    }
                }
                BluetoothDevice.ACTION_BOND_STATE_CHANGED -> {
                    val device: BluetoothDevice? = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    val state = intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, BluetoothDevice.ERROR)
                    if (state == BluetoothDevice.BOND_BONDED && device != null) {
                        selectListener(device)
                        onCancelListener = {}
                        dismissDialog()
                    }
                }
            }
        }
    }
}