package com.morozco.data.local

import com.morozco.core.model.Image
import com.morozco.core.model.ImageData
import com.morozco.core.model.ImageOriginal
import com.morozco.core.model.SubImage
import com.morozco.data.local.entities.ImageEntity
import com.morozco.domain.repository.LocalImageRepository
import com.morozco.domain.repository.SavedGif
import com.morozco.domain.repository.SavedSort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalImageRepositoryImpl(
    private val imageDao: ImageDao,
    private val clock: () -> Long = System::currentTimeMillis,
) : LocalImageRepository {
    override fun getAll(): Flow<List<Image>> =
        imageDao.getAll().map { entities ->
            entities.map { it.toDomain() }
        }

    override fun observeSaved(sort: SavedSort): Flow<List<SavedGif>> {
        val entities =
            when (sort) {
                SavedSort.RECENT -> imageDao.observeNewestFirst()
                SavedSort.OLDEST -> imageDao.observeOldestFirst()
                SavedSort.TITLE -> imageDao.observeByTitle()
            }
        return entities.map { list -> list.map { SavedGif(image = it.toDomain(), savedAt = it.savedAt) } }
    }

    override suspend fun insert(image: Image) {
        imageDao.insert(image.toEntity(savedAt = clock()))
    }

    override suspend fun restore(saved: SavedGif) {
        imageDao.insert(saved.image.toEntity(savedAt = saved.savedAt))
    }

    override suspend fun deleteById(id: String) {
        imageDao.deleteById(id)
    }

    override suspend fun imageById(id: String): Image? = imageDao.imageById(id)?.toDomain()

    private fun ImageEntity.toDomain(): Image =
        Image(
            id = uid,
            // Blank type marks a stored copy: it has no creator or page URL, so Detail refreshes it.
            type = "",
            url = originalUrl,
            title = title,
            rating = rating,
            images =
                SubImage(
                    original = ImageOriginal(url = originalUrl),
                    fixedHeightDownsampled = ImageData(url = fixedHeightDownsampled),
                    // Size only (no URL): grids size tiles from it and load fixedHeightDownsampled.
                    fixedWidth =
                        if (width != null &&
                            height != null
                        ) {
                            ImageData(width = width, height = height)
                        } else {
                            null
                        },
                ),
        )

    private fun Image.toEntity(savedAt: Long): ImageEntity {
        val size = images?.fixedWidth?.takeIf { it.width != null && it.height != null }
        return ImageEntity(
            uid = id,
            originalUrl = images?.original?.url.orEmpty(),
            fixedHeightDownsampled =
                images?.fixedHeightDownsampled?.url
                    ?: images?.fixedWidth?.url
                    ?: images?.original?.url.orEmpty(),
            title = title,
            savedAt = savedAt,
            rating = rating,
            width = size?.width ?: images?.original?.width,
            height = size?.height ?: images?.original?.height,
        )
    }
}
