package com.morozco.core.model

/** GIPHY media family. [path] is the URL segment: `/v1/{path}/trending`, `/v1/{path}/search`. */
enum class MediaType(
    val path: String,
) {
    GIFS("gifs"),
    STICKERS("stickers"),
}
