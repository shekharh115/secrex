package com.example.secrexapplication

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class SecrexMessagingService : FirebaseMessagingService() {

    companion object {
        const val EXTRA_DIRECT_CHANNEL_ID = "extra_direct_channel_id"
        private const val PING_CHANNEL_ID = "secrex_direct_ping_v1"
    }

    override fun onNewToken(token: String) {
        // Fresh tokens are synced automatically inside encrypted Direct sessions
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        val data = remoteMessage.data
        if (data["type"] != "PING") return
        val channelHash = data["ch"] ?: return

        // Verify this ping belongs to a locally paired contact (silently drops unknown/spam pings)
        val contact = DirectVault.findByChannelHash(applicationContext, channelHash) ?: return

        ensurePingChannel()

        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_DIRECT_CHANNEL_ID, contact.channelId)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            contact.channelId.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Stealth lock-screen text: reveals no message content or sender identity
        val notification = NotificationCompat.Builder(this, PING_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_secrex_fg)
            .setContentTitle("Secrex")
            .setContentText("Encrypted ping received • Tap to connect")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = getSystemService(NotificationManager::class.java)
        manager?.notify(contact.channelId.hashCode(), notification)
    }

    private fun ensurePingChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                PING_CHANNEL_ID,
                "Direct Encrypted Pings",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts you when a paired Secrex contact pings you"
                enableVibration(true)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }
}