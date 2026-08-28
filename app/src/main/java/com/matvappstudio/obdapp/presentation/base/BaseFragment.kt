package com.matvappstudio.obdapp.presentation.base

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.viewbinding.ViewBinding
import com.matvappstudio.obdapp.databinding.FragmentBaseBinding
import com.matvappstudio.obdapp.utils.viewLifecycle

abstract class BaseFragment<VB : ViewBinding> : Fragment() {

    protected var baseBinding: FragmentBaseBinding by viewLifecycle()
    protected var binding: VB by viewLifecycle()
    protected val handler = Handler(Looper.getMainLooper())
    fun getBaseActivity(): BaseActivity<*>? = activity as? BaseActivity<*>
    open fun isScrollable() = false
    abstract fun getViewBinding(): VB

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        baseBinding = FragmentBaseBinding.inflate(inflater, container, false)
        binding = getViewBinding()
        baseBinding.container.addView(binding.root)


        return baseBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (isScrollable()) {
            getBaseActivity()?.baseBinding?.apply {
                container.setPadding(0, 0, 0, 0)
            }
        }

        setUp()
    }

    abstract fun setUp()

}