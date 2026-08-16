package com.matvappstudio.obdapp.presentation.connect.choose_device

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.databinding.DialogBluetoothDevicesBinding
import com.matvappstudio.obdapp.presentation.base.BaseBottomSheetDialog
import com.matvappstudio.obdapp.utils.adapter.RecyclerViewUtils.setUpSimple
import com.matvappstudio.obdapp.utils.adapter.SRAdapter
import timber.log.Timber

class ChooseBluetoothDeviceDialog(
    val selectListener: (BluetoothDevice) -> Unit,
    var onCancelListener: () -> Unit = {}
) :
    BaseBottomSheetDialog<DialogBluetoothDevicesBinding>() {
    override fun getViewBinding() = DialogBluetoothDevicesBinding.inflate(layoutInflater)
    override fun getDialogTag() = ChooseBluetoothDeviceDialog::class.simpleName

    private lateinit var btAdapter: BluetoothAdapter
    private lateinit var usedDeviceAdapter: SRAdapter<Pair<Boolean, BluetoothDevice>>
    private lateinit var newDeviceAdapter: SRAdapter<Pair<Boolean, BluetoothDevice>>

    override fun setUp() {
        binding.apply {



            usedDeviceAdapter = recyclerUsedDevices.setUpSimple(
                R.layout.item_bt_device,
                BtDeviceViewHolder::class.java,
                onClickListener = {
                    onSelect(it.second)
                    onCancelListener = {}
                    dismissAllowingStateLoss()
                }
            )

            newDeviceAdapter = recyclerFoundDevices.setUpSimple(
                R.layout.item_bt_device,
                BtDeviceViewHolder::class.java,
                onClickListener = {
                    onSelect(it.second)
                    onCancelListener = {}
                    dismissAllowingStateLoss()
                }
            )

            initBluetoothAdapter()
            doDiscovery()
        }


    }


    private fun onSelect(device: BluetoothDevice) {
        selectListener(device)
    }


    @SuppressLint("MissingPermission")
    private fun initBluetoothAdapter() {

        // Register for broadcasts when a device is discovered
        var filter = IntentFilter(BluetoothDevice.ACTION_FOUND)
        requireActivity().registerReceiver(btReceiver, filter)

        // Register for broadcasts when discovery has finished
        filter = IntentFilter(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        requireActivity().registerReceiver(btReceiver, filter)

        val bluetoothManager =
            requireActivity().getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        btAdapter = BluetoothAdapter.getDefaultAdapter()


        // Get a set of currently paired devices
        val pairedDevices: Set<BluetoothDevice> = btAdapter.bondedDevices
        usedDeviceAdapter.setItems(pairedDevices.map { Pair(false, it) }.toMutableList())
    }


    @SuppressLint("MissingPermission")
    private fun doDiscovery() {
        if (btAdapter.isDiscovering) {
            btAdapter.cancelDiscovery()
        }

        Timber.d("doDiscovery() -> ")
        btAdapter.startDiscovery()
    }


    @SuppressLint("MissingPermission")
    override fun onDestroy() {
        super.onDestroy()
        btAdapter.cancelDiscovery()
        requireActivity().unregisterReceiver(btReceiver)
        onCancelListener()
    }


    private val btReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(context: Context, intent: Intent) {
            val action = intent.action
            Timber.d("onReceive() -> $action")

            if (BluetoothDevice.ACTION_FOUND == action) {
                val device: BluetoothDevice? =
                    intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                if (device!!.bondState != BluetoothDevice.BOND_BONDED) {
                    newDeviceAdapter.addObject(0, Pair(true, device))
                    val index = usedDeviceAdapter.getItems()
                        ?.indexOfFirst { it.second.name == device.name && it.second.address == device.address }
                    index?.let { i ->
                        usedDeviceAdapter.updateObject(i, Pair(true, device))
                    }
                }
            } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED == action) {

            }
        }
    }

}