package com.culpen90.charliedash.logic

object World {
    const val WIDTH = 1080f
    const val HEIGHT = 1920f
    const val GROUND_Y = 1490f
    const val PLAYER_X = 236f

    const val STAND_WIDTH = 96f
    const val STAND_HEIGHT = 112f
    const val SLIDE_WIDTH = 138f
    const val SLIDE_HEIGHT = 54f

    const val GRAVITY = 2700f
    const val JUMP_VELOCITY = -1480f
    const val SLIDE_DURATION = 1.18f

    const val SPAWN_X = 1180f

    fun playerRect(feetY: Float, sliding: Boolean): RectF {
        val w = if (sliding) SLIDE_WIDTH else STAND_WIDTH
        val h = if (sliding) SLIDE_HEIGHT else STAND_HEIGHT
        val left = PLAYER_X - 4f
        val inset = 6f
        return RectF(left + inset, feetY - h + inset, left + w - inset, feetY)
    }

    fun obstacleRect(kind: ObstacleKind, x: Float): RectF {
        return if (kind.mustJump) {
            RectF(x, GROUND_Y - kind.height, x + kind.width, GROUND_Y)
        } else {
            // Overhead hazards hang down and leave a slide gap above the ground.
            val bottom = GROUND_Y - SLIDE_HEIGHT - 18f
            RectF(x, bottom - kind.height, x + kind.width, bottom)
        }
    }

    fun obstacleTop(kind: ObstacleKind, x: Float): Float = obstacleRect(kind, x).top

    fun feetOverlap(obstacleX: Float, width: Float): Boolean {
        val footLeft = PLAYER_X + 12f
        val footRight = PLAYER_X + 76f
        return footRight > obstacleX + 6f && footLeft < obstacleX + width - 6f
    }
}
