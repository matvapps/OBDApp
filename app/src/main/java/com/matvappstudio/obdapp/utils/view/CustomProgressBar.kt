package com.matvappstudio.obdapp.utils.view

import android.content.Context
import android.util.AttributeSet
import android.widget.ProgressBar
import com.matvappstudio.obdapp.R

class CustomProgressBar : ProgressBar {

    constructor(context: Context, attrs: AttributeSet?) : super(
        context,
        attrs,
        android.R.attr.progressBarStyleHorizontal
    ) {
        val drawable = ProgressDrawable()

        attrs?.let {
            val a = context.obtainStyledAttributes(it, R.styleable.CustomProgressBar)
            val typeIndex = a.getInt(R.styleable.CustomProgressBar_cpb_type, 1)
            drawable.type = ProgressDrawable.ProgressType.values()[typeIndex]
            drawable.showTitles = a.getBoolean(R.styleable.CustomProgressBar_cpb_with_titles, true)
            a.recycle()
        }

        progressDrawable = drawable
    }
}
