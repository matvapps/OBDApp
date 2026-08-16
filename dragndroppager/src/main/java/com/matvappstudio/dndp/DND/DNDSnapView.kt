package com.matvappstudio.obdapp.dragndroppager.DND

import android.content.Context
import android.view.View
import android.widget.RelativeLayout
import com.matvappstudio.obdapp.dragndroppager.DND.IDNDPager.Coordinates

class DNDSnapView(context: Context?) : View(context), Coordinates {
    protected var x = 0
    protected var y = 0
    protected var layout: RelativeLayout? = null
    override fun setPosition(x: Int, y: Int) {
        this.x = x
        this.y = y
    }

    override fun setPosition(coordinates: Coordinates) {
        x = coordinates.positionX
        y = coordinates.positionY
    }

    override fun getPositionX(): Int {
        return x
    }

    override fun getPositionY(): Int {
        return y
    }

    fun getParentLayout(): RelativeLayout {
        return parent as RelativeLayout
    }
}