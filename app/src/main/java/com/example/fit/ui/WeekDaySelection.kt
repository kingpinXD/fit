package com.example.fit.ui

import com.example.fit.data.DayInfo

/** The day to show, and whether the currently selected exercise still belongs to it. */
internal data class DaySelection(val day: String, val keepExercise: Boolean)

/**
 * The week to select once weeks load, or null to leave the current one alone.
 * Only picks when nothing is selected yet: the first incomplete week, else the last week.
 */
internal fun selectWeek(weeks: List<Int>, currentWeek: Int?, initialDay: DayInfo?): Int? {
    if (weeks.isEmpty() || currentWeek != null) return null
    val target = initialDay?.weekNumber ?: weeks.last()
    return if (target in weeks) target else weeks.first()
}

/**
 * The day to select when the day list loads or changes, or null while it is empty.
 * A week picked by the user starts at its first day. A day already selected is kept, so a
 * recreated activity (fold/unfold) keeps its place. Otherwise this is app start: the first
 * incomplete day, or the last day when everything is done.
 */
internal fun selectDay(
    days: List<String>,
    currentDay: String?,
    selectedWeek: Int?,
    initialDay: DayInfo?,
    userChangedWeek: Boolean
): DaySelection? {
    if (days.isEmpty()) return null
    if (userChangedWeek) return DaySelection(days.first(), keepExercise = false)
    if (currentDay != null) {
        if (currentDay in days) return DaySelection(currentDay, keepExercise = true)
        return DaySelection(days.first(), keepExercise = false)
    }
    return DaySelection(startDay(days, selectedWeek, initialDay), keepExercise = false)
}

private fun startDay(days: List<String>, selectedWeek: Int?, initialDay: DayInfo?): String {
    if (initialDay == null) return days.last()
    if (initialDay.weekNumber != selectedWeek) return days.first()
    return initialDay.dayName.takeIf { it in days } ?: days.first()
}
