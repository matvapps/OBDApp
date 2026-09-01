package com.matvappstudio.brrrum.presentation.main.garage.history

import android.os.Build
import android.view.View
import androidx.core.os.bundleOf
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.dao.ObdSessionWithCount
import com.matvappstudio.brrrum.data.db.app.entities.CarEntity
import com.matvappstudio.brrrum.databinding.FragmentHistoryBinding
import com.matvappstudio.brrrum.databinding.ItemHistorySessionBinding
import com.matvappstudio.brrrum.presentation.base.BaseFragment
import com.matvappstudio.brrrum.presentation.base.startActivityWithFragment
import com.matvappstudio.brrrum.utils.adapter.RecyclerViewUtils.setUpSimple
import com.matvappstudio.brrrum.utils.adapter.SRAdapter
import com.matvappstudio.brrrum.utils.makeVisibleOrGone
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryFragment : BaseFragment<FragmentHistoryBinding>() {

    private val viewModel: HistoryViewModel by viewModel()
    private var carEntity: CarEntity? = null
    override fun isScrollable() = true

    companion object {
        const val ARG_CAR_ENTITY = "arg_car_entity"
    }

    override fun getViewBinding() = FragmentHistoryBinding.inflate(layoutInflater)

    override fun setUp() {
        carEntity = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable(ARG_CAR_ENTITY, CarEntity::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable(ARG_CAR_ENTITY)
        }

        carEntity?.let { car ->
            observeSessions(car.id)
        }
    }

    private fun observeSessions(carId: Long) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.getSessionsForCar(carId).collectLatest { sessions ->
                    setupRecyclerView(sessions)
                }
            }
        }
    }

    private fun setupRecyclerView(sessions: List<ObdSessionWithCount>) {
        binding.emptyContainer.makeVisibleOrGone(sessions.isEmpty())
        binding.recyclerSessions.setUpSimple(
            layoutResId = R.layout.item_history_session,
            holderClass = SessionViewHolder::class.java,
            items = sessions.toMutableList(),
            onClickListener = { session ->
                startActivityWithFragment(
                    HistoryPidsFragment::class.java,
                    title = getString(R.string.title_session_details),
                    bundle = bundleOf(HistoryPidsFragment.ARG_SESSION_ID to session.session.id)
                )
            }
        )
    }
}

class SessionViewHolder(view: View, adapter: SRAdapter<ObdSessionWithCount>) :
    SRAdapter.SRViewHolder<ObdSessionWithCount>(view, adapter) {
    private val itemBinding = ItemHistorySessionBinding.bind(view)
    private val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

    override fun bindHolder(obj: ObdSessionWithCount) {
        itemView.setOnClickListener { adapter.onClick(obj) }
        itemBinding.apply {
            txtvSessionId.text = "Session #${obj.session.id}"
            txtvDate.text = dateFormat.format(Date(obj.session.startTime))
            txtvPidsCount.text = "${itemView.context.getString(R.string.pids_recorded)}: ${obj.pidsCount}"
        }
    }
}
