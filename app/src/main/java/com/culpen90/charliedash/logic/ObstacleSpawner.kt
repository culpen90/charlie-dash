package com.culpen90.charliedash.logic

import kotlin.math.max
import kotlin.random.Random

data class SpawnedObstacle(
    val id: Int,
    val kind: ObstacleKind,
    val x: Float,
)

/**
 * Procedural obstacle planner. Density (how tightly obstacles pack) rises
 * with elapsed run time, while a reaction-time floor keeps patterns fair
 * at the current [SpeedRamp] speed.
 */
class ObstacleSpawner(
    private val random: Random = Random.Default,
) {
    var nextId: Int = 1
        private set

    fun reset() {
        nextId = 1
    }

    fun difficulty(elapsedSeconds: Float): Float {
        return (elapsedSeconds / DIFFICULTY_RAMP_SECONDS).coerceIn(0f, 1f)
    }

    fun densityFactor(elapsedSeconds: Float): Float = difficulty(elapsedSeconds)

    /** Typical gap used for tests: midpoint of the random range, before the reaction floor. */
    fun plannedGap(elapsedSeconds: Float, speed: Float): Float {
        val d = difficulty(elapsedSeconds)
        val base = lerp(EARLY_GAP, LATE_GAP, d)
        val jitterMid = lerp(EARLY_JITTER, LATE_JITTER, d) * 0.5f
        return applyReactionFloor(base + jitterMid, speed)
    }

    fun nextGap(elapsedSeconds: Float, speed: Float): Float {
        val d = difficulty(elapsedSeconds)
        val base = lerp(EARLY_GAP, LATE_GAP, d)
        val jitter = random.nextFloat() * lerp(EARLY_JITTER, LATE_JITTER, d)
        return applyReactionFloor(base + jitter, speed)
    }

    fun nextKind(elapsedSeconds: Float): ObstacleKind {
        val d = difficulty(elapsedSeconds)
        val slideChance = 0.30f + 0.22f * d
        return if (random.nextFloat() < slideChance) {
            if (random.nextBoolean()) ObstacleKind.BRANCH else ObstacleKind.CLOTHESLINE
        } else {
            if (random.nextBoolean()) ObstacleKind.HYDRANT else ObstacleKind.FENCE
        }
    }

    fun spawn(kind: ObstacleKind, x: Float): SpawnedObstacle {
        val obstacle = SpawnedObstacle(id = nextId, kind = kind, x = x)
        nextId += 1
        return obstacle
    }

    private fun applyReactionFloor(gap: Float, speed: Float): Float {
        val floor = speed.coerceAtLeast(SpeedRamp.BASE) * MIN_REACTION_SECONDS
        return max(gap, floor)
    }

    companion object {
        const val DIFFICULTY_RAMP_SECONDS = 70f
        const val EARLY_GAP = 820f
        const val LATE_GAP = 340f
        const val EARLY_JITTER = 150f
        const val LATE_JITTER = 64f
        const val MIN_REACTION_SECONDS = 0.58f
        const val FIRST_SPAWN_DELAY_DISTANCE = 780f

        fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t.coerceIn(0f, 1f)
    }
}
