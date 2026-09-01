package com.matvappstudio.brrrum.utils

import android.app.Activity
import android.content.Context
import android.os.IBinder
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager


fun Activity.showKeyboardFor(view: View) {
    if (view.requestFocus()) {
        val imm =
            getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager?
        val isShowing = imm!!.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT)
        if (!isShowing) window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
    }
}

fun Context.hideKeyboard() {
    (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).toggleSoftInput(0, 0)
}

fun Activity.showKeyboard() {
    val imm = this.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    imm.toggleSoftInput(InputMethodManager.SHOW_IMPLICIT, InputMethodManager.HIDE_IMPLICIT_ONLY)
}

fun Activity.hideKeyboard() {
    val view = this.currentFocus
    if (view != null) {
        hideKeyboard(view.windowToken)
    }
}

private fun Activity.hideKeyboard(windowToken: IBinder?) {
    val inputManager = this.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    inputManager.hideSoftInputFromWindow(windowToken, InputMethodManager.HIDE_NOT_ALWAYS)
}