package com.matvappstudio.brrrum.data.workers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.AppDatabase
import com.matvappstudio.brrrum.data.db.app.entities.AnalysisDataPointEntity
import com.matvappstudio.brrrum.data.db.app.entities.MessageStatus
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.data.remote.api.GeminiRepo
import com.matvappstudio.brrrum.domain.model.AnalysisInterval
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.model.MonitorStatus
import com.matvappstudio.brrrum.domain.repository.ICarsRepo
import com.matvappstudio.brrrum.domain.repository.IPidsRepo
import com.matvappstudio.brrrum.domain.util.IResourceManager
import com.matvappstudio.brrrum.obd.OBDReader
import com.matvappstudio.brrrum.obd.ObdService
import com.matvappstudio.brrrum.presentation.aiagent.AiAgentFragment
import com.matvappstudio.brrrum.presentation.aiagent.result.AnalysisResultFragment
import com.matvappstudio.brrrum.presentation.base.BaseContainerActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class AnalysisWorker(
    private val appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params), KoinComponent {

    private val db: AppDatabase by inject()
    private val obdReader: OBDReader by inject()
    private val pidsRepo: IPidsRepo by inject()
    private val prefs: PrefsRepo by inject()
    private val geminiRepo: GeminiRepo by inject()
    private val carsRepo: ICarsRepo by inject()
    private val resourceManager: IResourceManager by inject()

    private val notificationManager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val CHANNEL_ID = "analysis_channel"
    private val GROUP_KEY = "com.matvappstudio.brrrum.ANALYSIS_GROUP"

    companion object {
        const val EXTRA_SCROLL_TO_MESSAGE_ID = "extra_scroll_to_message_id"
    }

    override suspend fun doWork(): Result = coroutineScope {
        val messageId = inputData.getLong("message_id", -1)
        val workflowName = inputData.getString("workflow") ?: "UNKNOWN"
        val duration = inputData.getLong("duration", 5000L)
        val selectedIds = inputData.getStringArray("selected_ids")?.toList() ?: emptyList()

        if (messageId == -1L) return@coroutineScope Result.failure()

        val workflow = try { AnalysisWorkflow.valueOf(workflowName) } catch (_: Exception) { null }
        if (workflow == null) return@coroutineScope Result.failure()

        val analysisTitle = resourceManager.getString(workflow.titleRes)
        createNotificationChannel()

        val car = try {
            val carId = prefs.selectedCarId
            if (carId != -1L) {
                carsRepo.getCarById(carId).firstElement().blockingGet()
            } else null
        } catch (e: Exception) { null }
        val carName = car?.let { "${it.make} ${it.model}" } ?: resourceManager.getString(R.string.car_label_default)

        val allPids = try {
            pidsRepo.getPids().firstElement().blockingGet() ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
        val pidMap = allPids.associateBy { it.pidCode }

        // 1. Determine PIDs to poll
        val pidsToPoll: List<String> = when (workflow) {
            AnalysisWorkflow.INPUT_DATA -> selectedIds
            AnalysisWorkflow.FULL -> allPids.map { it.pidCode }
            else -> workflow.requiredPids
        }

        if (pidsToPoll.isNotEmpty()) {
            appContext.startService(Intent(appContext, ObdService::class.java).apply {
                action = ObdService.ACTION_UPDATE_AI_PIDS
                putStringArrayListExtra(ObdService.EXTRA_PIDS, ArrayList(pidsToPoll))
            })
        }

        val collectedPids = mutableSetOf<String>()
        if (workflow == AnalysisWorkflow.INPUT_DATA) {
            collectedPids.addAll(selectedIds)
        }
        
        try {
            // 2. Data collection into DB
            if (workflow.requiresDtc && selectedIds.isNotEmpty()) {
                selectedIds.forEach { code ->
                    db.analysisDataDao().insert(
                        AnalysisDataPointEntity(
                            analysisId = messageId,
                            pid = "DTC",
                            value = code
                        )
                    )
                }
            }

            val dataJob = launch {
                // Collect new DTCs if they appear during analysis
                if (workflow.requiresDtc) {
                    ObdService.faultFlow.collect { (code, _) ->
                        // Only insert if it's new and (no selection was made OR it's in selection)
                        if (selectedIds.isEmpty() || selectedIds.contains(code)) {
                            db.analysisDataDao().insert(
                                AnalysisDataPointEntity(
                                    analysisId = messageId,
                                    pid = "DTC",
                                    value = code
                                )
                            )
                        }
                    }
                }
                
                if (pidsToPoll.isNotEmpty()) {
                    ObdService.obdDataFlow.collect { (pid, value) ->
                        if (pidsToPoll.contains(pid)) {
                            collectedPids.add(pid)
                            db.analysisDataDao().insert(
                                AnalysisDataPointEntity(
                                    analysisId = messageId,
                                    pid = pid,
                                    value = value
                                )
                            )
                        }
                    }
                }
            }

            // 3. Progress updates
            if (workflow == AnalysisWorkflow.DTC && selectedIds.isEmpty()) {
                // Special case for initial DTC fetching without selection (if we ever do that)
                // But usually we have fetching -> selection.
                // If we are here, it means we are ANALYZING the results.
            } 
            
            val updateInterval = 1000L
            val totalSteps = (duration / updateInterval).toInt().coerceAtLeast(1)
            val collectStatusMsg = resourceManager.getString(R.string.analysis_collecting_data)
            
            db.chatDao().updateMessage(messageId, collectStatusMsg, null, MessageStatus.ANALYZING.name)
            showProgressNotification(messageId, analysisTitle, 0, collectStatusMsg)

            for (i in 1..totalSteps) {
                if (!obdReader.isConnected()) {
                    handleAnalysisFailure(messageId, R.string.ai_agent_connection_lost, analysisTitle, carName)
                    dataJob.cancel()
                    return@coroutineScope Result.failure()
                }
                delay(updateInterval)
                val progress = (i * 99) / totalSteps 
                val remaining = duration - (i * updateInterval)
                db.chatDao().updateAnalysisProgress(messageId, progress, remaining.coerceAtLeast(0))
                showProgressNotification(messageId, analysisTitle, progress, collectStatusMsg)
            }
            
            dataJob.cancel()

            // 4. AI Processing Phase
            val aiThinkingMsg = resourceManager.getString(R.string.analysis_ai_thinking)
            db.chatDao().updateMessage(messageId, aiThinkingMsg, null, MessageStatus.ANALYZING.name)
            db.chatDao().updateProgress(messageId, 100)
            showProgressNotification(messageId, analysisTitle, 100, aiThinkingMsg)

            val resultText = try {
                if (!obdReader.isConnected()) {
                    handleAnalysisFailure(messageId, R.string.ai_agent_connection_lost, analysisTitle, carName)
                    return@coroutineScope Result.failure()
                }

                val rawData = db.analysisDataDao().getPointsForAnalysis(messageId)
                val optimizedData = optimizeData(rawData, workflow, pidMap)

                val languageName = when (prefs.language) {
                    "uk" -> "Ukrainian"
                    "ru" -> "Russian"
                    "es" -> "Spanish"
                    "fr" -> "French"
                    else -> "English"
                }

                val prompt = resourceManager.getString(
                    R.string.ai_agent_analysis_prompt_template,
                    car?.make ?: "Unknown",
                    car?.model ?: "Car",
                    car?.engineInfo ?: "Unknown",
                    optimizedData,
                    languageName
                )

                if (com.matvappstudio.brrrum.presentation.aiagent.AiAgentViewModel.isInAITestMode) {
                    delay(4000)
                    "TEST MODE RESPONSE:\n$prompt"
                } else {
                    geminiRepo.analyze(prompt)
                } ?: throw Exception("AI Error")
            } catch (e: Exception) {
                handleAnalysisFailure(messageId, R.string.ai_agent_analysis_error, analysisTitle, carName)
                return@coroutineScope Result.failure()
            }

            // 5. Cleanup and Final Update
            val collectedData = db.analysisDataDao().getPointsForAnalysis(messageId)
            db.analysisDataDao().clearAnalysisData(messageId)

            val foundCodes = if (workflow.requiresDtc) {
                val codesFromDb = collectedData.filter { it.pid == "DTC" }.map { it.value }.distinct()
                if (codesFromDb.isEmpty() && selectedIds.isNotEmpty()) selectedIds else codesFromDb
            } else null

            val processedNames = if (workflow == AnalysisWorkflow.DTC) {
                emptyList()
            } else {
                val pidsToUse = if (collectedPids.isEmpty()) selectedIds else collectedPids.toList()
                pidsToUse.map { pid ->
                    pidMap[pid]?.shortName ?: pidMap[pid]?.name ?: pid
                }.sorted()
            }

            val chatMessage = db.chatDao().getMessageById(messageId)
            if (chatMessage != null) {
                val finalSelectedIds = if (workflow.requiresDtc) foundCodes else processedNames
                val updatedMessage = chatMessage.copy(
                    status = MessageStatus.COMPLETED,
                    fullAnalysis = resultText,
                    progress = 100,
                    selectedIds = finalSelectedIds,
                    carName = carName
                )
                db.chatDao().insertMessage(updatedMessage)
            }
            
            showCompletedNotification(messageId, analysisTitle)
            
            // Clean up AI PIDs from polling
            appContext.startService(Intent(appContext, ObdService::class.java).apply {
                action = ObdService.ACTION_UPDATE_AI_PIDS
                putStringArrayListExtra(ObdService.EXTRA_PIDS, arrayListOf())
            })

            Result.success()
        } catch (e: CancellationException) {
            appContext.startService(Intent(appContext, ObdService::class.java).apply {
                action = ObdService.ACTION_UPDATE_AI_PIDS
                putStringArrayListExtra(ObdService.EXTRA_PIDS, arrayListOf())
            })
            handleAnalysisFailure(messageId, R.string.ai_agent_analysis_stopped, analysisTitle, carName)
            throw e
        } catch (e: Exception) {
            appContext.startService(Intent(appContext, ObdService::class.java).apply {
                action = ObdService.ACTION_UPDATE_AI_PIDS
                putStringArrayListExtra(ObdService.EXTRA_PIDS, arrayListOf())
            })
            handleAnalysisFailure(messageId, R.string.ai_agent_analysis_error, analysisTitle, carName)
            Result.failure()
        }
    }

    private suspend fun handleAnalysisFailure(messageId: Long, errorResId: Int, title: String, carName: String?) {
        val chatMessage = db.chatDao().getMessageById(messageId)
        if (chatMessage != null) {
            db.chatDao().insertMessage(chatMessage.copy(
                status = MessageStatus.FAILED,
                resId = errorResId,
                progress = 0,
                remainingTime = 0,
                carName = carName
            ))
        }
        showFailedNotification(messageId, title, errorResId)
    }

    private fun showFailedNotification(messageId: Long, title: String, errorResId: Int) {
        if (!prefs.isNotificationsEnabled) return
        val bundle = Bundle().apply { putLong(EXTRA_SCROLL_TO_MESSAGE_ID, messageId) }
        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(resourceManager.getString(errorResId))
            .setSmallIcon(R.drawable.ic_ai_agent)
            .setAutoCancel(true)
            .setGroup(GROUP_KEY)
            .setContentIntent(createPendingIntent(messageId, AiAgentFragment::class.java, resourceManager.getString(R.string.title_ai_agent), bundle))
            .build()
        notificationManager.notify(messageId.toInt(), notification)
        updateSummaryNotification()
    }

    private fun optimizeData(
        data: List<AnalysisDataPointEntity>,
        workflow: AnalysisWorkflow,
        pidMap: Map<String, com.matvappstudio.brrrum.obd.models.PidObj>
    ): String {
        if (data.isEmpty()) return "NoData"
        val sb = StringBuilder()
        
        data.groupBy { it.pid }.forEach { (pid, points) ->
            if (pid == "DTC") {
                val dtcs = points.map { it.value }.distinct()
                sb.append("DTCs:${dtcs.joinToString(",")}; ")
                return@forEach
            }

            if (pid == "0101") {
                val lastPayload = points.lastOrNull()?.value ?: ""
                val bytes = lastPayload.chunked(2).filter { it.length == 2 }.mapNotNull { it.toIntOrNull(16) }
                if (bytes.size >= 4) {
                    val status = com.matvappstudio.brrrum.obd.MonitorStatusParser.parse(bytes[0], bytes[1], bytes[2], bytes[3])
                    sb.append("MonitorStatus: [MIL:${if (status.isMilOn) "ON" else "OFF"}, DTC_Count:${status.dtcCount}, Ignition:${status.ignitionType.name}, ")
                    val monitorStates = status.monitors.joinToString(",") { "${it.name}:${if (it.isComplete) "OK" else "INC"}" }
                    sb.append("Monitors:$monitorStates]; ")
                }
                return@forEach
            }
            
            val pidName = pidMap[pid]?.shortName ?: pidMap[pid]?.name ?: pid
            val values = points.mapNotNull { it.value.toFloatOrNull() }
            if (values.isEmpty()) {
                sb.append("$pidName:${points.lastOrNull()?.value}; ")
                return@forEach
            }

            val min = values.minOrNull()
            val max = values.maxOrNull()
            val start = values.first()
            val end = values.last()
            
            if (min == max) sb.append("$pidName:$min; ")
            else sb.append("$pidName[$min..$max]${start}->${end}; ")
        }
        return sb.toString().trim()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, resourceManager.getString(R.string.analysis_group_title), NotificationManager.IMPORTANCE_LOW).apply {
                description = resourceManager.getString(R.string.analysis_systems)
                setShowBadge(false)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createPendingIntent(messageId: Long, fragmentClass: Class<*>, title: String, bundle: Bundle): PendingIntent {
        val intent = Intent(appContext, BaseContainerActivity::class.java).apply {
            putExtra("extra_fragment_class", fragmentClass.name)
            putExtra("extra_title", title)
            putExtra("extra_bundle", bundle)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(appContext, messageId.toInt(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun showProgressNotification(messageId: Long, title: String, progress: Int, statusText: String?) {
        if (!prefs.isNotificationsEnabled) return
        val bundle = Bundle().apply { putLong(EXTRA_SCROLL_TO_MESSAGE_ID, messageId) }
        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(statusText ?: resourceManager.getString(R.string.analysis_in_progress, progress))
            .setSmallIcon(R.drawable.ic_ai_agent)
            .setProgress(100, progress, false)
            .setOngoing(true)
            .setGroup(GROUP_KEY)
            .setContentIntent(createPendingIntent(messageId, AiAgentFragment::class.java, resourceManager.getString(R.string.title_ai_agent), bundle))
            .build()
        notificationManager.notify(messageId.toInt(), notification)
        updateSummaryNotification()
    }

    private fun showCompletedNotification(messageId: Long, title: String) {
        if (!prefs.isNotificationsEnabled) return
        val bundle = AnalysisResultFragment.createBundle(messageId)
        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(resourceManager.getString(R.string.analysis_completed_success))
            .setSmallIcon(R.drawable.ic_ai_agent)
            .setAutoCancel(true)
            .setGroup(GROUP_KEY)
            .setContentIntent(createPendingIntent(messageId, AnalysisResultFragment::class.java, resourceManager.getString(R.string.title_analysis_result), bundle))
            .build()
        notificationManager.notify(messageId.toInt(), notification)
        updateSummaryNotification()
    }

    private fun updateSummaryNotification() {
        val summaryNotification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setContentTitle(resourceManager.getString(R.string.analysis_group_title))
            .setSmallIcon(R.drawable.ic_ai_agent)
            .setGroup(GROUP_KEY)
            .setGroupSummary(true)
            .build()
        notificationManager.notify(0, summaryNotification)
    }
}
