package com.matvappstudio.brrrum.presentation.main.charts

import android.widget.ImageView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.dashboarddevices.base.DeviceType
import com.matvappstudio.brrrum.databinding.FragmentSessionHistoryBinding
import com.matvappstudio.brrrum.presentation.base.BaseActivity
import com.matvappstudio.brrrum.presentation.base.BaseFragment
import com.matvappstudio.brrrum.presentation.main.add_device.choose_pid.ChoosePidDialog
import com.matvappstudio.brrrum.presentation.main.charts.adapter.ObdChartsAdapter
import com.matvappstudio.brrrum.utils.makeVisible
import com.matvappstudio.brrrum.utils.makeVisibleOrGone
import com.matvappstudio.brrrum.utils.makeVisibleOrInvisible
import com.matvappstudio.brrrum.utils.preventMultiTap
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class ChartLiveFragment : BaseFragment<FragmentSessionHistoryBinding>(),
    ChoosePidDialog.ChoosePidDialogCallback {

    private val viewModel: ChartLiveViewModel by viewModel()
    private lateinit var adapter: ObdChartsAdapter
    private lateinit var btnAction: ImageView

    override fun isScrollable() = true
    override fun getViewBinding() = FragmentSessionHistoryBinding.inflate(layoutInflater)

    override fun setUp() {
        val baseActivity = requireActivity() as? BaseActivity<*> ?: return
        btnAction = baseActivity.baseBinding.toolbar.btnAction

        setupRecyclerView()
        observe()
        setupToolbarAction()

        binding.btnAddChart.setOnClickListener {
            it.preventMultiTap { showAddChartDialog() }
        }
    }

    private fun showAddChartDialog() {
        val pids = viewModel.pids.value
        if (pids.isEmpty()) return

        ChoosePidDialog(
            pids = pids,
            deviceType = DeviceType.DIGITAL_DEVICE,
            isMultiSelect = true,
            onSelect = { selectedPids ->
                val title = selectedPids.joinToString(" & ") { it.shortName ?: "" }
                viewModel.addChart(title, selectedPids.map { it.pidCode })
            }
        ).show(childFragmentManager)
    }

    private fun setupToolbarAction() {
        btnAction.apply {
            makeVisible()
            setImageResource(R.drawable.ic_delete_red)
            setOnClickListener {
                if (adapter.getEditMode()) {
                    adapter.getSelectedItems().toList().forEach { viewModel.deleteChart(it) }
                    adapter.setEditMode(false)
                    setImageResource(R.drawable.ic_delete_red)
                } else {
                    adapter.setEditMode(true)
                    setImageResource(R.drawable.ic_done)
                }
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = ObdChartsAdapter(requireContext(), mutableListOf(), viewModel)
        binding.recyclerCharts.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerCharts.adapter = adapter
    }

    private fun observe() {

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.charts.collect { charts ->
                    binding.emptyContainer.makeVisibleOrGone(charts.isEmpty())
                    btnAction.makeVisibleOrInvisible(charts.isNotEmpty())
                    adapter.updateList(charts.toMutableList())
                }
            }
        }
    }

    override fun getSupportedPids(): List<String> = emptyList()
    override fun isObdConnected(): Boolean = false
}
