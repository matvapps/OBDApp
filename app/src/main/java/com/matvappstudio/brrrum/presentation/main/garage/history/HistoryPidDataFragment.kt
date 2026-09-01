package com.matvappstudio.brrrum.presentation.main.garage.history

import android.content.Context
import android.util.Pair
import android.view.View
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.entities.ObdDataPointEntity
import com.matvappstudio.brrrum.databinding.FragmentHistoryPidDataBinding
import com.matvappstudio.brrrum.databinding.ItemHistoryDataPointBinding
import com.matvappstudio.brrrum.obd.models.PidObj
import com.matvappstudio.brrrum.presentation.base.BaseFragment
import com.matvappstudio.brrrum.utils.adapter.SRAdapter
import com.matvappstudio.brrrum.utils.makeVisibleOrGone
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryPidDataFragment : BaseFragment<FragmentHistoryPidDataBinding>() {

    private val viewModel: HistoryViewModel by viewModel()
    private var sessionId: Long = -1
    private var pid: String = ""
    private lateinit var adapter: HistoryPidDataAdapter

    companion object {
        const val ARG_SESSION_ID = "arg_session_id"
        const val ARG_PID = "arg_pid"
    }

    override fun getViewBinding() = FragmentHistoryPidDataBinding.inflate(layoutInflater)

    override fun setUp() {
        sessionId = arguments?.getLong(ARG_SESSION_ID) ?: -1
        pid = arguments?.getString(ARG_PID) ?: ""

        adapter = HistoryPidDataAdapter(requireContext(), mutableListOf())
        binding.recyclerData.adapter = adapter

        if (sessionId != -1L && pid.isNotEmpty()) {
            observeData()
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

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.getPointsForSessionAndPid(sessionId, pid).collectLatest { points ->
                    adapter.setItems(points)
                }
            }
        }
    }
}

class HistoryPidDataAdapter(context: Context, items: MutableList<ObdDataPointEntity>) : 
    SRAdapter<ObdDataPointEntity>(context, items) {
    var pidsList: List<PidObj> = emptyList()

    override fun getHolderType(obj: ObdDataPointEntity): Pair<Class<out SRViewHolder<ObdDataPointEntity>>, Int> {
        return Pair(DataPointViewHolder::class.java, R.layout.item_history_data_point)
    }
}

class DataPointViewHolder(view: View, adapter: SRAdapter<ObdDataPointEntity>) :
    SRAdapter.SRViewHolder<ObdDataPointEntity>(view, adapter) {
    private val itemBinding = ItemHistoryDataPointBinding.bind(view)
    private val timeFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())

    override fun bindHolder(obj: ObdDataPointEntity) {
        itemBinding.apply {
            val pids = (adapter as? HistoryPidDataAdapter)?.pidsList ?: emptyList()
            val pidInfo = pids.find { it.pidCode == obj.pid }
            val unit = pidInfo?.units ?: ""

            val displayValue = obj.formattedValue ?: "${obj.value} $unit"
            txtvValue.text = displayValue
            txtvTime.text = timeFormat.format(Date(obj.timestamp))

            txtvRaw.makeVisibleOrGone(!obj.rawValue.isNullOrBlank() && obj.rawValue != obj.formattedValue)
            txtvRaw.text = "Raw: ${obj.rawValue}"
        }
    }
}
