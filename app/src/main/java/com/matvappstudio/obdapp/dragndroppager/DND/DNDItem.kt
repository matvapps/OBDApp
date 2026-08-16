package com.matvappstudio.obdapp.dragndroppager.DND

import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType

/**
 * the DNDItem class is only a template used for creating views inside a DNDPager.
 */
class DNDItem(
    var itemId: Long,
    var title: String,
    var cell_height_ratio: Int,
    var cell_width_ratio: Int,
    var x: Int,
    var y: Int,
    var deviceType: DeviceType?,
    @JvmField var page_num: Int,
    var deviceId: String,
    var unit: String
) {
    var view: DNDView? = null

    @JvmField
    var is_added = false

    fun setValue(pid: String, value: Float) {
        view?.setValue(pid, value)
    }

    fun reset() {
        view?.reset()
    }

//    fun setUnit(unit: String?) {
//        view?.unit = unit ?: ""
//    }

    fun validateProperties() {
        if (is_added && view != null) {
            itemId = view!!.itemId
            cell_height_ratio = view!!.cellHeightRatio
            cell_width_ratio = view!!.cellWidthRatio
            x = view!!.positionX
            y = view!!.positionY
            page_num = view!!.lastPager.pageNum

            deviceId = view!!.deviceId
            deviceType = view!!.deviceType
            unit = view!!.unit
            title = view!!.title
        }
    }


}