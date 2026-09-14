package com.matvappstudio.brrrum.presentation.features.ai_agent

import android.R
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.analysis_completed_success
import brrrum.composeapp.generated.resources.analysis_group_title
import brrrum.composeapp.generated.resources.analysis_in_progress
import brrrum.composeapp.generated.resources.analysis_systems
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString

class AndroidAnalysisProgressReporter(
    private val context: Context,
    private val prefs: PrefsRepo
) : AnalysisProgressReporter {

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val CHANNEL_ID = "analysis_channel"
    private val GROUP_KEY = "com.matvappstudio.brrrum.ANALYSIS_GROUP"
    private val activeNotifications = mutableSetOf<Int>()

    init {
        createNotificationChannel()
    }

    override fun showProgress(messageId: Long, title: String, progress: Int, statusText: String?) {
        if (!prefs.isNotificationsEnabled) return
        val notificationId = messageId.toInt()
        activeNotifications.add(notificationId)
        
        val text = statusText ?: runBlocking { getString(Res.string.analysis_in_progress, progress) }
        val iconRes = context.resources.getIdentifier("ic_ai_agent", "drawable", context.packageName)
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(if (iconRes != 0) iconRes else R.drawable.stat_notify_sync)
            .setProgress(100, progress, progress >= 100)
            .setOngoing(progress < 100)
            .setGroup(GROUP_KEY)
        
        val pendingIntent = createPendingIntent(messageId, "ai_agent")
        if (pendingIntent != null) {
            builder.setContentIntent(pendingIntent)
        }
            
        notificationManager.notify(notificationId, builder.build())
        updateSummaryNotification()
    }

    override fun showCompleted(messageId: Long, title: String) {
        if (!prefs.isNotificationsEnabled) return
        val notificationId = messageId.toInt()
        activeNotifications.remove(notificationId)

        val iconRes = context.resources.getIdentifier("ic_ai_agent", "drawable", context.packageName)
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(runBlocking { getString(Res.string.analysis_completed_success) })
            .setSmallIcon(if (iconRes != 0) iconRes else R.drawable.stat_notify_sync)
            .setAutoCancel(true)
            .setGroup(GROUP_KEY)
            
        val pendingIntent = createPendingIntent(messageId, "analysis_result")
        if (pendingIntent != null) {
            builder.setContentIntent(pendingIntent)
        }
            
        notificationManager.notify(notificationId, builder.build())
        updateSummaryNotification()
    }

    override fun showFailed(messageId: Long, title: String, errorText: String) {
        if (!prefs.isNotificationsEnabled) return
        val notificationId = messageId.toInt()
        activeNotifications.remove(notificationId)

        val iconRes = context.resources.getIdentifier("ic_ai_agent", "drawable", context.packageName)
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(errorText)
            .setSmallIcon(if (iconRes != 0) iconRes else R.drawable.stat_notify_sync)
            .setAutoCancel(true)
            .setGroup(GROUP_KEY)
            
        val pendingIntent = createPendingIntent(messageId, "ai_agent")
        if (pendingIntent != null) {
            builder.setContentIntent(pendingIntent)
        }
            
        notificationManager.notify(notificationId, builder.build())
        updateSummaryNotification()
    }

    override fun hideProgress(messageId: Long) {
        val notificationId = messageId.toInt()
        activeNotifications.remove(notificationId)
        notificationManager.cancel(notificationId)
        if (activeNotifications.isEmpty()) {
            notificationManager.cancel(0)
        } else {
            updateSummaryNotification()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = runBlocking { getString(Res.string.analysis_group_title) }
            val descriptionText = runBlocking { getString(Res.string.analysis_systems) }
            val channel = NotificationChannel(CHANNEL_ID, name, NotificationManager.IMPORTANCE_HIGH).apply {
                description = descriptionText
                setShowBadge(true)
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createPendingIntent(messageId: Long, route: String): PendingIntent? {
        val packageName = context.packageName
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)?.apply {
            putExtra("extra_route", route)
            putExtra("extra_message_id", messageId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
        } ?: return null
        
        return PendingIntent.getActivity(context, messageId.toInt(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun updateSummaryNotification() {
        val iconRes = context.resources.getIdentifier("ic_ai_agent", "drawable", context.packageName)
        val summaryNotification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(runBlocking { getString(Res.string.analysis_group_title) })
            .setSmallIcon(if (iconRes != 0) iconRes else R.drawable.stat_notify_sync)
            .setGroup(GROUP_KEY)
            .setGroupSummary(true)
            .build()
        notificationManager.notify(0, summaryNotification)
    }
}
