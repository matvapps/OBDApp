package com.matvappstudio.brrrum.presentation.connect.choose_device

import android.net.wifi.ScanResult
import android.view.View
import com.matvappstudio.brrrum.databinding.ItemWifiDeviceBinding
import com.matvappstudio.brrrum.utils.adapter.SRAdapter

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