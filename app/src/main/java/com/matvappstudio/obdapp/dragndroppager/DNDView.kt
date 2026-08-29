package com.matvappstudio.obdapp.dragndroppager

import android.content.Context
import android.view.MotionEvent
import android.view.ViewGroup
import android.widget.FrameLayout
import com.matvappstudio.obdapp.dashboarddevices.base.DashboardPagerDevice
import com.matvappstudio.obdapp.dashboarddevices.base.DashboardPagerDevice.Companion.getDeviceByType
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType

class DNDView(context: Context?) : FrameLayout(context!!), IDNDPager.Item {
    protected var group_id: String? = null
    protected var pager: DNDPager? = null
    protected var x = 0
    protected var y = 0
    protected var cell_width = 0
    protected var cell_height = 0

    var itemId: Long = 0L


    var unit = ""
        set(value) {
            field = value
            dpDevice?.deviceUnit = unit
        }

    var title = ""
        set(value) {
            field = value
            dpDevice?.title = title
        }


    var deviceId = ""
        set(value) {
            field = value
            dpDevice?.deviceId = deviceId
        }


    var deviceType: DeviceType? = null
        set(value) {
            field = value
            dpDevice = getDeviceByType(context, deviceType!!)
            dpDevice?.deviceId = deviceId
            dpDevice?.title = title
            dpDevice?.deviceUnit = unit
//            dpDevice?.currentValue = this@DNDView.value
            addView(dpDevice)
        }

    fun setValue(pid: String, value: String) {
        dpDevice?.setValue(pid, value)
    }

    fun reset() {
        dpDevice?.reset()
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        if (pager?.isEditable == true && pager?.is_holding == true) {
            return true
        }
        return super.onInterceptTouchEvent(ev)
    }

    var dpDevice: DashboardPagerDevice? = null

    init {
        isFocusable = true
        isFocusableInTouchMode = true
        layoutParams = ViewGroup.LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.MATCH_PARENT
        )

    }

    override fun getCellWidthRatio(): Int {
        return cell_width
    }

    override fun setCellWidthRatio(cell_width: Int) {
        this.cell_width = cell_width
    }

    override fun getCellHeightRatio(): Int {
        return cell_height
    }

    override fun setCellHeightRatio(cell_height: Int) {
        this.cell_height = cell_height
    }


    override fun setLastPager(pager: DNDPager) {
        this.pager = pager
    }

    override fun getLastPager(): DNDPager {
        return pager!!
    }

    override fun getGroupId(): String {
        return group_id!!
    }

    override fun setGroupId(group_id: String) {
        this.group_id = group_id
    }

    override fun setBackgroundColor(color: Int) {
        super.setBackgroundColor(color)
    }


    override fun setPosition(x: Int, y: Int) {
        this.x = x
        this.y = y
    }

    override fun setPosition(coordinates: IDNDPager.Coordinates) {
        x = coordinates.positionX
        y = coordinates.positionY
    }

    override fun getPositionX() = x
    override fun getPositionY() = y


}