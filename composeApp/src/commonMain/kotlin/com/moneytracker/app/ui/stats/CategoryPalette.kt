package com.moneytracker.app.ui.stats

import androidx.compose.ui.graphics.Color

/**
 * Fixed-order categorical palette validated for the app's dark surface
 * (see dataviz skill: worst adjacent CVD ΔE 10.3 — floor band, legal only
 * with direct labels, which the Stats legend always provides).
 * Never cycled or reordered per category — slot N always maps to the Nth slice.
 */
object CategoryPalette {
    val slots = listOf(
        Color(0xFF3987E5), // blue
        Color(0xFF199E70), // aqua
        Color(0xFFC98500), // yellow
        Color(0xFF008300), // green
        Color(0xFF9085E9), // violet
        Color(0xFFE66767), // red
        Color(0xFFD55181), // magenta
        Color(0xFFD95926), // orange
    )

    fun colorFor(index: Int): Color = slots[index % slots.size]

    /** Single-hue sequential ramp default (blue) for magnitude encodings like the daily trend bars. */
    val sequential = Color(0xFF3987E5)
}
