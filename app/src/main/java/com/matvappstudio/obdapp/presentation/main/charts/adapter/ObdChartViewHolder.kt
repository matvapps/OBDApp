package com.matvappstudio.obdapp.presentation.main.charts.adapter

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
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.data.db.app.entities.ObdChartEntity
import com.matvappstudio.obdapp.databinding.ItemObdChartBinding
import com.matvappstudio.obdapp.presentation.base.startActivityWithFragment
import com.matvappstudio.obdapp.presentation.main.charts.detail.ChartDetailFragment
import com.matvappstudio.obdapp.utils.PidUtility
import com.matvappstudio.obdapp.utils.adapter.SRAdapter
import com.matvappstudio.obdapp.utils.makeGone
import com.matvappstudio.obdapp.utils.makeVisible
import kotlinx.coroutines.Job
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
            val dataSets = chart.pids.mapIndexed { index, pid ->
                val history = viewModel.getHistoryOnce(pid)
                val label = PidUtility.getDeviceNameBy(view.context, pid)
                createDataSet(history.toMutableList(), label, index)
            }

            val hasInitialData = dataSets.any { it.entryCount > 0 }
            if (hasInitialData) binding.emptyContainer.makeGone() else binding.emptyContainer.makeVisible()

            binding.lineChart.data = LineData(dataSets)
            binding.lineChart.invalidate()

            viewModel.newPointFlow.collect { point ->
                val pidIndex = chart.pids.indexOf(point.pid)
                if (pidIndex != -1) {
                    binding.emptyContainer.makeGone()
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
