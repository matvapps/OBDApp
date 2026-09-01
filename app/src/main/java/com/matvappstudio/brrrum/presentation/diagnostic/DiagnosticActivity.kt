package com.matvappstudio.brrrum.presentation.diagnostic

import android.content.Context
import android.content.Intent
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.databinding.ActivityDiagnosticBinding
import com.matvappstudio.brrrum.presentation.base.BaseNavigationActivity

fun Context.startDiagnosticActivity() {
    startActivity(Intent(this, DiagnosticActivity::class.java))
}

class DiagnosticActivity : BaseNavigationActivity<ActivityDiagnosticBinding>() {
    override fun showActionBtn() = false
    override fun withGoBack() = true
    override fun useToolbar() = true
    override fun getNavigationRes() = R.navigation.nav_diagnostic
    override fun getViewBinding() = ActivityDiagnosticBinding.inflate(layoutInflater)

    override fun setUp() {

    }


}