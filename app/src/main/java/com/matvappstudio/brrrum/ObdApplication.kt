package com.matvappstudio.brrrum

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.matvappstudio.brrrum.di.appModule
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import timber.log.Timber

class ObdApplication: Application() {

    override fun onCreate() {
        super.onCreate()
        android.webkit.WebView.enableSlowWholeDocumentDraw()
        startKoin {
            androidContext(this@ObdApplication)
            modules(appModule)
        }

        val prefs: PrefsRepo = get()
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(prefs.language))

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

    }
}