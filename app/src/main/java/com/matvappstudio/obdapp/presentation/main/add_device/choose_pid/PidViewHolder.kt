package com.matvappstudio.obdapp.presentation.main.add_device.choose_pid

import android.view.View
import com.matvappstudio.obdapp.databinding.ItemDeviceTypeBinding
import com.matvappstudio.obdapp.obd.models.PidObj
import com.matvappstudio.obdapp.utils.PidUtility
import com.matvappstudio.obdapp.utils.adapter.SRAdapter

class PidViewHolder(
    val view: View,
    adapter: SRAdapter<PidObj>
) :
    SRAdapter.SRViewHolder<PidObj>(view, adapter) {

    override fun bindHolder(pid: PidObj) {
        ItemDeviceTypeBinding.bind(view).apply {

            val pidDimension = PidUtility.getDeviceDimenBy(root.context, pid.pidCode)
            text.text = String.format("%s (%s)", pid.name, pidDimension)
            image.setImageResource(PidUtility.getDeviceIconIdBy(pid.pidCode))

            root.setOnClickListener {
                adapter.onClick(pid)
            }

        }
    }
}