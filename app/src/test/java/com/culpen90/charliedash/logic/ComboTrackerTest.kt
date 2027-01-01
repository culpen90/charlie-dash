package com.culpen90.charliedash.logic

import org.junit.Assert.assertEquals
import org.junit.Test

class ComboTrackerTest {
    @Test
    fun consecutiveClearsBuildComboAndMultiplier() {
        val tracker = ComboTracker()
        assertEquals(0, tracker.combo)
        assertEquals(1, tracker.multiplier)

        repeat(4) { tracker.onCleanClear() }
        assertEquals(4, tracker.combo)
        assertEquals(2, tracker.multiplier)

        repeat(4) { tracker.onCleanClear() }
        assertEquals(8, tracker.combo)
        assertEquals(3, tracker.multiplier)
    }

    @Test
    fun hitBreaksCombo() {
        val tracker = ComboTracker()
        repeat(5) { tracker.onCleanClear() }
        tracker.onHit()
        assertEquals(0, tracker.combo)
        assertEquals(1, tracker.multiplier)
    }

    @Test
    fun longGapBreaksCombo() {
        val tracker = ComboTracker(gapBreakSeconds = 2.6f)
        tracker.onCleanClear()
        tracker.onCleanClear()
        tracker.update(1.0f)
        assertEquals(2, tracker.combo)
        tracker.update(1.7f)
        assertEquals(0, tracker.combo)
        assertEquals(1, tracker.multiplier)
    }

    @Test
    fun clearResetsGapTimer() {
        val tracker = ComboTracker(gapBreakSeconds = 2.6f)
        tracker.onCleanClear()
        tracker.update(2.0f)
        tracker.onCleanClear()
        tracker.update(2.0f)
        assertEquals(2, tracker.combo)
    }
}
