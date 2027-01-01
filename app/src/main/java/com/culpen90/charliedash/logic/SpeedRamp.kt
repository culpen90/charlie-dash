package com.culpen90.charliedash.logic

/**
 * Run speed starts at [BASE] and climbs both gradually and in discrete steps,
 * then holds at [MAX].
 */
object SpeedRamp {
    const val BASE = 400f
    const val MAX = 940f
    const val GRADUAL_PER_SEC = 3.6f
    const val STEP_EVERY_SECONDS = 9f
    const val STEP_SIZE = 38f

    fun stepIndex(elapsedSeconds: Float): Int {
        if (elapsedSeconds <= 0f) return 0
        return (elapsedSeconds / STEP_EVERY_SECONDS).toInt()
    }

    fun speedAt(elapsedSeconds: Float): Float {
        val t = elapsedSeconds.coerceAtLeast(0f)
        val stepped = BASE + t * GRADUAL_PER_SEC + stepIndex(t) * STEP_SIZE
        return stepped.coerceAtMost(MAX)
    }
}
