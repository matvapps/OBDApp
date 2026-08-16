package com.matvappstudio.obdapp.presentation.base

import android.os.Bundle
import androidx.annotation.NavigationRes
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.viewbinding.ViewBinding
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.databinding.ActivityBaseNavigationBinding
import com.matvappstudio.obdapp.utils.hideKeyboard
import com.matvappstudio.obdapp.utils.viewBinding
import timber.log.Timber

abstract class BaseNavigationActivity<VB : ViewBinding> : BaseActivity<VB>() {

    protected var backPressedListener: OnBackPressedListener? = null
    protected lateinit var navController: NavController

    private val navigationBinding by viewBinding(ActivityBaseNavigationBinding::inflate)

//    protected lateinit var navHostFragment: NavHostFragment

    @NavigationRes
    abstract fun getNavigationRes(): Int


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        baseBinding.container.addView(navigationBinding.root)

        getNavigationRes().let { navRes ->
            val navHostFragment =
                supportFragmentManager.findFragmentById(R.id.nav_host_fragment_container) as NavHostFragment
            navController = navHostFragment.navController
            navController.setGraph(navRes)

//            startDestinationId()?.let { id ->
//                val graph = navController.graph
//                graph.setStartDestination(id)
//                navController.graph = graph
//            }
        }
    }


    override fun onBackPressed() {
        Timber.d("onBackPressed listener=null: ${backPressedListener == null}")
        if (backPressedListener != null) {
            backPressedListener?.onBackPressed()
        } else {
            if (!this::navController.isInitialized) {
                handler.postDelayed({
                    onBackPressedDispatcher.onBackPressed()
                }, 500)
                return
            } else {
                hideKeyboard()
                if (navController.navigateUp().not()) super.onBackPressed()
            }
        }
    }

    interface OnBackPressedListener {
        fun onBackPressed()
    }

}
