package com.matvappstudio.obdapp.utils.view

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.SystemClock
import android.provider.Settings
import android.text.format.DateFormat
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import java.util.Calendar


class DigitalClock : AppCompatTextView {
    var mCalendar: Calendar = Calendar.getInstance()
    private var mFormatChangeObserver: FormatChangeObserver? = null
    private lateinit var mTicker: Runnable
    private var mHandler: Handler = Handler()
    private var mTickerStopped = false
    var mFormat: String? = null

    constructor(context: Context) : super(context) {
        initClock(context)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        initClock(context)
    }

    private fun initClock(context: Context) {
        if (mCalendar == null) {
            mCalendar = Calendar.getInstance()
        }
        mFormatChangeObserver = FormatChangeObserver()
        getContext().contentResolver.registerContentObserver(
            Settings.System.CONTENT_URI, true, mFormatChangeObserver!!
        )
        setFormat()
    }

    override fun onAttachedToWindow() {
        mTickerStopped = false
        super.onAttachedToWindow()
        /**
         * requests a tick on the next hard-second boundary
         */
        mTicker = Runnable {
            if (mTickerStopped) return@Runnable
            mCalendar.setTimeInMillis(System.currentTimeMillis())
            setText(DateFormat.format(mFormat, mCalendar))
            invalidate()
            val now = SystemClock.uptimeMillis()
            val next = now + (1000 - now % 1000)
            mHandler.postAtTime(mTicker, next)
        }
        mTicker.run()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        mTickerStopped = true
    }

    private fun setFormat() {
        mFormat = m24
    }

    private inner class FormatChangeObserver : ContentObserver(Handler()) {
        override fun onChange(selfChange: Boolean) {
            setFormat()
        }
    }

    companion object {
        private const val m24 = "k:mm"
    }
}