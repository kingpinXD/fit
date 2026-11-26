package com.example.fit.ui

import kotlin.math.roundToInt

/** How an exercise's effort is logged: RPE 1-10, or a percentage 50-100 in steps of 5. */
enum class IntensityScale(
    val range: ClosedFloatingPointRange<Float>,
    val steps: Int,
    val ticks: List<Int>,
    val label: String
) {
    RPE(1f..10f, steps = 8, ticks = (1..10).toList(), label = "RPE"),
    PERCENT(50f..100f, steps = 9, ticks = (50..100 step 10).toList(), label = "Percent")
}

private const val PERCENT_STEP = 5
private const val PERCENT_FALLBACK = 75

internal fun scaleFor(target: String): IntensityScale =
    if (target.trim().endsWith("%")) IntensityScale.PERCENT else IntensityScale.RPE

/**
 * Slider start position for a target. A range takes its upper end.
 * Percentages round half-up to the nearest 5 ("77.5%" -> 80) and clamp to 50..100.
 */
internal fun defaultValue(scale: IntensityScale, target: String): Int {
    if (scale == IntensityScale.RPE) return parseDefaultRpe(target)
    val max = target.replace("%", "").split("-").mapNotNull { it.trim().toDoubleOrNull() }.maxOrNull()
        ?: return PERCENT_FALLBACK
    val rounded = (max / PERCENT_STEP).roundToInt() * PERCENT_STEP
    return rounded.coerceIn(scale.range.start.toInt(), scale.range.endInclusive.toInt())
}

/** The value as stored in the log: "80%" or "8". */
internal fun format(scale: IntensityScale, value: Float): String = when (scale) {
    IntensityScale.PERCENT -> "${value.roundToInt()}%"
    IntensityScale.RPE -> "${value.roundToInt()}"
}

/** Reads a stored value back; null when blank, unparseable, or logged on the other scale. */
internal fun observedValue(observed: String?, scale: IntensityScale): Int? {
    val trimmed = observed?.trim().orEmpty()
    if (trimmed.isEmpty()) return null
    val isPercent = trimmed.endsWith("%")
    if (isPercent != (scale == IntensityScale.PERCENT)) return null
    return trimmed.removeSuffix("%").trim().toIntOrNull()
}

/** How a target or logged value reads on screen: "80%" or "RPE 8". */
internal fun intensityLabel(value: String): String {
    val trimmed = value.trim()
    return if (trimmed.endsWith("%")) trimmed else "RPE $trimmed"
}
