package com.matvappstudio.obdapp.utils

import androidx.annotation.StringRes

interface IResourceManager {
    fun getString(@StringRes resId: Int): String
    fun getString(@StringRes resId: Int, vararg formatArgs: Any): String
}
