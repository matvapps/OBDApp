package com.matvappstudio.obdapp.presentation.connect

import android.content.Context
import android.content.Intent
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.databinding.ActivityConnectBinding
import com.matvappstudio.obdapp.presentation.base.BaseNavigationActivity

fun Context.startConnectActivity() {
    startActivity(Intent(this, ConnectActivity::class.java))
}

class ConnectActivity : BaseNavigationActivity<ActivityConnectBinding>() {
    override fun getViewBinding() = ActivityConnectBinding.inflate(layoutInflater)
    override fun getNavigationRes() = R.navigation.nav_connect
    override fun showBluetoothBtn() = false
    override fun withGoBack() = true
    override fun useToolbar() = true

    override fun setUp() {
        setTitle(getString(R.string.title_connection))
    }



}