package com.morozco.presentation.common

import com.morozco.core.model.Image
import com.morozco.core.model.ImageData
import com.morozco.core.model.ImageOriginal
import com.morozco.core.model.ImageSmall
import com.morozco.core.model.SubImage
import org.junit.Assert.assertEquals
import org.junit.Test

class GifPlaybackTest {
    private fun gif(still: String?) =
        Image(
            type = "gif",
            id = "1",
            url = "",
            title = "",
            images =
                SubImage(
                    original = ImageOriginal(url = "original.gif"),
                    fixedWidth = ImageData(url = "animated.gif"),
                    fixedHeightStill = still?.let { ImageSmall(url = it) },
                ),
        )

    @Test
    fun animatingLoadsTheAnimatedRendition() {
        assertEquals("animated.gif", gif(still = "still.gif").gridModel(animate = true))
    }

    @Test
    fun notAnimatingLoadsTheStill() {
        assertEquals("still.gif", gif(still = "still.gif").gridModel(animate = false))
    }

    @Test
    fun withoutAStillTheGifKeepsAnimating() {
        assertEquals("animated.gif", gif(still = null).gridModel(animate = false))
    }
}
