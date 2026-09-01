package com.matvappstudio.brrrum.presentation.main.add_device.choose_pid

import android.graphics.Color
import android.view.View
import androidx.core.content.ContextCompat
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.databinding.ItemDeviceTypeBinding
import com.matvappstudio.brrrum.obd.models.PidObj
import com.matvappstudio.brrrum.utils.PidUtility
import com.matvappstudio.brrrum.utils.adapter.SRAdapter
import com.matvappstudio.brrrum.utils.adapter.SelectionType
import com.matvappstudio.brrrum.utils.makeGone
import com.matvappstudio.brrrum.utils.makeVisible

class PidViewHolder(
    val view: View,
    adapter: SRAdapter<PidObj>
) :
    SRAdapter.SRViewHolder<PidObj>(view, adapter) {

    override fun bindHolder(pid: PidObj) {
        ItemDeviceTypeBinding.bind(view).apply {
            val context = root.context
            val pidDimension = PidUtility.getDeviceDimenBy(context, pid.pidCode)
            val pidText = StringBuilder()
            val pidName = if (pid.name.isNullOrBlank()) pid.shortName else pid.name
            pidText.append(pidName)
            if (pidDimension.isNotBlank())
                pidText.append(" ($pidDimension)")
            text.text = pidText.toString()
            image.setImageResource(PidUtility.getDeviceIconIdBy(pid.pidCode))

            // Highlight supported/unsupported PIDs
            val isSupported = (adapter as? ChoosePidAdapter)?.isPidSupported(pid.pidCode)
            if (isSupported != null) {
                if (isSupported)
                    text.setTextColor(
                         ContextCompat.getColor(context, R.color.colorAccent)
                    )
            }

            // Visual feedback for selection
            val isSelected = adapter.isSelected(pid)
            if (adapter.selection == SelectionType.MULTISELECT) {
                imgCheckbox.makeVisible()
                imgCheckbox.setImageResource(if (isSelected) R.drawable.chbx_on else R.drawable.chbx_off)
                root.setBackgroundColor(Color.TRANSPARENT)
            } else {
                imgCheckbox.makeGone()
                if (isSelected) {
                    root.setBackgroundColor(ContextCompat.getColor(context, R.color.colorAccent))
                    text.setTextColor(Color.BLACK)
                } else {
                    root.setBackgroundColor(Color.TRANSPARENT)
                }
            }

            root.setOnClickListener {
                if (adapter.selection != SelectionType.NONE) {
                    adapter.toggleSelection(pid)
                }
                adapter.onClick(pid)
            }
        }
    }
}
