package com.matvappstudio.obdapp.presentation.diagnostic.fault_list

import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.databinding.FragmentFaultListBinding
import com.matvappstudio.obdapp.obd.OnReceiveFaultCodeListener
import com.matvappstudio.obdapp.obd.models.Fault
import com.matvappstudio.obdapp.presentation.base.BaseFragment
import com.matvappstudio.obdapp.utils.adapter.RecyclerViewUtils.setUpSimple
import com.matvappstudio.obdapp.utils.adapter.SRAdapter
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.matvappstudio.obdapp.presentation.diagnostic.fault_list.FaultListViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber

class FaultListFragment : BaseFragment<FragmentFaultListBinding>() {

    private val viewModel: FaultListViewModel by viewModel()

    override fun getViewBinding() = FragmentFaultListBinding.inflate(layoutInflater)
    private lateinit var adapter: SRAdapter<Fault>

    override fun setUp() {
        binding.apply {
            adapter = recycler.setUpSimple(
                R.layout.item_fault,
                FaultViewHolder::class.java,
                items = mutableListOf()
            )

            btnClear.setOnClickListener {
                adapter.setItems(mutableListOf())
                viewModel.getFaults()
            }
        }

        observe()
        viewModel.getFaults()
    }

    private fun observe() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.faults.collect { faults ->
                    Timber.d("faultsFlow = ${faults.map { it.code }}")
                    adapter.setItems(faults.toMutableList())
                }
            }
        }
    }
}
