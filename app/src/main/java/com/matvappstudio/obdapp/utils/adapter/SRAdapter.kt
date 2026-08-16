package com.matvappstudio.obdapp.utils.adapter

import android.content.Context
import android.util.Pair
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.matvappstudio.obdapp.utils.adapter.SRAdapter.SRViewHolder
import com.matvappstudio.obdapp.utils.adapter.SelectionType.MULTISELECT
import com.matvappstudio.obdapp.utils.adapter.SelectionType.NONE
import com.matvappstudio.obdapp.utils.adapter.SelectionType.SINGLE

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
    var selection: SelectionType = NONE

    enum class ChangeType {
        ADDED, MODIFIED, REMOVED
    }

    private val selectedItems: MutableList<T> = mutableListOf()

    fun getSelectedItems() = selectedItems
    fun getSelectedItem() = selectedItems.firstOrNull()

    fun isSelected(item: T) =
        if (selection == NONE) false
        else selectedItems.contains(item)


    fun selectItem(item: T, select: Boolean = true) {
        if (select)
            when (selection) {
                SINGLE -> {
                    if (!isSelected(item)) {
                        selectedItems.clear()
                        selectedItems.add(item)
                        itemSelectListener(item, select)
                        notifyDataSetChanged()
                    }
                }

                MULTISELECT -> {
                    if (select)
                        if (!selectedItems.contains(item))
                            selectedItems.add(item)
                        else if (selectedItems.contains(item))
                            selectedItems.remove(item)

                    itemSelectListener(item, select)
                    notifyItemChanged(items.indexOf(item))
                }

                NONE -> {}
            }
        else {

        }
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
        items = list
        notifyDataSetChanged()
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
        if (position >= 0 && position < items!!.size) {
            obj = items!!.removeAt(position)
            notifyItemRemoved(preCount + position)
        }
        return obj
    }

    @Synchronized
    fun removeObjects(position: Int, count: Int) {
        if (position >= 0 && position < items!!.size) {
//            list.removeAll(list.subList(position, position + count));
            for (i in 0 until count) {
                items!!.removeAt(position)
            }
            notifyItemRangeRemoved(preCount + position, count)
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
        if (position >= preCount && position < preCount + items!!.size) {
            holder.bindHolder(items!![position - preCount])
        }
//        else {
//            holder.bindHolder(null)
//        }
    }

    override fun getItemCount(): Int {
        return preCount + (if (items == null) 0 else items!!.size) + postCount
    }

    val preCount: Int
        get() = if (preHolders == null) 0 else preHolders!!.size
    val postCount: Int
        get() = if (postHolders == null) 0 else postHolders!!.size

    fun getItems(): List<T>? {
        return items
    }

    fun setItems(items: MutableList<T>) {
        this.items = items
        notifyDataSetChanged()
    }

    abstract class SRViewHolder<T>(itemView: View?, var adapter: SRAdapter<T>) :
        RecyclerView.ViewHolder(
            itemView!!
        ) {
        abstract fun bindHolder(obj: T)
    }
}