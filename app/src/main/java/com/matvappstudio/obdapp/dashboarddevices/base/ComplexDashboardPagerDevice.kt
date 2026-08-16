package com.matvappstudio.obdapp.dashboarddevices.base

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType.*


abstract class ComplexDashboardPagerDevice : DashboardPagerDevice {

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)

    @SuppressLint("ClickableViewAccessibility")
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    )

    abstract fun getUsedPids(): List<String>
    override var deviceUnit: String = ""
    override var deviceId: String
        get() = getUsedPids().joinToString("|")
        set(value) {}
}