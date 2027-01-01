package com.kumkum.home.util

import java.util.Calendar

enum class GreetingPeriod {
    MORNING,
    AFTERNOON,
    EVENING,
    NIGHT
}

data class ClockDigitSlot(
    val key: String,
    val char: Char
)

object ClockFormatter {
    private val days = arrayOf(
        "Sunday",
        "Monday",
        "Tuesday",
        "Wednesday",
        "Thursday",
        "Friday",
        "Saturday"
    )

    private val months = arrayOf(
        "January",
        "February",
        "March",
        "April",
        "May",
        "June",
        "July",
        "August",
        "September",
        "October",
        "November",
        "December"
    )

    fun greetingPeriodForHour(hour24: Int): GreetingPeriod {
        val h = ((hour24 % 24) + 24) % 24
        return when (h) {
            in 5..11 -> GreetingPeriod.MORNING
            in 12..16 -> GreetingPeriod.AFTERNOON
            in 17..20 -> GreetingPeriod.EVENING
            else -> GreetingPeriod.NIGHT
        }
    }

    fun formatDateAndDay(calendar: Calendar): String {
        return formatDateAndDay(
            dayOfWeekCalendar = calendar.get(Calendar.DAY_OF_WEEK),
            dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH),
            monthZeroIndexed = calendar.get(Calendar.MONTH)
        )
    }

    fun formatDateAndDay(
        dayOfWeekCalendar: Int,
        dayOfMonth: Int,
        monthZeroIndexed: Int
    ): String {
        val dayIndex = (dayOfWeekCalendar - Calendar.SUNDAY).coerceIn(0, days.lastIndex)
        val monthIndex = monthZeroIndexed.coerceIn(0, months.lastIndex)
        return "${days[dayIndex]}, $dayOfMonth ${months[monthIndex]}"
    }

    fun formatTime(hour24: Int, minute: Int, is24Hour: Boolean): String {
        val safeHour24 = ((hour24 % 24) + 24) % 24
        val safeMinute = minute.coerceIn(0, 59)
        return if (is24Hour) {
            "%02d:%02d".format(safeHour24, safeMinute)
        } else {
            val h12 = when (val mod = safeHour24 % 12) {
                0 -> 12
                else -> mod
            }
            "%d:%02d".format(h12, safeMinute)
        }
    }

    /**
     * Splits a formatted time string ("9:59", "10:00", "23:45") into stable slot keys
     * anchored from the right so only changed digits trigger the rolling animation.
     */
    fun toDigitSlots(formattedTime: String): List<ClockDigitSlot> {
        val parts = formattedTime.split(":")
        val hourPart = parts.getOrElse(0) { "0" }
        val minutePart = parts.getOrElse(1) { "00" }
        val slots = ArrayList<ClockDigitSlot>(hourPart.length + 1 + minutePart.length)

        hourPart.forEachIndexed { idx, ch ->
            val posFromRight = hourPart.length - 1 - idx
            slots.add(ClockDigitSlot(key = "h$posFromRight", char = ch))
        }
        slots.add(ClockDigitSlot(key = "sep", char = ':'))
        minutePart.forEachIndexed { idx, ch ->
            val posFromRight = minutePart.length - 1 - idx
            slots.add(ClockDigitSlot(key = "m$posFromRight", char = ch))
        }
        return slots
    }
}
