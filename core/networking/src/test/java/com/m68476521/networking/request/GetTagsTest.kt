package com.m68476521.networking.request

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class GetTagsTest {
    @Test
    fun searchTagsSendTheQueryAsAParameter() {
        val request = GetSearchTags(q = "cat dance", limit = 5)

        assertEquals("/v1/gifs/search/tags", request.path)
        assertEquals(mapOf("q" to "cat dance", "limit" to "5"), request.parameters)
    }

    @Test
    fun relatedTagsEncodeTheTermInThePath() {
        val request = GetRelatedTags(term = "funny cat", limit = 6)

        assertEquals("/v1/tags/related/funny%20cat", request.path)
        assertEquals(mapOf("limit" to "6"), request.parameters)
    }

    @Test
    fun decodesTagNamesAndIgnoresAnalytics() {
        val body = """{"data": [{"name": "cats", "analytics_response_payload": "e=abc"}], "meta": {"status": 200}}"""

        val response = Json { ignoreUnknownKeys = true }.decodeFromString(TagsResponse.serializer(), body)

        assertEquals(listOf("cats"), response.data.map { it.name })
    }
}
