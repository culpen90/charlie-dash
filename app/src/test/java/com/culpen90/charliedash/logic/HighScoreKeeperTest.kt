package com.culpen90.charliedash.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HighScoreKeeperTest {
    @Test
    fun startsAtZeroWhenStoreIsEmpty() {
        val keeper = HighScoreKeeper(MemoryIntStore())
        assertEquals(0, keeper.best())
    }

    @Test
    fun higherScoreBecomesBestAndPersistsInStore() {
        val store = MemoryIntStore()
        val keeper = HighScoreKeeper(store)

        val first = keeper.submit(120)
        assertTrue(first.isNewBest)
        assertEquals(120, first.best)
        assertEquals(120, store.getInt(HighScoreKeeper.KEY, 0))

        val second = keeper.submit(80)
        assertFalse(second.isNewBest)
        assertEquals(120, second.best)
        assertEquals(120, keeper.best())
    }

    @Test
    fun laterSessionReadsPersistedBest() {
        val store = MemoryIntStore()
        HighScoreKeeper(store).submit(250)

        val reloaded = HighScoreKeeper(store)
        assertEquals(250, reloaded.best())
        val result = reloaded.submit(250)
        assertFalse(result.isNewBest)
        assertEquals(250, result.best)
    }

    @Test
    fun newBestRequiresStrictlyHigherScore() {
        val keeper = HighScoreKeeper(MemoryIntStore())
        keeper.submit(40)
        val tied = keeper.submit(40)
        assertFalse(tied.isNewBest)
        val better = keeper.submit(41)
        assertTrue(better.isNewBest)
        assertEquals(41, better.best)
    }
}
