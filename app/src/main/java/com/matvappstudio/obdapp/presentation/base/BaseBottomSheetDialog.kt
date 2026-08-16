package com.matvappstudio.obdapp.presentation.base

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.AnimatedVectorDrawable
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewTreeObserver
import android.view.Window
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentManager
import androidx.viewbinding.ViewBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.databinding.DialogBaseBottomSheetBinding
import com.matvappstudio.obdapp.utils.dpToPx
import com.matvappstudio.obdapp.utils.viewLifecycle
import kotlinx.coroutines.MainScope

abstract class BaseBottomSheetDialog<VB : ViewBinding> : BottomSheetDialogFragment() {

    protected lateinit var behavior: BottomSheetBehavior<View>
    protected var rootBinding: DialogBaseBottomSheetBinding by viewLifecycle()
    protected var binding: VB by viewLifecycle()
    private lateinit var mDialog: Dialog

    abstract fun getViewBinding(): VB
    abstract fun getDialogTag(): String?
    open fun useDim(): Boolean = false

    abstract fun setUp()

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        mDialog = dialog

        val view = View.inflate(requireContext(), R.layout.dialog_base_bottom_sheet, null)
//        val rootView = LayoutInflater.from(context)
//            .inflate(getLayoutResId(), null, false)

        rootBinding = DialogBaseBottomSheetBinding.bind(view)
        binding = getViewBinding()
        rootBinding.container.addView(binding.root)

        mDialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        mDialog.setContentView(view)
        mDialog.window?.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)


        if (!useDim()) {
            mDialog.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            mDialog.window?.setDimAmount(0f)
        }

        setStatusBarColorIfPossible(Color.WHITE)

        mDialog.window?.setBackgroundDrawable(
            ColorDrawable(
                Color.TRANSPARENT
            )
        )

        val animation = (rootBinding.lineExpand.background as AnimatedVectorDrawable)
        animation.reset()

        behavior = BottomSheetBehavior.from(view.parent as View)
        behavior.peekHeight = 300.dpToPx
        behavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                if (newState == BottomSheetBehavior.STATE_EXPANDED) {
//                    setStatusBarColorIfPossible(Color.WHITE)
                    (rootBinding.parent as View).setBackgroundColor(Color.parseColor("#FF2C3735"))
                    val animation = (rootBinding.lineExpand.background as AnimatedVectorDrawable)
                    animation.start()
//                    rootBinding.lineExpand.postDelayed({
//                        rootBinding.lineExpand.setBackgroundResource(R.drawable.ellipse_smooth_anim_reverse)
//                    }, 1000)

                } else {
                    val animation = (rootBinding.lineExpand.background as AnimatedVectorDrawable)
                    animation.reset()
//                    setStatusBarColorIfPossible(Color.TRANSPARENT)
                    (rootBinding.parent as View).background = ContextCompat.getDrawable(
                        requireContext(),
                        R.drawable.bg_base_bottom_sheet
                    )
//                    val animation = (rootBinding.lineExpand.background as AnimatedVectorDrawable)
//                    animation.start()
//                    rootBinding.lineExpand.postDelayed({
//                        rootBinding.lineExpand.setBackgroundResource(R.drawable.ellipse_smooth_anim)
//                    }, 1000)
                }
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {

            }
        })

        view.viewTreeObserver.addOnGlobalLayoutListener(object :
            ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                view.viewTreeObserver.removeOnGlobalLayoutListener(this)
                behavior.state = BottomSheetBehavior.STATE_COLLAPSED
                val bottomSheet =
                    dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet) as FrameLayout?
                val newHeight = activity?.window?.decorView?.measuredHeight
                val viewGroupLayoutParams = bottomSheet?.layoutParams
                viewGroupLayoutParams?.height = newHeight ?: 0
                bottomSheet?.layoutParams = viewGroupLayoutParams
            }
        })

        setUp()
        return mDialog
    }

    override fun dismissAllowingStateLoss() {
        rootBinding.root.postDelayed({ super.dismissAllowingStateLoss() }, 300)
    }

    protected fun setStatusBarColorIfPossible(color: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            mDialog.window!!.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            mDialog.window!!.statusBarColor = color
        }
    }

    override fun onActivityCreated(arg0: Bundle?) {
        super.onActivityCreated(arg0)
        dialog?.window?.attributes?.windowAnimations = R.style.AppBottomSheetDialogTheme
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.AppBottomSheetDialogTheme)
    }

    fun showWithDelay(fragmentManager: FragmentManager, delay: Long) {
        Handler(Looper.getMainLooper()).postDelayed({
            show(fragmentManager)
        }, delay)
    }

    fun show(fragmentManager: FragmentManager) {
        super.show(fragmentManager, getDialogTag())
    }

}