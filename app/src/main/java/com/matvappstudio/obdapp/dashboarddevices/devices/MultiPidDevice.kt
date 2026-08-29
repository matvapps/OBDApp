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
import com.matvappstudio.obdapp.databinding.LayoutMultiPidDeviceBinding
import com.matvappstudio.obdapp.utils.PidUtility
import com.matvappstudio.obdapp.data.local.prefs.PrefsRepo
import java.util.Locale

class MultiPidDevice : DashboardPagerDevice {

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)

    private var _binding: LayoutMultiPidDeviceBinding? = null
    private val binding get() = _binding!!
    
    private val adapter = PidAdapter()

    @SuppressLint("ClickableViewAccessibility")
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        _binding = LayoutMultiPidDeviceBinding.inflate(LayoutInflater.from(context), this, true)
        binding.recyclerPids.layoutManager = LinearLayoutManager(context)
        binding.recyclerPids.adapter = adapter

        // Delegate long click to parent
        val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
            override fun onLongPress(e: MotionEvent) {
                (this@MultiPidDevice.parent as? View)?.performLongClick() ?: this@MultiPidDevice.performLongClick()
            }
        })

        binding.recyclerPids.addOnItemTouchListener(object : RecyclerView.SimpleOnItemTouchListener() {
            override fun onInterceptTouchEvent(rv: RecyclerView, e: MotionEvent): Boolean {
                gestureDetector.onTouchEvent(e)
                return false
            }
        })
    }

    override var deviceSize: DeviceSize = DeviceSize.Medium()
    override var deviceUnit: String = ""
    override var deviceId: String = ""
        set(value) {
            field = value
            initPids()
        }
    override var title: String = ""
        set(value) {
            field = value
            if (_binding != null) {
                binding.txtvTitle.text = value
            }
        }

    private fun initPids() {
        if (deviceId.isEmpty()) return
        val isMetric = PrefsRepo(context).isMetric
        val pids = deviceId.split("|").mapNotNull { code ->
            PidUtility.getPidObj(code)?.let { pid ->
                PidItem(
                    code = code,
                    name = pid.shortName ?: pid.name ?: code,
                    unit = pid.getUnitLabel(isMetric)
                )
            }
        }
        adapter.setItems(pids)
    }

    override fun setValue(pid: String, value: String) {
        adapter.updateValue(pid, value)
    }

    override fun setValue(pid: String, value: Float) {
        // Fallback for numeric calls: convert back to string
        setValue(pid, String.format(Locale.US, "%.1f", value))
    }

    override fun getDeviceSizes() = listOf(
        DeviceSize.Full(context),
        DeviceSize.FullLong(context)
    )

    override fun getDeviceType() = DeviceType.MULTI_PID

    override fun reset() {
        adapter.resetAll()
    }

    private class PidItem(
        val code: String,
        val name: String,
        val unit: String,
        var value: String = "-"
    )

    private class PidAdapter : RecyclerView.Adapter<PidViewHolder>() {
        private var items = mutableListOf<PidItem>()

        @SuppressLint("NotifyDataSetChanged")
        fun setItems(newItems: List<PidItem>) {
            items = newItems.toMutableList()
            notifyDataSetChanged()
        }

        fun updateValue(code: String, value: String) {
            val index = items.indexOfFirst { it.code == code }
            if (index != -1) {
                items[index].value = value
                notifyItemChanged(index)
            }
        }

        fun resetAll() {
            items.forEach { it.value = "-" }
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PidViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_multi_pid, parent, false)
            return PidViewHolder(view)
        }

        override fun onBindViewHolder(holder: PidViewHolder, position: Int) {
            holder.bind(items[position])
        }

        override fun getItemCount() = items.size
    }

    private class PidViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        fun bind(item: PidItem) {
            itemView.findViewById<TextView>(R.id.txtv_pid_name).text = item.name
            val pidValue = itemView.findViewById<TextView>(R.id.txtv_pid_value)
            pidValue.text = item.value
            if (item.value == "-")
                pidValue.setTextColor(ContextCompat.getColor(itemView.context, R.color.colorAccentSecondary))
            else
                pidValue.setTextColor(ContextCompat.getColor(itemView.context, R.color.colorAccent))
            itemView.findViewById<TextView>(R.id.txtv_pid_unit).text = item.unit
        }
    }
}
