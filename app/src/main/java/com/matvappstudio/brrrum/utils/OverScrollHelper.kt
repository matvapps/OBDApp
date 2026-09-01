package com.matvappstudio.brrrum.utils

import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager.widget.ViewPager
import me.everything.android.ui.overscroll.OverScrollDecoratorHelper

object OverScrollHelper {

    fun RecyclerView.setUpOverScroll(orientation: Int = OverScrollDecoratorHelper.ORIENTATION_VERTICAL) {
        OverScrollDecoratorHelper.setUpOverScroll(this, orientation)
    }

    fun ViewPager.setUpOverScroll() {
        OverScrollDecoratorHelper.setUpOverScroll(this)
    }

}