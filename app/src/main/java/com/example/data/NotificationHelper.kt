package com.example.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.google.firebase.messaging.FirebaseMessaging

object NotificationHelper {
    const val TOPIC_ALL = "grand_gt_all"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        NotificationType.entries.forEach { type ->
            val importance = when (type) {
                NotificationType.IMPORTANT_NOTIFICATION,
                NotificationType.YOUTUBE_LIVE -> NotificationManager.IMPORTANCE_HIGH
                else -> NotificationManager.IMPORTANCE_DEFAULT
            }
            val channel = NotificationChannel(
                type.channelId,
                type.label,
                importance
            ).apply {
                description = "GRAND GT ${type.label} alerts"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun subscribeToDefaultTopic() {
        try {
            FirebaseMessaging.getInstance().subscribeToTopic(TOPIC_ALL)
                .addOnFailureListener { e ->
                    Log.w("GrandGtFCM", "Topic subscription skipped: ${e.message}")
                }
        } catch (e: Exception) {
            Log.w("GrandGtFCM", "FCM unavailable: ${e.message}")
        }
    }

    fun showLocalNotification(
        context: Context,
        title: String,
        body: String,
        type: NotificationType
    ) {
        ensureChannels(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            type.ordinal,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, type.channelId)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context)
            .notify((System.currentTimeMillis() and 0xFFFFFF).toInt(), notification)
    }
}
