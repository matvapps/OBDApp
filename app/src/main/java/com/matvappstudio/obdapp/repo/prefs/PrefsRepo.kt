package com.matvappstudio.obdapp.repo.prefs

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences

class PrefsRepo constructor(val context: Context) {

    companion object {
        const val PREFERENCES_NAME = "itms_prefs"

        const val PREFS_FIRST_LAUNCH = "key_first_launch"
        const val PREFS_REMIND_BETA ="key_dont_remind_beta"


//        // For Singleton instantiation
//        @Volatile
//        private var instance: PrefsRepo? = null

//        fun getInstance(context: Application) =
//            instance ?: synchronized(this) {
//                instance
//                    ?: PrefsRepo(context).also { instance = it }
//            }
    }

    var prefs: SharedPreferences =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)


    var isFirstLaunch: Boolean
        get() = prefs.getBoolean(PREFS_FIRST_LAUNCH, true)
        set(value) = prefs.edit().putBoolean(PREFS_FIRST_LAUNCH, value).apply()


    var isShowBetaDialog: Boolean
        get() = prefs.getBoolean(PREFS_REMIND_BETA, true)
        set(value) = prefs.edit().putBoolean(PREFS_REMIND_BETA, value).apply()

    fun logout() {
        prefs.edit().clear().apply()
        val intent = Intent("logout")
        intent.setPackage(context.packageName)
        intent.putExtra("LOGOUT", true)
        context.sendBroadcast(intent)
    }

}