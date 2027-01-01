package com.culpen90.charliedash.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {
    @Test
    fun jumpClearsHydrantAndBuildsCombo() {
        val engine = newEngine()
        engine.startRun()
        engine.addObstacleForTest(ObstacleKind.HYDRANT, World.PLAYER_X + 280f)
        engine.jump()
        advance(engine, 1.05f)
        assertEquals("jump should clear the hydrant", ScreenState.PLAYING, engine.screen)
        assertTrue(engine.combo >= 1)
        assertTrue(engine.score > 0)
    }

    @Test
    fun standingIntoHydrantEndsRunAndBreaksCombo() {
        val engine = newEngine()
        engine.startRun()
        engine.addObstacleForTest(ObstacleKind.HYDRANT, World.PLAYER_X + 20f)
        advance(engine, 0.4f)
        assertEquals(ScreenState.GAME_OVER, engine.screen)
        assertEquals(0, engine.combo)
    }

    @Test
    fun slideClearsOverheadBranch() {
        val engine = newEngine()
        engine.startRun()
        engine.addObstacleForTest(ObstacleKind.BRANCH, World.PLAYER_X + 240f)
        engine.slide()
        advance(engine, 1.25f)
        assertEquals("slide should clear the branch", ScreenState.PLAYING, engine.screen)
        assertTrue(engine.combo >= 1)
    }

    @Test
    fun gameOverRestartsOnlyFromRestartAction() {
        val engine = newEngine()
        engine.startRun()
        engine.addObstacleForTest(ObstacleKind.FENCE, World.PLAYER_X + 10f)
        advance(engine, 0.4f)
        assertEquals(ScreenState.GAME_OVER, engine.screen)
        engine.onTap()
        engine.jump()
        engine.slide()
        assertEquals(ScreenState.GAME_OVER, engine.screen)
        advance(engine, 0.4f)
        engine.restartFromGameOver()
        assertEquals(ScreenState.PLAYING, engine.screen)
    }

    @Test
    fun highScorePersistsAfterCrash() {
        val store = MemoryIntStore()
        val engine = GameEngine(HighScoreKeeper(store), Random(1))
        engine.startRun()
        advance(engine, 1.2f)
        val scored = engine.score
        engine.addObstacleForTest(ObstacleKind.FENCE, World.PLAYER_X + 10f)
        advance(engine, 0.3f)
        assertEquals(ScreenState.GAME_OVER, engine.screen)
        assertTrue(store.getInt(HighScoreKeeper.KEY, 0) >= scored)
        assertEquals(store.getInt(HighScoreKeeper.KEY, 0), engine.best)
    }

    private fun newEngine(): GameEngine {
        return GameEngine(HighScoreKeeper(MemoryIntStore()), Random(11))
    }

    private fun advance(engine: GameEngine, seconds: Float) {
        var left = seconds
        while (left > 0f) {
            val step = minOf(0.016f, left)
            engine.update(step)
            left -= step
        }
    }
}
