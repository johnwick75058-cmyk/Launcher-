package com.kumkum.home

import com.kumkum.home.data.ImportantDayLogic
import com.kumkum.home.data.ReminderUrgency
import com.kumkum.home.model.ImportantDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ImportantDayLogicTest {
    private val utc: TimeZone = TimeZone.getTimeZone("UTC")

    private fun millis(year: Int, month: Int, day: Int, hour: Int = 0, minute: Int = 0, sec: Int = 0): Long {
        return Calendar.getInstance(utc).apply {
            clear()
            set(year, month - 1, day, hour, minute, sec)
        }.timeInMillis
    }

    @Test
    fun reminderAppearsExactly24HoursBeforeSwitchesAtMidnightAndDisappearsAfterDay() {
        val exam = ImportantDay("1", "Optometry test", 2027, 1, 10, hour = 10, minute = 30)

        // 1 second before the 24h window -> hidden
        assertTrue(ImportantDayLogic.getActiveReminders(listOf(exam), millis(2027, 1, 8, 23, 59, 59), utc).isEmpty())

        // Exactly 24h before day start -> Tomorrow
        val tomorrow = ImportantDayLogic.getActiveReminders(listOf(exam), millis(2027, 1, 9, 0, 0, 0), utc)
        assertEquals(1, tomorrow.size)
        assertEquals(ReminderUrgency.TOMORROW, tomorrow[0].urgency)

        // Still Tomorrow at 23:59:59 on Jan 9
        val lateTomorrow = ImportantDayLogic.getActiveReminders(listOf(exam), millis(2027, 1, 9, 23, 59, 59), utc)
        assertEquals(ReminderUrgency.TOMORROW, lateTomorrow[0].urgency)

        // Midnight on Jan 10 -> Today
        val todayStart = ImportantDayLogic.getActiveReminders(listOf(exam), millis(2027, 1, 10, 0, 0, 0), utc)
        assertEquals(ReminderUrgency.TODAY, todayStart[0].urgency)

        // End of Jan 10 -> still Today
        val todayEnd = ImportantDayLogic.getActiveReminders(listOf(exam), millis(2027, 1, 10, 23, 59, 59), utc)
        assertEquals(ReminderUrgency.TODAY, todayEnd[0].urgency)

        // Midnight Jan 11 -> disappears automatically
        assertTrue(ImportantDayLogic.getActiveReminders(listOf(exam), millis(2027, 1, 11, 0, 0, 0), utc).isEmpty())
    }

    @Test
    fun overlappingRemindersOrderNearestTodayBeforeTomorrowAndEarlierTimeFirst() {
        val tomorrowEvent = ImportantDay("a", "Tomorrow event", 2027, 1, 11)
        val todayLate = ImportantDay("b", "Late exam", 2027, 1, 10, hour = 15, minute = 0)
        val todayEarly = ImportantDay("c", "Morning lab", 2027, 1, 10, hour = 9, minute = 0)

        val active = ImportantDayLogic.getActiveReminders(
            listOf(tomorrowEvent, todayLate, todayEarly),
            millis(2027, 1, 10, 8, 0),
            utc
        )
        assertEquals(listOf("Morning lab", "Late exam", "Tomorrow event"), active.map { it.day.title })
    }

    @Test
    fun notificationTriggersHandleTimedAndAllDayEvents() {
        val timed = ImportantDay("1", "Optometry test", 2027, 1, 10, hour = 10, minute = 30)
        val (beforeTimed, morningTimed) = ImportantDayLogic.computeNotificationTriggers(timed, utc)
        assertEquals(millis(2027, 1, 9, 10, 30), beforeTimed)
        assertEquals(millis(2027, 1, 10, 8, 0), morningTimed)

        val allDay = ImportantDay("2", "Viva day", 2027, 1, 10)
        val (beforeAllDay, morningAllDay) = ImportantDayLogic.computeNotificationTriggers(allDay, utc)
        assertEquals(millis(2027, 1, 9, 9, 0), beforeAllDay)
        assertEquals(millis(2027, 1, 10, 8, 0), morningAllDay)
    }

    @Test
    fun formatsShortDateAndOptionalTime() {
        val day = ImportantDay("1", "Test", 2027, 1, 5, hour = 14, minute = 5)
        assertEquals("5 Jan 2027", ImportantDayLogic.formatDateShort(day))
        assertEquals("2:05 pm", ImportantDayLogic.formatTimeOptional(14, 5, is24Hour = false))
        assertEquals("14:05", ImportantDayLogic.formatTimeOptional(14, 5, is24Hour = true))
        assertEquals(null, ImportantDayLogic.formatTimeOptional(null, null, is24Hour = false))
    }
}
