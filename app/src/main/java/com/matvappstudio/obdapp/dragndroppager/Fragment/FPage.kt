package com.matvappstudio.dndp.Fragment

import android.os.Bundle
import android.view.DragEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import androidx.fragment.app.Fragment
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.dragndroppager.DND.DNDItem
import com.matvappstudio.obdapp.dragndroppager.DND.DNDPager
import com.matvappstudio.obdapp.dragndroppager.DND.DNDView
import com.matvappstudio.obdapp.dragndroppager.DND.IDNDPager
import com.matvappstudio.obdapp.dragndroppager.DND.IDNDPager.AutoSwipe
import com.matvappstudio.obdapp.dragndroppager.DND.IDNDPager.OnButtonPreInit
import com.matvappstudio.obdapp.dragndroppager.DND.IDNDPager.OnChangeLocationListener
import com.matvappstudio.obdapp.dragndroppager.DND.IDNDPager.SettingsPreference
import java.util.Date

/**
 * A simple [Fragment] subclass.
 */
class FPage : Fragment {
    protected var item_list: List<DNDItem> = ArrayList()
    protected var swipe_buffer = 300
    protected var rl_grid: RelativeLayout? = null
    protected var auto_swipe: AutoSwipe? = null
    protected var left_bound: View? = null
    protected var right_bound: View? = null
//    protected var topBound: View? = null
//    private var imageTrash: View? = null


    var deleteView: View? = null

    /**
     * get the current pager of the Fragment
     *
     * @return
     */
    lateinit var pager: DNDPager
    protected var page_num = -1
    protected var post_action: IDNDPager.ActionEvent? = null
    protected lateinit var settingsPreference: SettingsPreference
    protected var event: IDNDPager.ItemView? = null
    protected var group_id = ""
    protected var row_num = -1
    protected var col_num = -1
    protected var on_change_location: OnChangeLocationListener? = null
    protected var button_pre_init: OnButtonPreInit? = null

    constructor(
        page_num: Int,
        auto_swipe: AutoSwipe?,
        row_num: Int,
        col_num: Int,
        group_id: String,
        settingsPreference: SettingsPreference
    ) {
        this.auto_swipe = auto_swipe
        this.page_num = page_num
        this.settingsPreference = settingsPreference
        this.group_id = group_id
        this.row_num = row_num
        this.col_num = col_num
    }

    /**
     * empty constructor is required when switching orientation
     */
    constructor()

    /**
     * modify the button before rendering to layout
     *
     * @param button_pre_init - called on generateButton() method
     */
    fun setOnButtonPreInit(button_pre_init: OnButtonPreInit?) {
        this.button_pre_init = button_pre_init
    }

    /**
     * define the general customize fragment to all buttons inside the layout.
     *
     * @param event
     */
    fun setCustomizeFragment(event: IDNDPager.ItemView?) {
        this.event = event
    }

    private var dragListener = { view: DNDView, event: DragEvent -> }
    fun setOnDragListener(listener: (DNDView, DragEvent) -> Unit) {
        this.dragListener = listener
    }


    /**
     * set the group of DNDItems to be applied on DNDPager
     *
     * @param item_list
     */
    fun setItemList(item_list: List<DNDItem>) {
        this.item_list = item_list
    }

    fun getItemList() = item_list

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_page, container, false)
        rl_grid = view.findViewById(R.id.rl_grid)
        left_bound = view.findViewById(R.id.left_bound)
        right_bound = view.findViewById(R.id.right_bound)
//        topBound = view.findViewById(R.id.top_bound)
//        imageTrash = view.findViewById(R.id.img_trash)
        init()
        return view
    }

    private fun init() {
        left_bound!!.setOnDragListener { view: View?, dragEvent: DragEvent ->
            if (DragEvent.ACTION_DRAG_ENTERED == dragEvent.action && recent_swipe + swipe_buffer < Date().time) {
                recent_swipe = Date().time
                auto_swipe!!.onSwipeLeft()
            }
            true
        }
        right_bound!!.setOnDragListener { view: View?, dragEvent: DragEvent ->
            if (DragEvent.ACTION_DRAG_ENTERED == dragEvent.action && recent_swipe + swipe_buffer < Date().time) {
                recent_swipe = Date().time

//                val windowManager = requireContext().getSystemService(Context.WINDOW_SERVICE) as WindowManager
//
//                windowManager.addView(LayoutInflater.from(context).inflate(R.layout.test_view, null),
//                    WindowManager.LayoutParams(
//                        WindowManager.LayoutParams.WRAP_CONTENT,
//                        WindowManager.LayoutParams.WRAP_CONTENT,
//                        WindowManager.LayoutParams.TYPE_APPLICATION,
//                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
//                        PixelFormat.TRANSLUCENT
//                    ))


                auto_swipe!!.onSwipeRight()
            }
            true
        }

//        var playing = false
//        deleteView?.setOnDragListener { view: View, dragEvent: DragEvent ->
//
//            true
//        }

        deleteView?.visibility = View.GONE
        pager = DNDPager(rl_grid!!, row_num, col_num, group_id, requireContext())
        pager.pageNum = page_num
        pager.setIsEditable(settingsPreference)
        pager.setOnChangeLocationListener(on_change_location!!)
        pager.setOnButtonPreInit(button_pre_init)
        pager.setonDragEventChanged { event ->
            pager.lastDraggableView?.let { view ->
                dragListener(view, event)
            }

//            if (event.action == DragEvent.ACTION_DRAG_STARTED) {
//                deleteView?.visibility = View.VISIBLE
//            } else if (event.action == DragEvent.ACTION_DRAG_ENDED) {
//                deleteView?.visibility = View.GONE
//            }
        }


//        pager.setOnCustomize(new IDNDPager.ItemView() {
//            @Override
//            public void onCustomize(DNDPager pager, View view) {
//                Log.d(TAG, "onCustomize: is nulll");
//                if(event == null){
//
//                    DNDView btn = (DNDView) view;
//                    FCustomizePanel
//                            .getInstance(btn)
//                            .show(getActivity().getSupportFragmentManager(),"customized");
//                }else {
//                    event.onCustomize(pager,view);
//                }
//            }
//        });
        pager.render {
            pager.addButtonToLayout(item_list)
            if (post_action != null) {
                post_action!!.onExecute()
            }
        }
    }

    /**
     * callback when draggable view's location is change or moved to another layout
     *
     * @param event
     */
    fun setOnChangeLocationListener(event: OnChangeLocationListener?) {
        on_change_location = event
    }

    /**
     * execute after all views are rendered in DNDPager
     *
     * @param post_action
     */
    fun setPostAction(post_action: IDNDPager.ActionEvent?) {
        this.post_action = post_action
    }

    companion object {
        const val TAG = "FPAGE"
        protected var recent_swipe = Date().time
    }
}