package com.matvappstudio.obdapp.data.util

import android.content.Context
import android.content.res.Configuration
import com.matvappstudio.obdapp.domain.util.IResourceManager
import com.matvappstudio.obdapp.data.local.prefs.PrefsRepo
import java.util.Locale

class ResourceManager(
    private val context: Context,
    private val prefs: PrefsRepo
) : IResourceManager {
    
    private fun getLocalizedContext(): Context {
        val lang = prefs.language
        val locale = Locale(lang)
        Locale.setDefault(locale)
        
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        
        return context.createConfigurationContext(config)
    }

    override fun getString(resId: Int): String = 
        getLocalizedContext().getString(resId)
        
    override fun getString(resId: Int, vararg formatArgs: Any): String = 
        getLocalizedContext().getString(resId, *formatArgs)
}
