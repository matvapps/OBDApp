package com.matvappstudio.obdapp.utils.adapter

import android.util.Pair
import androidx.annotation.LayoutRes
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

object RecyclerViewUtils {

    fun <T> RecyclerView.setUpSimple(
        @LayoutRes layoutResId: Int,
        holderClass: Class<out SRAdapter.SRViewHolder<T>>,
        layoutManager: RecyclerView.LayoutManager = LinearLayoutManager(
            context
        ),
        items: MutableList<T> = mutableListOf(),
        initialSelectedItems: List<T> = emptyList(),
        ignoreExtraHolders: Boolean = false,
        selectionType: SelectionType = SelectionType.NONE,
        onClickListener: (T) -> Unit = {},
        onItemSelectListener: (T, Boolean) -> Unit = { _, _ -> }
    ): SRAdapter<T> {
        val recyclerAdapter = object : SRAdapter<T>(context, items) {
            override fun addPreholder(preHolder: Pair<Class<out SRViewHolder<T>>, Int>) {
                if (ignoreExtraHolders) return
                super.addPreholder(preHolder)
            }

            override fun getHolderType(obj: T): Pair<Class<out SRViewHolder<T>>, Int> {
                return Pair(holderClass, layoutResId)
            }
        }.apply {
            selection = selectionType
            onClick = onClickListener
            itemSelectListener = onItemSelectListener
            setSelectedItems(initialSelectedItems)
        }
        this@setUpSimple.layoutManager = layoutManager
        adapter = recyclerAdapter

        return recyclerAdapter
    }

}