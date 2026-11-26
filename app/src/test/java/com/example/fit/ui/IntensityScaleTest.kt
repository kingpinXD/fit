package com.example.fit.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class IntensityScaleTest {

    private fun defaultFor(target: String) = defaultValue(scaleFor(target), target)

    @Test
    fun `percent target picks percent scale`() {
        assertEquals(IntensityScale.PERCENT, scaleFor("80%"))
    }

    @Test
    fun `percent default 80 stays 80`() {
        assertEquals(80, defaultFor("80%"))
    }

    @Test
    fun `percent default 77_5 rounds up to 80`() {
        assertEquals(80, defaultFor("77.5%"))
    }

    @Test
    fun `percent default 87_5 rounds up to 90`() {
        assertEquals(90, defaultFor("87.5%"))
    }

    @Test
    fun `percent default 82_5 rounds up to 85`() {
        assertEquals(85, defaultFor("82.5%"))
    }

    @Test
    fun `percent default 67_5 rounds up to 70`() {
        assertEquals(70, defaultFor("67.5%"))
    }

    @Test
    fun `percent range takes upper end`() {
        assertEquals(80, defaultFor("75-80%"))
    }

    @Test
    fun `percent default clamped to 50 min`() {
        assertEquals(50, defaultFor("45%"))
    }

    @Test
    fun `percent default clamped to 100 max`() {
        assertEquals(100, defaultFor("110%"))
    }

    @Test
    fun `rpe range picks rpe scale and upper end`() {
        assertEquals(IntensityScale.RPE, scaleFor("8-9"))
        assertEquals(9, defaultFor("8-9"))
    }

    @Test
    fun `empty target picks rpe scale default 5`() {
        assertEquals(IntensityScale.RPE, scaleFor(""))
        assertEquals(5, defaultFor(""))
    }

    @Test
    fun `format percent rounds and adds unit`() {
        assertEquals("75%", format(IntensityScale.PERCENT, 74.999f))
    }

    @Test
    fun `format rpe is the bare number`() {
        assertEquals("8", format(IntensityScale.RPE, 8f))
    }

    @Test
    fun `observed percent on percent scale`() {
        assertEquals(80, observedValue("80%", IntensityScale.PERCENT))
    }

    @Test
    fun `observed rpe on rpe scale`() {
        assertEquals(8, observedValue("8", IntensityScale.RPE))
    }

    @Test
    fun `observed percent on rpe scale is null`() {
        assertNull(observedValue("80%", IntensityScale.RPE))
    }

    @Test
    fun `observed rpe on percent scale is null`() {
        assertNull(observedValue("8", IntensityScale.PERCENT))
    }

    @Test
    fun `observed blank is null`() {
        assertNull(observedValue("", IntensityScale.RPE))
        assertNull(observedValue(null, IntensityScale.RPE))
    }

    @Test
    fun `format then read back round-trips`() {
        val stored = format(IntensityScale.PERCENT, 75f)
        assertEquals(75, observedValue(stored, IntensityScale.PERCENT))
    }

    @Test
    fun `intensityLabel keeps percent and prefixes RPE`() {
        assertEquals("80%", intensityLabel("80%"))
        assertEquals("80%", intensityLabel(" 80% "))
        assertEquals("RPE 8", intensityLabel("8"))
        assertEquals("RPE 8-9", intensityLabel("8-9"))
    }
}
