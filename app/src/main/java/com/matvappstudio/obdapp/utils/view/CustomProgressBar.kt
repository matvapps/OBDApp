package com.matvappstudio.obdapp.utils.view

import android.content.Context
import android.util.AttributeSet
import android.widget.ProgressBar

class CustomProgressBar : ProgressBar {

    constructor(context: Context, attrs: AttributeSet?) : super(
        context,
        attrs,
        android.R.attr.progressBarStyleHorizontal
    ) {
        progressDrawable = ProgressDrawable()

    }


}