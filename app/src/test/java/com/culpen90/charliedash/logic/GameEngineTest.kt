package com.culpen90.charliedash.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        assertEquals("jump should clear or perch the hydrant", ScreenState.PLAYING, engine.screen)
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
    fun fallingOntoCrateIsASafePerch() {
        val engine = landFromAbove(ObstacleKind.CRATE)
        val top = World.GROUND_Y - ObstacleKind.CRATE.height
        assertEquals(ScreenState.PLAYING, engine.screen)
        assertTrue(engine.grounded)
        assertEquals(top, engine.feetY, 0.6f)
        assertTrue("perch should raise the combo", engine.combo >= 1)
        assertTrue(engine.score >= 30)
    }

    @Test
    fun fallingOntoFenceIsASafePerch() {
        val engine = landFromAbove(ObstacleKind.FENCE)
        val top = World.GROUND_Y - ObstacleKind.FENCE.height
        assertEquals(ScreenState.PLAYING, engine.screen)
        assertTrue(engine.grounded)
        assertEquals(top, engine.feetY, 0.6f)
    }

    @Test
    fun sideHitStillCrashesEvenThoughObstaclesAreStandable() {
        val engine = newEngine()
        engine.startRun()
        engine.addObstacleForTest(ObstacleKind.CRATE, World.PLAYER_X + 16f)
        advance(engine, 0.45f)
        assertEquals(ScreenState.GAME_OVER, engine.screen)
        assertEquals(0, engine.combo)
    }

    @Test
    fun jumpFromObstacleLeavesThePerch() {
        val engine = landFromAbove(ObstacleKind.FENCE)
        val top = engine.feetY
        val combo = engine.combo
        engine.jump()
        advance(engine, 0.14f)
        assertEquals(ScreenState.PLAYING, engine.screen)
        assertFalse(engine.grounded)
        assertTrue("Charlie should rise off the fence", engine.feetY < top - 40f)
        assertTrue(engine.combo >= combo)
    }

    @Test
    fun chainedJumpCanLandOnTheNextObstacle() {
        var x = 250f
        while (x < 780f) {
            val engine = landFromAbove(ObstacleKind.CRATE)
            engine.jump()
            engine.addObstacleForTest(ObstacleKind.FENCE, x)
            var t = 0f
            while (t < 1.35f && engine.screen == ScreenState.PLAYING) {
                advance(engine, 0.016f)
                t += 0.016f
                val fenceTop = World.GROUND_Y - ObstacleKind.FENCE.height
                if (engine.grounded && kotlin.math.abs(engine.feetY - fenceTop) < 0.8f) {
                    assertEquals(ScreenState.PLAYING, engine.screen)
                    assertTrue(engine.combo >= 2)
                    return
                }
            }
            x += 14f
        }
        throw AssertionError("Charlie never chained a jump onto the fence")
    }

    @Test
    fun ridingOffAFenceReturnsToTheSidewalk() {
        val engine = landFromAbove(ObstacleKind.FENCE)
        var t = 0f
        while (t < 1.6f && engine.screen == ScreenState.PLAYING && engine.feetY < World.GROUND_Y - 1f) {
            advance(engine, 0.016f)
            t += 0.016f
        }
        assertEquals(ScreenState.PLAYING, engine.screen)
        assertEquals(World.GROUND_Y, engine.feetY, 0.6f)
        assertTrue(engine.grounded)
    }

    @Test
    fun branchCannotBeStoodOn() {
        val engine = newEngine()
        engine.startRun()
        engine.jump()
        advanceUntil(engine, 1.2f) { engine.velocityY > 0f && engine.feetY > 1200f }
        engine.addObstacleForTest(ObstacleKind.BRANCH, World.PLAYER_X - 12f)
        advance(engine, 0.5f)
        assertEquals(ScreenState.GAME_OVER, engine.screen)
    }

    @Test
    fun clotheslineCannotBeStoodOn() {
        val engine = newEngine()
        engine.startRun()
        engine.jump()
        advanceUntil(engine, 1.2f) { engine.velocityY > 0f && engine.feetY > 1200f }
        engine.addObstacleForTest(ObstacleKind.CLOTHESLINE, World.PLAYER_X - 12f)
        advance(engine, 0.5f)
        assertEquals(ScreenState.GAME_OVER, engine.screen)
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

    private fun landFromAbove(kind: ObstacleKind): GameEngine {
        var x = 250f
        while (x < 780f) {
            val engine = newEngine()
            engine.startRun()
            engine.jump()
            engine.addObstacleForTest(kind, x)
            var t = 0f
            while (t < 1.35f && engine.screen == ScreenState.PLAYING) {
                advance(engine, 0.016f)
                t += 0.016f
                if (engine.screen == ScreenState.PLAYING &&
                    engine.grounded &&
                    engine.feetY < World.GROUND_Y - 20f
                ) {
                    return engine
                }
            }
            x += 14f
        }
        throw AssertionError("Charlie never landed on $kind")
    }

    private fun newEngine(): GameEngine {
        return GameEngine(HighScoreKeeper(MemoryIntStore()), Random(11))
    }

    private fun advanceUntil(engine: GameEngine, limit: Float, done: () -> Boolean) {
        var left = limit
        while (left > 0f && engine.screen == ScreenState.PLAYING && !done()) {
            val step = minOf(0.016f, left)
            engine.update(step)
            left -= step
        }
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
