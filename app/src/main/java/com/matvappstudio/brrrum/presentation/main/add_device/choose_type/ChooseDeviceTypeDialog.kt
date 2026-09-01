package com.matvappstudio.brrrum.presentation.main.add_device.choose_type


import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.dashboarddevices.base.DeviceType
import com.matvappstudio.brrrum.databinding.DialogChooseDeviceTypeBinding
import com.matvappstudio.brrrum.presentation.base.BaseBottomSheetDialog
import com.matvappstudio.brrrum.utils.adapter.RecyclerViewUtils.setUpSimple
import com.matvappstudio.brrrum.utils.dpToPx

class ChooseDeviceTypeDialog(val onSelect: (DeviceType) -> Unit = {}) :
    BaseBottomSheetDialog<DialogChooseDeviceTypeBinding>() {
    override fun getViewBinding() = DialogChooseDeviceTypeBinding.inflate(layoutInflater)
    override fun getDialogTag(): String? = ChooseDeviceTypeDialog::class.simpleName
    override fun getStandardHeight() = 500.dpToPx

    override fun setUp() {
        binding.apply {
            recycler.setUpSimple(
                R.layout.item_device_type,
                DeviceTypeViewHolder::class.java,
                items = DeviceType.values()
                    .filter { it != DeviceType.DIGITAL_CLOCK }
                    .toMutableList(),
                onClickListener = {
                    onSelect(it)
                    dismissAllowingStateLoss()
                }
            )
        }

    }
}