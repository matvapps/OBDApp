package com.matvappstudio.obdapp.presentation.main.add_device.choose_type

import android.view.View
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType
import com.matvappstudio.obdapp.databinding.ItemDeviceTypeBinding
import com.matvappstudio.obdapp.utils.adapter.SRAdapter

class DeviceTypeViewHolder(
    val view: View,
    adapter: SRAdapter<DeviceType>
//    listener: (DeviceType) -> Unit
) :
    SRAdapter.SRViewHolder<DeviceType>(view, adapter) {

    override fun bindHolder(deviceType: DeviceType) {
        ItemDeviceTypeBinding.bind(view).apply {
            text.text = view.context.getText(deviceType.getTextRes())
            image.setImageResource(deviceType.getImageResource())

            root.setOnClickListener { adapter.onClick(deviceType) }

        }
    }
}