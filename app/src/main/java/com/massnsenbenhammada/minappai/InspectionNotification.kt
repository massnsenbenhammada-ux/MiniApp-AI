package com.massnsenbenhammada.minappai

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.NotificationManager.IMPORTANCE_LOW
import android.app.Notification.Action.Builder as ActionBuilder
import android.app.Notification.Builder as NotificationBuilder
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

object InspectionNotification {
    private const val CHANNEL_ID = "telegram_read_only_scan"
    private const val NOTIFICATION_ID = 4102
    const val ACTION_SCAN = "com.massnsenbenhammada.minappai.ACTION_SCAN_TELEGRAM"

    fun show(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val manager = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    "فحص Telegram للقراءة فقط",
                    NotificationManager.IMPORTANCE_LOW,
                ),
            )
        }

        val intent =
            Intent(context, ScanRequestReceiver::class.java).apply {
                action = ACTION_SCAN
            }
        val pendingIntent =
            PendingIntent.getBroadcast(
                context,
                NOTIFICATION_ID,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        val notification =
            NotificationBuilder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .setContentTitle(context.getString(R.string.notification_title))
                .setContentText(context.getString(R.string.notification_text))
                .setCategory(Notification.CATEGORY_SERVICE)
                .setOnlyAlertOnce(true)
                .setOngoing(true)
                .addAction(
                    ActionBuilder(
                        null,
                        context.getString(R.string.notification_action_scan),
                        pendingIntent,
                    ).build(),
                ).build()
        manager.notify(NOTIFICATION_ID, notification)
    }

    fun cancel(context: Context) {
        context.getSystemService(NotificationManager::class.java).cancel(NOTIFICATION_ID)
    }
}
