package com.m68476521.networking.request

import com.morozco.core.model.Image
import com.morozco.core.model.MediaType
import com.morozco.core.model.Rating
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable

/** A single random GIF or sticker ("surprise me" on Explore). */
@Serializable
data class GetRandomGif(
    val rating: String = Rating.PG_13.rating,
    val mediaType: String = MediaType.GIFS.path,
) : Request<RandomGifResponse> {
    override val path: String = "/v1/$mediaType/random"

    override val method = RequestMethod.GET

    override fun <T : NetworkResponse> responseType(): KSerializer<T> {
        @Suppress("UNCHECKED_CAST")
        return RandomGifResponse.serializer() as KSerializer<T>
    }

    override val parameters: Map<String, String>
        get() = mapOf("rating" to rating)
}

/** `{"data": <one GIF>}`: the envelope of the random and by-id endpoints. */
@Serializable
data class RandomGifResponse(
    val data: Image,
) : NetworkResponse
