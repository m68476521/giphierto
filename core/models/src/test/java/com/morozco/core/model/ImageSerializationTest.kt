package com.morozco.core.model

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ImageSerializationTest {
    private val json =
        Json {
            coerceInputValues = true
            ignoreUnknownKeys = true
            isLenient = true
        }

    @Test
    fun decodesImageWhenARenditionIsAnEmptyObject() {
        val body =
            """
            {
              "type": "gif",
              "id": "34Hwtr415oXN1GPFP9",
              "url": "https://giphy.com/gifs/34Hwtr415oXN1GPFP9",
              "title": "",
              "images": {
                "original": { "url": "https://media.giphy.com/original.gif" },
                "downsized_still": {}
              }
            }
            """.trimIndent()

        val image = json.decodeFromString<Image>(body)

        assertEquals("https://media.giphy.com/original.gif", image.images?.original?.url)
        assertNull(image.images?.downsizedStill?.url)
    }
}
