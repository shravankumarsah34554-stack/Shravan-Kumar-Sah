package com.example.data

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class GrandGtMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("GrandGtFCM", "FCM token refreshed")
        NotificationHelper.subscribeToDefaultTopic()
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title ?: message.data["title"] ?: "GRAND GT"
        val body = message.notification?.body ?: message.data["message"] ?: "New update available"
        val rawType = message.data["type"]
        val type = NotificationType.fromRaw(rawType)
        NotificationHelper.showLocalNotification(applicationContext, title, body, type)
    }
}
