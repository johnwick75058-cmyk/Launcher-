package com.kumkum.home

import com.kumkum.home.util.ClockFormatter
import com.kumkum.home.util.GreetingPeriod
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class ClockFormatterTest {

    @Test
    fun greetingPeriodCoversAllDayRanges() {
        assertEquals(GreetingPeriod.NIGHT, ClockFormatter.greetingPeriodForHour(0))
        assertEquals(GreetingPeriod.NIGHT, ClockFormatter.greetingPeriodForHour(4))
        assertEquals(GreetingPeriod.MORNING, ClockFormatter.greetingPeriodForHour(5))
        assertEquals(GreetingPeriod.MORNING, ClockFormatter.greetingPeriodForHour(11))
        assertEquals(GreetingPeriod.AFTERNOON, ClockFormatter.greetingPeriodForHour(12))
        assertEquals(GreetingPeriod.AFTERNOON, ClockFormatter.greetingPeriodForHour(16))
        assertEquals(GreetingPeriod.EVENING, ClockFormatter.greetingPeriodForHour(17))
        assertEquals(GreetingPeriod.EVENING, ClockFormatter.greetingPeriodForHour(20))
        assertEquals(GreetingPeriod.NIGHT, ClockFormatter.greetingPeriodForHour(21))
        assertEquals(GreetingPeriod.NIGHT, ClockFormatter.greetingPeriodForHour(23))
    }

    @Test
    fun formatsHindiDateAndDayInDevanagari() {
        val result = ClockFormatter.formatHindiDateAndDay(
            dayOfWeekCalendar = Calendar.FRIDAY,
            dayOfMonth = 1,
            monthZeroIndexed = Calendar.JANUARY
        )
        assertEquals("शुक्रवार, 1 जनवरी", result)

        val sunday = ClockFormatter.formatHindiDateAndDay(
            dayOfWeekCalendar = Calendar.SUNDAY,
            dayOfMonth = 15,
            monthZeroIndexed = Calendar.AUGUST
        )
        assertEquals("रविवार, 15 अगस्त", sunday)
    }

    @Test
    fun formats12And24HourTimeCorrectly() {
        assertEquals("12:05", ClockFormatter.formatTime(0, 5, is24Hour = false))
        assertEquals("9:30", ClockFormatter.formatTime(9, 30, is24Hour = false))
        assertEquals("12:45", ClockFormatter.formatTime(12, 45, is24Hour = false))
        assertEquals("7:09", ClockFormatter.formatTime(19, 9, is24Hour = false))
        assertEquals("00:05", ClockFormatter.formatTime(0, 5, is24Hour = true))
        assertEquals("19:09", ClockFormatter.formatTime(19, 9, is24Hour = true))
    }

    @Test
    fun toDigitSlotsAnchorsKeysFromRightSoOnlyChangedDigitsRoll() {
        val nineFiftyNine = ClockFormatter.toDigitSlots("9:59")
        val tenZeroZero = ClockFormatter.toDigitSlots("10:00")

        assertEquals(listOf("h0", "sep", "m1", "m0"), nineFiftyNine.map { it.key })
        assertEquals(listOf("h1", "h0", "sep", "m1", "m0"), tenZeroZero.map { it.key })

        val m1Before = ClockFormatter.toDigitSlots("10:23")
        val m1After = ClockFormatter.toDigitSlots("10:24")
        val changedKeys = m1Before.zip(m1After)
            .filter { (a, b) -> a.char != b.char }
            .map { it.second.key }
        assertEquals(listOf("m0"), changedKeys)
    }
}
