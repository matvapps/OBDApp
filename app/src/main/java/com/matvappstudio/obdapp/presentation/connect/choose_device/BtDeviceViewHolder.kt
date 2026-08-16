package com.matvappstudio.obdapp.presentation.connect.choose_device

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.view.View
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.databinding.ItemDeviceTypeBinding
import com.matvappstudio.obdapp.utils.adapter.SRAdapter

class BtDeviceViewHolder(
    val view: View,
    adapter: SRAdapter<Pair<Boolean, BluetoothDevice>>
) :
    SRAdapter.SRViewHolder<Pair<Boolean, BluetoothDevice>>(view, adapter) {

    @SuppressLint("MissingPermission")
    override fun bindHolder(item: Pair<Boolean, BluetoothDevice>) {
        ItemDeviceTypeBinding.bind(view).apply {
            val bluetoothDevice = item.second
            val online = item.first

            val name =
                if (bluetoothDevice.name.isNullOrEmpty() || bluetoothDevice.name == "null") ""
                else bluetoothDevice.name

            text.text = String.format("%s (%s)", name, bluetoothDevice.address)
            image.setImageResource(if (online) R.drawable.ic_bluetooth_enabled else R.drawable.ic_bt_device)

            root.setOnClickListener {
                adapter.onClick(item)
            }

        }
    }
}