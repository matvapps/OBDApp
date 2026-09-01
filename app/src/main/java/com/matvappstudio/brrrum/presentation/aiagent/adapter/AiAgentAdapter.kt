package com.matvappstudio.brrrum.presentation.aiagent.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.entities.ChatMessage
import com.matvappstudio.brrrum.data.db.app.entities.MessageSender
import com.matvappstudio.brrrum.data.db.app.entities.MessageStatus
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.model.ChatStepId
import com.matvappstudio.brrrum.utils.addColorSpan
import com.matvappstudio.brrrum.utils.makeGone
import com.matvappstudio.brrrum.utils.makeVisible
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AiAgentAdapter(
    private val onStopClick: (Long) -> Unit,
    private val onViewAnalysisClick: (Long) -> Unit
) : ListAdapter<ChatMessage, RecyclerView.ViewHolder>(DiffCallback()) {

    private val expandedIds = mutableSetOf<Long>()

    companion object {
        private const val TYPE_SYSTEM = 0
        private const val TYPE_USER = 1
        private const val TYPE_AGENT = 2

        private const val PAYLOAD_PROGRESS = "payload_progress"
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position).sender) {
            MessageSender.SYSTEM -> TYPE_SYSTEM
            MessageSender.USER -> TYPE_USER
            MessageSender.AGENT -> TYPE_AGENT
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_SYSTEM -> SystemViewHolder(inflater.inflate(R.layout.item_chat_system, parent, false))
            TYPE_USER -> UserViewHolder(inflater.inflate(R.layout.item_chat_user, parent, false))
            TYPE_AGENT -> AgentViewHolder(inflater.inflate(R.layout.item_chat_agent, parent, false))
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int, payloads: MutableList<Any>) {
        if (payloads.isNotEmpty()) {
            val item = getItem(position)
            if (holder is AgentViewHolder) {
                holder.updateProgressOnly(item)
            }
        } else {
            onBindViewHolder(holder, position)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = getItem(position)
        when (holder) {
            is SystemViewHolder -> holder.bind(item)
            is UserViewHolder -> holder.bind(item)
            is AgentViewHolder -> holder.bind(item)
        }
    }

    class SystemViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        fun bind(message: ChatMessage) {
            val context = itemView.context
            val displayMessage = if (message.resId != null && message.resId != 0) {
                if (message.formatArgs != null) {
                    context.getString(message.resId, *message.formatArgs.toTypedArray())
                } else {
                    context.getString(message.resId)
                }
            } else {
                message.text
            }
            itemView.findViewById<TextView>(R.id.txtv_system_message).text = displayMessage
        }
    }

    inner class UserViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        fun bind(message: ChatMessage) {
            val txtMessage = itemView.findViewById<TextView>(R.id.txtv_user_message)
            val txtTimestamp = itemView.findViewById<TextView>(R.id.txtv_user_timestamp)
            val context = itemView.context

            val displayMessage = when {
                message.optionId != null -> {
                    val resId = context.resources.getIdentifier(message.optionId, "string", context.packageName)
                    if (resId != 0) context.getString(resId) else message.text
                }
                message.selectedIds != null -> {
                    context.getString(R.string.selected_prefix) + message.selectedIds.joinToString(", ")
                }
                else -> message.text
            }

            txtMessage.text = displayMessage
            txtTimestamp.text = formatTimestamp(message.timestamp)

            if (message.selectedIds != null) {
                val isExpanded = expandedIds.contains(message.id)
                txtMessage.maxLines = if (isExpanded) Integer.MAX_VALUE else 2
                txtMessage.ellipsize = if (isExpanded) null else android.text.TextUtils.TruncateAt.END
                
                itemView.setOnClickListener {
                    if (expandedIds.contains(message.id)) expandedIds.remove(message.id) else expandedIds.add(message.id)
                    notifyItemChanged(adapterPosition)
                }
            } else {
                txtMessage.maxLines = Integer.MAX_VALUE
                txtMessage.ellipsize = null
                itemView.setOnClickListener(null)
            }
        }
    }

    inner class AgentViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        fun bind(message: ChatMessage) {
            val txtTitle = itemView.findViewById<TextView>(R.id.txtv_agent_title)
            val txtMessage = itemView.findViewById<TextView>(R.id.txtv_agent_message)
            val txtTimestamp = itemView.findViewById<TextView>(R.id.txtv_agent_timestamp)
            val layoutProgress = itemView.findViewById<View>(R.id.layout_analysis_progress)
            val btnStopAnalysis = itemView.findViewById<TextView>(R.id.btn_stop_analysis)
            val btnViewFullAnalysis = itemView.findViewById<TextView>(R.id.btn_view_full_analysis)

            val context = itemView.context
            
            val displayTitle = when (message.analysisType) {
                AnalysisWorkflow.DTC -> context.getString(R.string.analysis_dtc)
                AnalysisWorkflow.INPUT_DATA -> context.getString(R.string.analysis_input_data)
                AnalysisWorkflow.FULL -> context.getString(R.string.analysis_full)
                AnalysisWorkflow.FUEL_CONSUMPTION -> context.getString(R.string.analysis_fuel_consumption)
                AnalysisWorkflow.COOLING_SYSTEM -> context.getString(R.string.analysis_cooling_system)
                AnalysisWorkflow.O2_SENSOR -> context.getString(R.string.analysis_o2_sensor)
                AnalysisWorkflow.FUEL_SYSTEM -> context.getString(R.string.analysis_fuel_system)
                AnalysisWorkflow.IGNITION_SYSTEM -> context.getString(R.string.analysis_ignition_system)
                AnalysisWorkflow.ENGINE_PERFORMANCE -> context.getString(R.string.analysis_engine_performance)
                AnalysisWorkflow.EGR_SYSTEM -> context.getString(R.string.analysis_egr_system)
                AnalysisWorkflow.FUEL_TRIMS -> context.getString(R.string.analysis_fuel_trims)
                else -> message.title ?: ""
            }

            if (displayTitle.isNotEmpty()) {
                txtTitle.makeVisible()
                txtTitle.text = displayTitle
                if (message.status == MessageStatus.FAILED) {
                    txtTitle.setTextColor(ContextCompat.getColor(context, R.color.colorRed))
                } else {
                    txtTitle.setTextColor(ContextCompat.getColor(context, R.color.colorAccent))
                }
            } else {
                txtTitle.makeGone()
            }

            val displayMessage: CharSequence = when {
                message.status == MessageStatus.ANALYZING -> {
                    context.getString(R.string.ai_agent_analysis_in_progress_msg)
                }
                message.status == MessageStatus.COMPLETED -> {
                    val durationStr = if (message.analysisType != AnalysisWorkflow.DTC && message.duration > 0) {
                        val seconds = message.duration / 1000
                        val formattedTime = if (seconds >= 60) {
                            context.getString(R.string.duration_min_format, (seconds / 60).toInt())
                        } else {
                            context.getString(R.string.duration_sec_format, seconds.toInt())
                        }
                        context.getString(R.string.analysis_duration_template, formattedTime)
                    } else ""

                    val carNameStr = message.carName ?: context.getString(R.string.car_label_default)
                    val titleWithCar = context.getString(R.string.analysis_for_params, displayTitle, carNameStr)

                    if (message.analysisType == AnalysisWorkflow.DTC) {
                        if (message.selectedIds.isNullOrEmpty()) {
                            context.getString(R.string.analysis_dtc_completed_no_errors_with_car, carNameStr)
                        } else {
                            context.getString(R.string.analysis_dtc_completed_with_errors_with_car, carNameStr, message.selectedIds.joinToString(", "))
                        }
                    } else {
                        val sensorList = if (message.selectedIds.isNullOrEmpty()) {
                            context.getString(R.string.no_data_available)
                        } else {
                            message.selectedIds.joinToString(", ")
                        }
                        
                        context.getString(
                            R.string.analysis_success_completed_template_with_car,
                            titleWithCar,
                            sensorList,
                            durationStr
                        )
                    }
                }
                message.status == MessageStatus.FAILED -> {
                    val sensorList = message.selectedIds?.joinToString(", ") ?: ""
                    val stoppedText = if (message.resId != null && message.resId != 0) {
                        context.getString(message.resId)
                    } else {
                        context.getString(R.string.ai_agent_analysis_stopped)
                    }
                    val carNameStr = message.carName ?: context.getString(R.string.car_label_default)
                    val titleWithCar = context.getString(R.string.analysis_for_params, displayTitle, carNameStr)
                    val base = context.getString(R.string.analysis_completed_template, titleWithCar, sensorList, stoppedText)
                    base.addColorSpan(stoppedText, ContextCompat.getColor(context, R.color.colorRed))
                }
                message.stepId == ChatStepId.LIST_ANALYSIS -> {
                    val pos = adapterPosition
                    val isFirstAgent = (pos + 1 until itemCount).none { getItem(it).sender == MessageSender.AGENT }
                    if (isFirstAgent) context.getString(R.string.ai_agent_greeting) else context.getString(R.string.ai_agent_whats_next)
                }
                message.stepId != null -> {
                    val resId = context.resources.getIdentifier("ai_agent_msg_${message.stepId.name.lowercase()}", "string", context.packageName)
                    if (resId == 0) {
                         val altResId = when(message.stepId) {
                             ChatStepId.ANALYSIS_DURATION -> R.string.ai_agent_select_duration
                             ChatStepId.DTC_FETCHING -> R.string.ai_agent_fetching_dtcs
                             ChatStepId.INPUT_DATA_SELECTION -> R.string.ai_agent_select_pids
                             ChatStepId.DTC_SELECTION -> R.string.ai_agent_select_dtcs
                             ChatStepId.INTERRUPTED_ANALYSIS -> R.string.ai_agent_analysis_interrupted
                             else -> 0
                         }
                         if (altResId != 0) context.getString(altResId) else message.text
                    } else context.getString(resId)
                }
                else -> message.text
            }

            txtMessage.text = displayMessage
            txtTimestamp.text = formatTimestamp(message.timestamp)

            if (message.status == MessageStatus.COMPLETED || message.status == MessageStatus.FAILED) {
                val isExpanded = expandedIds.contains(message.id)
                txtMessage.maxLines = if (isExpanded) Integer.MAX_VALUE else 3
                txtMessage.ellipsize = if (isExpanded) null else android.text.TextUtils.TruncateAt.END
                
                itemView.setOnClickListener {
                    if (expandedIds.contains(message.id)) expandedIds.remove(message.id) else expandedIds.add(message.id)
                    notifyItemChanged(adapterPosition)
                }
            } else {
                txtMessage.maxLines = 3
                txtMessage.ellipsize = android.text.TextUtils.TruncateAt.END
                itemView.setOnClickListener(null)
            }

            if (message.status == MessageStatus.ANALYZING) {
                layoutProgress.makeVisible()
                updateProgressOnly(message)
                btnStopAnalysis.setOnClickListener { onStopClick(message.id) }
            } else {
                layoutProgress.makeGone()
            }

            if (message.status == MessageStatus.COMPLETED && message.fullAnalysis != null) {
                btnViewFullAnalysis.makeVisible()
                btnViewFullAnalysis.setOnClickListener { onViewAnalysisClick(message.id) }
            } else {
                btnViewFullAnalysis.makeGone()
            }
        }

        fun updateProgressOnly(message: ChatMessage) {
            val progressAnalysis = itemView.findViewById<ProgressBar>(R.id.progress_analysis)
            val progressInfinite = itemView.findViewById<ProgressBar>(R.id.progress_infinite)
            val txtRemainingTime = itemView.findViewById<TextView>(R.id.txtv_remaining_time)
            val context = itemView.context

            val isAiThinking = message.progress >= 100 && message.status == MessageStatus.ANALYZING
            if (isAiThinking) {
                progressInfinite.makeVisible()
                progressAnalysis.makeGone()
                txtRemainingTime.makeVisible()
                txtRemainingTime.text = context.getString(R.string.analysis_ai_thinking)
            } else {
                progressInfinite.makeGone()
                progressAnalysis.makeVisible()
                progressAnalysis.progress = message.progress
                txtRemainingTime.makeVisible()
                
                val remainingMs = if (message.remainingTime > 0) message.remainingTime else {
                    val durationToUse = if (message.duration > 0) message.duration else 10000L
                    (durationToUse * (100 - message.progress) / 100)
                }
                
                val totalSec = (remainingMs / 1000).toInt()
                val minutes = totalSec / 60
                val seconds = totalSec % 60

                val formattedTime = if (minutes > 0) {
                    context.getString(R.string.duration_min_sec_format, minutes, seconds)
                } else {
                    context.getString(R.string.duration_sec_format, seconds)
                }
                txtRemainingTime.text = context.getString(R.string.analysis_remaining_template, formattedTime)
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<ChatMessage>() {
        override fun areItemsTheSame(oldItem: ChatMessage, newItem: ChatMessage) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: ChatMessage, newItem: ChatMessage) = oldItem == newItem

        override fun getChangePayload(oldItem: ChatMessage, newItem: ChatMessage): Any? {
            if (oldItem.id == newItem.id && oldItem.status == newItem.status && 
                (oldItem.progress != newItem.progress || oldItem.remainingTime != newItem.remainingTime)) {
                return PAYLOAD_PROGRESS
            }
            return super.getChangePayload(oldItem, newItem)
        }
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
