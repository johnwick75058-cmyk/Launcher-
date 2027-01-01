package com.kumkum.home.music

import com.kumkum.home.model.DailyMusicStats
import com.kumkum.home.model.MusicSource
import com.kumkum.home.model.MusicTrackerData
import com.kumkum.home.util.ClockDigitSlot
import java.util.Calendar
import java.util.TimeZone

/**
 * Pure event-driven music listening accounting.
 * Splits elapsed PLAYING segments across midnight boundaries and retains only the last 7 days.
 */
object MusicMinutesLogic {
    const val RETENTION_DAYS = 7
    private const val MAX_SINGLE_SEGMENT_MS = 6L * 60L * 60L * 1000L // Safety cap against bogus clock jumps

    private val shortDays = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    fun sourceForPackage(packageName: String): MusicSource {
        return when (packageName) {
            "com.spotify.music", "com.spotify.lite" -> MusicSource.SPOTIFY
            "com.google.android.apps.youtube.music" -> MusicSource.YOUTUBE_MUSIC
            else -> MusicSource.OTHER
        }
    }

    fun dateKeyForMillis(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(y, m, d)
    }

    fun nextMidnightMillis(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): Long {
        return Calendar.getInstance(timeZone).apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_MONTH, 1)
        }.timeInMillis
    }

    fun flushActiveSegment(
        data: MusicTrackerData,
        nowMillis: Long,
        nextActiveSource: MusicSource?,
        timeZone: TimeZone = TimeZone.getDefault()
    ): MusicTrackerData {
        val activeSrc = data.activeSource
        val startedAt = data.activeSinceMillis
        val updatedDays = if (activeSrc != null && startedAt != null && nowMillis > startedAt) {
            val cappedEnd = minOf(nowMillis, startedAt + MAX_SINGLE_SEGMENT_MS)
            addElapsedAcrossDays(data.days, startedAt, cappedEnd, activeSrc, timeZone)
        } else {
            pruneToLast7Days(data.days, nowMillis, timeZone)
        }
        return MusicTrackerData(
            days = updatedDays,
            activeSource = nextActiveSource,
            activeSinceMillis = if (nextActiveSource != null) nowMillis else null
        )
    }

    fun addElapsedAcrossDays(
        existingDays: Map<String, DailyMusicStats>,
        startMillis: Long,
        endMillis: Long,
        source: MusicSource,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Map<String, DailyMusicStats> {
        if (endMillis <= startMillis) return pruneToLast7Days(existingDays, endMillis, timeZone)
        val mutable = existingDays.toMutableMap()
        var cursor = startMillis
        while (cursor < endMillis) {
            val nextMidnight = nextMidnightMillis(cursor, timeZone)
            val sliceEnd = minOf(endMillis, nextMidnight)
            val delta = sliceEnd - cursor
            val key = dateKeyForMillis(cursor, timeZone)
            val current = mutable[key] ?: DailyMusicStats(dateKey = key)
            mutable[key] = when (source) {
                MusicSource.SPOTIFY -> current.copy(
                    spotifyMs = current.spotifyMs + delta,
                    totalMs = current.totalMs + delta
                )
                MusicSource.YOUTUBE_MUSIC -> current.copy(
                    ytMusicMs = current.ytMusicMs + delta,
                    totalMs = current.totalMs + delta
                )
                MusicSource.OTHER -> current.copy(
                    otherMs = current.otherMs + delta,
                    totalMs = current.totalMs + delta
                )
            }
            cursor = sliceEnd
        }
        return pruneToLast7Days(mutable, endMillis, timeZone)
    }

    fun pruneToLast7Days(
        days: Map<String, DailyMusicStats>,
        nowMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Map<String, DailyMusicStats> {
        val validKeys = buildLast7DateKeys(nowMillis, timeZone).toSet()
        return days.filterKeys { it in validKeys }
    }

    fun liveStatsForToday(
        data: MusicTrackerData,
        nowMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): DailyMusicStats {
        val todayKey = dateKeyForMillis(nowMillis, timeZone)
        val flushed = flushActiveSegment(data, nowMillis, nextActiveSource = null, timeZone = timeZone)
        return flushed.days[todayKey] ?: DailyMusicStats(dateKey = todayKey)
    }

    fun last7DaysBreakdown(
        data: MusicTrackerData,
        nowMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): List<Pair<String, DailyMusicStats>> {
        val flushed = flushActiveSegment(data, nowMillis, nextActiveSource = null, timeZone = timeZone)
        val result = ArrayList<Pair<String, DailyMusicStats>>(RETENTION_DAYS)
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        for (offset in 0 until RETENTION_DAYS) {
            val dayKey = dateKeyForMillis(cal.timeInMillis, timeZone)
            val label = when (offset) {
                0 -> "Today"
                1 -> "Yesterday"
                else -> shortDays[(cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)]
            }
            result.add(label to (flushed.days[dayKey] ?: DailyMusicStats(dateKey = dayKey)))
            cal.add(Calendar.DAY_OF_MONTH, -1)
        }
        return result
    }

    fun msToMinutes(ms: Long): Int = (ms / 60_000L).toInt().coerceAtLeast(0)

    /**
     * Right-anchored digit slots so changing 47 -> 48 only rolls '7' -> '8'.
     */
    fun toNumberSlots(number: Int): List<ClockDigitSlot> {
        val str = number.coerceAtLeast(0).toString()
        return str.mapIndexed { idx, ch ->
            val posFromRight = str.length - 1 - idx
            ClockDigitSlot(key = "n$posFromRight", char = ch)
        }
    }

    private fun buildLast7DateKeys(nowMillis: Long, timeZone: TimeZone): List<String> {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        return List(RETENTION_DAYS) {
            val key = dateKeyForMillis(cal.timeInMillis, timeZone)
            cal.add(Calendar.DAY_OF_MONTH, -1)
            key
        }
    }
}
