package com.example.fit.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class AdaptiveLayoutTest {

    @Test
    fun `barbell becomes BB`() {
        assertEquals("BB Bench Press", shortExerciseName("Barbell Bench Press"))
    }

    @Test
    fun `dumbbell becomes DB`() {
        assertEquals("DB Row", shortExerciseName("Dumbbell Row"))
    }

    @Test
    fun `plural barbells stays unchanged`() {
        assertEquals("Barbells", shortExerciseName("Barbells"))
    }

    @Test
    fun `machine stays unchanged`() {
        assertEquals("Machine Chest Press", shortExerciseName("Machine Chest Press"))
    }

    @Test
    fun `cover screen width is side by side`() {
        assertTrue(isSideBySide(475f))
        assertTrue(isSideBySide(440f))
    }

    @Test
    fun `phone width below 440 stays stacked`() {
        assertFalse(isSideBySide(439.9f))
        assertFalse(isSideBySide(411f))
    }
}
