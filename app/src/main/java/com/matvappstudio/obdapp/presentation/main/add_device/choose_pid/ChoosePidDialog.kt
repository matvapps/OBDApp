package com.matvappstudio.obdapp.presentation.main.add_device.choose_pid

import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType
import com.matvappstudio.obdapp.databinding.DialogChoosePidBinding
import com.matvappstudio.obdapp.obd.models.PidObj
import com.matvappstudio.obdapp.presentation.base.BaseBottomSheetDialog
import com.matvappstudio.obdapp.utils.adapter.RecyclerViewUtils.setUpSimple

class ChoosePidDialog(val pids: List<PidObj>, deviceType: DeviceType, val onSelect: (PidObj) -> Unit = {}) :
    BaseBottomSheetDialog<DialogChoosePidBinding>() {
    override fun getViewBinding() = DialogChoosePidBinding.inflate(layoutInflater)
    override fun getDialogTag(): String? = ChoosePidDialog::class.simpleName

    override fun setUp() {
        binding.apply {
            recycler.setUpSimple(
                R.layout.item_device_type,
                PidViewHolder::class.java,
                items = pids.toMutableList(),
                onClickListener = {
                    onSelect(it)
                    dismissAllowingStateLoss()
                }
            )
        }

    }
}