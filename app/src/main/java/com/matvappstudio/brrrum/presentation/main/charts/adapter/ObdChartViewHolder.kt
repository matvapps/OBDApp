package com.matvappstudio.brrrum.presentation.main.charts.adapter

import android.content.pm.ActivityInfo
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.entities.ObdChartEntity
import com.matvappstudio.brrrum.databinding.ItemObdChartBinding
import com.matvappstudio.brrrum.presentation.base.startActivityWithFragment
import com.matvappstudio.brrrum.presentation.main.charts.detail.ChartDetailFragment
import com.matvappstudio.brrrum.utils.PidUtility
import com.matvappstudio.brrrum.utils.adapter.SRAdapter
import com.matvappstudio.brrrum.utils.makeGone
import com.matvappstudio.brrrum.utils.makeVisible
import com.matvappstudio.brrrum.utils.makeVisibleOrGone
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class ObdChartViewHolder(
    val view: View,
    adapter: SRAdapter<ObdChartEntity>
) : SRAdapter.SRViewHolder<ObdChartEntity>(view, adapter) {

    private var observeJob: Job? = null

    override fun bindHolder(chart: ObdChartEntity) {
        val binding = ItemObdChartBinding.bind(view)
        val chartAdapter = adapter as? ObdChartsAdapter ?: return
        val viewModel = chartAdapter.viewModel

        val context = binding.root.context
        binding.txtvChartTitle.text = chart.title
        setupChartStyle(binding)

        if (chartAdapter.getEditMode()) {
            binding.imgCheckbox.makeVisible()
            val isSelected = adapter.isSelected(chart)
            binding.imgCheckbox.setImageResource(if (isSelected) R.drawable.chbx_on else R.drawable.chbx_off)

            view.setOnClickListener {
                adapter.toggleSelection(chart)
            }
        } else {
            binding.imgCheckbox.makeGone()
            view.setOnClickListener {
                view.context.startActivityWithFragment(
                    ChartDetailFragment::class.java,
                    chart.title,
                    ChartDetailFragment.createBundle(chart.id),
                    ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                )
            }
        }

        observeJob?.cancel()
        val lifecycleOwner = view.findViewTreeLifecycleOwner() ?: (view.context as? LifecycleOwner)

        observeJob = lifecycleOwner?.lifecycleScope?.launch {
            launch {
                combine(
                    viewModel.isConnected,
                    viewModel.activeChartIds.map { it.contains(chart.id) }.distinctUntilChanged()
                ) { connected, isActive ->

                    binding.btnStart.makeVisibleOrGone(connected && !isActive)

                    if (!connected) {
                        binding.infoContainer.makeVisible()
                        binding.lineChart.data?.clearValues()
                        binding.lineChart.notifyDataSetChanged()
                        binding.lineChart.invalidate()
                        view.setOnClickListener {}
                        binding.lineChart.alpha = 1.0f
                    } else if (!isActive) {
                        binding.infoContainer.makeVisible()
                        binding.lineChart.alpha = 0.3f
                        // Clear data if we are not active
                        binding.lineChart.data?.clearValues()
                        binding.lineChart.notifyDataSetChanged()
                        binding.lineChart.invalidate()
                    } else {
                        binding.lineChart.alpha = 1.0f
                        // If we are active and chart has no data points, load history
                        val currentData = binding.lineChart.data
                        val hasEntries = currentData != null && currentData.entryCount > 0
                        if (!hasEntries) {
                            val dataSets = chart.pids.mapIndexed { index, pid ->
                                val history = viewModel.getHistoryOnce(pid)
                                val label = PidUtility.getDeviceNameBy(view.context, pid)
                                createDataSet(history.toMutableList(), label, index)
                            }
                            binding.lineChart.data = LineData(dataSets)
                            binding.lineChart.notifyDataSetChanged()
                            binding.lineChart.invalidate()
                            
                            if (dataSets.any { it.entryCount > 0 }) {
                                binding.infoContainer.makeGone()
                            } else {
                                binding.infoContainer.makeVisible()
                            }
                        } else {
                            binding.infoContainer.makeGone()
                        }
                    }
                }.collect {}
            }

            binding.btnStart.setOnClickListener {
                viewModel.startCollection(chart.id)
            }

            // Initialize DataSets
            val initialDataSets = chart.pids.mapIndexed { index, pid ->
                // history will be loaded in combine flow if active
                createDataSet(mutableListOf(), PidUtility.getDeviceNameBy(view.context, pid), index)
            }
            binding.lineChart.data = LineData(initialDataSets)
            binding.lineChart.invalidate()
            binding.infoContainer.makeVisible()

            viewModel.newPointFlow.collect { point ->
                // Only update chart if it's currently active (user pressed Start)
                if (!viewModel.activeChartIds.value.contains(chart.id)) return@collect

                val pidIndex = chart.pids.indexOf(point.pid)
                if (pidIndex != -1) {
                    binding.infoContainer.makeGone()
                    val currentData = binding.lineChart.data ?: return@collect
                    val set =
                        currentData.getDataSetByIndex(pidIndex) as? LineDataSet ?: return@collect

                    val entry = Entry(set.entryCount.toFloat(), point.value)
                    currentData.addEntry(entry, pidIndex)

                    currentData.notifyDataChanged()
                    binding.lineChart.notifyDataSetChanged()



                    if (set.entryCount > 100) {
                        binding.lineChart.setVisibleXRangeMaximum(100f)
                        binding.lineChart.moveViewToX(currentData.entryCount.toFloat())
                    } else {
                        binding.lineChart.invalidate()
                    }
                }
            }
        }
    }

    private fun createDataSet(entries: MutableList<Entry>, label: String, index: Int): LineDataSet {
        return LineDataSet(entries, label).apply {
            color = getLineColor(index)
            setDrawCircles(false)
            setDrawValues(false)
            lineWidth = 2.5f
            mode = LineDataSet.Mode.CUBIC_BEZIER
            setDrawFilled(true)
            fillDrawable = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(getLineColor(index, 0x66), Color.TRANSPARENT)
            )
        }
    }

    private fun setupChartStyle(binding: ItemObdChartBinding) {
        binding.lineChart.apply {
            description.isEnabled = false
            setNoDataText("Initializing...")
            setTouchEnabled(false)
            isDragEnabled = false
            setScaleEnabled(false)
            setPinchZoom(false)

            xAxis.apply {
                textColor = Color.WHITE
                setDrawGridLines(false)
                position = XAxis.XAxisPosition.BOTTOM
            }

            axisLeft.apply {
                textColor = Color.WHITE
                setDrawGridLines(true)
                gridColor = Color.argb(40, 255, 255, 255)
            }

            axisRight.isEnabled = false

            legend.apply {
                textColor = Color.WHITE
                verticalAlignment = Legend.LegendVerticalAlignment.BOTTOM
                horizontalAlignment = Legend.LegendHorizontalAlignment.LEFT
                orientation = Legend.LegendOrientation.HORIZONTAL
                setDrawInside(false)
            }
        }
    }

    private fun getLineColor(index: Int, alpha: Int = 0xFF): Int {
        val colors = intArrayOf(
            Color.parseColor("#00FFD1"),
            Color.parseColor("#FF4D00"),
            Color.parseColor("#FF00FF"),
            Color.parseColor("#FFFF00"),
            Color.parseColor("#00AAFF")
        )
        val color = colors[index % colors.size]
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
    }
}
