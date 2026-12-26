package com.g3tech.paceful.ui.utils

import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Locale

/** True if [date] is today or later, up to the last day of the current calendar week (device locale). */
fun isInCurrentWeek(
    date: LocalDate,
    today: LocalDate = LocalDate.now(),
    locale: Locale = Locale.getDefault(),
): Boolean {
    val endOfWeek = endOfCurrentWeek(today, locale)
    return !date.isBefore(today) && !date.isAfter(endOfWeek)
}

/** Last day of the calendar week containing [today] (device locale). */
fun endOfCurrentWeek(
    today: LocalDate = LocalDate.now(),
    locale: Locale = Locale.getDefault(),
): LocalDate = today.with(WeekFields.of(locale).dayOfWeek(), 7)
