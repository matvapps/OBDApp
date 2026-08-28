package com.matvappstudio.obdapp.presentation.diagnostic.fault_list

import android.view.View
import androidx.annotation.StringRes
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.databinding.FragmentFaultListBinding
import com.matvappstudio.obdapp.obd.ObdService
import com.matvappstudio.obdapp.obd.models.Fault
import com.matvappstudio.obdapp.presentation.aiagent.AiAgentFragment
import com.matvappstudio.obdapp.presentation.base.BaseContainerActivity
import com.matvappstudio.obdapp.presentation.base.BaseFragment
import com.matvappstudio.obdapp.presentation.connect.startConnectActivity
import com.matvappstudio.obdapp.presentation.dialog.AppAlertDialog
import com.matvappstudio.obdapp.presentation.dialog.ButtonStyle
import com.matvappstudio.obdapp.presentation.dialog.DialogButton
import com.matvappstudio.obdapp.presentation.dialog.SelectionListDialog
import com.matvappstudio.obdapp.utils.adapter.RecyclerViewUtils.setUpSimple
import com.matvappstudio.obdapp.utils.adapter.SRAdapter
import com.matvappstudio.obdapp.utils.adapter.SelectionType
import com.matvappstudio.obdapp.utils.makeGone
import com.matvappstudio.obdapp.utils.makeVisible
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class FaultListFragment : BaseFragment<FragmentFaultListBinding>() {

    enum class Filter(val id: Int, @param:StringRes val titleRes: Int, val prefix: String) {
        ALL(-1, R.string.filter_all, ""),
        POWERTRAIN(0, R.string.filter_powertrain, "P"),
        BODY(1, R.string.filter_body, "B"),
        CHASSIS(2, R.string.filter_chassis, "C"),
        NETWORK(3, R.string.filter_network, "U");

        companion object {
            fun fromInt(id: Int) = values().firstOrNull { it.id == id } ?: ALL
        }
    }

    private val viewModel: FaultListViewModel by viewModel()

    override fun getViewBinding() = FragmentFaultListBinding.inflate(layoutInflater)
    private lateinit var adapter: SRAdapter<Fault>
    private var isMultiSelectMode = false

    override fun setUp() {
        setupToolbar()
        setupButtons()
        setupAdapter()
        observe()
    }

    private fun setupToolbar() {
        getBaseActivity()?.apply {
            btnAction.apply {
                setImageResource(R.drawable.ic_filter)
                makeVisible()
                setOnClickListener { showFilterDialog() }
            }
            btnAction2.apply {
                setImageResource(R.drawable.ic_ai_agent_action)
                makeVisible()
                setOnClickListener { toggleMultiSelectMode() }
            }
        }
    }

    private fun showFilterDialog() {
        SelectionListDialog(
            requireContext().getString(R.string.dialog_title_filter),
            Filter.values().map {
                SelectionListDialog.SelectionItem(it.id.toString(), getString(it.titleRes))
            },
            selectionType = SelectionType.SINGLE,
            initialSelectedIds = listOf(viewModel.getFilter().id.toString())
        ) { items ->
            val filter = Filter.fromInt(items.first().id.toInt())
            viewModel.setFilter(filter)
        }.show(childFragmentManager)
    }

    private fun setupButtons() {
        binding.apply {
            btnScan.setOnClickListener { viewModel.getFaults() }
            btnClear.setOnClickListener {
                AppAlertDialog.Builder()
                    .setTitle(getString(R.string.dialog_tiitle_clearing_faults))
                    .setSubtitle(getString(R.string.dialog_subtitle_clearing_faults))
                    .addButton(DialogButton(getString(R.string.cancel)))
                    .addButton(
                        DialogButton(
                            getString(R.string.btn_clear_faults),
                            style = ButtonStyle.ButtonOrange
                        ) {
                            viewModel.clearSavedFaults()
                        })
                    .build()
                    .show(childFragmentManager)

            }
            btnConnect.setOnClickListener { requireContext().startConnectActivity() }

            btnSelectAll.setOnClickListener {
                val currentFaults = viewModel.faults.value
                val selectedCount = adapter.getSelectedItems().size
                if (selectedCount == currentFaults.size) {
                    adapter.setSelectedItems(emptyList())
                } else {
                    adapter.setSelectedItems(currentFaults)
                }
                updateMultiSelectButtons()
            }

            btnAnalyzeAi.setOnClickListener {
                val selectedCodes = adapter.getSelectedItems().map { it.code }
                analyzeWithAi(selectedCodes)
            }
        }
    }

    private fun setupAdapter() {
        adapter = binding.recycler.setUpSimple(
            R.layout.item_fault,
            FaultViewHolder::class.java,
            items = mutableListOf()
        )
        adapter.itemSelectListener = { _, _ ->
            updateMultiSelectButtons()
        }
        adapter.onClick = { fault ->
            if (isMultiSelectMode) {
                adapter.toggleSelection(fault)
            } else {
                AppAlertDialog.Builder()
                    .setTitle(getString(R.string.dialog_title_analyze_dtc))
                    .setSubtitle(getString(R.string.dialog_subitlte_analyze_dtc))
                    .addButton(
                        DialogButton(
                            getString(R.string.btn_ok),
                            style = ButtonStyle.ButtonOrange
                        )
                    )
                    .build()
                    .show(childFragmentManager)
            }
        }
    }

    private fun toggleMultiSelectMode() {
        isMultiSelectMode = !isMultiSelectMode
        adapter.selection = if (isMultiSelectMode) SelectionType.MULTISELECT else SelectionType.NONE
        adapter.setSelectedItems(emptyList())

        binding.apply {
            if (isMultiSelectMode) {
                getBaseActivity()?.btnAction2?.setImageResource(R.drawable.ic_cancel_action)
                btnScan.makeGone()
                btnClear.makeGone()
                layoutMultiSelect.makeVisible()
            } else {
                getBaseActivity()?.btnAction2?.setImageResource(R.drawable.ic_ai_agent_action)
                btnScan.makeVisible()
                btnClear.makeVisible()
                layoutMultiSelect.makeGone()
            }
        }
        updateMultiSelectButtons()
        adapter.notifyDataSetChanged()
    }

    private fun updateMultiSelectButtons() {
        if (!isMultiSelectMode) return

        val currentFaults = viewModel.faults.value
        val selectedItems = adapter.getSelectedItems()

        binding.apply {
            btnSelectAll.text =
                if (selectedItems.size == currentFaults.size && currentFaults.isNotEmpty()) {
                    getString(R.string.btn_unselect_all)
                } else {
                    getString(R.string.btn_select_all)
                }

            btnAnalyzeAi.isEnabled = selectedItems.isNotEmpty()
            btnAnalyzeAi.alpha = if (btnAnalyzeAi.isEnabled) 1.0f else 0.5f
        }
    }

    private fun analyzeWithAi(codes: List<String>) {
        val bundle = AiAgentFragment.createDtcAnalysisBundle(codes)
        BaseContainerActivity.start(
            requireContext(),
            AiAgentFragment::class.java,
            getString(R.string.title_ai_agent),
            bundle
        )
    }

    override fun onResume() {
        super.onResume()
        if (ObdService.connectionFlow.replayCache.firstOrNull() != null) {
            viewModel.getFaults()

        }
    }

    private fun observe() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(
                    viewModel.isConnected,
                    viewModel.faults,
                    viewModel.isLoading
                ) { isConnected, faults, isLoading ->
                    Triple(isConnected, faults, isLoading)
                }.collectLatest { (isConnected, faults, isLoading) ->
                    binding.apply {
                        // 1. Adapter update
                        adapter.setItems(faults.toMutableList())

                        // 2. Loading state (ProgressBar)
                        if (isLoading) progressBar.makeVisible()
                        else progressBar.makeGone()
                        btnScan.isEnabled = !isLoading

                        // 3. Connection and Empty list logic
                        if (!isConnected) {
                            recycler.makeGone()
                            noConnection.makeVisible()
                            emptyList.makeGone()
                            btnScan.makeGone()
                            btnClear.makeGone()
                            btnConnect.makeVisible()
                        } else {
                            recycler.makeVisible()
                            noConnection.makeGone()
                            btnConnect.makeGone()

                            if (isMultiSelectMode) {
                                btnScan.makeGone()
                                btnClear.makeGone()
                                layoutMultiSelect.makeVisible()
                            } else {
                                btnScan.makeVisible()
                                btnClear.makeVisible()
                                layoutMultiSelect.makeGone()
                            }

                            getBaseActivity()?.btnAction2?.visibility =
                                if (faults.isNotEmpty()) View.VISIBLE else View.GONE

                            if (isLoading) {
                                emptyList.makeGone()
                            } else {
                                if (faults.isEmpty()) emptyList.makeVisible()
                                else emptyList.makeGone()
                            }
                        }
                    }
                }
            }
        }
    }
}
