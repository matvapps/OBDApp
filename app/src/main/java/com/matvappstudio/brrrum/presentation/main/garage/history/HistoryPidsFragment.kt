package com.matvappstudio.brrrum.presentation.main.garage.history

import android.content.Context
import android.content.pm.ActivityInfo
import android.util.Pair
import android.view.View
import androidx.core.os.bundleOf
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.dao.PidCount
import com.matvappstudio.brrrum.databinding.FragmentHistoryPidsBinding
import com.matvappstudio.brrrum.databinding.ItemHistoryPidBinding
import com.matvappstudio.brrrum.obd.models.PidObj
import com.matvappstudio.brrrum.presentation.base.BaseFragment
import com.matvappstudio.brrrum.presentation.base.startActivityWithFragment
import com.matvappstudio.brrrum.presentation.main.charts.detail.ChartDetailFragment
import com.matvappstudio.brrrum.presentation.main.garage.history.HistoryPidsFragment.MultiselectMode.*
import com.matvappstudio.brrrum.utils.adapter.SRAdapter
import com.matvappstudio.brrrum.utils.adapter.SelectionType
import com.matvappstudio.brrrum.utils.makeInvisible
import com.matvappstudio.brrrum.utils.makeVisible
import com.matvappstudio.brrrum.utils.makeVisibleOrGone
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber

class HistoryPidsFragment : BaseFragment<FragmentHistoryPidsBinding>() {

    enum class MultiselectMode { NONE, CHART, AI }

    private val viewModel: HistoryViewModel by viewModel()
    private var sessionId: Long = -1
    private lateinit var adapter: HistoryPidsAdapter
    private var multiselectMode = MultiselectMode.NONE

    override fun isScrollable() = true


    companion object {
        const val ARG_SESSION_ID = "arg_session_id"
    }

    override fun getViewBinding() = FragmentHistoryPidsBinding.inflate(layoutInflater)

    override fun setUp() {
        sessionId = arguments?.getLong(ARG_SESSION_ID) ?: -1

        adapter = HistoryPidsAdapter(requireContext(), mutableListOf())
        adapter.onClick = { item ->
            val pidInfo = adapter.pidsList.find { it.pidCode == item.pid }
            val title = when (item.pid) {
                "03" -> getString(R.string.pid_name_03)
                "07" -> getString(R.string.pid_name_07)
                "0A" -> getString(R.string.pid_name_0A)
                else -> pidInfo?.name ?: item.pid
            }
            
            startActivityWithFragment(
                fragmentClass = HistoryPidDataFragment::class.java,
                title = title,
                bundle = bundleOf(
                    HistoryPidDataFragment.ARG_SESSION_ID to sessionId,
                    HistoryPidDataFragment.ARG_PID to item.pid
                )
            )
        }
        binding.recyclerPids.adapter = adapter

        getBaseActivity()?.btnAction?.apply {
            makeVisible()
            setImageResource(R.drawable.ic_chart_action)
            setOnClickListener {
                if (multiselectMode != MultiselectMode.NONE) {
                    toggleMultiselect(MultiselectMode.NONE)
                } else {
                    toggleMultiselect(MultiselectMode.CHART)
                }
            }
        }

        getBaseActivity()?.btnAction2?.apply {
            makeVisible()
            setImageResource(R.drawable.ic_ai_agent_action)
            setOnClickListener {
                toggleMultiselect(MultiselectMode.AI)
            }
        }

        binding.btnMain.setOnClickListener {
            val selectedPids = adapter.getSelectedItems().map { it.pid }
            if (selectedPids.isEmpty()) return@setOnClickListener

            if (multiselectMode == MultiselectMode.CHART) {
                startActivityWithFragment(
                    fragmentClass = ChartDetailFragment::class.java,
                    title = getString(R.string.title_charts),
                    bundle = ChartDetailFragment.createHistoryBundle(sessionId, selectedPids),
                    orientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                )
            } else if (multiselectMode == MultiselectMode.AI) {
                // Future AI analysis implementation
                Timber.d("AI analysis requested for pids: $selectedPids")
            }
        }

        if (sessionId != -1L) {
            loadPids()
        }

        observePids()
    }

    private fun observePids() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.pids.collectLatest { pids ->
                    adapter.pidsList = pids
                    adapter.notifyDataSetChanged()
                }
            }
        }
    }

    private fun loadPids() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                val pidCounts = viewModel.getPidsInSession(sessionId)
                adapter.setItems(pidCounts)
            }
        }
    }

    private fun toggleMultiselect(mode: MultiselectMode) {
        val oldMode = multiselectMode
        if (mode == NONE || multiselectMode == mode) {
            multiselectMode = NONE
        } else {
            multiselectMode = mode
        }

        when (mode) {
            NONE, CHART -> adapter.setMaxSelectedItems(3)
            AI -> adapter.setMaxSelectedItems(Integer.MAX_VALUE)
        }

        if (oldMode != multiselectMode) {
            adapter.setSelectedItems(emptyList())
        }

        if (multiselectMode != MultiselectMode.NONE) {
            adapter.selection = SelectionType.MULTISELECT
            getBaseActivity()?.btnAction?.setImageResource(R.drawable.ic_cancel_action)
            binding.btnMain.makeVisible()
            binding.btnMain.text = if (multiselectMode == MultiselectMode.CHART) {
                getString(R.string.btn_show_as_chart)
            } else {
                getString(R.string.btn_ai_analyze)
            }
        } else {
            adapter.selection = SelectionType.NONE
            adapter.setSelectedItems(emptyList())
            getBaseActivity()?.btnAction?.setImageResource(R.drawable.ic_chart_action)
            binding.btnMain.makeInvisible()
        }
        adapter.notifyDataSetChanged()
    }
}

class HistoryPidsAdapter(context: Context, items: MutableList<PidCount>) :
    SRAdapter<PidCount>(context, items) {
    var pidsList: List<PidObj> = emptyList()

    override fun getHolderType(obj: PidCount): Pair<Class<out SRViewHolder<PidCount>>, Int> {
        return Pair(PidViewHolder::class.java, R.layout.item_history_pid)
    }
}

class PidViewHolder(view: View, adapter: SRAdapter<PidCount>) :
    SRAdapter.SRViewHolder<PidCount>(view, adapter) {
    private val itemBinding = ItemHistoryPidBinding.bind(view)

    override fun bindHolder(obj: PidCount) {
        val isSelected = adapter.isSelected(obj)

        itemView.setOnClickListener {
            if (adapter.selection == SelectionType.MULTISELECT) {
                adapter.toggleSelection(obj)
            } else {
                adapter.onClick(obj)
            }
        }

        itemBinding.apply {
            val pids = (adapter as? HistoryPidsAdapter)?.pidsList ?: emptyList()
            val pidInfo = pids.find { it.pidCode == obj.pid }

            chbxSelection.makeVisibleOrGone(adapter.selection == SelectionType.MULTISELECT)
            chbxSelection.isChecked = isSelected

            txtvPidName.text = when (obj.pid) {
                "03" -> itemView.context.getString(R.string.pid_name_03)
                "07" -> itemView.context.getString(R.string.pid_name_07)
                "0A" -> itemView.context.getString(R.string.pid_name_0A)
                else -> pidInfo?.name ?: obj.pid
            }
            txtvPidCode.text = obj.pid
            txtvPointsCount.text =
                "${itemView.context.getString(R.string.data_points_count)}: ${obj.count}"
        }
    }
}
