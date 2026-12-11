package com.m68476521.networking.request

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable

/** One GIF by id, with full metadata (creator, rating), to refresh a saved or partial copy. */
@Serializable
data class GetGifById(
    val gifId: String,
) : Request<RandomGifResponse> {
    override val path: String = "/v1/gifs/$gifId"

    override val method = RequestMethod.GET

    override fun <T : NetworkResponse> responseType(): KSerializer<T> {
        @Suppress("UNCHECKED_CAST")
        return RandomGifResponse.serializer() as KSerializer<T>
    }
}
