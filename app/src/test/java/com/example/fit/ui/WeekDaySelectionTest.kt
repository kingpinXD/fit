package com.example.fit.ui

import com.example.fit.data.DayInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class WeekDaySelectionTest {

    private val weeks = listOf(1, 2, 3)
    private val days = listOf("Upper", "Lower", "Full")

    @Test
    fun `week picks the initial day's week at start`() {
        assertEquals(2, selectWeek(weeks, currentWeek = null, initialDay = DayInfo(2, "Lower")))
    }

    @Test
    fun `week picks the last week when everything is done`() {
        assertEquals(3, selectWeek(weeks, currentWeek = null, initialDay = null))
    }

    @Test
    fun `week falls back to the first when the initial week is missing`() {
        assertEquals(1, selectWeek(weeks, currentWeek = null, initialDay = DayInfo(9, "Lower")))
    }

    @Test
    fun `week is kept after recreate`() {
        assertNull(selectWeek(weeks, currentWeek = 1, initialDay = DayInfo(2, "Lower")))
    }

    @Test
    fun `week waits for weeks to load`() {
        assertNull(selectWeek(emptyList(), currentWeek = null, initialDay = null))
    }

    @Test
    fun `day picks the initial day at start`() {
        val selection = selectDay(days, null, selectedWeek = 2, initialDay = DayInfo(2, "Lower"), userChangedWeek = false)
        assertEquals(DaySelection("Lower", keepExercise = false), selection)
    }

    @Test
    fun `day picks the last day when everything is done`() {
        val selection = selectDay(days, null, selectedWeek = 3, initialDay = null, userChangedWeek = false)
        assertEquals(DaySelection("Full", keepExercise = false), selection)
    }

    @Test
    fun `day picks the first day when the initial day is in another week`() {
        val selection = selectDay(days, null, selectedWeek = 1, initialDay = DayInfo(2, "Lower"), userChangedWeek = false)
        assertEquals(DaySelection("Upper", keepExercise = false), selection)
    }

    @Test
    fun `day and exercise are kept after recreate`() {
        val selection = selectDay(days, "Full", selectedWeek = 2, initialDay = DayInfo(2, "Lower"), userChangedWeek = false)
        assertEquals(DaySelection("Full", keepExercise = true), selection)
    }

    @Test
    fun `user week change picks the first day and clears the exercise`() {
        val selection = selectDay(days, "Full", selectedWeek = 3, initialDay = DayInfo(2, "Lower"), userChangedWeek = true)
        assertEquals(DaySelection("Upper", keepExercise = false), selection)
    }

    @Test
    fun `day missing from a changed list falls back to the first`() {
        val selection = selectDay(days, "Arms", selectedWeek = 2, initialDay = null, userChangedWeek = false)
        assertEquals(DaySelection("Upper", keepExercise = false), selection)
    }

    @Test
    fun `day waits for days to load`() {
        assertNull(selectDay(emptyList(), "Full", selectedWeek = 2, initialDay = null, userChangedWeek = true))
    }
}
