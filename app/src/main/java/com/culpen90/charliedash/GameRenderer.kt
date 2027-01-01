package com.culpen90.charliedash

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.culpen90.charliedash.logic.GameSnapshot
import com.culpen90.charliedash.logic.ObstacleKind
import com.culpen90.charliedash.logic.ScreenState
import com.culpen90.charliedash.logic.World
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class GameRenderer {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF2B2118.toInt()
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    private val path = Path()
    private val rect = RectF()

    fun draw(canvas: Canvas, viewW: Int, viewH: Int, snap: GameSnapshot) {
        val scale = min(viewW / World.WIDTH, viewH / World.HEIGHT)
        val dx = (viewW - World.WIDTH * scale) / 2f
        val dy = (viewH - World.HEIGHT * scale) / 2f

        canvas.drawColor(0xFF6BB7D6.toInt())
        canvas.save()
        canvas.translate(dx + snap.shakeX * scale, dy + snap.shakeY * scale)
        canvas.scale(scale, scale)

        drawSky(canvas)
        drawParallax(canvas, snap.scroll)
        drawGround(canvas, snap.scroll)
        snap.obstacles.forEach { drawObstacle(canvas, it.kind, it.x) }
        drawCharlie(canvas, snap)
        drawParticles(canvas, snap)
        drawHud(canvas, snap)

        when (snap.screen) {
            ScreenState.START -> drawStart(canvas, snap)
            ScreenState.PAUSED -> drawPaused(canvas)
            ScreenState.GAME_OVER -> drawGameOver(canvas, snap)
            ScreenState.PLAYING -> Unit
        }

        if (snap.flash > 0f) {
            fill.color = ((snap.flash * 150).toInt().coerceIn(0, 180) shl 24) or 0x00FFFFFF
            canvas.drawRect(0f, 0f, World.WIDTH, World.HEIGHT, fill)
        }
        canvas.restore()
    }

    fun restartButtonContains(logicalX: Float, logicalY: Float): Boolean {
        return logicalX in 290f..790f && logicalY in 1288f..1408f
    }

    private fun drawSky(canvas: Canvas) {
        fill.shader = LinearGradient(
            0f, 0f, 0f, 1180f,
            intArrayOf(0xFF6EBFE4.toInt(), 0xFFF7D9A4.toInt()),
            null,
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, 0f, World.WIDTH, World.HEIGHT, fill)
        fill.shader = null

        fill.color = 0x66FFFFFF
        canvas.drawCircle(180f, 220f, 70f, fill)
        canvas.drawCircle(250f, 200f, 92f, fill)
        canvas.drawCircle(330f, 228f, 64f, fill)
        canvas.drawCircle(820f, 280f, 58f, fill)
        canvas.drawCircle(890f, 258f, 80f, fill)
        canvas.drawCircle(960f, 286f, 50f, fill)
    }

    private fun drawParallax(canvas: Canvas, scroll: Float) {
        val far = scroll * 0.18f
        val mid = scroll * 0.38f
        fill.color = 0xFF8FCB7A.toInt()
        var x = -((far % 280f))
        while (x < World.WIDTH + 80f) {
            canvas.drawCircle(x + 40f, 1188f, 70f, fill)
            canvas.drawCircle(x + 110f, 1168f, 88f, fill)
            canvas.drawCircle(x + 180f, 1194f, 62f, fill)
            x += 280f
        }
        fill.color = 0xFF6EAF62.toInt()
        x = -((mid % 340f))
        while (x < World.WIDTH + 80f) {
            drawTree(canvas, x + 70f, 1288f, 1f)
            drawHouse(canvas, x + 230f, 1268f)
            x += 340f
        }
    }

    private fun drawTree(canvas: Canvas, x: Float, ground: Float, s: Float) {
        fill.color = 0xFF7A5230.toInt()
        canvas.drawRect(x - 8f * s, ground - 70f * s, x + 8f * s, ground, fill)
        fill.color = 0xFF3E8F45.toInt()
        canvas.drawCircle(x, ground - 92f * s, 36f * s, fill)
        canvas.drawCircle(x - 22f * s, ground - 74f * s, 26f * s, fill)
        canvas.drawCircle(x + 22f * s, ground - 76f * s, 26f * s, fill)
    }

    private fun drawHouse(canvas: Canvas, x: Float, ground: Float) {
        fill.color = 0xFFE8D2B0.toInt()
        canvas.drawRect(x, ground - 78f, x + 86f, ground, fill)
        fill.color = 0xFFC45B3A.toInt()
        path.reset()
        path.moveTo(x - 8f, ground - 78f)
        path.lineTo(x + 43f, ground - 118f)
        path.lineTo(x + 94f, ground - 78f)
        path.close()
        canvas.drawPath(path, fill)
        fill.color = 0xFF6AA7C9.toInt()
        canvas.drawRect(x + 16f, ground - 52f, x + 38f, ground - 28f, fill)
        fill.color = 0xFF8A5A32.toInt()
        canvas.drawRect(x + 52f, ground - 40f, x + 72f, ground, fill)
    }

    private fun drawGround(canvas: Canvas, scroll: Float) {
        fill.color = 0xFF6FBF4A.toInt()
        canvas.drawRect(0f, 1288f, World.WIDTH, World.HEIGHT, fill)
        fill.color = 0xFFD7C19A.toInt()
        canvas.drawRect(0f, World.GROUND_Y, World.WIDTH, World.GROUND_Y + 78f, fill)
        fill.color = 0xFFC4A97E.toInt()
        canvas.drawRect(0f, World.GROUND_Y + 78f, World.WIDTH, World.HEIGHT, fill)

        stroke.color = 0x55FFFFFF
        stroke.strokeWidth = 6f
        val dash = 70f
        var x = -((scroll % (dash * 2f)))
        val y = World.GROUND_Y + 38f
        while (x < World.WIDTH + dash) {
            canvas.drawLine(x, y, x + dash * 0.55f, y, stroke)
            x += dash * 2f
        }

        fill.color = 0xFF5EAE3E.toInt()
        var gx = -((scroll % 46f))
        while (gx < World.WIDTH) {
            canvas.drawCircle(gx, World.GROUND_Y + 2f, 7f, fill)
            gx += 46f
        }
    }

    private fun drawObstacle(canvas: Canvas, kind: ObstacleKind, x: Float) {
        when (kind) {
            ObstacleKind.HYDRANT -> drawHydrant(canvas, x)
            ObstacleKind.FENCE -> drawFence(canvas, x)
            ObstacleKind.CRATE -> drawCrate(canvas, x, ObstacleKind.CRATE)
            ObstacleKind.STACK -> drawStack(canvas, x)
            ObstacleKind.PLATFORM -> drawPlatform(canvas, x)
            ObstacleKind.BRANCH -> drawBranch(canvas, x)
            ObstacleKind.CLOTHESLINE -> drawClothesline(canvas, x)
        }
    }

    private fun drawHydrant(canvas: Canvas, x: Float) {
        val box = WorldBox.jump(x, ObstacleKind.HYDRANT)
        fill.color = 0xFFD33232.toInt()
        rect.set(box.left + 10f, box.top + 18f, box.right - 10f, box.bottom)
        canvas.drawRoundRect(rect, 12f, 12f, fill)
        fill.color = 0xFFB42323.toInt()
        canvas.drawRoundRect(box.left + 4f, box.top, box.right - 4f, box.top + 22f, 10f, 10f, fill)
        fill.color = 0xFFE8C14A.toInt()
        canvas.drawCircle((box.left + box.right) / 2f, box.top + 2f, 10f, fill)
        fill.color = 0xFFD33232.toInt()
        canvas.drawRoundRect(box.left - 8f, box.top + 42f, box.left + 14f, box.top + 62f, 8f, 8f, fill)
        canvas.drawRoundRect(box.right - 14f, box.top + 42f, box.right + 8f, box.top + 62f, 8f, 8f, fill)
        fill.color = 0x66FFFFFF
        canvas.drawRoundRect(box.left + 18f, box.top + 34f, box.left + 28f, box.bottom - 12f, 6f, 6f, fill)
    }

    private fun drawFence(canvas: Canvas, x: Float) {
        val box = WorldBox.jump(x, ObstacleKind.FENCE)
        fill.color = 0xFFC9A36A.toInt()
        canvas.drawRect(box.left, box.top + 18f, box.right, box.top + 34f, fill)
        canvas.drawRect(box.left, box.top + 62f, box.right, box.top + 78f, fill)
        var px = box.left + 6f
        while (px < box.right - 8f) {
            fill.color = 0xFFB8894E.toInt()
            path.reset()
            path.moveTo(px, box.bottom)
            path.lineTo(px, box.top + 16f)
            path.lineTo(px + 10f, box.top)
            path.lineTo(px + 20f, box.top + 16f)
            path.lineTo(px + 20f, box.bottom)
            path.close()
            canvas.drawPath(path, fill)
            px += 26f
        }
    }

    private fun drawCrate(canvas: Canvas, x: Float, kind: ObstacleKind) {
        val box = WorldBox.jump(x, kind)
        fill.color = 0xFFC48A45.toInt()
        canvas.drawRoundRect(box.left, box.top, box.right, box.bottom, 8f, 8f, fill)
        fill.color = 0xFFA56C32.toInt()
        canvas.drawRect(box.left, box.top, box.right, box.top + 10f, fill)
        stroke.color = 0xFF7A4E22.toInt()
        stroke.strokeWidth = 4f
        canvas.drawLine(box.left + 8f, box.top + 22f, box.right - 8f, box.bottom - 12f, stroke)
        canvas.drawLine(box.right - 8f, box.top + 22f, box.left + 8f, box.bottom - 12f, stroke)
        stroke.color = 0xFF8A5A28.toInt()
        stroke.strokeWidth = 3f
        canvas.drawRect(box.left + 6f, box.top + 16f, box.right - 6f, box.bottom - 8f, stroke)
    }

    private fun drawStack(canvas: Canvas, x: Float) {
        val box = WorldBox.jump(x, ObstacleKind.STACK)
        val mid = box.top + (box.bottom - box.top) * 0.52f
        fill.color = 0xFFB57A3C.toInt()
        canvas.drawRoundRect(box.left + 6f, mid, box.right - 4f, box.bottom, 8f, 8f, fill)
        fill.color = 0xFFC9924C.toInt()
        canvas.drawRoundRect(box.left, box.top, box.right - 8f, mid + 8f, 8f, 8f, fill)
        fill.color = 0xFFA56C32.toInt()
        canvas.drawRect(box.left, box.top, box.right - 8f, box.top + 10f, fill)
        stroke.color = 0xFF7A4E22.toInt()
        stroke.strokeWidth = 3.5f
        canvas.drawLine(box.left + 10f, box.top + 20f, box.right - 20f, mid - 4f, stroke)
        canvas.drawLine(box.left + 16f, mid + 16f, box.right - 14f, box.bottom - 12f, stroke)
    }

    private fun drawPlatform(canvas: Canvas, x: Float) {
        val box = WorldBox.jump(x, ObstacleKind.PLATFORM)
        fill.color = 0xFF8A5A32.toInt()
        canvas.drawRect(box.left + 16f, box.top + 18f, box.left + 30f, box.bottom, fill)
        canvas.drawRect(box.right - 30f, box.top + 18f, box.right - 16f, box.bottom, fill)
        fill.color = 0xFFD2A15A.toInt()
        canvas.drawRoundRect(box.left, box.top, box.right, box.top + 22f, 8f, 8f, fill)
        fill.color = 0xFFB98445.toInt()
        canvas.drawRect(box.left + 8f, box.top + 22f, box.right - 8f, box.top + 34f, fill)
        stroke.color = 0xFF7A4E22.toInt()
        stroke.strokeWidth = 3f
        var plank = box.left + 28f
        while (plank < box.right - 16f) {
            canvas.drawLine(plank, box.top + 4f, plank, box.top + 18f, stroke)
            plank += 28f
        }
    }

    private fun drawBranch(canvas: Canvas, x: Float) {
        val box = WorldBox.slide(x, ObstacleKind.BRANCH)
        stroke.color = 0xFF6B4423.toInt()
        stroke.strokeWidth = 16f
        canvas.drawLine(box.left - 10f, box.top + 28f, box.right + 8f, box.bottom - 10f, stroke)
        fill.color = 0xFF3F9340.toInt()
        canvas.drawCircle(box.left + 36f, box.top + 34f, 28f, fill)
        canvas.drawCircle(box.left + 78f, box.top + 22f, 32f, fill)
        canvas.drawCircle(box.left + 118f, box.top + 40f, 26f, fill)
        fill.color = 0xFF57A84A.toInt()
        canvas.drawCircle(box.left + 60f, box.bottom - 18f, 22f, fill)
        canvas.drawCircle(box.left + 104f, box.bottom - 12f, 18f, fill)
    }

    private fun drawClothesline(canvas: Canvas, x: Float) {
        val box = WorldBox.slide(x, ObstacleKind.CLOTHESLINE)
        stroke.color = 0xFF5A4636.toInt()
        stroke.strokeWidth = 5f
        canvas.drawLine(box.left, box.top + 10f, box.right, box.top + 18f, stroke)
        fill.color = 0xFF7A5A3A.toInt()
        canvas.drawRect(box.left - 6f, box.top - 40f, box.left + 8f, World.GROUND_Y, fill)
        canvas.drawRect(box.right - 8f, box.top - 36f, box.right + 6f, World.GROUND_Y, fill)
        drawShirt(canvas, box.left + 28f, box.top + 16f, 0xFFF4F1EA.toInt())
        drawShirt(canvas, box.left + 78f, box.top + 20f, 0xFF7EB6E0.toInt())
        drawShirt(canvas, box.left + 126f, box.top + 18f, 0xFFF0A0B4.toInt())
    }

    private fun drawShirt(canvas: Canvas, x: Float, y: Float, color: Int) {
        fill.color = color
        canvas.drawRoundRect(x, y, x + 36f, y + 52f, 6f, 6f, fill)
        canvas.drawRoundRect(x - 10f, y + 4f, x + 6f, y + 22f, 5f, 5f, fill)
        canvas.drawRoundRect(x + 30f, y + 4f, x + 46f, y + 22f, 5f, 5f, fill)
        stroke.color = 0xFF5A4636.toInt()
        stroke.strokeWidth = 3f
        canvas.drawLine(x + 18f, y, x + 18f, y - 8f, stroke)
    }

    private fun drawCharlie(canvas: Canvas, snap: GameSnapshot) {
        val sitting = snap.screen == ScreenState.START
        canvas.save()
        canvas.translate(World.PLAYER_X + 40f, snap.feetY)

        val flop = snap.flop
        if (flop > 0f) {
            canvas.rotate(78f * flop)
            canvas.translate(10f * flop, 8f * flop)
        }

        val stretch = when {
            !snap.grounded && snap.velocityY < 0f -> 1.12f
            !snap.grounded -> 1.06f
            else -> 1f
        }
        val squashX = 1f + snap.squash * 0.28f
        val squashY = 1f - snap.squash * 0.32f
        canvas.scale(squashX, squashY * stretch)

        if (snap.sliding && flop <= 0f) {
            canvas.scale(1.18f, 0.52f)
            canvas.translate(8f, 0f)
        } else if (sitting) {
            canvas.scale(1f, 0.92f)
        }

        drawTail(canvas, snap)
        drawLegs(canvas, snap, sitting)
        drawBody(canvas, snap)
        drawHead(canvas, snap)
        canvas.restore()
    }

    private fun drawTail(canvas: Canvas, snap: GameSnapshot) {
        val wag = snap.tailWag * if (snap.screen == ScreenState.GAME_OVER) 8f else 28f
        stroke.color = GINGER_DARK
        stroke.strokeWidth = 16f
        path.reset()
        path.moveTo(-46f, -58f)
        path.quadTo(-78f, -78f + wag * 0.3f, -92f, -108f + wag)
        canvas.drawPath(path, stroke)
        stroke.color = GINGER
        stroke.strokeWidth = 11f
        canvas.drawPath(path, stroke)
        fill.color = WHITE
        canvas.drawCircle(-92f, -108f + wag, 8f, fill)
    }

    private fun drawLegs(canvas: Canvas, snap: GameSnapshot, sitting: Boolean) {
        val swing = if (snap.grounded && !snap.sliding && snap.screen == ScreenState.PLAYING) {
            sin(snap.runPhase) * 16f
        } else {
            0f
        }
        fill.color = GINGER
        if (sitting) {
            canvas.drawRoundRect(-28f, -28f, -8f, 0f, 8f, 8f, fill)
            canvas.drawRoundRect(10f, -28f, 30f, 0f, 8f, 8f, fill)
        } else if (snap.sliding) {
            canvas.drawRoundRect(-50f, -16f, 8f, 2f, 8f, 8f, fill)
            canvas.drawRoundRect(18f, -16f, 62f, 2f, 8f, 8f, fill)
        } else {
            canvas.drawRoundRect(-34f, -36f + swing * 0.2f, -16f, 0f + swing, 8f, 8f, fill)
            canvas.drawRoundRect(-8f, -36f - swing * 0.2f, 10f, 0f - swing, 8f, 8f, fill)
            canvas.drawRoundRect(16f, -36f + swing * 0.15f, 34f, 0f + swing * 0.6f, 8f, 8f, fill)
            canvas.drawRoundRect(38f, -36f - swing * 0.15f, 56f, 0f - swing * 0.6f, 8f, 8f, fill)
        }
        fill.color = WHITE
        if (snap.sliding) {
            canvas.drawOval(-52f, -8f, -28f, 6f, fill)
            canvas.drawOval(40f, -8f, 66f, 6f, fill)
        } else {
            canvas.drawOval(-38f, -10f + swing, -12f, 6f + swing, fill)
            canvas.drawOval(-12f, -10f - swing, 14f, 6f - swing, fill)
            canvas.drawOval(14f, -10f + swing * 0.6f, 38f, 6f + swing * 0.6f, fill)
            canvas.drawOval(36f, -10f - swing * 0.6f, 60f, 6f - swing * 0.6f, fill)
        }
    }

    private fun drawBody(canvas: Canvas, snap: GameSnapshot) {
        fill.color = GINGER
        canvas.drawOval(-58f, -92f, 52f, -22f, fill)
        fill.color = GINGER_LIGHT
        canvas.drawOval(-50f, -86f, 20f, -40f, fill)
        fill.color = WHITE
        canvas.drawOval(-18f, -78f, 42f, -28f, fill)
        if (snap.screen == ScreenState.GAME_OVER) {
            fill.color = 0xFFE07A8A.toInt()
            canvas.drawOval(28f, -48f, 52f, -28f, fill)
        }
    }

    private fun drawHead(canvas: Canvas, snap: GameSnapshot) {
        val headY = if (snap.sliding) -58f else -108f
        val earDrop = 18f + snap.earFlop * 26f
        fill.color = GINGER_DARK
        // floppy ears
        canvas.save()
        canvas.rotate(-18f - snap.earFlop * 22f, -18f, headY - 8f)
        canvas.drawOval(-48f, headY - 10f, -16f, headY + earDrop + 28f, fill)
        canvas.restore()
        canvas.save()
        canvas.rotate(16f + snap.earFlop * 18f, 28f, headY - 8f)
        canvas.drawOval(18f, headY - 8f, 52f, headY + earDrop + 26f, fill)
        canvas.restore()

        fill.color = GINGER
        canvas.drawCircle(8f, headY, 34f, fill)
        fill.color = WHITE
        canvas.drawOval(-6f, headY + 4f, 28f, headY + 30f, fill)
        fill.color = GINGER_LIGHT
        canvas.drawCircle(8f, headY - 6f, 22f, fill)

        // eyes
        if (snap.screen == ScreenState.GAME_OVER) {
            stroke.color = INK
            stroke.strokeWidth = 4f
            canvas.drawLine(-2f, headY - 6f, 8f, headY + 2f, stroke)
            canvas.drawLine(8f, headY - 6f, -2f, headY + 2f, stroke)
            canvas.drawLine(16f, headY - 6f, 26f, headY + 2f, stroke)
            canvas.drawLine(26f, headY - 6f, 16f, headY + 2f, stroke)
        } else {
            fill.color = INK
            canvas.drawCircle(0f, headY - 4f, 4.4f, fill)
            canvas.drawCircle(20f, headY - 4f, 4.4f, fill)
            fill.color = 0xFFFFFFFF.toInt()
            canvas.drawCircle(1.4f, headY - 5.4f, 1.5f, fill)
            canvas.drawCircle(21.4f, headY - 5.4f, 1.5f, fill)
        }

        fill.color = INK
        canvas.drawOval(6f, headY + 10f, 20f, headY + 20f, fill)
        stroke.color = INK
        stroke.strokeWidth = 3f
        if (snap.screen == ScreenState.GAME_OVER) {
            canvas.drawLine(4f, headY + 24f, 24f, headY + 22f, stroke)
        } else {
            path.reset()
            path.moveTo(6f, headY + 22f)
            path.quadTo(13f, headY + 28f, 22f, headY + 22f)
            canvas.drawPath(path, stroke)
        }
    }

    private fun drawParticles(canvas: Canvas, snap: GameSnapshot) {
        for (p in snap.particles) {
            val a = ((p.life / p.maxLife).coerceIn(0f, 1f) * 255).toInt()
            fill.color = (a shl 24) or (p.color and 0x00FFFFFF)
            canvas.drawCircle(p.x, p.y, p.size, fill)
        }
    }

    private fun drawHud(canvas: Canvas, snap: GameSnapshot) {
        if (snap.screen == ScreenState.START) return
        text.textAlign = Paint.Align.LEFT
        text.color = 0xFF2B2118.toInt()
        text.textSize = 52f
        canvas.drawText("SCORE  ${snap.score}", 48f, 96f, text)
        text.textSize = 36f
        canvas.drawText("BEST  ${snap.best}", 48f, 146f, text)
        text.textAlign = Paint.Align.RIGHT
        text.textSize = 40f
        val comboLabel = if (snap.combo > 0) "COMBO  x${snap.multiplier}   ${snap.combo}" else "COMBO  —"
        canvas.drawText(comboLabel, World.WIDTH - 48f, 96f, text)
        text.textSize = 32f
        canvas.drawText("SPEED  ${snap.speed.toInt()}", World.WIDTH - 48f, 144f, text)
        text.textAlign = Paint.Align.CENTER
    }

    private fun drawStart(canvas: Canvas, snap: GameSnapshot) {
        fill.color = 0x66000000
        canvas.drawRect(0f, 0f, World.WIDTH, World.HEIGHT, fill)
        text.color = 0xFFFFF6EA.toInt()
        text.textSize = 108f
        canvas.drawText("Charlie Dash", World.WIDTH / 2f, 430f, text)
        text.textSize = 40f
        canvas.drawText("A very dramatic neighborhood sprint", World.WIDTH / 2f, 500f, text)
        text.textSize = 44f
        canvas.drawText("BEST  ${snap.best}", World.WIDTH / 2f, 590f, text)
        text.textSize = 36f
        canvas.drawText("Tap or swipe up to jump", World.WIDTH / 2f, 1648f, text)
        canvas.drawText("Land on crates and fences, then jump again", World.WIDTH / 2f, 1700f, text)
        canvas.drawText("Swipe down to slide", World.WIDTH / 2f, 1752f, text)
        text.textSize = 48f
        canvas.drawText("TAP TO DASH", World.WIDTH / 2f, 1840f, text)
    }

    private fun drawPaused(canvas: Canvas) {
        fill.color = 0x88000000.toInt()
        canvas.drawRect(0f, 0f, World.WIDTH, World.HEIGHT, fill)
        text.color = 0xFFFFF6EA.toInt()
        text.textSize = 84f
        canvas.drawText("Paused", World.WIDTH / 2f, 900f, text)
        text.textSize = 40f
        canvas.drawText("Tap to keep running", World.WIDTH / 2f, 980f, text)
    }

    private fun drawGameOver(canvas: Canvas, snap: GameSnapshot) {
        val e = snap.gameOverEase
        fill.color = ((e * 170).toInt() shl 24)
        canvas.drawRect(0f, 0f, World.WIDTH, World.HEIGHT, fill)

        val rise = (1f - e) * 80f
        canvas.save()
        canvas.translate(0f, rise)
        fill.color = ((e * 235).toInt() shl 24) or 0x00FFF6EA
        canvas.drawRoundRect(90f, 520f, 990f, 1460f, 36f, 36f, fill)

        text.color = 0xFF2B2118.toInt()
        text.textSize = 78f
        canvas.drawText("Charlie flopped!", World.WIDTH / 2f, 640f, text)
        text.textSize = 40f
        canvas.drawText("The drama was simply too much.", World.WIDTH / 2f, 700f, text)
        text.textSize = 56f
        canvas.drawText("SCORE  ${snap.score}", World.WIDTH / 2f, 820f, text)
        text.textSize = 44f
        canvas.drawText("BEST  ${snap.best}", World.WIDTH / 2f, 890f, text)
        if (snap.isNewBest) {
            text.color = 0xFFD3541A.toInt()
            text.textSize = 52f
            val pulse = 1f + 0.04f * sin(snap.elapsed * 8f + e * 6f)
            canvas.save()
            canvas.scale(pulse, pulse, World.WIDTH / 2f, 970f)
            canvas.drawText("NEW BEST!", World.WIDTH / 2f, 980f, text)
            canvas.restore()
        }

        fill.color = 0xFFE07A32.toInt()
        canvas.drawRoundRect(290f, 1288f, 790f, 1408f, 28f, 28f, fill)
        text.color = 0xFFFFF6EA.toInt()
        text.textSize = 52f
        canvas.drawText("RESTART", World.WIDTH / 2f, 1366f, text)
        text.color = 0xFF2B2118.toInt()
        text.textSize = 32f
        canvas.drawText("Tap Restart to run again", World.WIDTH / 2f, 1450f, text)
        canvas.restore()
    }

    private object WorldBox {
        fun jump(x: Float, kind: ObstacleKind) = com.culpen90.charliedash.logic.World.obstacleRect(kind, x)
        fun slide(x: Float, kind: ObstacleKind) = com.culpen90.charliedash.logic.World.obstacleRect(kind, x)
    }

    companion object {
        private const val GINGER = 0xFFE07A32.toInt()
        private const val GINGER_DARK = 0xFFC45E22.toInt()
        private const val GINGER_LIGHT = 0xFFF0A05A.toInt()
        private const val WHITE = 0xFFFFF6EC.toInt()
        private const val INK = 0xFF2A211C.toInt()
    }
}
