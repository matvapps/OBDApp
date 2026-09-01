package com.matvappstudio.brrrum.presentation.diagnostic.fault_list

import android.view.View
import androidx.core.content.ContextCompat
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.databinding.ItemFaultBinding
import com.matvappstudio.brrrum.obd.models.Fault
import com.matvappstudio.brrrum.utils.adapter.SRAdapter
import com.matvappstudio.brrrum.utils.adapter.SelectionType
import com.matvappstudio.brrrum.utils.makeVisibleOrGone

class FaultViewHolder(
    val view: View,
    adapter: SRAdapter<Fault>
) :
    SRAdapter.SRViewHolder<Fault>(view, adapter) {

    override fun bindHolder(fault: Fault) {
        ItemFaultBinding.bind(view).apply {
            val context = view.context
            val statusColor = ContextCompat.getColor(context, fault.status.colorRes)

            txtvFaultCode.text = fault.code
            txtvFaultCode.setTextColor(statusColor)
            
            txtvFaultTitle.text = fault.title
            txtvFaultTitle.setTextColor(statusColor)
            
            txtvFaultDescription.text = fault.description ?: fault.descriptionRu

            imgFaultType.setImageResource(
                when(fault.code.getOrNull(0)?.toString()) {
                    "P" -> R.drawable.ic_dvig
                    "B" -> R.drawable.ic_kuzov
                    "C" -> R.drawable.ic_shasi
                    "U" -> R.drawable.ic_electro
                    else -> R.drawable.ic_zaglush
                }
            )
            imgFaultType.setColorFilter(statusColor)

            cbSelected.makeVisibleOrGone(adapter.selection == SelectionType.MULTISELECT)
            cbSelected.isChecked = adapter.isSelected(fault)

//            root.isSelected = adapter.isSelected(fault)
            root.setOnClickListener {
                adapter.onClick(fault)
            }

        }
    }
}