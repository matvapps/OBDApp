package com.matvappstudio.obdapp.presentation.base

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.viewbinding.ViewBinding
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.databinding.ActivityBaseBinding
import com.matvappstudio.obdapp.utils.changeStatusBarContrastStyle
import com.matvappstudio.obdapp.utils.makeStatusBarTransparent
import com.matvappstudio.obdapp.utils.makeVisible
import com.matvappstudio.obdapp.utils.makeVisibleOrGone
import com.matvappstudio.obdapp.utils.makeVisibleOrInvisible
import com.matvappstudio.obdapp.utils.viewBinding
import timber.log.Timber


abstract class BaseActivity<VB : ViewBinding> : AppCompatActivity() {

    val baseBinding by viewBinding(ActivityBaseBinding::inflate)
    protected lateinit var binding: VB
    protected val handler = Handler(Looper.getMainLooper())

    protected fun setTitle(title: String) {
        baseBinding.toolbar.txtvTitle.text = title
    }

    val btnAction: ImageView
        get() = baseBinding.toolbar.btnAction

    val btnAction2: ImageView
        get() = baseBinding.toolbar.btnAction2

    abstract fun showActionBtn(): Boolean
    abstract fun withGoBack(): Boolean
    abstract fun useToolbar(): Boolean
    abstract fun getViewBinding(): VB

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycle.addObserver(ActivityObserver(this::class.simpleName ?: ""))

        makeStatusBarTransparent()
        changeStatusBarContrastStyle(true)

        setContentView(baseBinding.root)

        binding = getViewBinding()

        baseBinding.apply {
            toolbar.root.makeVisibleOrGone(useToolbar())
            container.addView(binding.root)

            toolbar.btnAction.makeVisibleOrInvisible(showActionBtn())

            if (withGoBack()) {
                toolbar.btnMain.setImageResource(R.drawable.ic_btn_back)
                toolbar.btnMain.makeVisible()
                toolbar.btnMain.setOnClickListener {
                    goBack()
                }
            }
        }

        setUp()
    }


    abstract fun setUp()

    fun goBack() {
        onBackPressedDispatcher.onBackPressed()
    }

    inner class ActivityObserver(val className: String) : DefaultLifecycleObserver {
        override fun onDestroy(owner: LifecycleOwner) {
            Timber.d("$className -> onDestroy()")
        }

        override fun onCreate(owner: LifecycleOwner) {
            Timber.d("$className -> onCreate()")
        }

        override fun onStart(owner: LifecycleOwner) {
            Timber.d("$className -> onStart()")
        }

        override fun onResume(owner: LifecycleOwner) {
            Timber.d("$className -> onResume()")
        }

        override fun onPause(owner: LifecycleOwner) {
            Timber.d("$className -> onPause()")
        }

        override fun onStop(owner: LifecycleOwner) {
            Timber.d("$className -> onStop() ")
        }
    }

}