package com.matvappstudio.brrrum.utils

import android.app.Activity
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.annotation.MainThread
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelLazy
import androidx.lifecycle.ViewModelProvider

fun Activity.makeStatusBarTransparent() {
    WindowCompat.setDecorFitsSystemWindows(window, false)
    window.statusBarColor = Color.TRANSPARENT
    window.navigationBarColor = Color.TRANSPARENT
}

fun Activity.changeStatusBarContrastStyle(lightIcons: Boolean) {
    WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = !lightIcons
}

fun Activity.getStatusBarHeight(): Int {
    val statusBarHeightId = resources.getIdentifier("status_bar_height", "dimen", "android")
    val dps = resources.getDimensionPixelSize(statusBarHeightId).pxToDp
    return if (dps > 24)
        resources.getDimensionPixelSize(statusBarHeightId) - 20.dpToPx
    else
        resources.getDimensionPixelSize(statusBarHeightId)
}

fun Activity.getNavigationBarHeight(): Int {
    val resourceId: Int = resources.getIdentifier("navigation_bar_height", "dimen", "android")
    return if (resourceId > 0) {
        resources.getDimensionPixelSize(resourceId)
    } else 0
}

fun View.setMarginTop(marginTop: Int) {
    val params = this.layoutParams as ViewGroup.MarginLayoutParams
    params.setMargins(
        params.leftMargin,
        marginTop,
        params.rightMargin,
        params.bottomMargin
    )
    this.layoutParams = params
}

fun View.setMarginEnd(end: Int) {
    val params = this.layoutParams as ViewGroup.MarginLayoutParams
    params.setMargins(
        params.leftMargin,
        params.topMargin,
        end,
        params.bottomMargin,
    )
    this.layoutParams = params
}

fun View.setMarginBottom(marginBottom: Int) {
    val params = this.layoutParams as ViewGroup.MarginLayoutParams
    params.setMargins(
        params.leftMargin,
        params.topMargin,
        params.rightMargin,
        marginBottom
    )
    this.layoutParams = params
}

@MainThread
inline fun <reified VM : ViewModel> ComponentActivity.viewModels(
    noinline factoryProducer: (() -> ViewModelProvider.Factory)? = null
): Lazy<VM> {
    val factoryPromise = factoryProducer ?: {
        val application = application ?: throw IllegalArgumentException(
            "ViewModel can be accessed only when Activity is attached"
        )
        ViewModelProvider.AndroidViewModelFactory.getInstance(application)
    }

    return ViewModelLazy(VM::class, { viewModelStore }, factoryPromise)
}