package com.culpen90.charliedash.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeedRampTest {
    @Test
    fun startsAtBaseSpeed() {
        assertEquals(SpeedRamp.BASE, SpeedRamp.speedAt(0f), 0.001f)
    }

    @Test
    fun speedIncreasesOverTime() {
        val early = SpeedRamp.speedAt(4f)
        val later = SpeedRamp.speedAt(20f)
        assertTrue("speed should ramp up, early=$early later=$later", later > early)
    }

    @Test
    fun stepUpsRaiseSpeedBeyondGradualClimbAlone() {
        val justBeforeStep = SpeedRamp.STEP_EVERY_SECONDS - 0.01f
        val justAfterStep = SpeedRamp.STEP_EVERY_SECONDS + 0.01f
        val before = SpeedRamp.speedAt(justBeforeStep)
        val after = SpeedRamp.speedAt(justAfterStep)
        val gradualOnly = SpeedRamp.GRADUAL_PER_SEC * 0.02f
        assertTrue(
            "a discrete step should jump more than gradual drift, before=$before after=$after",
            after - before > gradualOnly + SpeedRamp.STEP_SIZE * 0.5f,
        )
        assertEquals(1, SpeedRamp.stepIndex(justAfterStep))
    }

    @Test
    fun speedIsCappedAtMax() {
        assertEquals(SpeedRamp.MAX, SpeedRamp.speedAt(10_000f), 0.001f)
        assertTrue(SpeedRamp.speedAt(40f) <= SpeedRamp.MAX)
    }
}
