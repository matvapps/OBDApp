package com.matvappstudio.obdapp.dragndroppager.DND

import android.graphics.Canvas
import android.graphics.Point
import android.view.View

class CustomShadowBuilder(view: View) : View.DragShadowBuilder(view) {

    //1
//    private val shadow = ResourcesCompat.getDrawable(view.context.resources, R.drawable.ic_mask, view.context.theme)


    // 2
    override fun onProvideShadowMetrics(size: Point, touch: Point) {

        val width: Int = view.width
        val height: Int = view.height


        size.set(width, height)
        touch.set(width / 4, height / 4)

    }

    override fun onDrawShadow(canvas: Canvas?) {
        super.onDrawShadow(canvas?.apply {
//            enableZ()
//            rotate(10f)
        } ?: canvas)
    }

//    // 8
//    override fun onDrawShadow(canvas: Canvas) {
//        // 9
//        shadow?.draw(canvas)
//    }
}