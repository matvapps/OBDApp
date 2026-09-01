package com.matvappstudio.brrrum.dragndroppager

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.os.Build
import android.util.Log
import android.view.DragEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup.MarginLayoutParams
import android.view.ViewTreeObserver.OnGlobalLayoutListener
import android.widget.RelativeLayout
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.dragndroppager.IDNDPager.Coordinates
import com.matvappstudio.brrrum.dragndroppager.IDNDPager.OnButtonPreInit
import com.matvappstudio.brrrum.dragndroppager.IDNDPager.OnChangeLocationListener
import com.matvappstudio.brrrum.dragndroppager.IDNDPager.SettingsPreference

/**
 * the DNDPager is the core class of the library
 */
class DNDPager(
    /**
     * The layout to be populated.
     */
    protected var layout: RelativeLayout,
    /**
     * The number of rows & columns from each page to support.
     * When using multiple DNDPager with the same group id, ensure that
     * row_num & col_num values are the same from each class.
     */
    protected var row_num: Int, protected var col_num: Int,
    /**
     * draggable views are only allowed to migrate to another layout
     * if it has the same group_id
     */
    protected var group_id: String, var context: Context
) {
    init {
        if (row_num <= 0) row_num = 1
        if (col_num <= 0) col_num = 1
    }

    protected var btn_listener: View.OnClickListener? = null

    /**
     * The size of the layout, this is updated using updateLayoutSize(layout,IDNDPager)
     */
    protected var layout_width = 0.0
    protected var layout_height = 0.0

    /**
     * This variables depends on row num & col num & layout size.
     */
    protected var cell_width = 0.0
    protected var cell_height = 0.0

    /**
     * The margin in width & height of a button, use for checking the sizes in buttons.
     * a percentage is ignored when an element overlaps another element.
     */
    protected var margin_percentage = 0.00

    /**
     * tables to be added after layout load
     */
    protected var list_item: MutableList<DNDItem> = ArrayList()

    /**
     * background color of the layout, since the layout's background color would be override by the grid snap view.
     */
    protected var background_color = Color.TRANSPARENT

    /**
     * grant user to drag & drop views
     */
    protected var editable = false

    val isEditable: Boolean
        get() = settingsPreference.isEditable()

    /**
     * verify if the user is holding the button
     */
    var is_holding = false
    /**
     * @return an integer of color
     */
    /**
     * changes the shadow of draggable view when dragged in an obstructed place.
     *
     * @param invalid_color
     */
    /**
     * set the default invalid color, this is used when a view overlaps another view.
     */
    var invalidColor = Color.parseColor("#e74c3c")

    /**
     * the default height & width of pins
     */
    protected var pin_height = 70
    protected var pin_width = 70

    /**
     * the distance of the pin from the view, 0 starts at edge
     */
    protected var pin_distance = 70

    /**
     * action response when button is double tap (only applies when editable set to true)
     */
    protected var db_tap_event: IDNDPager.ItemView? = null
    protected var on_change_location = OnChangeLocationListener {
        //do nothing
    }

    /**
     * additional modification on buttons before rendering to layout
     */
    protected var button_pre_init: OnButtonPreInit? = null

    /**
     * message response when updating the button's properties on setCustomize() callback method.
     */
    enum class MESSAGE {
        OUT_OF_BOUNDS, OVERLAPPED, SAVED
    }

    protected var db_tap: DNDDoubleTap

    /**
     * used for events
     */
    protected var instance: DNDPager

    /**
     * enable user to customize the properties of a button by setting the editable from true to false.
     * setting the method isEditable as an interface can manipulate a group of DNDPager classes setting as one.
     */
    protected var settingsPreference = SettingsPreference { false }
    /**
     * get the current page number
     *
     * @return
     */
    /**
     * set the page number, this must be unique if applied in a ViewPager or to a group of group_id
     *
     * @return
     */
    /**
     * page number, -1 is not assigned.
     */
    var pageNum = -1

    var lastDraggableView: DNDView? = null

    /**
     * @param layout items are populated in this layout.
     */
    init {
        db_tap = DNDDoubleTap()
        db_tap.maxDuration = 250
        instance = this
    }

    /**
     * must be called right after the constructor, renders the DNDSnapView.
     */
    fun render() {
        updateLayoutSize(layout) { width, height ->
            layout_height = height
            layout_width = width
            cell_height = getCellSize(row_num, height).toDouble()
            cell_width = getCellSize(col_num, width).toDouble()
            layout.removeAllViews()
            generateSnapGrid()
        }
    }

    /**
     * alternative render must be called right after the constructor, renders the DNDSnapView.
     *
     * @param post_render - a callback is called after the view's are rendered.
     */
    fun render(post_render: IDNDPager.ActionEvent) {
        updateLayoutSize(layout) { width, height ->
            layout_height = height
            layout_width = width
            cell_height = getCellSize(row_num, height).toDouble()
            cell_width = getCellSize(col_num, width).toDouble()
            layout.removeAllViews()
            generateSnapGrid()
            post_render.onExecute()
        }
    }

    /**
     * alternative render must be called right after the constructor, renders the DNDSnapView.
     *
     * @param list_item directly add a list of DNDItems on render.
     */
    protected fun render(list_item: List<DNDItem>) {
        render { addButtonToLayout(list_item) }
    }

    protected fun setBackgroundToAllSnapView(resId: Int) {
        for (i in 0 until layout.childCount) {
            val child = layout.getChildAt(i)
            if (child.tag == "snap_view") {
                child.setBackgroundResource(resId)
            }
        }
    }

    private var onDragEventChanged = { event: DragEvent -> }
    fun setonDragEventChanged(listener: (DragEvent) -> Unit) {
        onDragEventChanged = listener
    }

    private var isGridVisible = false

    /**
     * populates the entire layout with [DNDSnapView],
     * the number varies on the number of rows & columns specified in a DNDPager.
     * It is the base listener of [DNDView]
     */
    protected fun generateSnapGrid() {
        for (y in 0 until row_num) for (x in 0 until col_num) {
            val snap_view = DNDSnapView(context)
            val params = RelativeLayout.LayoutParams(cell_width.toInt(), cell_height.toInt())
            val x_margin = (x * cell_width).toInt()
            val y_margin = (y * cell_height).toInt()
            params.setMargins(x_margin, y_margin, 0, 0)
            /**
             * guide only: creates a chess pattern in the layout.
             */
//                snap_view.setBackgroundColor((y + x) % 2== 0? Color.parseColor("#74b9ff"): Color.parseColor("#0984e3"));
            snap_view.setBackgroundColor(background_color)
            snap_view.layoutParams = params
            snap_view.setPosition(x, y)
            snap_view.tag = "snap_view"
            snap_view.setOnDragListener { view: View, dragEvent: DragEvent ->
                if (!settingsPreference.isEditable) {
                    return@setOnDragListener false
                }
                
                val vlp = view.layoutParams as MarginLayoutParams
                val snap_view1 = view as DNDSnapView
                var current_layout: RelativeLayout
                var cell_point: RelativeLayout.LayoutParams
                val btn = current_drag_view as DNDView?
                
                when (dragEvent.action) {
                    DragEvent.ACTION_DRAG_STARTED -> {
                        if (!isGridVisible) {
                            isGridVisible = true
                            lastDraggableView = btn
                            onDragEventChanged(dragEvent)
                            btn?.alpha = 0.3f
                            setBackgroundToAllSnapView(R.drawable.bg_snap_view_visible)
                        }
                        if (pin_left != null) {
                            pin_left!!.visibility = View.INVISIBLE
                            pin_top!!.visibility = View.INVISIBLE
                            pin_right!!.visibility = View.INVISIBLE
                            pin_bottom!!.visibility = View.INVISIBLE
                        }
                    }

                    DragEvent.ACTION_DRAG_ENTERED -> {
                        lastDraggableView = btn
                        /**
                         * when a view enters the snap_view (cell)
                         * it creates a shadow where it will be drop when the user releases
                         * this serves as a guideline for the user.
                         *
                         */
                        drop_shadow_view = View(context)
                        drop_shadow_view!!.tag = "drop_shadow_view"
                        current_layout = snap_view1.getParentLayout()
                        val shadow_params = setGridPosition(
                            btn!!.cellWidthRatio.toDouble(),
                            btn.cellHeightRatio.toDouble(),
                            snap_view1.positionX,
                            snap_view1.positionY
                        )
                        drop_shadow_view!!.layoutParams = shadow_params
                        drop_shadow_view!!.setBackgroundResource(R.drawable.bg_item_with_stroke)
                        drop_shadow_view!!.alpha = 0.5f
                        var forRemove: MutableList<View?> = ArrayList()
                        run {
                            var i = 0
                            while (i < layout.childCount) {
                                if (layout.getChildAt(i).tag === "drop_shadow_view") forRemove.add(
                                    layout.getChildAt(i)
                                )
                                i++
                            }
                        }
                        run {
                            var i = 0
                            while (i < forRemove.size) {
                                layout.removeView(forRemove[i])
                                i++
                            }
                        }
                        forRemove = ArrayList()
                        var i = 0
                        while (i < snap_view1.getParentLayout().childCount) {
                            if (snap_view1.getParentLayout()
                                    .getChildAt(i).tag === "drop_shadow_view"
                            ) forRemove.add(snap_view1.getParentLayout().getChildAt(i))
                            i++
                        }
                        if (snap_view1.getParentLayout() != null) {
                            var i = 0
                            while (i < forRemove.size) {
                                snap_view1.getParentLayout().removeView(forRemove[i])
                                i++
                            }
                        }
                        current_layout.addView(drop_shadow_view)


                        //check if view is outside of bounds (layout)
                        /**
                         * check if view overlaps another view
                         */
                        cell_point = setGridPosition(
                            btn.cellWidthRatio.toDouble(),
                            btn.cellHeightRatio.toDouble(),
                            snap_view1.positionX,
                            snap_view1.positionY
                        )
                        if (hasOverlapView(
                                getParams(drop_shadow_view),
                                btn
                            ) || vlp.leftMargin + cell_point.width > layout_width || vlp.topMargin + cell_point.height > layout_height
                        ) {
                            drop_shadow_view!!.setBackgroundResource(R.drawable.bg_item_shadow_invalid)
                            //                                drop_shadow_view.getBackground().setAlpha(100);
                            Log.d(TAG, "onDrag: element overlap ")
                        }
                    }

                    DragEvent.ACTION_DRAG_EXITED -> {
                        /**
                         * when the view exits the cell, it is returned to its default color.
                         */
                        drop_shadow_view!!.setBackgroundResource(R.drawable.bg_item_with_stroke)
                        layout.removeView(pin_top)
                        layout.removeView(pin_left)
                        layout.removeView(pin_right)
                        layout.removeView(pin_bottom)
                    }

                    DragEvent.ACTION_DRAG_LOCATION -> {
                        onDragEventChanged(dragEvent)
                    }
                    DragEvent.ACTION_DROP -> {
                        onDragEventChanged(dragEvent)
                        //check if view is outside of bounds (layout)
                        cell_point = setGridPosition(
                            btn!!.cellWidthRatio.toDouble(),
                            btn.cellHeightRatio.toDouble(),
                            snap_view1.positionX,
                            snap_view1.positionY
                        )
                        if (vlp.leftMargin + cell_point.width > layout_width
                            ||
                            vlp.topMargin + cell_point.height > layout_height
                        ) {
                            return@setOnDragListener false
                        }
                        //check if button group id is equal to layout's group id.
                        if (group_id != btn.groupId) {
                            return@setOnDragListener false
                        }
                        //check if it overlaps other views (buttons)
                        if (hasOverlapView(vlp, btn)) {
                            val current_cell =
                                getButtonByCoordinates(snap_view1.positionX, snap_view1.positionY)
                            /**
                             * check if the cell (snap_view) is already occupied,
                             * the getButtonByCoordinates() returns null if it is unoccupied
                             */
                            if (current_cell != null) {
                                /**
                                 * check if both parties has the same ratio (width & height).
                                 */
                                if (!hasTheSameRatio(current_cell, btn)) {
                                    return@setOnDragListener false
                                }
                                /**
                                 * This might be confusing at first but it is simple.
                                 * When swapping views both parties switch coordinates.
                                 * Since we cannot guarantee the size of layout which may change at any point in time
                                 * a recalculation is done using setGridPosition() this gives a definite size and location for the view.
                                 * then updates their current coordinates in the layout.
                                 */

                                //view a
                                cell_point = setGridPosition(
                                    btn.lastPager,
                                    btn.cellWidthRatio.toDouble(),
                                    btn.cellHeightRatio.toDouble(),
                                    btn.positionX,
                                    btn.positionY
                                )
                                current_cell.layoutParams = cell_point
                                current_cell.setPosition(btn)

                                //view b
                                cell_point = setGridPosition(
                                    current_cell.lastPager,
                                    btn.cellWidthRatio.toDouble(),
                                    btn.cellHeightRatio.toDouble(),
                                    snap_view1.positionX,
                                    snap_view1.positionY
                                )
                                btn.layoutParams = cell_point
                                btn.setPosition(snap_view1)
                                /**
                                 * When both parties are in different layouts,
                                 * they switch layouts.
                                 */
                                if (btn.lastPager.layout !== layout) {
                                    //view a
                                    layout.removeView(current_cell)
                                    btn.lastPager.layout.addView(current_cell)
                                    current_cell.lastPager = btn.lastPager
                                    //view b
                                    btn.lastPager.layout.removeView(btn)
                                    layout.addView(btn)
                                    btn.lastPager = instance
                                }
                                /**
                                 * returns to their current states of background (opacity).
                                 */
                                current_cell.background.alpha = 255
                                btn.alpha = 1.0f
                                on_change_location.onChange(btn)
//                                on_change_location.onChange(current_cell)
                            }
                        } else {
                            /**
                             * when cell is unoccupied, the view is able to occupy the cell
                             * the view's coordinates are updated to snap_view's coordinates.
                             */
                            drop_shadow_view!!.setBackgroundResource(R.drawable.bg_item_with_stroke)
                            view.setBackgroundColor(background_color)
                            cell_point = setGridPosition(
                                btn.cellWidthRatio.toDouble(),
                                btn.cellHeightRatio.toDouble(),
                                snap_view1.positionX,
                                snap_view1.positionY
                            )
                            btn.layoutParams = cell_point
                            btn.alpha = 1.0f
                            /**
                             * when the unoccupied cell is located in foreign layout it is transfer to that layout.
                             */
                            if (btn.lastPager.layout !== layout) {
                                btn.setPosition(snap_view1)
                                btn.lastPager.layout.removeView(current_drag_view)
                                btn.lastPager = instance
                                layout.addView(btn)
                                on_change_location.onChange(btn)
                            } else if (!hasTheSamePoint(btn, snap_view1)) {
                                btn.setPosition(snap_view1)
                                on_change_location.onChange(btn)
                            }
                        }
                    }

                    DragEvent.ACTION_DRAG_ENDED -> {
                        /**
                         * resets temporary changes to default.
                         */
                        if (isGridVisible) {
                            isGridVisible = false
                            onDragEventChanged(dragEvent)
                            btn!!.alpha = 1.0f
                            setBackgroundToAllSnapView(R.drawable.bg_snap_view_invisible)
                            var removeList: MutableList<View?> = ArrayList()
                            run {
                                var i = 0
                                while (i < layout.childCount) {
                                    if (layout.getChildAt(i).tag === "drop_shadow_view") removeList.add(
                                        layout.getChildAt(i)
                                    )
                                    i++
                                }
                            }
                            run {
                                var i = 0
                                while (i < removeList.size) {
                                    layout.removeView(removeList[i])
                                    i++
                                }
                            }
                            removeList = ArrayList()
                            var i = 0
                            while (i < snap_view1.getParentLayout().childCount) {
                                if (snap_view1.getParentLayout()
                                        .getChildAt(i).tag === "drop_shadow_view"
                                ) removeList.add(snap_view1.getParentLayout().getChildAt(i))
                                i++
                            }
                            if (snap_view1.getParentLayout() != null) {
                                var i = 0
                                while (i < removeList.size) {
                                    snap_view1.getParentLayout().removeView(removeList[i])
                                    i++
                                }
                            }
                        }

                        is_holding = false
                    }
                }
                true
            }
            layout.addView(snap_view)
        }
    }

    /**
     * computes the cell length base on the number of cells available in a layout_size
     *
     * @param cell_count  - the number of cells to fit in layout_size
     * @param layout_size - the length of a layout e.g height or width
     * @return the cell_size
     */
    private fun getCellSize(cell_count: Int, layout_size: Double): Int {
        val count = if (cell_count <= 0) 1 else cell_count
        return layout_size.toInt() / count
    }

    /**
     * modify the button before rendering to layout
     *
     * @param button_pre_init - called on generateButton() method
     */
    fun setOnButtonPreInit(button_pre_init: OnButtonPreInit?) {
        this.button_pre_init = button_pre_init
    }

    /**
     * Listens to layout size change.
     * This method also avoid receiving 0 width & height on initial load of the layout.
     *
     * @param layout   - safely takes the layout size.
     * @param callback - called when size changes.
     */
    fun updateLayoutSize(layout: RelativeLayout, callback: IDNDPager) {
        val width = layout.measuredWidth.toDouble()
        val height = layout.measuredHeight.toDouble()
        if (width != 0.0 && height != 0.0) {
            callback.onSizeChange(width, height)
            return
        }

        val vto = layout.viewTreeObserver
        vto.addOnGlobalLayoutListener(object : OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                val width = layout.measuredWidth.toDouble()
                val height = layout.measuredHeight.toDouble()
                if (width != 0.0 && height != 0.0) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
                        layout.viewTreeObserver
                            .removeOnGlobalLayoutListener(this)
                    } else {
                        layout.viewTreeObserver
                            .removeGlobalOnLayoutListener(this)
                    }
                    callback.onSizeChange(width, height)
                }
            }
        })
    }

    fun updateLayoutSize(callback: IDNDPager) {
        updateLayoutSize(layout, callback)
    }

    /**
     * Creates a DNDView to be viewed in the layout.
     *
     * @param width_ratio  - the ratio is base on the layout_width
     * @param height_ratio - the ratio is base on the layout_height
     * @param x            - coordinates in the layout this is base on the snap gridview (the col_num).
     * @param y            - coordinates in the layout this is base on the snap gridview (the row_num).
     */
    @SuppressLint("ClickableViewAccessibility")
    fun generateView(item: DNDItem): DNDView {
        item.apply {
            val view = DNDView(context)

            button_pre_init?.onInitialize(view)

            if (deviceId != "") {
                view.tag = deviceId
            }
            val shadowBuilder = CustomShadowBuilder(view)

            view.setOnTouchListener { v: View, me: MotionEvent ->
                if (!settingsPreference.isEditable) {
                    return@setOnTouchListener false
                }
                if (!is_holding) {
                    return@setOnTouchListener false
                }
                /**
                 * updates the current view being drag.
                 */
                current_drag_view = v
                if (me.action == MotionEvent.ACTION_UP || me.action == MotionEvent.ACTION_CANCEL) {
                    v.performClick()
                    Log.d(TAG, "onTouch: unclicked")
                    is_holding = false
                }
                if (me.action == MotionEvent.ACTION_DOWN) {
                    Log.d(TAG, "onTouch: cliked")
                }
                if (me.action == MotionEvent.ACTION_MOVE) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        v.startDragAndDrop(null, shadowBuilder, null, 0)
                    } else {
                        v.startDrag(null, shadowBuilder, null, 0)
                    }
                }
                true
            }
            view.setOnLongClickListener { view: View? ->
                is_holding = true
                true
            }
            view.setOnClickListener { view: View? ->
                if (!settingsPreference.isEditable) {
                    if (btn_listener != null) {
                        btn_listener!!.onClick(view)
                    }
                } else {
//                    db_tap.doubleTap(view) { db_tap_event!!.onCustomize(instance, view) }
                }
            }


//        btn.setBackgroundColor(btnbg_color);
            view.title = title
            view.itemId = itemId
            view.unit = unit
            view.deviceId = deviceId

            view.deviceType = deviceType
            view.groupId = group_id
            view.lastPager = instance
            view.cellWidthRatio = cell_width_ratio
            view.cellHeightRatio = cell_height_ratio
            view.setPosition(x, y)
            view.layoutParams =
                setGridPosition(cell_width_ratio.toDouble(), cell_height_ratio.toDouble(), x, y)


            return view
        }
    }

    /**
     * set the default listener for all interactive views
     *
     * @param btn_listener - callback, to distinguish views from one another add tags on DNDItem.
     */
    fun setOnClickBtnListener(btn_listener: View.OnClickListener?) {
        this.btn_listener = btn_listener
    }

    /**
     * calculates the cell designated position base on the cell ratio given followed by x & y coordinates
     *
     * @param width_ratio  - cell_width
     * @param height_ratio - cell_height
     * @param x            - position in layout
     * @param y            - position in layout
     * @return LayoutParameters
     */
    fun setGridPosition(
        width_ratio: Double,
        height_ratio: Double,
        x: Int,
        y: Int
    ): RelativeLayout.LayoutParams {
        val params = RelativeLayout.LayoutParams(
            (width_ratio * cell_width).toInt(),
            (height_ratio * cell_height).toInt()
        )
        params.setMargins((x * cell_width).toInt(), (y * cell_height).toInt(), 0, 0)
        return params
    }

    /**
     * calculates the cell designated position base on the cell ratio given followed by x & y coordinates
     *
     * @param pager        - calculates the exact properties inside the layout, mostly used when migrating from one layout to another.
     * @param width_ratio  - cell_width
     * @param height_ratio - cell_height
     * @param x            - position in layout
     * @param y            - position in layout
     * @return LayoutParameters
     */
    fun setGridPosition(
        pager: DNDPager,
        width_ratio: Double,
        height_ratio: Double,
        x: Int,
        y: Int
    ): RelativeLayout.LayoutParams {
        val width = (width_ratio * pager.cell_width).toInt()
        val height = (height_ratio * pager.cell_height).toInt()
        val params = RelativeLayout.LayoutParams(width, height)
        params.setMargins((x * pager.cell_width).toInt(), (y * pager.cell_height).toInt(), 0, 0)
        return params
    }

    /**
     * @param color - set the background color of the layout.
     * Take Note: this is only applied before render()
     */
    fun setBackgroundColor(color: Int) {
        background_color = color
    }

    /**
     * @param color  - the color to be adjust
     * @param factor - ranges from 0.8 to 1.0f to set the contrast
     * @return the contrasted value.
     */
    private fun colorContrast(color: Int, factor: Float): Int {
        val a = Color.alpha(color)
        val r = Math.round(Color.red(color) * factor)
        val g = Math.round(Color.green(color) * factor)
        val b = Math.round(Color.blue(color) * factor)
        return Color.argb(
            a,
            Math.min(r, 255),
            Math.min(g, 255),
            Math.min(b, 255)
        )
    }

    /**
     * determines if the element overlaps to other elements
     *
     * @param btn    - takes the ratio to validate
     * @param params - new coordinates & size to validate
     * @return true if it has overlap.
     */
    private fun hasOverlapView(params: MarginLayoutParams, btn: IDNDPager.Item?): Boolean {
        Log.d(
            TAG,
            "hasOverlapView: shrink size" + shrinkSize(
                params.leftMargin + cell_width * btn!!.cellWidthRatio,
                margin_percentage
            )
        )
        Log.d(
            TAG,
            "hasOverlapView: actual size " + params.leftMargin + cell_width * btn.cellWidthRatio
        )
        Log.d(TAG, "hasOverlapView:btn count " + buttons.size)
        for (b in buttons) {
            if (b != btn && expandSize(
                    getParams(b).leftMargin.toDouble(),
                    margin_percentage
                ) < params.leftMargin + cell_width * btn.cellWidthRatio && shrinkSize(
                    getButtonFullWidth(b),
                    margin_percentage
                ) > params.leftMargin && expandSize(
                    getParams(b).topMargin.toDouble(),
                    margin_percentage
                ) < params.topMargin + cell_height * btn.cellHeightRatio && shrinkSize(
                    getButtonFullHeight(b),
                    margin_percentage
                ) > params.topMargin
            ) {
                return true
            }
        }
        return false
    }

    private fun getParams(view: View?): MarginLayoutParams {
        return view!!.layoutParams as MarginLayoutParams
    }

    /**
     * Takes the full width of a button base on the cell_width.
     *
     * @param btn
     * @return returns the full size
     */
    private fun getButtonFullWidth(btn: DNDView): Double {
        return getParams(btn).leftMargin + cell_width * btn.cellWidthRatio
    }

    /**
     * Takes the full height of a button base on the cell_height.
     *
     * @param btn
     * @return returns the full size
     */
    private fun getButtonFullHeight(btn: DNDView): Double {
        return getParams(btn).topMargin + cell_height * btn.cellHeightRatio
    }

    val buttons: List<DNDView>
        /**
         * Takes all buttons inside a layout.
         *
         * @return list of buttons
         */
        get() {
            val btn: MutableList<DNDView> = ArrayList()
            for (i in 0 until layout.childCount) {
                val child = layout.getChildAt(i)
                if (child is DNDView) {
                    btn.add(child)
                }
            }
            Log.d(TAG, "getButtons: " + btn.size)
            return btn
        }
    val snapViews: List<DNDSnapView>
        /**
         * Takes all snapviews inside a layout.
         *
         * @return list of snap_views
         */
        get() {
            val btn: MutableList<DNDSnapView> = ArrayList()
            for (i in 0 until layout.childCount) {
                val child = layout.getChildAt(i)
                if (child is DNDSnapView) {
                    btn.add(child)
                }
            }
            Log.d(TAG, "getSnapViews: " + btn.size)
            return btn
        }

    /**
     * shrink the size base on percentage
     *
     * @param size       - target value
     * @param percentage - works effectively with range 0.0 to 1.0f;
     * @return shrink size
     */
    fun shrinkSize(size: Double, percentage: Double): Double {
        Log.d(TAG, "shrinkSize: $size $percentage")
        return size - size * percentage
    }

    /**
     * expand the size base on percentage
     *
     * @param size       - target value
     * @param percentage - works effectively with range 0.0 to 1.0f;
     * @return
     */
    fun expandSize(size: Double, percentage: Double): Double {
        Log.d(TAG, "shrinkSize: $size $percentage")
        return size + size * percentage
    }

    /**
     * Checks if both parties has the same ratio
     *
     * @param btn1 to compare
     * @param btn2 to compare
     * @return true if they have the same ratio
     */
    fun hasTheSameRatio(btn1: DNDView, btn2: DNDView?): Boolean {
        return if (btn1.cellHeightRatio == btn2!!.cellHeightRatio
            && btn1.cellWidthRatio == btn2.cellWidthRatio
        ) {
            true
        } else false
    }

    /**
     * check if both coordinates hold the same positions
     *
     * @param c1 - first coordinate to compare
     * @param c2 - second coordinate to compare
     * @return true if both coordinates has the same positions.
     */
    fun hasTheSamePoint(c1: Coordinates?, c2: Coordinates): Boolean {
        return if (c1!!.positionX != c2.positionX || c1.positionY != c2.positionY) {
            false
        } else true
    }

    /**
     * get button by coordinates inside the layout
     *
     * @param x
     * @param y
     * @return the button that has the coordinates
     */
    fun getButtonByCoordinates(x: Int, y: Int): DNDView? {
        for (b in buttons) {
            if (b.positionX == x && b.positionY == y) {
                Log.d(TAG, "getButtonByCoordinates -> $b")
                return b
            }
        }
        Log.d(TAG, "getButtonByCoordinates -> return null")
        return null
    }

    /**
     * Manipulate the button's properties inside the DNDPager,
     * a callback is called only if the DNDPager is set to editable & double clicked.
     *
     * @param view
     */
    fun setOnCustomize(view: IDNDPager.ItemView?) {
        db_tap_event = view
    }

    /**
     * check the buttons coordinates & ratio
     *
     * @param btn to validate
     * @return response
     */
    fun checkItem(params: MarginLayoutParams, btn: DNDView?): MESSAGE {
        return if (hasOverlapView(params, btn)) {
            MESSAGE.OVERLAPPED
        } else if (params.leftMargin + params.width > layout_width
            ||
            params.topMargin + params.height > layout_height
        ) {
            MESSAGE.OUT_OF_BOUNDS
        } else {
            MESSAGE.SAVED
        }
    }

    /**
     * @param btn      target button to add pins
     * @param location {left,right,top,bottom} pins are added to button
     */
    private fun generatePin(btn: DNDView, location: String): DNDPin {
        val btn_params = getParams(btn)
        val params = RelativeLayout.LayoutParams(pin_width, pin_height)
        val btn_width = cell_width.toInt() * btn.cellWidthRatio
        val btn_height = cell_height.toInt() * btn.cellHeightRatio
        var x_margin = 0
        var y_margin = 0
        var direction: DNDPin.DRAG_DIRECTION = when (location) {
            "left" -> {
                x_margin -= pin_distance
                y_margin += btn_height / 2 - pin_height / 2
                DNDPin.DRAG_DIRECTION.DRAG_HORIZONAL
            }

            "top" -> {
                x_margin += btn_width / 2 - pin_width / 2
                y_margin -= pin_distance
                DNDPin.DRAG_DIRECTION.DRAG_VERTICAL
            }

            "right" -> {
                x_margin += btn_width
                y_margin += btn_height / 2 - pin_height / 2
                DNDPin.DRAG_DIRECTION.DRAG_HORIZONAL
            }

            "bottom" -> {
                x_margin += btn_width / 2 - pin_width / 2
                y_margin += btn_height
                DNDPin.DRAG_DIRECTION.DRAG_VERTICAL
            }

            else -> {
                DNDPin.DRAG_DIRECTION.DRAG_VERTICAL
            }
        }
        val pin = DNDPin(direction, context)
        pin.setBackgroundColor(Color.RED)
        val left_margin = btn_params.leftMargin + x_margin
        val top_margin = btn_params.topMargin + y_margin
        params.setMargins(left_margin, top_margin, 0, 0)
        pin.layoutParams = params
        return pin
    }

    /**
     * Add a group of DNDItems to a layout
     *
     * @param items - list of DNDItems
     */
    fun addButtonToLayout(items: List<DNDItem>) {
        DNDUtils.sortItems(items)
        for (item in items) {
            addButtonToLayout(item)
        }
    }

    /**
     * add items to the DNDPager's layout.
     *
     * @param item to be added.
     * @return true if item is added in layout else it does not have enough space.
     */
    fun addButtonToLayout(item: DNDItem): Boolean {
        if (item.is_added) {
            return true
        }
        if (item.page_num != -1 && pageNum != item.page_num) {
            return false
        }
        if (item.x > -1 && item.y > -1) {
            item.view = generateView(item)
            layout.addView(
                item.view
            )
            item.is_added = true
            return true
        }
        for (y in 0 until row_num) {
            for (x in 0 until col_num) {
                Log.d(
                    TAG,
                    "addButtonToLayout: " + item.cell_width_ratio + "-" + item.cell_height_ratio + "-" + x + "-" + y + "-" + row_num + " " + col_num + " " + (x < col_num)
                )
                val btn = getButtonByCoordinates(x, y)
                if (btn != null) {
                    continue
                }
                val params = setGridPosition(
                    item.cell_width_ratio.toDouble(),
                    item.cell_height_ratio.toDouble(),
                    x,
                    y
                )
                val temp_btn = DNDView(context)
                temp_btn.cellWidthRatio = item.cell_width_ratio
                temp_btn.cellHeightRatio = item.cell_height_ratio
                if (hasOverlapView(params, temp_btn)) {
                    continue
                }
                list_item.add(item)
                item.x = x
                item.y = y
                item.view = generateView(
                    item
                )
                layout.addView(
                    item.view
                )
                item.page_num = pageNum
                item.is_added = true
                Log.d(TAG, "addButtonToLayout: -------------------$x $y ")
                return true
            }
        }
        return false
    }

    /**
     * Callback used for advance validations
     *
     * @param settingsPreference
     */
    fun setIsEditable(settingsPreference: SettingsPreference) {
        this.settingsPreference = settingsPreference
    }

    /**
     * directly change the editable
     *
     * @param editable
     */
    fun setIsEditable(editable: Boolean) {
        settingsPreference = SettingsPreference { editable }
    }

    /**
     * remove all buttons inside the layout
     */
    fun clearInteractiveViews() {
        for (btn in buttons) {
            layout.removeView(btn)
        }
    }

    /**
     * reset is_added from true to false, applied to all items
     *
     * @param item_list
     */
    fun clearCache(item_list: List<DNDItem>?) {
        DNDUtils.resetItems(item_list)
    }

    /**
     * update the items inside the layout
     *
     * @param list_item
     */
    fun updateButtons(list_item: List<DNDItem>) {
        if (layout_height == 0.0 && layout_width == 0.0) {
            updateLayoutSize { width, height ->
                clearCache(list_item)
                clearInteractiveViews()
                addButtonToLayout(list_item)
            }
        } else {
            clearCache(list_item)
            clearInteractiveViews()
            addButtonToLayout(list_item)
        }
    }

    /**
     * callback when draggable view's location is change or moved to another layout
     *
     * @param event
     */
    fun setOnChangeLocationListener(event: OnChangeLocationListener) {
        on_change_location = event
    }

    companion object {
        const val TAG = "DNDPager"

        /**
         * The current_drag_view is the current view being drag, this can also be pass from
         * one layout to another, the same principle applies with drop_shadow_view;
         */
        protected var current_drag_view: View? = null
        protected var drop_shadow_view: View? = null
        protected var pin_left: DNDPin? = null
        protected var pin_top: DNDPin? = null
        protected var pin_right: DNDPin? = null
        protected var pin_bottom: DNDPin? = null
    }
}