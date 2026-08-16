package com.matvappstudio.obdapp.presentation.diagnostic.fault_list

import android.view.View
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.databinding.ItemFaultBinding
import com.matvappstudio.obdapp.obd.models.Fault
import com.matvappstudio.obdapp.utils.adapter.SRAdapter

class FaultViewHolder(
    val view: View,
    adapter: SRAdapter<Fault>
) :
    SRAdapter.SRViewHolder<Fault>(view, adapter) {

    override fun bindHolder(fault: Fault) {
        ItemFaultBinding.bind(view).apply {

            txtvFaultCode.text = fault.code
            txtvFaultTitle.text = fault.title
            txtvFaultDescription.text = fault.description ?: fault.descriptionRu

            imgFaultType.setImageResource(
                when(fault.code.substring(0, 1)) {
                    "P" -> R.drawable.ic_dvig
                    "B" -> R.drawable.ic_kuzov
                    "C" -> R.drawable.ic_shasi
                    "U" -> R.drawable.ic_electro
                    else -> R.drawable.ic_zaglush
                }
            )

            root.setOnClickListener {
                adapter.onClick(fault)
            }

        }
    }
}