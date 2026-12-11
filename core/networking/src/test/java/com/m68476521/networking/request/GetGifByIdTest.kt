package com.m68476521.networking.request

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetGifByIdTest {
    @Test
    fun pathCarriesTheId() {
        assertEquals("/v1/gifs/abc", GetGifById("abc").path)
    }

    @Test
    fun decodesTheDetailMetadata() {
        val body =
            """
            {"data": {"type": "gif", "id": "abc", "url": "https://giphy.com/gifs/abc", "title": "Dance Cat GIF",
              "rating": "g", "username": "resp", "source_tld": "", "source_post_url": "",
              "images": {"original": {"url": "https://media.giphy.com/abc.gif", "width": "480", "height": "270"}},
              "user": {"username": "resp", "display_name": "Respective", "avatar_url": "https://a/b.jpg",
                "profile_url": "https://giphy.com/resp/", "is_verified": true, "description": "ignored"}}}
            """.trimIndent()

        val image = Json { ignoreUnknownKeys = true }.decodeFromString(RandomGifResponse.serializer(), body).data

        assertEquals("g", image.rating)
        assertEquals("Respective", image.user?.displayName)
        assertTrue(image.user?.isVerified == true)
        assertEquals("480", image.images?.original?.width)
    }

    @Test
    fun olderPayloadsWithoutTheNewFieldsStillDecode() {
        val body = """{"data": {"type": "gif", "id": "abc", "url": "", "title": ""}}"""

        val image = Json { ignoreUnknownKeys = true }.decodeFromString(RandomGifResponse.serializer(), body).data

        assertEquals(null, image.rating)
        assertEquals(null, image.user)
    }
}
