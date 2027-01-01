package com.kumkum.home.reminders

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.kumkum.home.R
import com.kumkum.home.data.ImportantDayLogic
import com.kumkum.home.model.ImportantDay

/**
 * Battery-friendly one-shot AlarmManager scheduler for Important Day notifications.
 * No constant background running, no wake locks, and no exact-alarm permission required.
 */
object ReminderScheduler {
    const val CHANNEL_ID = "important_days"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_MESSAGE = "extra_message"
    const val EXTRA_NOTIF_ID = "extra_notif_id"

    private const val REQUEST_CODE_BEFORE = 100
    private const val REQUEST_CODE_MORNING = 200

    fun ensureNotificationChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val existing = manager.getNotificationChannel(CHANNEL_ID)
        if (existing != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notif_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notif_channel_desc)
        }
        manager.createNotificationChannel(channel)
    }

    fun syncAllAlarms(context: Context, days: List<ImportantDay>, nowMillis: Long = System.currentTimeMillis()) {
        days.forEach { day ->
            if (day.notifyEnabled) {
                scheduleForDay(context, day, nowMillis)
            } else {
                cancelForDay(context, day.id)
            }
        }
    }

    fun scheduleForDay(context: Context, day: ImportantDay, nowMillis: Long = System.currentTimeMillis()) {
        cancelForDay(context, day.id)
        if (!day.notifyEnabled) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val (beforeMillis, morningMillis) = ImportantDayLogic.computeNotificationTriggers(day)

        if (beforeMillis > nowMillis) {
            scheduleSingleAlarm(
                context = context,
                alarmManager = alarmManager,
                requestCode = requestCodeFor(day.id, REQUEST_CODE_BEFORE),
                triggerAtMillis = beforeMillis,
                title = context.getString(R.string.days_tomorrow_prefix, day.title),
                message = ImportantDayLogic.formatDateShort(day)
            )
        }

        if (morningMillis > nowMillis) {
            scheduleSingleAlarm(
                context = context,
                alarmManager = alarmManager,
                requestCode = requestCodeFor(day.id, REQUEST_CODE_MORNING),
                triggerAtMillis = morningMillis,
                title = context.getString(R.string.days_today_prefix, day.title),
                message = ImportantDayLogic.formatDateShort(day)
            )
        }
    }

    fun cancelForDay(context: Context, dayId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        for (offset in listOf(REQUEST_CODE_BEFORE, REQUEST_CODE_MORNING)) {
            val code = requestCodeFor(dayId, offset)
            val intent = Intent(context, ReminderReceiver::class.java)
            val pending = PendingIntent.getBroadcast(
                context,
                code,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pending != null) {
                alarmManager.cancel(pending)
                pending.cancel()
            }
        }
    }

    private fun scheduleSingleAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        triggerAtMillis: Long,
        title: String,
        message: String
    ) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_MESSAGE, message)
            putExtra(EXTRA_NOTIF_ID, requestCode)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
        } catch (_: SecurityException) {
            // Safe fallback if system restricts alarms
        }
    }

    private fun requestCodeFor(dayId: String, offset: Int): Int {
        return (dayId.hashCode() and 0x00FFFFFF) + offset * 1000
    }
}
