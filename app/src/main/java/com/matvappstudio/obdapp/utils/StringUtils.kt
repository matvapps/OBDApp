package com.matvappstudio.obdapp.utils

import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StrikethroughSpan
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
import android.view.View
import androidx.core.text.getSpans


fun CharSequence.addClickableSpan(string: CharSequence, click: () -> Unit): CharSequence {
    val ssb = SpannableStringBuilder(this)
    if (this.contains(string))
        ssb.setSpan(
            object : ClickableSpan() {
                override fun onClick(p0: View) {
                    click.invoke()
                }
            },
            this.indexOf(string.toString()),
            this.indexOf(string.toString()) + string.length,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )

    return ssb
}

fun CharSequence.addColorSpan(string: CharSequence, color: Int): CharSequence {
    val ssb = SpannableStringBuilder(this)
    if (this.contains(string))
        ssb.setSpan(
            ForegroundColorSpan(color),
            this.indexOf(string.toString()),
            this.indexOf(string.toString()) + string.length,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )

    return ssb
}

fun CharSequence.addBoldSpan(string: CharSequence): CharSequence {
    val ssb = SpannableStringBuilder(this)
    if (this.contains(string))
        ssb.setSpan(
            StyleSpan(Typeface.BOLD),
            this.indexOf(string.toString()),
            this.indexOf(string.toString()) + string.length,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )

    return ssb
}

fun CharSequence.addStrikeThroughSpan(string: CharSequence): CharSequence {
    val ssb = SpannableStringBuilder(this)
    if (this.contains(string))
        ssb.setSpan(
            StrikethroughSpan(),
            this.indexOf(string.toString()),
            this.indexOf(string.toString()) + string.length,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )

    return ssb
}

fun CharSequence.addUnderLineSpan(string: CharSequence): CharSequence {
    val ssb = SpannableStringBuilder(this)
    if (this.contains(string))
        ssb.setSpan(
            UnderlineSpan(),
            this.indexOf(string.toString()),
            this.indexOf(string.toString()) + string.length,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )

    return ssb
}

fun CharSequence.toUnderLineSpan(): CharSequence {
    return this.addUnderLineSpan(this)
}

fun CharSequence.toStrikeThroughSpan(): CharSequence {
    return this.addStrikeThroughSpan(this)
}

fun CharSequence.toColorSpan(color: Int): CharSequence {
    return this.addColorSpan(this, color)
}

fun CharSequence.clearSpans(): CharSequence {
    val ssb = SpannableStringBuilder(this)
    ssb.getSpans<Any>().forEach {
        ssb.removeSpan(it)
    }

    return ssb
}


fun bytesToHexString(inarray: ByteArray): String {
    var i: Int
    var `in`: Int
    val hex =
        arrayOf("0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "A", "B", "C", "D", "E", "F")
    var out = ""
    var j = 0
    while (j < inarray.size) {
        `in` = inarray[j].toInt() and 0xff
        i = `in` shr 4 and 0x0f
        out += hex[i]
        i = `in` and 0x0f
        out += hex[i]
        ++j
    }
    return out
}
