package com.matvappstudio.brrrum.presentation.connect

import android.content.Context
import android.content.Intent
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.databinding.ActivityConnectBinding
import com.matvappstudio.brrrum.presentation.base.BaseNavigationActivity

fun Context.startConnectActivity() {
    startActivity(Intent(this, ConnectActivity::class.java))
}

class ConnectActivity : BaseNavigationActivity<ActivityConnectBinding>() {
    override fun getViewBinding() = ActivityConnectBinding.inflate(layoutInflater)
    override fun getNavigationRes() = R.navigation.nav_connect
    override fun showActionBtn() = false
    override fun withGoBack() = true
    override fun useToolbar() = true

    override fun setUp() {
        setTitle(getString(R.string.title_connection))
    }



}