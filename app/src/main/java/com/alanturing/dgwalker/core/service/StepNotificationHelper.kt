package com.alanturing.dgwalker.core.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.alanturing.dgwalker.MainActivity
import com.alanturing.dgwalker.R

object StepNotificationHelper {
    const val CHANNEL_ID = "step_tracker_channel"
    const val NOTIFICATION_ID = 1001
    const val REWARD_CHANNEL_ID = "reward_events_channel"
    const val LEVEL_UP_NOTIFICATION_ID = 1002
    const val RARE_DROP_NOTIFICATION_ID = 1003

    const val EGG_READY_NOTIFICATION_ID = 1004

    private var channelsCreated = false

    fun createNotificationChannels(context: Context) {
        if (channelsCreated) return
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val stepChannel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = context.getString(R.string.notification_channel_description)
        }

        val rewardChannel = NotificationChannel(
            REWARD_CHANNEL_ID,
            context.getString(R.string.reward_notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.reward_notification_channel_description)
        }

        notificationManager.createNotificationChannels(listOf(stepChannel, rewardChannel))
        channelsCreated = true
    }

    private fun createMainActivityPendingIntent(context: Context, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun buildNotification(context: Context, steps: Int): Notification {
        createNotificationChannels(context)

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(context.getString(R.string.notification_title))
            .setContentText(context.getString(R.string.notification_text, steps))
            .setSmallIcon(R.drawable.home_icon)
            .setContentIntent(createMainActivityPendingIntent(context, requestCode = 0))
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    fun notifyRewardEvent(
        context: Context,
        notificationId: Int,
        title: String,
        message: String
    ) {
        createNotificationChannels(context)
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification = NotificationCompat.Builder(context, REWARD_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setSmallIcon(R.drawable.home_icon)
            .setContentIntent(createMainActivityPendingIntent(context, requestCode = notificationId))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(notificationId, notification)
    }
}