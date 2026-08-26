package com.matvappstudio.obdapp.presentation.base

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.FrameLayout
import android.widget.RelativeLayout
import androidx.annotation.CallSuper
import androidx.annotation.LayoutRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.viewbinding.ViewBinding
import com.github.florent37.viewanimator.ViewAnimator
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.databinding.DialogBaseBlurBinding
import com.matvappstudio.obdapp.utils.makeVisible
import com.matvappstudio.obdapp.utils.makeVisibleOrGone
import com.matvappstudio.obdapp.utils.makeVisibleOrInvisible
import com.matvappstudio.obdapp.utils.viewLifecycle


abstract class BaseDialog<VB : ViewBinding> : DialogFragment() {
    var baseActivity: AppCompatActivity? = null
        private set

    private lateinit var mDialog: Dialog
    var rootBinding: DialogBaseBlurBinding by viewLifecycle()
    var binding: VB by viewLifecycle()

    abstract fun getDialogTag(): String?

    @LayoutRes
    abstract fun getLayoutResId(): Int
    abstract fun hasBlur(): Boolean
    open fun hasDim(): Boolean = false
    abstract fun getViewBinding(view: View): VB
    open fun isBottomDialog() = false

    @CallSuper
    protected open fun setUp(view: View) {
//        Blurry.with(requireContext())
//            .radius(4)
//            .sampling(4)
//            .color(ContextCompat.getColor(requireContext(), R.color.blur_bg))
//            .async()
//            .from(takeScreenShot(requireActivity()))
//            .into(rootBinding.imageView)

        if (!isBottomDialog())
            ViewAnimator
                .animate(rootBinding.container)
                .scale(0.5f, 1f)
                .fadeIn()
                .interpolator(AccelerateDecelerateInterpolator())
                .duration(300)
                .start()

        if (hasBlur())
            ViewAnimator
                .animate(rootBinding.imageView)
                .fadeIn()
                .interpolator(AccelerateDecelerateInterpolator())
                .duration(600)
                .onStart { rootBinding.imageView.makeVisible() }
                .start()

        if (hasDim())
            ViewAnimator
                .animate(rootBinding.dimImageView)
                .fadeIn()
                .interpolator(AccelerateDecelerateInterpolator())
                .duration(600)
                .onStart { rootBinding.dimImageView.makeVisible() }
                .start()


        rootBinding.dimImageView.setOnClickListener { dismissDialog() }
        rootBinding.imageView.setOnClickListener {
            dismissDialog()
        }
        rootBinding.container.setOnClickListener { }

        dialog!!.setOnKeyListener { _, keyCode, _ ->
            if (keyCode == KeyEvent.KEYCODE_BACK) {
                dismissDialog()
                true
            } else false
        }

    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        rootBinding = DialogBaseBlurBinding.inflate(inflater, container, false)
        rootBinding.imageView.makeVisibleOrInvisible(hasBlur())
        rootBinding.dimImageView.makeVisibleOrGone(hasDim())
        return rootBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val contentView = LayoutInflater.from(context)
            .inflate(getLayoutResId(), null, false)

        val frameLayout = FrameLayout(requireContext())

        rootBinding.container.addView(frameLayout)
        frameLayout.addView(contentView)
        rootBinding.imageView.makeVisibleOrInvisible(hasBlur())
        binding = getViewBinding(contentView)
        setUp(contentView)
    }

    open fun dismissDialog() {
        when {
            hasBlur() -> {
                val colorFrom = ContextCompat.getColor(requireContext(), R.color.blur_bg)
                val colorTo = ContextCompat.getColor(requireContext(), R.color.blur_bg)
                val colorAnimation =
                    ValueAnimator.ofObject(ArgbEvaluator(), colorFrom, colorTo)
                colorAnimation.duration = 340
                colorAnimation.interpolator = AccelerateDecelerateInterpolator()
                colorAnimation.addUpdateListener { animator -> setStatusBarColorIfPossible(animator.animatedValue as Int) }

                ViewAnimator
                    .animate(rootBinding.imageView)
                    .fadeOut()
                    .interpolator(AccelerateDecelerateInterpolator())
                    .duration(400)

                    .andAnimate(rootBinding.container)
                    .interpolator(AccelerateDecelerateInterpolator())
                    .scale(1f, 0.5f)
                    .fadeOut()
                    .duration(400)
                    .onStop { dismissAllowingStateLoss() }
                    .start()
                colorAnimation.start()
            }
            hasDim() -> {
                val colorFrom = ContextCompat.getColor(requireContext(), R.color.blur_bg)
                val colorTo = ContextCompat.getColor(requireContext(), R.color.blur_bg)
                val colorAnimation =
                    ValueAnimator.ofObject(ArgbEvaluator(), colorFrom, colorTo)
                colorAnimation.duration = 340
                colorAnimation.interpolator = AccelerateDecelerateInterpolator()
                colorAnimation.addUpdateListener { animator -> setStatusBarColorIfPossible(animator.animatedValue as Int) }

                ViewAnimator
                    .animate(rootBinding.dimImageView)
                    .fadeOut()
                    .interpolator(AccelerateDecelerateInterpolator())
                    .duration(400)

                    .andAnimate(rootBinding.container)
                    .interpolator(AccelerateDecelerateInterpolator())
                    .scale(1f, 0.5f)
                    .fadeOut()
                    .duration(400)
                    .onStop { dismissAllowingStateLoss() }
                    .start()
                colorAnimation.start()
            }
            else -> {
                dismissAllowingStateLoss()
            }
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        // the content
        val root = RelativeLayout(activity)
        root.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        // creating the fullscreen dialog
        mDialog = Dialog(requireContext(), android.R.style.Theme_Translucent_NoTitleBar)
        mDialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        mDialog.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        mDialog.window?.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        mDialog.window?.navigationBarColor = Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            mDialog.window?.navigationBarDividerColor = Color.TRANSPARENT
        }
        mDialog.window?.setDimAmount(0f)
        mDialog.setContentView(root)

        if (mDialog.window != null) {
            WindowCompat.setDecorFitsSystemWindows(mDialog.window!!, false)
            mDialog.window!!.setBackgroundDrawable(
                ColorDrawable(
                    Color.TRANSPARENT
                )
            )

            if (hasBlur() || hasDim()) {
                val colorFrom = ContextCompat.getColor(requireContext(), R.color.blur_bg)
                val colorTo = ContextCompat.getColor(requireContext(), R.color.blur_bg)
                val colorAnimation =
                    ValueAnimator.ofObject(ArgbEvaluator(), colorFrom, colorTo)
                colorAnimation.duration = 600
                colorAnimation.interpolator = AccelerateDecelerateInterpolator()
                colorAnimation.addUpdateListener { animator -> setStatusBarColorIfPossible(animator.animatedValue as Int) }
                colorAnimation.start()
            } else {
//                setStatusBarColorIfPossible(
//                    ContextCompat.getColor(
//                        requireContext(),
//                        R.color.white
//                    )
//                )


            }
            mDialog.window!!.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        mDialog.setCanceledOnTouchOutside(false)
        return mDialog
    }

    protected fun setStatusBarColorIfPossible(color: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            mDialog.window!!.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            mDialog.window!!.statusBarColor = color
        }
    }

    fun showWithDelay(fragmentManager: FragmentManager, delay: Long) {
        Handler(Looper.getMainLooper()).postDelayed({
            show(fragmentManager)
        }, delay)
    }

    fun show(supportFragmentManager: FragmentManager) {
        show(supportFragmentManager, getDialogTag())
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is AppCompatActivity) {
            baseActivity = context
        }
    }

//    @OnLifecycleEvent(Lifecycle.Event.ON_DESTROY)
//    override fun onDestroy() {
//        super.onDestroy()
////        dispatch(Lifecycle.Event.ON_DESTROY);
//    }

//    private fun dispatch(event: Lifecycle.Event) {
//        val activity: Activity? = activity
//        if (activity is LifecycleRegistryOwner) {
//            (activity as LifecycleRegistryOwner?)?.lifecycle?.handleLifecycleEvent(event)
//            return
//        }
//        if (activity is LifecycleOwner) {
//            val lifecycle: Lifecycle = (activity as LifecycleOwner?)!!.lifecycle
//            if (lifecycle is LifecycleRegistry) {
//                lifecycle.handleLifecycleEvent(event)
//            }
//        }
//    }

    override fun onDetach() {
        baseActivity = null
        super.onDetach()
    }

    override fun getDialog(): Dialog? {
        return mDialog
    }
}