package com.kumkum.home.data

import com.kumkum.home.model.ImportantDay
import java.util.Calendar
import java.util.TimeZone

enum class ReminderUrgency {
    TODAY,
    TOMORROW
}

data class ActiveReminder(
    val day: ImportantDay,
    val urgency: ReminderUrgency
)

/**
 * Pure date/time math for Important Days visibility windows and notification triggers.
 * Window: from exactly 24 hours before start of the day ("Tomorrow: <title>"),
 * switches to "Today: <title>" on the day itself, and disappears at end of day.
 */
object ImportantDayLogic {
    private const val DAY_MILLIS = 24L * 60L * 60L * 1000L

    private val shortMonths = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    fun dayStartMillis(day: ImportantDay, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            clear()
            set(Calendar.YEAR, day.year)
            set(Calendar.MONTH, (day.month - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, day.dayOfMonth.coerceIn(1, 31))
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun dayEndExclusiveMillis(day: ImportantDay, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = dayStartMillis(day, timeZone)
            add(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.timeInMillis
    }

    fun dayBeforeStartMillis(day: ImportantDay, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = dayStartMillis(day, timeZone)
            add(Calendar.DAY_OF_MONTH, -1)
        }
        return cal.timeInMillis
    }

    /**
     * Returns active reminders ordered nearest-first (TODAY before TOMORROW, then optional time, then title).
     */
    fun getActiveReminders(
        days: List<ImportantDay>,
        nowMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): List<ActiveReminder> {
        val active = ArrayList<ActiveReminder>()
        for (day in days) {
            val start = dayStartMillis(day, timeZone)
            val endExclusive = dayEndExclusiveMillis(day, timeZone)
            val tomorrowWindowStart = start - DAY_MILLIS

            when {
                nowMillis in start until endExclusive -> active.add(ActiveReminder(day, ReminderUrgency.TODAY))
                nowMillis in tomorrowWindowStart until start -> active.add(ActiveReminder(day, ReminderUrgency.TOMORROW))
            }
        }
        return active.sortedWith(
            compareBy<ActiveReminder> { if (it.urgency == ReminderUrgency.TODAY) 0 else 1 }
                .thenBy { dayStartMillis(it.day, timeZone) }
                .thenBy { timeSortKey(it.day) }
                .thenBy { it.day.title.lowercase() }
        )
    }

    /**
     * Returns upcoming (including today) important days sorted chronologically for Settings > Important Days.
     */
    fun getUpcomingDays(
        days: List<ImportantDay>,
        nowMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): List<ImportantDay> {
        return days
            .filter { dayEndExclusiveMillis(it, timeZone) > nowMillis }
            .sortedWith(
                compareBy<ImportantDay> { dayStartMillis(it, timeZone) }
                    .thenBy { timeSortKey(it) }
                    .thenBy { it.title.lowercase() }
            )
    }

    /**
     * Optional notification trigger times:
     * - 24h before (exact event time - 24h if time set, else 09:00 AM the day before)
     * - Morning of the day (08:00 AM)
     */
    fun computeNotificationTriggers(
        day: ImportantDay,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Pair<Long, Long> {
        val calBefore = Calendar.getInstance(timeZone).apply {
            clear()
            set(Calendar.YEAR, day.year)
            set(Calendar.MONTH, (day.month - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, day.dayOfMonth.coerceIn(1, 31))
            if (day.hour != null && day.minute != null) {
                set(Calendar.HOUR_OF_DAY, day.hour.coerceIn(0, 23))
                set(Calendar.MINUTE, day.minute.coerceIn(0, 59))
            } else {
                set(Calendar.HOUR_OF_DAY, 9)
                set(Calendar.MINUTE, 0)
            }
            add(Calendar.DAY_OF_MONTH, -1)
        }
        val calMorning = Calendar.getInstance(timeZone).apply {
            clear()
            set(Calendar.YEAR, day.year)
            set(Calendar.MONTH, (day.month - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, day.dayOfMonth.coerceIn(1, 31))
            set(Calendar.HOUR_OF_DAY, 8)
            set(Calendar.MINUTE, 0)
        }
        return calBefore.timeInMillis to calMorning.timeInMillis
    }

    fun formatDateShort(day: ImportantDay): String {
        val m = shortMonths[(day.month - 1).coerceIn(0, 11)]
        return "${day.dayOfMonth} $m ${day.year}"
    }

    fun formatTimeOptional(hour: Int?, minute: Int?, is24Hour: Boolean): String? {
        if (hour == null || minute == null) return null
        val h = hour.coerceIn(0, 23)
        val m = minute.coerceIn(0, 59)
        return if (is24Hour) {
            "%02d:%02d".format(h, m)
        } else {
            val suffix = if (h < 12) "am" else "pm"
            val h12 = when (val mod = h % 12) {
                0 -> 12
                else -> mod
            }
            "%d:%02d %s".format(h12, m, suffix)
        }
    }

    private fun timeSortKey(day: ImportantDay): Int {
        val h = day.hour ?: 24
        val m = day.minute ?: 0
        return h * 60 + m
    }
}
