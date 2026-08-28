package com.matvappstudio.obdapp.presentation.aiagent.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.domain.model.SelectionItem
import com.matvappstudio.obdapp.utils.makeGone
import com.matvappstudio.obdapp.utils.makeVisible

class SelectionAdapter(
    private val onToggle: (String) -> Unit
) : ListAdapter<Pair<SelectionItem, Boolean>, SelectionAdapter.SelectionViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SelectionViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_selection, parent, false)
        return SelectionViewHolder(view)
    }

    override fun onBindViewHolder(holder: SelectionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class SelectionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        fun bind(pair: Pair<SelectionItem, Boolean>) {
            val (item, isSelected) = pair
            val txtText = itemView.findViewById<TextView>(R.id.txtv_selection_text)
            val chbx = itemView.findViewById<CheckBox>(R.id.chbx_selection)
            val imgIcon = itemView.findViewById<ImageView>(R.id.img_selection_icon)
            val txtNotSupported = itemView.findViewById<TextView>(R.id.txtv_not_supported)

            txtText.text = item.text
            chbx.isChecked = isSelected
            chbx.isEnabled = item.isSupported
            itemView.alpha = if (item.isSupported) 1f else 0.4f
            
            if (item.iconRes != null) {
                imgIcon.makeVisible()
                imgIcon.setImageResource(item.iconRes)
            } else {
                imgIcon.makeGone()
            }

            if (!item.isSupported) {
                txtNotSupported.makeVisible()
            } else {
                txtNotSupported.makeGone()
            }

            itemView.setOnClickListener {
                if (item.isSupported) onToggle(item.id)
            }
            chbx.setOnClickListener {
                if (item.isSupported) onToggle(item.id)
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Pair<SelectionItem, Boolean>>() {
        override fun areItemsTheSame(oldItem: Pair<SelectionItem, Boolean>, newItem: Pair<SelectionItem, Boolean>) = oldItem.first.id == newItem.first.id
        override fun areContentsTheSame(oldItem: Pair<SelectionItem, Boolean>, newItem: Pair<SelectionItem, Boolean>) = oldItem == newItem
    }
}
