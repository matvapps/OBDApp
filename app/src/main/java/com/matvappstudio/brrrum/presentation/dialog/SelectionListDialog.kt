package com.matvappstudio.brrrum.presentation.dialog

import android.content.Context
import android.util.Pair
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.databinding.DialogSelectionListBinding
import com.matvappstudio.brrrum.databinding.ItemSelectionBinding
import com.matvappstudio.brrrum.presentation.base.BaseBottomSheetDialog
import com.matvappstudio.brrrum.utils.adapter.SRAdapter
import com.matvappstudio.brrrum.utils.adapter.SelectionType
import com.matvappstudio.brrrum.utils.makeGone
import com.matvappstudio.brrrum.utils.makeVisible
import com.matvappstudio.brrrum.utils.makeVisibleOrGone

class SelectionListDialog(
    private val title: String,
    private val items: List<SelectionItem>,
    private val selectionType: SelectionType = SelectionType.SINGLE,
    private val initialSelectedIds: List<String> = emptyList(),
    private val onSelected: (List<SelectionItem>) -> Unit
) : BaseBottomSheetDialog<DialogSelectionListBinding>() {

    override fun getViewBinding() = DialogSelectionListBinding.inflate(layoutInflater)
    override fun getDialogTag() = "SelectionListDialog"

    override fun setUp() {
        binding.txtvDialogTitle.text = title
        binding.recyclerSelection.layoutManager = LinearLayoutManager(context)
        
        val adapter = SelectionAdapter(requireContext(), items.toMutableList())
        adapter.selection = selectionType
        
        val initialSelected = items.filter { initialSelectedIds.contains(it.id) }
        adapter.setSelectedItems(initialSelected)

        binding.recyclerSelection.adapter = adapter

        if (selectionType == SelectionType.MULTISELECT) {
            binding.btnDone.makeVisible()
            binding.btnDone.setOnClickListener {
                onSelected(adapter.getSelectedItems())
                dismiss()
            }
        } else {
            binding.btnDone.makeGone()
            adapter.onClick = {
                onSelected(listOf(it))
                if (selectionType == SelectionType.SINGLE) dismiss()
            }
        }
    }

    class SelectionAdapter(
        context: Context,
        items: MutableList<SelectionItem>
    ) : SRAdapter<SelectionItem>(context, items) {
        override fun getHolderType(obj: SelectionItem): Pair<Class<out SRViewHolder<SelectionItem>>, Int> {
            return Pair(SelectionViewHolder::class.java, R.layout.item_selection)
        }
    }


    open class SelectionViewHolder(view: View, adapter: SRAdapter<SelectionItem>) : SRAdapter.SRViewHolder<SelectionItem>(view, adapter) {
        override fun bindHolder(obj: SelectionItem) {
            ItemSelectionBinding.bind(itemView).apply {
                obj.subtitle?.let {
                    subtitle.makeVisible()
                    subtitle.text = it
                }
                text.text = obj.title
                image.makeGone()
                val isSelected = adapter.isSelected(obj)
                
                val shouldShowCheckbox = if (adapter.selection == SelectionType.SINGLE) {
                    isSelected
                } else {
                    adapter.selection != SelectionType.NONE
                }
                
                imgCheckbox.makeVisibleOrGone(shouldShowCheckbox)
                imgCheckbox.setImageResource(if (isSelected) R.drawable.chbx_on else R.drawable.chbx_off)
                
                root.setOnClickListener { 
                    adapter.toggleSelection(obj)
                    adapter.onClick(obj)
                }
            }
        }
    }

    open class SelectionItem(val id: String, val title: String, val subtitle: String? = null)
}
