package com.m68476521.networking.request

import org.junit.Assert.assertEquals
import org.junit.Test

class GetTrendingEventsTest {
    @Test
    fun defaultsToGifs() {
        val request = GetTrendingEvents(rating = "PG-13", offset = 0, limit = 25)

        assertEquals("/v1/gifs/trending", request.path)
        assertEquals("PG-13", request.parameters["rating"])
    }

    @Test
    fun mediaTypeSelectsTheEndpoint() {
        val request = GetTrendingEvents(rating = "G", offset = 50, limit = 25, mediaType = "stickers")

        assertEquals("/v1/stickers/trending", request.path)
        assertEquals("G", request.parameters["rating"])
        assertEquals("50", request.parameters["offset"])
    }
}
