package com.kumkum.home

import com.kumkum.home.model.StudyData
import com.kumkum.home.music.MusicMinutesLogic
import com.kumkum.home.study.StudyTimerLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class StudyTimerLogicTest {

    private val utc = TimeZone.getTimeZone("UTC")

    private fun utcMillis(year: Int, month1Based: Int, day: Int, hour: Int, minute: Int): Long {
        return Calendar.getInstance(utc).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1Based - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun startSessionCreates25MinuteWindowAndComputesRemainingCeil() {
        val start = utcMillis(2027, 1, 10, 14, 0)
        val started = StudyTimerLogic.startSession(StudyData(), start, utc)

        assertTrue(StudyTimerLogic.isStudying(started, start))
        assertEquals(25, StudyTimerLogic.remainingMinutesCeil(started, start))
        assertEquals(0f, StudyTimerLogic.progressElapsedFraction(started, start), 0.001f)

        val sevenMinIn = start + 7 * 60_000L
        assertEquals(18, StudyTimerLogic.remainingMinutesCeil(started, sevenMinIn))
        assertEquals(7f / 25f, StudyTimerLogic.progressElapsedFraction(started, sevenMinIn), 0.001f)

        val sevenMinOneSec = start + 7 * 60_000L + 1_000L
        assertEquals(18, StudyTimerLogic.remainingMinutesCeil(started, sevenMinOneSec))
        assertFalse(StudyTimerLogic.isStudying(started, start + 25 * 60_000L))
    }

    @Test
    fun completeIfExpiredSplitsAcrossMidnightAndSetsCelebration() {
        val start = utcMillis(2027, 1, 10, 23, 50)
        val started = StudyTimerLogic.startSession(StudyData(), start, utc)

        val beforeEnd = start + 24 * 60_000L
        val (stillActive, earlyFlag) = StudyTimerLogic.completeIfExpired(started, beforeEnd, utc)
        assertFalse(earlyFlag)
        assertTrue(StudyTimerLogic.isStudying(stillActive, beforeEnd))

        val afterEnd = start + 26 * 60_000L
        val (completed, justCompleted) = StudyTimerLogic.completeIfExpired(started, afterEnd, utc)
        assertTrue(justCompleted)
        assertNull(completed.activeEndsAtMillis)
        assertNull(completed.activeStartedAtMillis)
        assertTrue(completed.pendingCelebration)

        val day1Key = MusicMinutesLogic.dateKeyForMillis(start, utc)
        val day2Key = MusicMinutesLogic.dateKeyForMillis(afterEnd, utc)
        assertEquals(10 * 60_000L, completed.daysMs[day1Key])
        assertEquals(15 * 60_000L, completed.daysMs[day2Key])
        assertEquals(15, StudyTimerLogic.todayStudyMinutes(completed, afterEnd, utc))

        val dismissed = StudyTimerLogic.acknowledgeCelebration(completed)
        assertFalse(dismissed.pendingCelebration)
    }

    @Test
    fun endEarlyCreditsWholeCompletedMinutesWithoutCelebration() {
        val start = utcMillis(2027, 1, 10, 16, 0)
        val started = StudyTimerLogic.startSession(StudyData(), start, utc)

        val after9m40s = start + 9 * 60_000L + 40_000L
        val ended = StudyTimerLogic.endEarly(started, after9m40s, utc)

        assertFalse(StudyTimerLogic.isStudying(ended, after9m40s))
        assertFalse(ended.pendingCelebration)
        assertEquals(9, StudyTimerLogic.todayStudyMinutes(ended, after9m40s, utc))

        val after30s = start + 30_000L
        val endedTooSoon = StudyTimerLogic.endEarly(started, after30s, utc)
        assertEquals(0, StudyTimerLogic.todayStudyMinutes(endedTooSoon, after30s, utc))
    }

    @Test
    fun prunesHistoryOlderThanSevenDaysAndBuildsBreakdown() {
        val today = utcMillis(2027, 1, 10, 12, 0)
        val oldKey = MusicMinutesLogic.dateKeyForMillis(utcMillis(2027, 1, 1, 12, 0), utc) // 9 days ago
        val yesterdayKey = MusicMinutesLogic.dateKeyForMillis(utcMillis(2027, 1, 9, 12, 0), utc)
        val todayKey = MusicMinutesLogic.dateKeyForMillis(today, utc)

        val data = StudyData(
            daysMs = mapOf(
                oldKey to 50 * 60_000L,
                yesterdayKey to 25 * 60_000L,
                todayKey to 50 * 60_000L
            )
        )
        val started = StudyTimerLogic.startSession(data, today, utc)
        assertFalse(oldKey in started.daysMs)
        assertTrue(yesterdayKey in started.daysMs)

        val breakdown = StudyTimerLogic.last7DaysBreakdown(started, today, utc)
        assertEquals(7, breakdown.size)
        assertEquals("Today" to 50, breakdown[0])
        assertEquals("Yesterday" to 25, breakdown[1])
        assertEquals(0, breakdown[6].second)
    }
}
