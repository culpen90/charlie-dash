package com.culpen90.charliedash.logic

enum class ObstacleKind(
    val mustJump: Boolean,
    val width: Float,
    val height: Float,
    val standable: Boolean,
    val tallPlatform: Boolean = false,
) {
    HYDRANT(mustJump = true, width = 74f, height = 78f, standable = true),
    FENCE(mustJump = true, width = 118f, height = 88f, standable = true),
    CRATE(mustJump = true, width = 86f, height = 72f, standable = true),
    STACK(mustJump = true, width = 98f, height = 136f, standable = true, tallPlatform = true),
    PLATFORM(mustJump = true, width = 188f, height = 152f, standable = true, tallPlatform = true),
    BRANCH(mustJump = false, width = 150f, height = 124f, standable = false),
    CLOTHESLINE(mustJump = false, width = 168f, height = 118f, standable = false);

    val mustSlide: Boolean get() = !mustJump
}
