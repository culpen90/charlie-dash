package com.culpen90.charliedash.logic

import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ObstacleSpawnerTest {
    @Test
    fun densityFactorIncreasesOverTime() {
        val spawner = ObstacleSpawner(Random(1))
        val early = spawner.densityFactor(2f)
        val mid = spawner.densityFactor(30f)
        val late = spawner.densityFactor(80f)
        assertTrue(early < mid)
        assertTrue(mid < late)
        assertTrue(late >= 0.99f)
    }

    @Test
    fun plannedGapsShrinkAsDifficultyRamps() {
        val spawner = ObstacleSpawner(Random(2))
        val speed = SpeedRamp.BASE
        val early = spawner.plannedGap(3f, speed)
        val late = spawner.plannedGap(65f, speed)
        assertTrue("late gaps should be tighter, early=$early late=$late", late < early)
    }

    @Test
    fun sampledGapsAreDenserLaterInARun() {
        val earlySpawner = ObstacleSpawner(Random(7))
        val lateSpawner = ObstacleSpawner(Random(7))
        val earlyAvg = averageGap(earlySpawner, elapsed = 4f, samples = 80)
        val lateAvg = averageGap(lateSpawner, elapsed = 68f, samples = 80)
        assertTrue(
            "average gap should shrink as density ramps, early=$earlyAvg late=$lateAvg",
            lateAvg < earlyAvg * 0.75f,
        )
    }

    @Test
    fun standableObstaclesLeaveRoomToDropBeforeTheNextHazard() {
        val spawner = ObstacleSpawner(Random(4))
        val fast = SpeedRamp.MAX
        val plain = spawner.plannedGap(70f, fast)
        repeat(20) {
            val gap = spawner.gapAfter(ObstacleKind.PLATFORM, 70f, fast)
            assertTrue("platform gap $gap should exceed a plain gap $plain", gap > plain)
            assertTrue(gap + 0.01f >= fast * ObstacleSpawner.MIN_REACTION_SECONDS)
        }
    }

    @Test
    fun reactionFloorKeepsGapsFairAtHighSpeed() {
        val spawner = ObstacleSpawner(Random(3))
        val fast = SpeedRamp.MAX
        repeat(40) {
            val gap = spawner.nextGap(90f, fast)
            assertTrue(gap + 0.01f >= fast * ObstacleSpawner.MIN_REACTION_SECONDS)
        }
    }

    private fun averageGap(spawner: ObstacleSpawner, elapsed: Float, samples: Int): Float {
        var sum = 0f
        repeat(samples) {
            sum += spawner.nextGap(elapsed, SpeedRamp.speedAt(elapsed))
        }
        return sum / samples
    }
}
