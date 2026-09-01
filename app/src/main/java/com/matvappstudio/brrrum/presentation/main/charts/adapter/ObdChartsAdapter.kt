package com.matvappstudio.brrrum.presentation.main.charts.adapter

import android.content.Context
import android.util.Pair
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.entities.ObdChartEntity
import com.matvappstudio.brrrum.presentation.main.charts.ChartLiveViewModel
import com.matvappstudio.brrrum.utils.adapter.SRAdapter
import com.matvappstudio.brrrum.utils.adapter.SelectionType

class ObdChartsAdapter(
    context: Context,
    items: MutableList<ObdChartEntity>,
    val viewModel: ChartLiveViewModel
) : SRAdapter<ObdChartEntity>(context, items) {

    private var isEditMode = false

    fun setEditMode(edit: Boolean) {
        isEditMode = edit
        selection = if (edit) SelectionType.MULTISELECT else SelectionType.NONE
        if (!edit) getSelectedItems().clear()
        notifyDataSetChanged()
    }

    fun getEditMode() = isEditMode

    override fun getHolderType(obj: ObdChartEntity): Pair<Class<out SRViewHolder<ObdChartEntity>>, Int> {
        return Pair(ObdChartViewHolder::class.java, R.layout.item_obd_chart)
    }
}
