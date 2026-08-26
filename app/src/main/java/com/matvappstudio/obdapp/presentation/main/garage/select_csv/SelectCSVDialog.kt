package com.matvappstudio.obdapp.presentation.main.garage.select_csv

import android.content.Context
import android.util.Pair
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.databinding.DialogSelectCsvBinding
import com.matvappstudio.obdapp.databinding.ItemSelectCsvBinding
import com.matvappstudio.obdapp.obd.models.PidFileInfo
import com.matvappstudio.obdapp.presentation.base.BaseDialog
import com.matvappstudio.obdapp.utils.adapter.SRAdapter
import com.matvappstudio.obdapp.utils.adapter.SelectionType
import java.io.File

class SelectCSVDialog(
    private val initiallySelected: List<String>,
    private val onSelected: (List<String>) -> Unit
) : BaseDialog<DialogSelectCsvBinding>() {

    override fun getDialogTag() = "SelectCSVDialog"
    override fun getLayoutResId() = R.layout.dialog_select_csv
    override fun hasBlur() = true
    override fun getViewBinding(view: View) = DialogSelectCsvBinding.bind(view)

    private lateinit var adapter: SelectCSVAdapter

    override fun setUp(view: View) {
        super.setUp(view)
        val allPidFiles = mutableListOf<PidFileInfo>()

        // 1. Load from assets
        try {
            requireContext().assets.list("")?.filter { it.endsWith(".csv") && it != "obd2_std_PIDs.csv" }?.forEach { name ->
                allPidFiles.add(PidFileInfo(name, true))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 2. Load from internal storage
        val files = requireContext().filesDir.listFiles()?.filter { it.extension == "csv" } ?: emptyList()
        files.forEach { file ->
            allPidFiles.add(PidFileInfo(file.name, false, file.lastModified(), file))
        }

        adapter = SelectCSVAdapter(requireContext(), allPidFiles.toMutableList())
        adapter.selection = SelectionType.MULTISELECT

        allPidFiles.forEach { fileInfo ->
            if (initiallySelected.contains(fileInfo.fileName)) {
                adapter.selectItem(fileInfo, true)
            }
        }

        binding.rvCsvFiles.adapter = adapter
        binding.rvCsvFiles.layoutManager = LinearLayoutManager(requireContext())

        binding.btnDone.setOnClickListener {
            onSelected(adapter.getSelectedItems().map { it.fileName })
            dismissDialog()
        }
    }

    class SelectCSVAdapter(
        context: Context,
        items: MutableList<PidFileInfo>
    ) : SRAdapter<PidFileInfo>(context, items) {
        override fun getHolderType(obj: PidFileInfo): Pair<Class<out SRViewHolder<PidFileInfo>>, Int> {
            return Pair(SelectCSVViewHolder::class.java, R.layout.item_select_csv)
        }
    }

    class SelectCSVViewHolder(view: View, adapter: SRAdapter<PidFileInfo>) : SRAdapter.SRViewHolder<PidFileInfo>(view, adapter) {
        private val itemBinding = ItemSelectCsvBinding.bind(view)

        override fun bindHolder(item: PidFileInfo) {
            itemBinding.tvFileName.text = item.fileName
            val isSelected = adapter.isSelected(item)
            itemBinding.cbSelected.isChecked = isSelected

            itemView.setOnClickListener {
                adapter.toggleSelection(item)
            }
        }
    }
}
