package com.m68476521.networking.request

import io.ktor.http.encodeURLPathPart
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable

/** Autocomplete: tags that start with [q] ("cat" → "cats", "cat dance"…). */
@Serializable
data class GetSearchTags(
    val q: String,
    val limit: Int,
) : Request<TagsResponse> {
    override val path: String = "/v1/gifs/search/tags"

    override val method = RequestMethod.GET

    override fun <T : NetworkResponse> responseType(): KSerializer<T> {
        @Suppress("UNCHECKED_CAST")
        return TagsResponse.serializer() as KSerializer<T>
    }

    override val parameters: Map<String, String>
        get() = mapOf("q" to q, "limit" to limit.toString())
}

/** Tags related to [term], for refining a search. */
@Serializable
data class GetRelatedTags(
    val term: String,
    val limit: Int,
) : Request<TagsResponse> {
    override val path: String = "/v1/tags/related/${term.encodeURLPathPart()}"

    override val method = RequestMethod.GET

    override fun <T : NetworkResponse> responseType(): KSerializer<T> {
        @Suppress("UNCHECKED_CAST")
        return TagsResponse.serializer() as KSerializer<T>
    }

    override val parameters: Map<String, String>
        get() = mapOf("limit" to limit.toString())
}

@Serializable
data class TagsResponse(
    val data: List<TagResponse>,
) : NetworkResponse

@Serializable
data class TagResponse(
    val name: String,
)
