package com.matvappstudio.obdapp.utils

import android.content.Context

class ResourceManager(private val context: Context) : IResourceManager {
    override fun getString(resId: Int): String = context.getString(resId)
    override fun getString(resId: Int, vararg formatArgs: Any): String = context.getString(resId, *formatArgs)
}
