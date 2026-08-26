package com.matvappstudio.obdapp.presentation.main.charts.adapter

import android.content.Context
import android.util.Pair
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.data.db.app.entities.ObdChartEntity
import com.matvappstudio.obdapp.presentation.main.charts.ChartsViewModel
import com.matvappstudio.obdapp.utils.adapter.SRAdapter
import com.matvappstudio.obdapp.utils.adapter.SelectionType

class ObdChartsAdapter(
    context: Context,
    items: MutableList<ObdChartEntity>,
    val viewModel: ChartsViewModel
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
