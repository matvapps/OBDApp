package com.matvappstudio.brrrum.dragndroppager.fragment

import android.os.Bundle
import android.util.Log
import android.view.DragEvent
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import com.matvappstudio.brrrum.dragndroppager.DNDItem
import com.matvappstudio.brrrum.dragndroppager.IDNDPager
import com.matvappstudio.brrrum.dragndroppager.IDNDPager.AutoSwipe
import com.matvappstudio.brrrum.dragndroppager.IDNDPager.OnButtonPreInit
import com.matvappstudio.brrrum.dragndroppager.IDNDPager.OnChangeLocationListener

class FCollectionAdapter : FragmentPagerAdapter {
    protected var auto_swipe: AutoSwipe
    var item_list: List<DNDItem>
    private var page_count: Int
    protected var btn_listener: View.OnClickListener? = null
    protected var is_editable = false
    protected var event: IDNDPager.ItemView? = null
    protected var group_id = ""
    protected var row_num: Int
    protected var col_num: Int
    protected var button_pre_init: OnButtonPreInit? = null
    var headerFragment: Fragment? = null
    protected var on_change_location = OnChangeLocationListener { view ->
        //do nothing
    }
    private var lastUpdateId = System.currentTimeMillis()

    /**
     * @param fm         - use support fragment manager
     * @param row_num    - number of rows of each page
     * @param col_num    - number of columns of each page
     * @param item_list  - DNDItems list to be applied in the view_pager
     * @param auto_swipe - callback method, use DNDUtils.defaultAutoSwipe().
     */
    constructor(
        fm: FragmentManager,
        row_num: Int,
        col_num: Int,
        item_list: List<DNDItem>,
        auto_swipe: AutoSwipe,
        pageCount: Int
    ) : super(fm) {
        this.auto_swipe = auto_swipe
        this.item_list = item_list
        this.row_num = row_num
        this.col_num = col_num
        this.page_count = pageCount
    }

    /**
     * @param fm         - use support fragment manager
     * @param row_num    - number of rows of each page
     * @param col_num    - number of columns of each page
     * @param item_list  - DNDItems list to be applied in the view_pager
     * @param group_id   - group id of each page
     * @param auto_swipe - callback method, use DNDUtils.defaultAutoSwipe().
     */
    constructor(
        fm: FragmentManager,
        row_num: Int,
        col_num: Int,
        item_list: List<DNDItem>,
        group_id: String,
        auto_swipe: AutoSwipe,
        pageCount: Int
    ) : super(fm) {
        this.auto_swipe = auto_swipe
        this.item_list = item_list
        this.group_id = group_id
        this.row_num = row_num
        this.col_num = col_num
        this.page_count = pageCount
    }

    /**
     * assign a listener from each page.
     *
     * @param btn_listener
     */
    fun setOnClickBtnListener(btn_listener: View.OnClickListener?) {
        this.btn_listener = btn_listener
    }

    fun resetAll() {
        item_list.forEach { it.reset() }
    }

    fun setValueFor(pid: String, value: String) {
        item_list.forEach { it.setValue(pid, value) }
    }

    private var onDragListener = { item: DNDItem, event: DragEvent -> }
    fun setOnDragListener(listener: (DNDItem, DragEvent) -> Unit) {
        this.onDragListener = listener
    }

    var deleteView: View? = null

    override fun getItem(position: Int): Fragment {
        Log.d("FCollectionAdapter", "getItem($position)")
        if (position == 0 && headerFragment != null) {
            return headerFragment!!
        }
        val fragment = FPage(position, auto_swipe, row_num, col_num, group_id) { is_editable }
        val bundle = Bundle()
        bundle.putString("message", "hello from pages : ${position + 1}")
        fragment.arguments = bundle
        fragment.setOnDragListener { view, event ->
            item_list.firstOrNull { it.itemId == view.itemId }?.let {
                onDragListener(it, event)
            }
        }
        fragment.deleteView = deleteView
        fragment.setItemList(item_list)
        fragment.setCustomizeFragment(event)
        fragment.setOnChangeLocationListener(on_change_location)
        fragment.setOnButtonPreInit(button_pre_init)
        fragment.setPostAction {
            hasRemainingItems()
            fragment.pager.setOnClickBtnListener(btn_listener)
        }
        return fragment
    }

    /**
     * modify the button before rendering to layout
     * note: avoid directly modifying the size & background of button thru here.
     *
     * @param button_pre_init - called on generateButton() method
     */
    fun setOnButtonPreInit(button_pre_init: OnButtonPreInit?) {
        this.button_pre_init = button_pre_init
    }

    /**
     * @param is_editable - if true users can drag & drop the buttons inside the view_pager,
     * this also allow users to customize the button's properties
     */
    fun setEditable(is_editable: Boolean) {
        this.is_editable = is_editable
    }

    /**
     * By default a customize fragment is already implemented on runtime.
     * To activate, the adapter must be set to editable and the selected button must be clicked two times.
     *
     * @param event - callback method on double clicked.
     */
    fun setCustomizeFragment(event: IDNDPager.ItemView?) {
        this.event = event
    }

    override fun getCount(): Int {
        return page_count
    }

    /**
     * set the number of pages inside the view_pager.
     *
     * @param page_count
     */
    fun setCount(page_count: Int) {
        this.page_count = page_count
        notifyDataSetChanged()
    }

    private fun hasRemainingItems() {
        for (item in item_list) {
            if (!item.is_added) {
                return
            }
        }
    }

    override fun getItemPosition(`object`: Any): Int {
        if (`object` === headerFragment) return POSITION_UNCHANGED
        return POSITION_NONE
    }

    override fun getItemId(position: Int): Long {
        if (position == 0) return 0
        return (position.toLong() shl 32) or (lastUpdateId and 0xFFFFFFFFL)
    }

    /**
     * updates the list of DNDItems and reset the page count to 1.
     * Note: the ViewPager.setAdapter(your_adapter) must be called again to apply changes.
     *
     * @param item_list - new list of DNDItems
     */
    fun updateItemList(new_item_list: List<DNDItem>) {
        val isSame = new_item_list.size == this.item_list.size && 
            new_item_list.all { newItem -> 
                this.item_list.any { oldItem -> 
                    oldItem.itemId == newItem.itemId && 
                    oldItem.x == newItem.x && 
                    oldItem.y == newItem.y && 
                    oldItem.page_num == newItem.page_num &&
                    oldItem.cell_width_ratio == newItem.cell_width_ratio &&
                    oldItem.cell_height_ratio == newItem.cell_height_ratio &&
                    oldItem.deviceId == newItem.deviceId &&
                    oldItem.title == newItem.title &&
                    oldItem.unit == newItem.unit
                } 
            }
            
        if (isSame) return

        this.item_list = new_item_list
        item_list.forEach { it.is_added = false }
        lastUpdateId = System.currentTimeMillis()
        notifyDataSetChanged()
    }

    /**
     * callback when draggable view's location is change or moved to another layout
     *
     * @param event
     */
    fun setOnChangeLocationListener(event: OnChangeLocationListener) {
        on_change_location = event
    }

    fun findFirstFreeSpot(page: Int, width: Int, height: Int): Pair<Int, Int> {
        val occupied = Array(row_num) { BooleanArray(col_num) }
        
        // Mark occupied cells
        item_list.filter { it.page_num == page }.forEach { item ->
            for (r in item.y until (item.y + item.cell_height_ratio)) {
                for (c in item.x until (item.x + item.cell_width_ratio)) {
                    if (r in 0 until row_num && c in 0 until col_num) {
                        occupied[r][c] = true
                    }
                }
            }
        }

        // Search for first free spot
        for (y in 0 until (row_num - height + 1)) {
            for (x in 0 until (col_num - width + 1)) {
                var canFit = true
                for (r in y until (y + height)) {
                    for (c in x until (x + width)) {
                        if (occupied[r][c]) {
                            canFit = false
                            break
                        }
                    }
                    if (!canFit) break
                }
                if (canFit) return Pair(x, y)
            }
        }

        return Pair(0, 0)
    }

    companion object {
        var TAG = "FCollectionAdapter"
    }
}