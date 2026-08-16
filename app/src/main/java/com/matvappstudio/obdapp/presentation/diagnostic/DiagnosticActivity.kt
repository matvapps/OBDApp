package com.matvappstudio.obdapp.presentation.diagnostic

import android.content.Context
import android.content.Intent
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.databinding.ActivityDiagnosticBinding
import com.matvappstudio.obdapp.presentation.base.BaseNavigationActivity

fun Context.startDiagnosticActivity() {
    startActivity(Intent(this, DiagnosticActivity::class.java))
}

class DiagnosticActivity : BaseNavigationActivity<ActivityDiagnosticBinding>() {
    override fun showBluetoothBtn() = false
    override fun withGoBack() = true
    override fun useToolbar() = true
    override fun getNavigationRes() = R.navigation.nav_diagnostic
    override fun getViewBinding() = ActivityDiagnosticBinding.inflate(layoutInflater)

    override fun setUp() {

    }


}