package com.matvappstudio.obdapp.presentation.main.add_device.choose_pid

import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType
import com.matvappstudio.obdapp.databinding.DialogChoosePidBinding
import com.matvappstudio.obdapp.obd.models.PidObj
import com.matvappstudio.obdapp.presentation.base.BaseBottomSheetDialog
import com.matvappstudio.obdapp.utils.adapter.SelectionType
import com.matvappstudio.obdapp.utils.dpToPx
import com.matvappstudio.obdapp.utils.makeVisible
import timber.log.Timber

class ChoosePidDialog(
    val pids: List<PidObj>,
    val deviceType: DeviceType,
    val isMultiSelect: Boolean = false,
    val onSelect: (List<PidObj>) -> Unit
) : BaseBottomSheetDialog<DialogChoosePidBinding>() {

    override fun getViewBinding() = DialogChoosePidBinding.inflate(layoutInflater)
    override fun getDialogTag(): String? = ChoosePidDialog::class.simpleName
    override fun getStandardHeight() = 500.dpToPx

    override fun setUp() {
        binding.apply {
            val callback = (parentFragment as? ChoosePidDialogCallback)
                ?: (activity as? ChoosePidDialogCallback)

            Timber.d("ChoosePidDialog() -> pids=${pids.map { it.pidCode }}")

            val filteredPids = if (deviceType == DeviceType.LAMP_DEVICE) {
                pids.filter { it.units.isNullOrEmpty() }
            } else {
                pids.filter { !it.units.isNullOrEmpty() }
            }


            val adapter = ChoosePidAdapter(
                requireContext(),
                filteredPids.toMutableList(),
                callback?.getSupportedPids() ?: emptyList(),
                callback?.isObdConnected() ?: false
            )

            edtSearch.doAfterTextChanged { text ->
                val query = text?.toString() ?: ""
                val searchResult = filteredPids.filter {
                    it.name?.contains(query, ignoreCase = true) == true ||
                            it.shortName?.contains(query, ignoreCase = true) == true ||
                            it.pidCode.contains(query, ignoreCase = true)
                }
                adapter.setItems(searchResult)
            }
            
            if (isMultiSelect) {
                adapter.selection = SelectionType.MULTISELECT
                adapter.setMaxSelectedItems(3)

                imgDone.makeVisible()
                imgDone.setOnClickListener {
                    val selected = adapter.getSelectedItems()
                    if (selected.isNotEmpty()) {
                        onSelect(selected)
                        dismissAllowingStateLoss()
                    }
                }
            } else {
                adapter.selection = SelectionType.SINGLE
                adapter.onClick = {
                    onSelect(listOf(it))
                    dismissAllowingStateLoss()
                }
            }

            recycler.adapter = adapter
            recycler.layoutManager = LinearLayoutManager(requireContext())
        }
    }

    interface ChoosePidDialogCallback {
        fun getSupportedPids(): List<String>
        fun isObdConnected(): Boolean
    }
}
