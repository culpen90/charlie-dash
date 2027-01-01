package com.culpen90.charliedash

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import com.culpen90.charliedash.logic.GameEngine
import com.culpen90.charliedash.logic.HighScoreKeeper
import com.culpen90.charliedash.logic.ScreenState
import com.culpen90.charliedash.logic.World
import kotlin.math.abs
import kotlin.math.min

@SuppressLint("ViewConstructor")
class GameView(context: Context) : SurfaceView(context), SurfaceHolder.Callback, Runnable {
    private val engine = GameEngine(HighScoreKeeper(SharedPreferencesIntStore(context)))
    private val renderer = GameRenderer()
    private val lock = Any()

    @Volatile
    private var running = false
    private var loopThread: Thread? = null

    private var downX = 0f
    private var downY = 0f
    private var tracking = false

    init {
        holder.addCallback(this)
        keepScreenOn = true
    }

    fun pauseForBackground() {
        synchronized(lock) { engine.pauseForBackground() }
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        startLoop()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) = Unit

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        stopLoop()
    }

    override fun run() {
        var last = System.nanoTime()
        while (running) {
            val frameStart = System.nanoTime()
            val dt = ((frameStart - last).coerceAtMost(50_000_000L)) / 1_000_000_000f
            last = frameStart

            val snap = synchronized(lock) {
                engine.update(dt)
                engine.snapshot()
            }

            val canvas = lockCanvas()
            if (canvas != null) {
                try {
                    renderer.draw(canvas, width, height, snap)
                } finally {
                    holder.unlockCanvasAndPost(canvas)
                }
            }

            val elapsed = System.nanoTime() - frameStart
            val sleepNs = FRAME_NS - elapsed
            if (sleepNs > 1_000_000L) {
                try {
                    Thread.sleep(sleepNs / 1_000_000L, (sleepNs % 1_000_000L).toInt())
                } catch (_: InterruptedException) {
                    break
                }
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                tracking = true
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (!tracking) return true
                tracking = false
                val dx = event.x - downX
                val dy = event.y - downY
                val swipe = abs(dy) > SWIPE_PX && abs(dy) > abs(dx)
                synchronized(lock) {
                    val screen = engine.snapshot().screen
                    if (screen == ScreenState.GAME_OVER) {
                        handleTap(event.x, event.y)
                    } else if (swipe) {
                        if (dy < 0f) engine.jump() else engine.slide()
                    } else {
                        handleTap(event.x, event.y)
                    }
                }
                return true
            }
        }
        return true
    }

    private fun handleTap(x: Float, y: Float) {
        val snap = engine.snapshot()
        if (snap.screen == ScreenState.GAME_OVER) {
            val logical = toLogical(x, y)
            if (snap.gameOverEase > 0.85f && renderer.restartButtonContains(logical.first, logical.second)) {
                engine.restartFromGameOver()
            }
            return
        }
        engine.onTap()
    }

    private fun toLogical(x: Float, y: Float): Pair<Float, Float> {
        val scale = min(width / World.WIDTH, height / World.HEIGHT)
        val dx = (width - World.WIDTH * scale) / 2f
        val dy = (height - World.HEIGHT * scale) / 2f
        return ((x - dx) / scale) to ((y - dy) / scale)
    }

    private fun lockCanvas(): Canvas? {
        return try {
            holder.lockHardwareCanvas()
        } catch (_: Throwable) {
            holder.lockCanvas()
        }
    }

    private fun startLoop() {
        if (running) return
        running = true
        loopThread = Thread(this, "charlie-dash-loop").also { it.start() }
    }

    private fun stopLoop() {
        running = false
        loopThread?.interrupt()
        try {
            loopThread?.join(400)
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        }
        loopThread = null
    }

    companion object {
        private const val FRAME_NS = 16_666_667L
        private const val SWIPE_PX = 72f
    }
}
