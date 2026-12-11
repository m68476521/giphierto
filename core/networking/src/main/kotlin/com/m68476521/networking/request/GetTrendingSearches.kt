package com.m68476521.networking.request

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable

/** The most popular search terms on GIPHY right now. */
@Serializable
data object GetTrendingSearches : Request<TrendingSearchesResponse> {
    override val path: String = "/v1/trending/searches"

    override val method = RequestMethod.GET

    override fun <T : NetworkResponse> responseType(): KSerializer<T> {
        @Suppress("UNCHECKED_CAST")
        return TrendingSearchesResponse.serializer() as KSerializer<T>
    }
}

@Serializable
data class TrendingSearchesResponse(
    val data: List<String>,
) : NetworkResponse
