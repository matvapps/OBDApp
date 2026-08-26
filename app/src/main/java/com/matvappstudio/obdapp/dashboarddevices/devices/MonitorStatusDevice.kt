package com.matvappstudio.obdapp.dashboarddevices.devices

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.matvappstudio.obdapp.R
import com.matvappstudio.obdapp.dashboarddevices.base.DashboardPagerDevice
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceSize
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType
import com.matvappstudio.obdapp.databinding.LayoutMonitorStatusDeviceBinding
import com.matvappstudio.obdapp.domain.model.MonitorStatus
import com.matvappstudio.obdapp.obd.ObdService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MonitorStatusDevice : DashboardPagerDevice {

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)

    private var _binding: LayoutMonitorStatusDeviceBinding? = null
    private val binding get() = _binding!!
    
    private val adapter = MonitorAdapter()
    private var scope: CoroutineScope? = null

    @SuppressLint("ClickableViewAccessibility")
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        _binding = LayoutMonitorStatusDeviceBinding.inflate(LayoutInflater.from(context), this, true)
        binding.recyclerMonitors.layoutManager = LinearLayoutManager(context)
        binding.recyclerMonitors.adapter = adapter

        // Fix: Delegate long click to parent because RecyclerView consumes it
        val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
            override fun onLongPress(e: MotionEvent) {
                (this@MonitorStatusDevice.parent as? View)?.performLongClick() ?: this@MonitorStatusDevice.performLongClick()
            }
        })

        binding.recyclerMonitors.addOnItemTouchListener(object : RecyclerView.SimpleOnItemTouchListener() {
            override fun onInterceptTouchEvent(rv: RecyclerView, e: MotionEvent): Boolean {
                gestureDetector.onTouchEvent(e)
                return false
            }
        })
    }

    override var deviceSize: DeviceSize = DeviceSize.Size8x8()
    override var deviceUnit: String = ""
    override var deviceId: String = "0101"
    override var title: String = ""

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
        scope?.launch {
            ObdService.monitorStatusFlow.collectLatest { status ->
                updateUi(status)
            }
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        scope?.cancel()
        scope = null
    }

    private fun updateUi(status: MonitorStatus?) {
        if (_binding == null) return
        if (status == null) {
            reset()
            return
        }

        binding.txtvMilStatus.text = context.getString(
            if (status.isMilOn) R.string.monitor_mil_on else R.string.monitor_mil_off
        )
        binding.txtvMilStatus.setTextColor(
            ContextCompat.getColor(context, if (status.isMilOn) R.color.colorRed else R.color.colorGreen2)
        )
        
        binding.txtvDtcCount.text = context.getString(R.string.monitor_dtc_count, status.dtcCount)
        adapter.setItems(status.monitors)
    }

    override fun getDeviceSizes() = listOf(
        DeviceSize(8, 8, context.getString(R.string.device_size_medium_title)),
        DeviceSize(12, 12, context.getString(R.string.device_size_big_title))
    )

    override fun getDeviceType() = DeviceType.MONITOR_STATUS

    override fun reset() {
        if (_binding == null) return
        binding.txtvMilStatus.text = context.getString(R.string.monitor_mil_off)
        binding.txtvMilStatus.setTextColor(ContextCompat.getColor(context, R.color.white))
        binding.txtvDtcCount.text = context.getString(R.string.monitor_dtc_count, 0)
        adapter.setItems(emptyList())
    }

    private class MonitorAdapter : RecyclerView.Adapter<MonitorViewHolder>() {
        private var items = emptyList<MonitorStatus.Monitor>()

        @SuppressLint("NotifyDataSetChanged")
        fun setItems(newItems: List<MonitorStatus.Monitor>) {
            items = newItems
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MonitorViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_monitor_status, parent, false)
            return MonitorViewHolder(view)
        }

        override fun onBindViewHolder(holder: MonitorViewHolder, position: Int) {
            holder.bind(items[position])
        }

        override fun getItemCount() = items.size
    }

    private class MonitorViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        fun bind(monitor: MonitorStatus.Monitor) {
            itemView.findViewById<TextView>(R.id.txtv_monitor_name).text = monitor.name
            val resultTv = itemView.findViewById<TextView>(R.id.txtv_monitor_result)
            
            if (monitor.isComplete) {
                resultTv.text = itemView.context.getString(R.string.monitor_ok)
                resultTv.setTextColor(ContextCompat.getColor(itemView.context, R.color.colorGreen2))
            } else {
                resultTv.text = itemView.context.getString(R.string.monitor_inc)
                resultTv.setTextColor(ContextCompat.getColor(itemView.context, R.color.colorAccentSecondary))
            }
        }
    }
}
