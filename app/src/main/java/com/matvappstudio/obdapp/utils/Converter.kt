package com.matvappstudio.obdapp.utils

import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType
import com.matvappstudio.obdapp.dragndroppager.DNDItem
import com.matvappstudio.obdapp.domain.model.DashboardDevice

object Converter {

    fun DNDItem.toDashboardDevice() =
        DashboardDevice(
            id = itemId,
            title = title,
            height = cell_height_ratio,
            width = cell_width_ratio,
            positionX = view?.positionX ?: x,
            positionY = view?.positionY ?: y,
            deviceType = deviceType ?: DeviceType.DIGITAL_DEVICE,
            pageNum = view?.lastPager?.pageNum ?: page_num,
            deviceId = deviceId,
            unit = unit
        )

    fun DashboardDevice.toDndItem(isMetric: Boolean = true) =
        DNDItem(
            itemId = id,
            title = title,
            cell_height_ratio = height,
            cell_width_ratio = width,
            x = positionX,
            y = positionY,
            deviceType = deviceType,
            page_num = pageNum,
            deviceId = deviceId,
            unit = PidUtility.getPidObj(deviceId)?.getUnitLabel(isMetric) ?: unit
        )


}