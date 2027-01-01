package com.culpen90.charliedash.logic

/**
 * Consecutive clean obstacle clears raise a combo. A hit or a long gap
 * with no clear resets it. Multiplier steps up every [CLEARS_PER_STEP] clears.
 */
class ComboTracker(
    val gapBreakSeconds: Float = 2.6f,
) {
    var combo: Int = 0
        private set
    var timeSinceClear: Float = 0f
        private set

    val multiplier: Int
        get() = 1 + combo / CLEARS_PER_STEP

    fun onCleanClear() {
        combo += 1
        timeSinceClear = 0f
    }

    fun onHit() {
        reset()
    }

    fun update(dt: Float) {
        if (combo <= 0) return
        timeSinceClear += dt.coerceAtLeast(0f)
        if (timeSinceClear >= gapBreakSeconds) {
            reset()
        }
    }

    fun reset() {
        combo = 0
        timeSinceClear = 0f
    }

    companion object {
        const val CLEARS_PER_STEP = 4
    }
}
