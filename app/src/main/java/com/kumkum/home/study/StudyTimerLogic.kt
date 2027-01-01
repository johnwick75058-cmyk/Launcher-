package com.kumkum.home.study

import com.kumkum.home.model.StudyData
import com.kumkum.home.music.MusicMinutesLogic
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.ceil

/**
 * Pure 25-minute Study Timer logic with midnight splitting, 7-day retention,
 * early-stop handling, and completion detection across screen-off / restarts.
 */
object StudyTimerLogic {
    const val SESSION_DURATION_MINUTES = 25
    const val SESSION_DURATION_MS = SESSION_DURATION_MINUTES * 60_000L
    const val RETENTION_DAYS = 7

    private val shortDays = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    fun startSession(
        data: StudyData,
        nowMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): StudyData {
        return StudyData(
            daysMs = pruneToLast7Days(data.daysMs, nowMillis, timeZone),
            activeStartedAtMillis = nowMillis,
            activeEndsAtMillis = nowMillis + SESSION_DURATION_MS,
            pendingCelebration = false
        )
    }

    fun isStudying(data: StudyData, nowMillis: Long): Boolean {
        val ends = data.activeEndsAtMillis ?: return false
        return nowMillis < ends
    }

    fun remainingMillis(data: StudyData, nowMillis: Long): Long {
        val ends = data.activeEndsAtMillis ?: return 0L
        return (ends - nowMillis).coerceAtLeast(0L)
    }

    fun remainingMinutesCeil(data: StudyData, nowMillis: Long): Int {
        val rem = remainingMillis(data, nowMillis)
        if (rem <= 0L) return 0
        return ceil(rem / 60_000.0).toInt().coerceIn(1, SESSION_DURATION_MINUTES)
    }

    fun progressElapsedFraction(data: StudyData, nowMillis: Long): Float {
        val started = data.activeStartedAtMillis ?: return 0f
        val ends = data.activeEndsAtMillis ?: return 0f
        val duration = (ends - started).coerceAtLeast(1L)
        return ((nowMillis - started).toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    }

    /**
     * Completes an active session once `nowMillis >= activeEndsAtMillis`.
     * Returns (updatedState, justCompleted).
     */
    fun completeIfExpired(
        data: StudyData,
        nowMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Pair<StudyData, Boolean> {
        val started = data.activeStartedAtMillis ?: return data to false
        val ends = data.activeEndsAtMillis ?: return data to false
        if (nowMillis < ends) return data to false

        val credited = addElapsedAcrossDays(data.daysMs, started, ends, timeZone)
        return StudyData(
            daysMs = pruneToLast7Days(credited, nowMillis, timeZone),
            activeStartedAtMillis = null,
            activeEndsAtMillis = null,
            pendingCelebration = true
        ) to true
    }

    /**
     * Ends an active session early after a 1-second hold.
     * Credits any completed whole minutes studied so far without triggering celebration.
     */
    fun endEarly(
        data: StudyData,
        nowMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): StudyData {
        val started = data.activeStartedAtMillis
        val updatedDays = if (started != null && nowMillis > started) {
            val wholeMinutes = ((nowMillis - started) / 60_000L).coerceAtMost(SESSION_DURATION_MINUTES.toLong())
            if (wholeMinutes > 0L) {
                addElapsedAcrossDays(data.daysMs, started, started + wholeMinutes * 60_000L, timeZone)
            } else {
                data.daysMs
            }
        } else {
            data.daysMs
        }
        return StudyData(
            daysMs = pruneToLast7Days(updatedDays, nowMillis, timeZone),
            activeStartedAtMillis = null,
            activeEndsAtMillis = null,
            pendingCelebration = false
        )
    }

    fun acknowledgeCelebration(data: StudyData): StudyData {
        return data.copy(pendingCelebration = false)
    }

    fun todayStudyMinutes(
        data: StudyData,
        nowMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Int {
        val todayKey = MusicMinutesLogic.dateKeyForMillis(nowMillis, timeZone)
        return MusicMinutesLogic.msToMinutes(data.daysMs[todayKey] ?: 0L)
    }

    fun last7DaysBreakdown(
        data: StudyData,
        nowMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): List<Pair<String, Int>> {
        val pruned = pruneToLast7Days(data.daysMs, nowMillis, timeZone)
        val result = ArrayList<Pair<String, Int>>(RETENTION_DAYS)
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        for (offset in 0 until RETENTION_DAYS) {
            val key = MusicMinutesLogic.dateKeyForMillis(cal.timeInMillis, timeZone)
            val label = when (offset) {
                0 -> "Today"
                1 -> "Yesterday"
                else -> shortDays[(cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)]
            }
            result.add(label to MusicMinutesLogic.msToMinutes(pruned[key] ?: 0L))
            cal.add(Calendar.DAY_OF_MONTH, -1)
        }
        return result
    }

    private fun addElapsedAcrossDays(
        existing: Map<String, Long>,
        startMillis: Long,
        endMillis: Long,
        timeZone: TimeZone
    ): Map<String, Long> {
        if (endMillis <= startMillis) return existing
        val mutable = existing.toMutableMap()
        var cursor = startMillis
        while (cursor < endMillis) {
            val nextMidnight = MusicMinutesLogic.nextMidnightMillis(cursor, timeZone)
            val sliceEnd = minOf(endMillis, nextMidnight)
            val key = MusicMinutesLogic.dateKeyForMillis(cursor, timeZone)
            mutable[key] = (mutable[key] ?: 0L) + (sliceEnd - cursor)
            cursor = sliceEnd
        }
        return mutable
    }

    private fun pruneToLast7Days(
        days: Map<String, Long>,
        nowMillis: Long,
        timeZone: TimeZone
    ): Map<String, Long> {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val valid = HashSet<String>(RETENTION_DAYS)
        repeat(RETENTION_DAYS) {
            valid.add(MusicMinutesLogic.dateKeyForMillis(cal.timeInMillis, timeZone))
            cal.add(Calendar.DAY_OF_MONTH, -1)
        }
        return days.filterKeys { it in valid }
    }
}
