package com.matvappstudio.obdapp.presentation.base

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.fragment.app.Fragment
import com.matvappstudio.obdapp.databinding.FragmentBaseBinding

open class BaseContainerActivity : BaseActivity<FragmentBaseBinding>() {

    companion object {
        private const val EXTRA_FRAGMENT_CLASS = "extra_fragment_class"
        private const val EXTRA_TITLE = "extra_title"
        private const val EXTRA_BUNDLE = "extra_bundle"
        private const val EXTRA_ORIENTATION = "extra_orientation"

        fun start(
            context: Context,
            fragmentClass: Class<out Fragment>,
            title: String = "",
            bundle: Bundle? = null,
            orientation: Int = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        ) {
            val activityClass = if (orientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE || 
                orientation == ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE ||
                orientation == ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE) {
                LandscapeContainerActivity::class.java
            } else {
                BaseContainerActivity::class.java
            }

            val intent = Intent(context, activityClass).apply {
                putExtra(EXTRA_FRAGMENT_CLASS, fragmentClass.name)
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_BUNDLE, bundle)
                putExtra(EXTRA_ORIENTATION, orientation)
            }
            context.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val orientation = intent.getIntExtra(EXTRA_ORIENTATION, ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED)
        if (orientation != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) {
            requestedOrientation = orientation
        }
        super.onCreate(savedInstanceState)
    }

    override fun showActionBtn() = false
    override fun withGoBack() = true
    override fun useToolbar() = true
    override fun getViewBinding() = FragmentBaseBinding.inflate(layoutInflater)

    override fun setUp() {
        val fragmentName = intent.getStringExtra(EXTRA_FRAGMENT_CLASS)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: ""
        val bundle = intent.getBundleExtra(EXTRA_BUNDLE)
        
        if (title.isNotEmpty()) setTitle(title)

        if (fragmentName != null) {
            val fragment = supportFragmentManager.fragmentFactory.instantiate(classLoader, fragmentName).apply {
                arguments = bundle
            }
            supportFragmentManager.beginTransaction()
                .replace(binding.container.id, fragment)
                .commit()
        }
    }
}

fun <T : Fragment> Fragment.startActivityWithFragment(
    fragmentClass: Class<T>,
    title: String = "",
    bundle: Bundle? = null,
    orientation: Int = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
) {
    BaseContainerActivity.start(requireContext(), fragmentClass, title, bundle, orientation)
}

fun <T : Fragment> Context.startActivityWithFragment(
    fragmentClass: Class<T>,
    title: String = "",
    bundle: Bundle? = null,
    orientation: Int = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
) {
    BaseContainerActivity.start(this, fragmentClass, title, bundle, orientation)
}