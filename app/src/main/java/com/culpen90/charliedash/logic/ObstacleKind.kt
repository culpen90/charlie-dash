package com.culpen90.charliedash.logic

enum class ObstacleKind(
    val mustJump: Boolean,
    val width: Float,
    val height: Float,
) {
    HYDRANT(mustJump = true, width = 62f, height = 78f),
    FENCE(mustJump = true, width = 108f, height = 88f),
    BRANCH(mustJump = false, width = 150f, height = 124f),
    CLOTHESLINE(mustJump = false, width = 168f, height = 118f);

    val mustSlide: Boolean get() = !mustJump
}
