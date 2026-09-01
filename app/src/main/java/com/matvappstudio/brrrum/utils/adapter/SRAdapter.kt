package com.matvappstudio.brrrum.utils.adapter

import android.content.Context
import android.util.Pair
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.matvappstudio.brrrum.utils.adapter.SRAdapter.SRViewHolder
import com.matvappstudio.brrrum.utils.adapter.SelectionType.NONE

enum class SelectionType {
    SINGLE, MULTISELECT, NONE
}

abstract class SRAdapter<T>(var context: Context, private var items: MutableList<T>) :
    RecyclerView.Adapter<SRViewHolder<T>>() {
    var layoutInflater: LayoutInflater
    private val holderTypeMap: MutableList<Pair<Class<out SRViewHolder<T>>, Int>> = ArrayList()
    private var preHolders = getPreHolders()
    private var postHolders = getPostHolders()
    var recyclerView: RecyclerView? = null
    open var selection: SelectionType = NONE

    enum class ChangeType {
        ADDED, MODIFIED, REMOVED
    }

    private val selectedItems: MutableList<T> = mutableListOf()

    private var maxSelectedItemsCount = Int.MAX_VALUE

    fun getSelectedItems() = selectedItems
    fun getSelectedItem() = selectedItems.firstOrNull()

    fun setMaxSelectedItems(count: Int) {
        maxSelectedItemsCount = count
    }

    open fun isSelected(item: T) =
        if (selection == SelectionType.NONE) false
        else selectedItems.contains(item)

    fun selectItem(item: T, select: Boolean = true) {
        if (selection == SelectionType.NONE) return

        when (selection) {
            SelectionType.SINGLE -> {
                if (select) {
                    if (!isSelected(item)) {
                        val oldItem = getSelectedItem()
                        selectedItems.clear()
                        selectedItems.add(item)
                        itemSelectListener(item,  true)
                        oldItem?.let {
                            val oldIndex = items.indexOf(it)
                            if (oldIndex != -1) notifyItemChanged(preCount + oldIndex)
                        }
                        val newIndex = items.indexOf(item)
                        if (newIndex != -1) notifyItemChanged(preCount + newIndex)
                    }
                } else if (isSelected(item)) {
                    selectedItems.clear()
                    itemSelectListener(item, false)
                    val index = items.indexOf(item)
                    if (index != -1) notifyItemChanged(preCount + index)
                }
            }

            SelectionType.MULTISELECT -> {
                val currentlySelected = isSelected(item)
                if (currentlySelected != select) {
                    if (select) {
                        if (selectedItems.size < maxSelectedItemsCount) {
                            selectedItems.add(item)
                        } else {
                            return
                        }
                    } else {
                        selectedItems.remove(item)
                    }

                    itemSelectListener(item, select)
                    val index = items.indexOf(item)
                    if (index != -1) notifyItemChanged(preCount + index)
                }
            }

            else -> {}
        }
    }

    fun toggleSelection(item: T) {
        selectItem(item, !isSelected(item))
    }

    fun setSelectedItems(newSelectedItems: List<T>) {
        val affectedPositions = mutableSetOf<Int>()
        selectedItems.forEach { item ->
            val index = items.indexOf(item)
            if (index != -1) affectedPositions.add(preCount + index)
        }
        selectedItems.clear()
        selectedItems.addAll(newSelectedItems)
        selectedItems.forEach { item ->
            val index = items.indexOf(item)
            if (index != -1) affectedPositions.add(preCount + index)
        }
        affectedPositions.forEach { notifyItemChanged(it) }
    }

//
//    fun setOnClickListener(listener: (T) -> Unit) {
//        this.onClick = listener
//    }

    var onClick: (T) -> Unit = {}
    var itemSelectListener: (T, Boolean) -> Unit = { _, _ -> }

    class ChangeObject<T>(
        var changeType: ChangeType,
        var oldPosition: Int,
        var newPosition: Int,
        var obj: T
    )

    abstract fun getHolderType(obj: T): Pair<Class<out SRViewHolder<T>>, Int>
    fun getPreHolders(): MutableList<Pair<Class<out SRViewHolder<T>>, Int>>? {
        return null
    }

    fun getPostHolders(): MutableList<Pair<Class<out SRViewHolder<T>>, Int>>? {
        return null
    }

    init {
        layoutInflater = LayoutInflater.from(context)
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        this.recyclerView = recyclerView
    }

    open fun addPreholder(preHolder: Pair<Class<out SRViewHolder<T>>, Int>) {
        if (preHolders == null) preHolders = ArrayList()
        preHolders!!.add(preHolder)
        notifyItemInserted(preHolders!!.indexOf(preHolder))
    }

    fun addPostholder(preHolder: Pair<Class<out SRViewHolder<T>>, Int>) {
        if (postHolders == null) postHolders = ArrayList()
        postHolders!!.add(preHolder)
        recyclerView!!.post { notifyItemInserted(itemCount - 1) }
    }

    fun removeAllPreholders() {
        if (preHolders != null) {
            notifyItemRangeRemoved(0, preHolders!!.size)
            preHolders = null
        }
    }

    fun removeAllPostholders() {
        if (postHolders != null) {
            notifyItemRangeRemoved(items!!.size, postHolders!!.size)
            postHolders = null
        }
    }

    fun renderChanges(changeObject: ChangeObject<T>) {
        when (changeObject.changeType) {
            ChangeType.ADDED -> addObject(changeObject.newPosition, changeObject.obj)
            ChangeType.REMOVED -> removeObject(changeObject.oldPosition)
            ChangeType.MODIFIED -> {
                if (changeObject.oldPosition != changeObject.newPosition) {
                    moveObject(changeObject.oldPosition, changeObject.newPosition)
                    recyclerView!!.scrollToPosition(0)
                }
                updateObject(changeObject.newPosition, changeObject.obj)
            }
        }
    }

    fun updateList(list: MutableList<T>) {
        setItems(list)
    }

    fun addList(list: List<T>?) {
        items!!.clear()
        items!!.addAll(list!!)
        notifyDataSetChanged()
        //        notifyItemRangeInserted(lastIndex, this.list.size() - 1);
    }

    fun addObject(position: Int, obj: T) {
        if (position < 0 || position > items!!.size - 1) {
            items!!.add(obj)
            notifyItemInserted(preCount + items!!.size - 1)
        } else {
            items!!.add(position, obj)
            notifyItemInserted(preCount + position)
        }
    }

    fun addObjects(position: Int, obj: List<T>) {
        if (position < 0 || position > items!!.size - 1) {
            val oldSize = items!!.size
            items!!.addAll(obj)
            notifyItemRangeInserted(preCount + oldSize, obj.size)
        } else {
            items!!.addAll(position, obj)
            notifyItemRangeInserted(preCount + position, obj.size)
        }
    }

    fun removeObject(position: Int): T? {
        var obj: T? = null
        if (position >= 0 && position < items.size) {
            obj = items.removeAt(position)
            val notifyPos = preCount + position
            notifyItemRemoved(notifyPos)
            notifyItemRangeChanged(notifyPos, itemCount - notifyPos)
        }
        return obj
    }

    @Synchronized
    fun removeObjects(position: Int, count: Int) {
        if (position >= 0 && position + count <= items.size) {
            for (i in 0 until count) {
                items.removeAt(position)
            }
            val notifyPos = preCount + position
            notifyItemRangeRemoved(notifyPos, count)
            notifyItemRangeChanged(notifyPos, itemCount - notifyPos)
        }
    }

    fun updateObject(position: Int, obj: T?) {
        if (position >= 0 && position < items!!.size) {
            if (obj != null) {
                items!!.removeAt(position)
                items!!.add(position, obj)
            }
            notifyItemChanged(preCount + position)
        }
    }

    fun moveObject(from: Int, to: Int) {
        val o = items!!.removeAt(from)
        items!!.add(to, o)
        notifyItemMoved(from, to)
    }

    override fun getItemViewType(position: Int): Int {
        val holderClass: Pair<Class<out SRViewHolder<T>>, Int>
        holderClass = if (position < preCount) {
            preHolders!![position]
        } else if (position >= preCount + items!!.size) {
            postHolders!![position - (preCount + items!!.size)]
        } else {
            getHolderType(items!![position - preCount])
        }
        if (holderTypeMap.indexOf(holderClass) == -1) holderTypeMap.add(holderClass)
        return holderTypeMap.indexOf(holderClass)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SRViewHolder<T> {
        val classPair = holderTypeMap[viewType]
        val v = layoutInflater.inflate(classPair.second, parent, false)
        val srViewHolder: SRViewHolder<T>
        srViewHolder = try {
            classPair.first.getConstructor(View::class.java, SRAdapter::class.java)
                .newInstance(v, this)
        } catch (e: Exception) {
            throw RuntimeException(e)
        }
        return srViewHolder
    }

    override fun onBindViewHolder(holder: SRViewHolder<T>, position: Int) {
        if (position >= preCount && position < preCount + items.size) {
            holder.itemPosition = position
            holder.bindHolder(items[position - preCount])
        }
//        else {
//            holder.bindHolder(null)
//        }
    }

    override fun getItemCount(): Int {
        return preCount + items.size + postCount
    }

    val preCount: Int
        get() = preHolders?.size ?: 0 // if (preHolders == null) 0 else preHolders!!.size
    val postCount: Int
        get() = postHolders?.size ?: 0 //if (postHolders == null) 0 else postHolders!!.size

    fun getItems(): List<T>? {
        return items
    }

    fun setItems(newItems: List<T>) {
        val diffCallback = object : DiffUtil.Callback() {
            override fun getOldListSize() = items.size
            override fun getNewListSize() = newItems.size
            override fun areItemsTheSame(oldPos: Int, newPos: Int) =
                items[oldPos] == newItems[newPos]

            override fun areContentsTheSame(oldPos: Int, newPos: Int) =
                items[oldPos] == newItems[newPos]
        }
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items.clear()
        items.addAll(newItems)
        diffResult.dispatchUpdatesTo(this)
    }

    abstract class SRViewHolder<T>(itemView: View?, var adapter: SRAdapter<T>) :
        RecyclerView.ViewHolder(
            itemView!!
        ) {
        var itemPosition: Int = -1
        abstract fun bindHolder(obj: T)
    }
}