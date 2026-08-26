package com.matvappstudio.obdapp.presentation.main.add_device.choose_pid

import android.content.Context
import android.util.Pair
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.obd.models.PidObj
import com.matvappstudio.obdapp.utils.adapter.SRAdapter

class ChoosePidAdapter(
    context: Context,
    items: MutableList<PidObj>,
    private val supportedPids: List<String>,
    private val isConnected: Boolean,
) : SRAdapter<PidObj>(context, items) {

    override fun getHolderType(obj: PidObj): Pair<Class<out SRViewHolder<PidObj>>, Int> {
        return Pair(PidViewHolder::class.java, R.layout.item_device_type)
    }

    fun isPidSupported(pidCode: String): Boolean? {
        if (!isConnected) return null
        return supportedPids.contains(pidCode)
    }
}