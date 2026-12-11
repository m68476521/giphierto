package com.m68476521.networking.request

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class GetRandomGifTest {
    @Test
    fun defaultsToGifs() {
        val request = GetRandomGif(rating = "PG-13")

        assertEquals("/v1/gifs/random", request.path)
        assertEquals(mapOf("rating" to "PG-13"), request.parameters)
    }

    @Test
    fun mediaTypeSelectsTheEndpoint() {
        assertEquals("/v1/stickers/random", GetRandomGif(rating = "G", mediaType = "stickers").path)
    }

    @Test
    fun decodesASingleGifObject() {
        val body =
            """
            {"data": {"type": "gif", "id": "abc", "url": "https://giphy.com/gifs/abc", "title": "Surprise",
              "images": {"original": {"url": "https://media.giphy.com/abc.gif"}}},
             "meta": {"status": 200}}
            """.trimIndent()

        val response = Json { ignoreUnknownKeys = true }.decodeFromString(RandomGifResponse.serializer(), body)

        assertEquals("abc", response.data.id)
        assertEquals("Surprise", response.data.title)
    }
}
