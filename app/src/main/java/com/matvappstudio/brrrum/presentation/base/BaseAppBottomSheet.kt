package com.matvappstudio.brrrum.presentation.base

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.AnimatedVectorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.viewbinding.ViewBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.databinding.LayoutBaseBottomSheetStableBinding
import com.matvappstudio.brrrum.utils.dpToPx
import com.matvappstudio.brrrum.utils.getStatusBarHeight
import com.matvappstudio.brrrum.utils.viewLifecycle

abstract class BaseAppBottomSheet<VB : ViewBinding> : DialogFragment() {

    protected var rootBinding: LayoutBaseBottomSheetStableBinding by viewLifecycle()
    protected var binding: VB by viewLifecycle()
    protected lateinit var behavior: BottomSheetBehavior<View>

    abstract fun getViewBinding(): VB
    abstract fun getDialogTag(): String?
    open fun getStandardHeight(): Int = 400.dpToPx

    abstract fun setUp()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NO_FRAME, R.style.AppBottomSheetStableTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.layout_base_bottom_sheet_stable, container, false)
        rootBinding = LayoutBaseBottomSheetStableBinding.bind(view)
        binding = getViewBinding()
        rootBinding.container.addView(binding.root)
        return rootBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupBottomSheet()
        
        rootBinding.touchOutside.setOnClickListener {
            dismissAllowingStateLoss()
        }

        setUp()
    }

    private fun setupBottomSheet() {
        behavior = BottomSheetBehavior.from(rootBinding.designBottomSheet)
        behavior.peekHeight = getStandardHeight()
        
        // Встановлюємо відступ зверху рівним висоті статус-бару
        // Це не дозволить "хендлу" заїхати під системний скрол
        val statusBarHeight = requireActivity().getStatusBarHeight()
        behavior.expandedOffset = statusBarHeight
        behavior.isFitToContents = false
        
        behavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                if (newState == BottomSheetBehavior.STATE_HIDDEN) {
                    dismissAllowingStateLoss()
                }
                
                updateUiForState(newState)
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                // Коли діалог майже доїхав до верху (наприклад, останні 10%), 
                // плавно або швидко змінюємо колір статус-бару
                if (slideOffset > 0.99f) {
                    rootBinding.dividerBackground.setBackgroundColor(Color.parseColor("#FF2C3735"))
//                    setStatusBarColorIfPossible(Color.parseColor("#FF2C3735"))
                } else if (slideOffset < 0.99f) {
                    rootBinding.dividerBackground.setBackgroundColor(Color.TRANSPARENT)

//                    setStatusBarColorIfPossible(Color.TRANSPARENT)
                }
            }
        })
        
        updateUiForState(BottomSheetBehavior.STATE_COLLAPSED)
    }

    private fun updateUiForState(state: Int) {
        if (state == BottomSheetBehavior.STATE_EXPANDED) {
            rootBinding.designBottomSheet.setBackgroundColor(Color.parseColor("#FF2C3735"))
            (rootBinding.lineExpand.background as? AnimatedVectorDrawable)?.start()
            setStatusBarColorIfPossible(Color.parseColor("#FF2C3735"))
        } else {
            (rootBinding.lineExpand.background as? AnimatedVectorDrawable)?.reset()
            setStatusBarColorIfPossible(Color.TRANSPARENT)
            rootBinding.designBottomSheet.background = ContextCompat.getDrawable(
                requireContext(),
                R.drawable.bg_base_bottom_sheet
            )
        }
    }

    protected fun setStatusBarColorIfPossible(color: Int) {
        dialog?.window?.let { window ->
            val isLight = if (color == Color.TRANSPARENT) false else ColorUtils.calculateLuminance(color) > 0.5
            WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = isLight
            
            if (android.os.Build.VERSION.SDK_INT < 35) {
                window.statusBarColor = color
            }
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.let { window ->
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT)
            window.setBackgroundDrawableResource(android.R.color.transparent)
            WindowCompat.setDecorFitsSystemWindows(window, false)
        }
    }

    fun show(fragmentManager: FragmentManager) {
        show(fragmentManager, getDialogTag())
    }

    fun showWithDelay(fragmentManager: FragmentManager, delay: Long) {
        Handler(Looper.getMainLooper()).postDelayed({
            show(fragmentManager, getDialogTag())
        }, delay)
    }

    fun dismissDialog() {
        dismissAllowingStateLoss()
    }
}
