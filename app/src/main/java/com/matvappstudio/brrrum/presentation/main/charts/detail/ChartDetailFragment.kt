package com.matvappstudio.brrrum.presentation.main.charts.detail

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.matvappstudio.brrrum.databinding.FragmentChartDetailBinding
import com.matvappstudio.brrrum.presentation.base.BaseFragment
import com.matvappstudio.brrrum.utils.PidUtility
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class ChartDetailFragment : BaseFragment<FragmentChartDetailBinding>() {

    private val viewModel: ChartsDetailViewModel by viewModel()
    private var chartId: Long = -1
    private var sessionId: Long = -1
    private var pids: List<String> = emptyList()

    override fun getViewBinding() = FragmentChartDetailBinding.inflate(layoutInflater)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        chartId = arguments?.getLong(ARG_CHART_ID) ?: -1
        sessionId = arguments?.getLong(ARG_SESSION_ID) ?: -1
        pids = arguments?.getStringArrayList(ARG_PIDS) ?: emptyList()
    }

    override fun setUp() {
        setupChartStyle()
        observeChart()
    }

    private fun observeChart() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                if (sessionId != -1L && pids.isNotEmpty()) {
                    val dataSets = pids.mapIndexed { index, pid ->
                        val history = viewModel.getSessionHistoryPoints(sessionId, pid)
                        val label = PidUtility.getDeviceNameBy(requireContext(), pid)
                        createDataSet(history.toMutableList(), label, index)
                    }
                    binding.lineChart.data = LineData(dataSets)
                    binding.lineChart.invalidate()
                    return@repeatOnLifecycle
                }

                viewModel.charts.collectLatest { charts ->
                    val chart = charts.find { it.id == chartId } ?: return@collectLatest
                    
                    val dataSets = chart.pids.mapIndexed { index, pid ->
                        val history = viewModel.getHistoryOnce(pid)
                        val label = PidUtility.getDeviceNameBy(requireContext(), pid)
                        createDataSet(history.toMutableList(), label, index)
                    }
                    
                    binding.lineChart.data = LineData(dataSets)
                    binding.lineChart.invalidate()

                    viewModel.newPointFlow.collect { point ->
                        val pidIndex = chart.pids.indexOf(point.pid)
                        if (pidIndex != -1) {
                            val data = binding.lineChart.data ?: return@collect
                            val set = data.getDataSetByIndex(pidIndex) as? LineDataSet ?: return@collect
                            
                            val entry = Entry(set.entryCount.toFloat(), point.value)
                            data.addEntry(entry, pidIndex)
                            
                            data.notifyDataChanged()
                            binding.lineChart.notifyDataSetChanged()
                            
                            if (set.entryCount > 100) {
                                binding.lineChart.setVisibleXRangeMaximum(100f)
                                binding.lineChart.moveViewToX(data.entryCount.toFloat())
                            } else {
                                binding.lineChart.invalidate()
                            }
                        }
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
            lineWidth = 3f
            mode = LineDataSet.Mode.CUBIC_BEZIER
            setDrawFilled(true)
            fillDrawable = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(getLineColor(index, 0x66), Color.TRANSPARENT)
            )
        }
    }

    private fun setupChartStyle() {
        binding.lineChart.apply {
            description.isEnabled = false
            setNoDataText("Initializing...")
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            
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
                textSize = 12f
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

    companion object {
        private const val ARG_CHART_ID = "arg_chart_id"
        const val ARG_SESSION_ID = "arg_session_id"
        const val ARG_PIDS = "arg_pids"

        fun createBundle(chartId: Long) = Bundle().apply {
            putLong(ARG_CHART_ID, chartId)
        }
        
        fun createHistoryBundle(sessionId: Long, pids: List<String>) = Bundle().apply {
            putLong(ARG_SESSION_ID, sessionId)
            putStringArrayList(ARG_PIDS, ArrayList(pids))
        }
    }
}
