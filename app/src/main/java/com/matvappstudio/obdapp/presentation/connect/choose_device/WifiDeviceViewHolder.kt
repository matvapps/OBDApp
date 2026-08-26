package com.matvappstudio.obdapp.presentation.connect.choose_device

import android.net.wifi.ScanResult
import android.view.View
import com.matvappstudio.obdapp.databinding.ItemWifiDeviceBinding
import com.matvappstudio.obdapp.utils.adapter.SRAdapter

class WifiDeviceViewHolder(
    val view: View,
    adapter: SRAdapter<ScanResult>
) : SRAdapter.SRViewHolder<ScanResult>(view, adapter) {

    override fun bindHolder(item: ScanResult) {
        ItemWifiDeviceBinding.bind(view).apply {
            text.text = item.SSID
            root.setOnClickListener {
                adapter.onClick(item)
            }
        }
    }
}