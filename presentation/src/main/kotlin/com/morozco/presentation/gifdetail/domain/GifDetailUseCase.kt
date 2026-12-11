package com.morozco.presentation.gifdetail.domain

import com.morozco.core.model.Image
import com.morozco.domain.giftevents.HomeRepository
import com.morozco.domain.giftevents.SearchRepository
import com.morozco.domain.repository.LocalImageRepository
import com.morozco.presentation.common.normalizeSearchQuery
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

// "Dance Cat GIF by Respective" → "Dance Cat"; "Wow Sticker" → "Wow"; "GIF by Mashable" → "" (no subject).
private val TitleSuffix = Regex("(^|\\s+)(GIF|Sticker)(\\s+by\\s+.*)?$", RegexOption.IGNORE_CASE)

/** Data for the redesigned GIF Detail screen. */
class GifDetailUseCase(
    private val homeRepository: HomeRepository,
    private val searchRepository: SearchRepository,
    private val localImages: LocalImageRepository,
) {
    /**
     * Saved copies (blank type: no creator or page URL) and older nav args (no rating) are refreshed by id;
     * fresh API copies are used as they are.
     */
    fun needsRefresh(image: Image): Boolean = image.type.isBlank() || image.rating == null

    suspend fun refresh(image: Image): Result<Image> = homeRepository.getGif(image.id)

    fun isSaved(id: String): Flow<Boolean> =
        localImages.getAll().map { saved -> saved.any { it.id == id } }.distinctUntilChanged()

    suspend fun setSaved(
        image: Image,
        saved: Boolean,
    ) {
        if (saved) localImages.insert(image) else localImages.deleteById(image.id)
    }

    /** "More like this", without the GIF itself or repeats. */
    suspend fun getRelated(image: Image): Result<List<Image>> =
        homeRepository.getRelated(image.id, RELATED_LIMIT).map { response ->
            response.data.filter { it.id != image.id }.distinctBy { it.id }
        }

    /**
     * The GIF's subject (its title without the "GIF by …" suffix) followed by GIPHY's related tags for it.
     * Empty when the title has no subject.
     */
    suspend fun getTags(image: Image): Result<List<String>> {
        val subject = subjectOf(image.title) ?: return Result.success(emptyList())
        return searchRepository.getRelatedTags(subject, RELATED_TAGS_LIMIT).map { related ->
            (listOf(subject) + related)
                .mapNotNull { normalizeSearchQuery(it)?.lowercase() }
                .distinct()
                .take(TAGS_SHOWN)
        }
    }

    internal fun subjectOf(title: String): String? = normalizeSearchQuery(title.replace(TitleSuffix, ""))?.lowercase()

    private companion object {
        const val RELATED_LIMIT = 20
        const val RELATED_TAGS_LIMIT = 6
        const val TAGS_SHOWN = 6
    }
}
