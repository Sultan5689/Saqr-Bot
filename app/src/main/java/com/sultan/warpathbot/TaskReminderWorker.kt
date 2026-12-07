package com.sultan.warpathbot

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.Worker
import androidx.work.WorkerParameters

class TaskReminderWorker(
    private val context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        val taskTitle = inputData.getString(KEY_TITLE) ?: "مهمة Warpath"
        val channelId = "warpath_task_reminders"
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(channelId, "تذكيرات Warpath", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }

        val openApp = PendingIntent.getActivity(
            context,
            taskTitle.hashCode(),
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            android.app.Notification.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_popup_sync)
                .setContentTitle("حان موعد $taskTitle")
                .setContentText("افتح Warpath وشغّل الروتين الذي أعددته.")
                .setContentIntent(openApp)
                .setAutoCancel(true)
                .build()
        } else {
            @Suppress("DEPRECATION")
            android.app.Notification.Builder(context)
                .setSmallIcon(android.R.drawable.ic_popup_sync)
                .setContentTitle("حان موعد $taskTitle")
                .setContentText("افتح Warpath وشغّل الروتين الذي أعددته.")
                .setContentIntent(openApp)
                .setAutoCancel(true)
                .build()
        }

        manager.notify(taskTitle.hashCode(), notification)
        return Result.success()
    }

    companion object {
        const val KEY_TITLE = "task_title"
    }
}
