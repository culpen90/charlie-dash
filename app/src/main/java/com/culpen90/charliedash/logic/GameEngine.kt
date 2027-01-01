package com.culpen90.charliedash.logic

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

enum class ScreenState { START, PLAYING, PAUSED, GAME_OVER }

data class LiveObstacle(
    val id: Int,
    val kind: ObstacleKind,
    var x: Float,
    var cleared: Boolean = false,
    var perched: Boolean = false,
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val color: Int,
    val size: Float,
)

data class GameSnapshot(
    val screen: ScreenState,
    val score: Int,
    val best: Int,
    val isNewBest: Boolean,
    val combo: Int,
    val multiplier: Int,
    val speed: Float,
    val elapsed: Float,
    val distance: Float,
    val feetY: Float,
    val velocityY: Float,
    val grounded: Boolean,
    val sliding: Boolean,
    val flop: Float,
    val squash: Float,
    val runPhase: Float,
    val tailWag: Float,
    val earFlop: Float,
    val shakeX: Float,
    val shakeY: Float,
    val flash: Float,
    val gameOverEase: Float,
    val obstacles: List<LiveObstacle>,
    val particles: List<Particle>,
    val scroll: Float,
)

class GameEngine(
    private val highScores: HighScoreKeeper,
    private val random: Random = Random.Default,
) {
    private val comboTracker = ComboTracker()
    private val spawner = ObstacleSpawner(random)

    var screen: ScreenState = ScreenState.START
        private set
    var score: Int = 0
        private set
    var best: Int = highScores.best()
        private set
    var isNewBest: Boolean = false
        private set
    var elapsed: Float = 0f
        private set
    var distance: Float = 0f
        private set
    var feetY: Float = World.GROUND_Y
        private set
    var velocityY: Float = 0f
        private set
    var grounded: Boolean = true
        private set
    var sliding: Boolean = false
        private set

    private var slideTimer = 0f
    private var squash = 0f
    private var runPhase = 0f
    private var tailTime = 0f
    private var flop = 0f
    private var shake = 0f
    private var flash = 0f
    private var gameOverAge = 0f
    private var distanceScoreAcc = 0f
    private var spawnTravel = 0f
    private var nextGap = ObstacleSpawner.FIRST_SPAWN_DELAY_DISTANCE
    private var supportId: Int? = null
    private var dropOffId: Int? = null
    private var prevFeetY = World.GROUND_Y
    private var pausedFrom: ScreenState = ScreenState.PLAYING
    private val obstacles = mutableListOf<LiveObstacle>()
    private val particles = mutableListOf<Particle>()

    val combo: Int get() = comboTracker.combo
    val multiplier: Int get() = comboTracker.multiplier
    val speed: Float get() = if (screen == ScreenState.PLAYING || screen == ScreenState.PAUSED) {
        SpeedRamp.speedAt(elapsed)
    } else {
        SpeedRamp.BASE
    }

    fun startRun() {
        screen = ScreenState.PLAYING
        score = 0
        isNewBest = false
        elapsed = 0f
        distance = 0f
        feetY = World.GROUND_Y
        velocityY = 0f
        grounded = true
        sliding = false
        slideTimer = 0f
        squash = 0f
        runPhase = 0f
        flop = 0f
        shake = 0f
        flash = 0f
        gameOverAge = 0f
        distanceScoreAcc = 0f
        spawnTravel = 0f
        nextGap = ObstacleSpawner.FIRST_SPAWN_DELAY_DISTANCE
        supportId = null
        dropOffId = null
        prevFeetY = World.GROUND_Y
        obstacles.clear()
        particles.clear()
        comboTracker.reset()
        spawner.reset()
        best = highScores.best()
    }

    fun onTap() {
        when (screen) {
            ScreenState.START -> startRun()
            ScreenState.PAUSED -> screen = pausedFrom
            ScreenState.PLAYING -> jump()
            ScreenState.GAME_OVER -> Unit
        }
    }

    fun restartFromGameOver() {
        if (screen == ScreenState.GAME_OVER && gameOverAge > 0.35f) {
            startRun()
        }
    }

    fun jump() {
        when (screen) {
            ScreenState.START -> startRun()
            ScreenState.PAUSED -> screen = pausedFrom
            ScreenState.PLAYING -> {
                if (grounded) {
                    sliding = false
                    slideTimer = 0f
                    grounded = false
                    supportId = null
                    dropOffId = null
                    velocityY = World.JUMP_VELOCITY
                    squash = -0.55f
                }
            }
            ScreenState.GAME_OVER -> Unit
        }
    }

    fun slide() {
        when (screen) {
            ScreenState.START -> startRun()
            ScreenState.PAUSED -> screen = pausedFrom
            ScreenState.PLAYING -> {
                if (grounded) {
                    sliding = true
                    slideTimer = World.SLIDE_DURATION
                }
            }
            ScreenState.GAME_OVER -> Unit
        }
    }

    fun pauseForBackground() {
        if (screen == ScreenState.PLAYING) {
            pausedFrom = ScreenState.PLAYING
            screen = ScreenState.PAUSED
        }
    }

    fun update(dtRaw: Float) {
        val dt = dtRaw.coerceIn(0f, 0.05f)
        tailTime += dt
        squash += (0f - squash) * min(1f, dt * 10f)
        if (shake > 0f) shake = max(0f, shake - dt * 2.8f)
        if (flash > 0f) flash = max(0f, flash - dt * 3.4f)
        updateParticles(dt)

        when (screen) {
            ScreenState.START, ScreenState.PAUSED -> Unit
            ScreenState.GAME_OVER -> {
                gameOverAge += dt
                flop = min(1f, flop + dt * 2.4f)
            }
            ScreenState.PLAYING -> updatePlaying(dt)
        }
    }

    fun snapshot(): GameSnapshot {
        val ease = easeOutCubic((gameOverAge / 0.55f).coerceIn(0f, 1f))
        val shakeAmp = shake * 18f
        return GameSnapshot(
            screen = screen,
            score = score,
            best = best,
            isNewBest = isNewBest,
            combo = combo,
            multiplier = multiplier,
            speed = speed,
            elapsed = elapsed,
            distance = distance,
            feetY = feetY,
            velocityY = velocityY,
            grounded = grounded,
            sliding = sliding,
            flop = flop,
            squash = squash,
            runPhase = runPhase,
            tailWag = sin(tailTime * if (screen == ScreenState.PLAYING) 13f else 6.5f),
            earFlop = earFlopAmount(),
            shakeX = sin(tailTime * 47f) * shakeAmp,
            shakeY = cos(tailTime * 39f) * shakeAmp * 0.7f,
            flash = flash,
            gameOverEase = if (screen == ScreenState.GAME_OVER) ease else 0f,
            obstacles = obstacles.map { it.copy() },
            particles = particles.map { it.copy() },
            scroll = distance,
        )
    }

    fun addObstacleForTest(kind: ObstacleKind, x: Float): LiveObstacle {
        val spawned = spawner.spawn(kind, x)
        val live = LiveObstacle(spawned.id, spawned.kind, spawned.x)
        obstacles.add(live)
        return live
    }

    fun obstacleCount(): Int = obstacles.size

    private fun updatePlaying(dt: Float) {
        elapsed += dt
        val spd = SpeedRamp.speedAt(elapsed)
        val travel = spd * dt
        distance += travel
        spawnTravel += travel
        runPhase += dt * (10f + spd / 90f)

        distanceScoreAcc += travel / 10f
        val gained = distanceScoreAcc.toInt()
        if (gained > 0) {
            score += gained
            distanceScoreAcc -= gained
        }

        moveObstacles(travel)
        maybeSpawn()
        updatePlayer(dt)
        resolveClearsAndHits()
        comboTracker.update(dt)
    }

    private fun updatePlayer(dt: Float) {
        if (sliding) {
            slideTimer -= dt
            if (slideTimer <= 0f) {
                sliding = false
                slideTimer = 0f
            }
        }

        prevFeetY = feetY
        val support = currentSupport()
        if (support != null) {
            feetY = World.obstacleTop(support.kind, support.x)
            velocityY = 0f
            grounded = true
            return
        }
        if (supportId != null) {
            dropOffId = supportId
            supportId = null
            grounded = false
        }

        if (grounded) {
            feetY = World.GROUND_Y
            velocityY = 0f
            return
        }

        velocityY += World.GRAVITY * dt
        feetY += velocityY * dt
        tryLandOnObstacle()
        if (!grounded && feetY >= World.GROUND_Y) {
            feetY = World.GROUND_Y
            velocityY = 0f
            grounded = true
            supportId = null
            dropOffId = null
            squash = 0.72f
            burstDust()
        }
    }

    private fun currentSupport(): LiveObstacle? {
        val id = supportId ?: return null
        val obstacle = obstacles.firstOrNull { it.id == id } ?: return null
        if (!obstacle.kind.standable) return null
        return if (World.feetOverlap(obstacle.x, obstacle.kind.width)) obstacle else null
    }

    private fun tryLandOnObstacle() {
        if (velocityY < 0f) return
        var chosen: LiveObstacle? = null
        var chosenTop = Float.POSITIVE_INFINITY
        for (obstacle in obstacles) {
            if (!obstacle.kind.standable) continue
            if (!World.feetOverlap(obstacle.x, obstacle.kind.width)) continue
            val top = World.obstacleTop(obstacle.kind, obstacle.x)
            val crossed = prevFeetY <= top + 10f && feetY >= top - 2f
            if (crossed && top < chosenTop) {
                chosen = obstacle
                chosenTop = top
            }
        }
        val landed = chosen ?: return
        feetY = chosenTop
        velocityY = 0f
        grounded = true
        sliding = false
        slideTimer = 0f
        supportId = landed.id
        dropOffId = null
        squash = 0.72f
        burstDust()
        awardPerch(landed)
    }

    private fun awardPerch(obstacle: LiveObstacle) {
        if (obstacle.perched) return
        obstacle.perched = true
        obstacle.cleared = true
        comboTracker.onCleanClear()
        score += 30 * comboTracker.multiplier
    }

    private fun moveObstacles(travel: Float) {
        val iterator = obstacles.iterator()
        while (iterator.hasNext()) {
            val obstacle = iterator.next()
            obstacle.x -= travel
            if (obstacle.x + obstacle.kind.width < -40f) {
                iterator.remove()
            }
        }
    }

    private fun maybeSpawn() {
        if (spawnTravel < nextGap) return
        spawnTravel = 0f
        val kind = spawner.nextKind(elapsed)
        val spawned = spawner.spawn(kind, World.SPAWN_X)
        obstacles.add(LiveObstacle(spawned.id, spawned.kind, spawned.x))
        nextGap = spawner.gapAfter(kind, elapsed, SpeedRamp.speedAt(elapsed))
    }

    private fun resolveClearsAndHits() {
        val player = World.playerRect(feetY, sliding)
        for (obstacle in obstacles) {
            val box = World.obstacleRect(obstacle.kind, obstacle.x)
            if (player.intersects(box) && !isSafePerch(obstacle) && !isDroppingOff(obstacle)) {
                onCollision(obstacle)
                return
            }
            if (!obstacle.cleared && obstacle.x + obstacle.kind.width < World.PLAYER_X) {
                obstacle.cleared = true
                comboTracker.onCleanClear()
                score += 20 * comboTracker.multiplier
            }
        }
    }

    private fun isSafePerch(obstacle: LiveObstacle): Boolean {
        if (!obstacle.kind.standable) return false
        if (supportId == obstacle.id) return true
        val top = World.obstacleTop(obstacle.kind, obstacle.x)
        return grounded && feetY <= top + 3f && World.feetOverlap(obstacle.x, obstacle.kind.width)
    }

    private fun isDroppingOff(obstacle: LiveObstacle): Boolean {
        // Leaving a perch from the top is safe while Charlie is still falling past that obstacle.
        return dropOffId == obstacle.id && !grounded && obstacle.kind.standable
    }

    private fun onCollision(obstacle: LiveObstacle) {
        comboTracker.onHit()
        sliding = false
        grounded = true
        velocityY = 0f
        shake = 1f
        flash = 1f
        flop = 0.08f
        burstHit(obstacle)
        val result = highScores.submit(score)
        best = result.best
        isNewBest = result.isNewBest
        screen = ScreenState.GAME_OVER
        gameOverAge = 0f
    }

    private fun burstDust() {
        repeat(7) {
            particles.add(
                Particle(
                    x = World.PLAYER_X + 30f + random.nextFloat() * 24f,
                    y = feetY - 4f,
                    vx = -80f - random.nextFloat() * 90f,
                    vy = -40f - random.nextFloat() * 70f,
                    life = 0.28f + random.nextFloat() * 0.16f,
                    maxLife = 0.44f,
                    color = 0xFFD9C7A3.toInt(),
                    size = 6f + random.nextFloat() * 6f,
                ),
            )
        }
    }

    private fun burstHit(obstacle: LiveObstacle) {
        val cx = obstacle.x + obstacle.kind.width / 2f
        val cy = if (obstacle.kind.mustJump) {
            World.obstacleTop(obstacle.kind, obstacle.x) + 24f
        } else {
            World.GROUND_Y - 120f
        }
        repeat(22) {
            val angle = random.nextFloat() * (Math.PI * 2.0).toFloat()
            val mag = 140f + random.nextFloat() * 280f
            particles.add(
                Particle(
                    x = cx,
                    y = cy,
                    vx = cos(angle) * mag,
                    vy = sin(angle) * mag - 80f,
                    life = 0.4f + random.nextFloat() * 0.35f,
                    maxLife = 0.75f,
                    color = if (it % 2 == 0) 0xFFFFE08A.toInt() else 0xFFFF6B4A.toInt(),
                    size = 7f + random.nextFloat() * 9f,
                ),
            )
        }
    }

    private fun updateParticles(dt: Float) {
        val iterator = particles.iterator()
        while (iterator.hasNext()) {
            val p = iterator.next()
            p.life -= dt
            if (p.life <= 0f) {
                iterator.remove()
            } else {
                p.x += p.vx * dt
                p.y += p.vy * dt
                p.vy += 520f * dt
            }
        }
    }

    private fun earFlopAmount(): Float {
        return when {
            screen == ScreenState.GAME_OVER -> 0.9f
            !grounded -> (0.35f + abs(velocityY) / 1800f).coerceAtMost(1f)
            sliding -> 0.45f
            else -> 0.12f + 0.08f * sin(runPhase)
        }
    }

    companion object {
        fun easeOutCubic(t: Float): Float {
            val u = 1f - t
            return 1f - u * u * u
        }
    }
}
