package com.matvappstudio.brrrum

import android.app.Application
import android.webkit.WebView
import com.google.android.gms.ads.MobileAds
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.di.initKoin
import com.matvappstudio.brrrum.presentation.components.ads.ActivityLifecycleTracker
import com.matvappstudio.brrrum.shared.BuildConfig
import com.matvappstudio.brrrum.utils.ConditionalAntilog
import com.matvappstudio.brrrum.utils.PlatformUtils
import io.github.aakira.napier.Napier
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import timber.log.Timber

class ObdApplication: Application() {
    override fun onCreate() {
        super.onCreate()
        WebView.enableSlowWholeDocumentDraw()
        
        if (BuildConfig.DEBUG) {
            Napier.base(ConditionalAntilog())
            Timber.plant(Timber.DebugTree())
        }

        initKoin {
            androidContext(this@ObdApplication)
        }

        MobileAds.initialize(this) {}
        ActivityLifecycleTracker.register(this)

        // Initialize language
        val prefs: PrefsRepo = get()
        PlatformUtils.setLocale(prefs.language)
    }
}
