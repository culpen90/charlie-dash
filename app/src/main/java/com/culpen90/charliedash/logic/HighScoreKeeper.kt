package com.culpen90.charliedash.logic

interface IntStore {
    fun getInt(key: String, default: Int): Int
    fun putInt(key: String, value: Int)
}

class MemoryIntStore : IntStore {
    private val values = mutableMapOf<String, Int>()

    override fun getInt(key: String, default: Int): Int = values[key] ?: default

    override fun putInt(key: String, value: Int) {
        values[key] = value
    }
}

data class HighScoreResult(
    val best: Int,
    val previousBest: Int,
    val isNewBest: Boolean,
)

/**
 * High-score persistence logic. Storage is injected so unit tests can use
 * an in-memory map and the app can use SharedPreferences.
 */
class HighScoreKeeper(
    private val store: IntStore,
    private val key: String = KEY,
) {
    fun best(): Int = store.getInt(key, 0).coerceAtLeast(0)

    fun submit(score: Int): HighScoreResult {
        val safeScore = score.coerceAtLeast(0)
        val previous = best()
        val isNew = safeScore > previous
        if (isNew) {
            store.putInt(key, safeScore)
        }
        return HighScoreResult(
            best = best(),
            previousBest = previous,
            isNewBest = isNew,
        )
    }

    companion object {
        const val KEY = "best_score"
        const val PREFS_NAME = "charlie_dash"
    }
}
