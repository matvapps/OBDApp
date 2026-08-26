package com.matvappstudio.obdapp.presentation.main.settings.pid_sets

import android.view.View
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.databinding.ItemPidSetBinding
import com.matvappstudio.obdapp.obd.models.PidFileInfo
import com.matvappstudio.obdapp.utils.adapter.SRAdapter
import com.matvappstudio.obdapp.utils.makeVisibleOrGone
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PidSetViewHolder(view: View, adapter: SRAdapter<PidFileInfo>) : SRAdapter.SRViewHolder<PidFileInfo>(view, adapter) {
    private val binding = ItemPidSetBinding.bind(view)

    override fun bindHolder(item: PidFileInfo) {
        binding.apply {
            txtvFileName.text = item.fileName
            if (item.isAsset) {
                txtvFileInfo.text = root.context.getString(R.string.built_in_file)
                btnDelete.makeVisibleOrGone(false)
            } else {
                val date = Date(item.lastModified)
                val formattedDate = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(date)
                txtvFileInfo.text = root.context.getString(R.string.pid_set_uploaded_on, formattedDate)
                btnDelete.makeVisibleOrGone(true)
            }

            btnDelete.setOnClickListener {
                (adapter as? PidSetsFragment.PidSetsAdapter)?.onDeleteClick?.invoke(item)
            }
        }
    }
}
