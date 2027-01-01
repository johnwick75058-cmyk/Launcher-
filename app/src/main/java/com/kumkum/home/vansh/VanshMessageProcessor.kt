package com.kumkum.home.vansh

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.kumkum.home.MainActivity
import com.kumkum.home.R
import com.kumkum.home.model.VanshMessage
import java.util.UUID

/**
 * Pure validation, privacy notification, and Hamara Khat launch helpers for Big Message from Vansh.
 */
object VanshMessageProcessor {
    const val HAMARA_KHAT_PACKAGE = "com.vansh.hamara_khat"
    const val CHANNEL_ID = "vansh_messages"
    const val NOTIFICATION_ID = 4041
    const val DEFAULT_MINUTES = 10
    const val MIN_MINUTES = 5
    const val MAX_MINUTES = 10

    /**
     * Validates an incoming FCM data payload:
     * - Must contain non-blank `text`.
     * - Must carry a sender identifier (`sender`, `sender_uid`, or `from_uid`) that matches
     *   [allowedSenderAccount] strictly. Everything else is ignored.
     * - `minutes` defaults to 10 and is clamped to 5..10 minutes.
     */
    fun parseAndValidate(
        data: Map<String, String>,
        allowedSenderAccount: String,
        nowMillis: Long
    ): VanshMessage? {
        val allowed = allowedSenderAccount.trim()
        if (allowed.isEmpty()) return null

        val sender = (data["sender_uid"] ?: data["sender"] ?: data["from_uid"])?.trim().orEmpty()
        if (sender.isEmpty() || !constantTimeEquals(sender, allowed)) return null

        val text = data["text"]?.trim().orEmpty()
        if (text.isEmpty()) return null

        val minutes = parseDurationMinutes(data["minutes"])
        return VanshMessage(
            id = UUID.randomUUID().toString(),
            text = text,
            receivedAtMillis = nowMillis,
            expiresAtMillis = nowMillis + minutes * 60_000L
        )
    }

    fun parseDurationMinutes(raw: String?): Int {
        val parsed = raw?.trim()?.toIntOrNull() ?: return DEFAULT_MINUTES
        return parsed.coerceIn(MIN_MINUTES, MAX_MINUTES)
    }

    fun createTestMessage(
        text: String,
        nowMillis: Long,
        minutes: Int = DEFAULT_MINUTES
    ): VanshMessage {
        val clamped = minutes.coerceIn(MIN_MINUTES, MAX_MINUTES)
        return VanshMessage(
            id = UUID.randomUUID().toString(),
            text = text.trim(),
            receivedAtMillis = nowMillis,
            expiresAtMillis = nowMillis + clamped * 60_000L
        )
    }

    fun isActive(message: VanshMessage?, nowMillis: Long): Boolean {
        return message != null && message.text.isNotBlank() && nowMillis < message.expiresAtMillis
    }

    fun ensureNotificationChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.vansh_notif_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.vansh_notif_channel_desc)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)
    }

    /**
     * Lock-screen safe alert: NEVER includes the message text, only "A message from Vansh".
     */
    fun postPrivacyNotification(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        ensureNotificationChannel(context)
        val openHome = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        val pending = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            openHome,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alertTitle = context.getString(R.string.vansh_notif_title)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(alertTitle)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pending)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission revoked concurrently
        }
    }

    fun openHamaraKhat(context: Context): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(HAMARA_KHAT_PACKAGE)
            ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var diff = 0
        for (i in a.indices) {
            diff = diff or (a[i].code xor b[i].code)
        }
        return diff == 0
    }
}
