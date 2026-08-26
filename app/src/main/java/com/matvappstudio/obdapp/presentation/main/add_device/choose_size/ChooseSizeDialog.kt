package com.matvappstudio.obdapp.presentation.main.add_device.choose_size

import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceSize
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType
import com.matvappstudio.obdapp.databinding.DialogChooseSizeBinding
import com.matvappstudio.obdapp.presentation.base.BaseDialog
import com.matvappstudio.obdapp.utils.adapter.RecyclerViewUtils.setUpSimple
import com.matvappstudio.obdapp.utils.adapter.SRAdapter
import com.matvappstudio.obdapp.utils.adapter.SelectionType

class ChooseSizeDialog(
    val deviceType: DeviceType,
    val deviceId: String,
    val onSelect: (DeviceType, String, DeviceSize) -> Unit
) : BaseDialog<DialogChooseSizeBinding>() {
    override fun getViewBinding(view: View) = DialogChooseSizeBinding.bind(view)
    override fun getDialogTag() = ChooseSizeDialog::class.simpleName
    override fun getLayoutResId() = R.layout.dialog_choose_size
    override fun hasBlur() = true

    override fun setUp(view: View) {
        super.setUp(view)

        binding.apply {
            recyclerSize.setUpSimple(
                R.layout.item_device_size,
                DeviceSizeViewHolder::class.java,
                items = deviceType.getDeviceSizes(requireContext()).toMutableList(),
                layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false),
                selectionType = SelectionType.SINGLE,
                onItemSelectListener = { _, _ ->
                    btnSelect.isEnabled = true
                }
            )

            val adapter = recyclerSize.adapter as SRAdapter<DeviceSize>

            btnSelect.setOnClickListener {
                adapter.getSelectedItem()?.let { size ->
                    onSelect(deviceType, deviceId, size)
                }
                dismissDialog()
            }


        }

    }

}