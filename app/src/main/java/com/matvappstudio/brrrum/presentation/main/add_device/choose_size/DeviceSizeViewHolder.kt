package com.matvappstudio.brrrum.presentation.main.add_device.choose_size

import android.view.View
import android.widget.LinearLayout
import com.matvappstudio.brrrum.dashboarddevices.base.DeviceSize
import com.matvappstudio.brrrum.databinding.ItemDeviceSizeBinding
import com.matvappstudio.brrrum.utils.adapter.SRAdapter
import com.matvappstudio.brrrum.utils.dpToPx

class DeviceSizeViewHolder(
    val view: View,
    adapter: SRAdapter<DeviceSize>
) :
    SRAdapter.SRViewHolder<DeviceSize>(view, adapter) {

    override fun bindHolder(deviceSize: DeviceSize) {
        ItemDeviceSizeBinding.bind(view).apply {
            val isSelected = adapter.isSelected(deviceSize)
            item.isSelected = isSelected
            item.setOnClickListener {
                adapter.selectItem(deviceSize)
                adapter.onClick(deviceSize)
            }

            txtvTitle.text = deviceSize.title

            val biggestItem =
                (adapter.getItems() as List<DeviceSize>).maxBy { it.height + it.width }
            val heightMini = 110.dpToPx / biggestItem.height


            item.layoutParams = LinearLayout.LayoutParams(
                deviceSize.width * heightMini,
                deviceSize.height * heightMini,
//                Gravity.CENTER_HORIZONTAL or Gravity.BOTTOM
            )
        }
    }
}