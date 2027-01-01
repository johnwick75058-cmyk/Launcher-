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
    private val hindiDays = arrayOf(
        "रविवार",     // Calendar.SUNDAY = 1
        "सोमवार",     // Calendar.MONDAY = 2
        "मंगलवार",    // Calendar.TUESDAY = 3
        "बुधवार",     // Calendar.WEDNESDAY = 4
        "गुरुवार",    // Calendar.THURSDAY = 5
        "शुक्रवार",   // Calendar.FRIDAY = 6
        "शनिवार"      // Calendar.SATURDAY = 7
    )

    private val hindiMonths = arrayOf(
        "जनवरी",
        "फरवरी",
        "मार्च",
        "अप्रैल",
        "मई",
        "जून",
        "जुलाई",
        "अगस्त",
        "सितंबर",
        "अक्टूबर",
        "नवंबर",
        "दिसंबर"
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

    fun formatHindiDateAndDay(calendar: Calendar): String {
        return formatHindiDateAndDay(
            dayOfWeekCalendar = calendar.get(Calendar.DAY_OF_WEEK),
            dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH),
            monthZeroIndexed = calendar.get(Calendar.MONTH)
        )
    }

    fun formatHindiDateAndDay(
        dayOfWeekCalendar: Int,
        dayOfMonth: Int,
        monthZeroIndexed: Int
    ): String {
        val dayIndex = (dayOfWeekCalendar - Calendar.SUNDAY).coerceIn(0, hindiDays.lastIndex)
        val monthIndex = monthZeroIndexed.coerceIn(0, hindiMonths.lastIndex)
        return "${hindiDays[dayIndex]}, $dayOfMonth ${hindiMonths[monthIndex]}"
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
