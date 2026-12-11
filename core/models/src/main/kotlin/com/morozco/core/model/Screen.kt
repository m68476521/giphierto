package com.morozco.core.model

import kotlinx.serialization.Serializable

@Serializable
sealed class Screen {
    @Serializable
    data object Dashboard : Screen()

    @Serializable
    data class Search(
        val word: String,
    ) : Screen()

    /** The Search tab: search field, recent and trending searches. Results open as [Search]. */
    @Serializable
    data object SearchHome : Screen()

    @Serializable
    data object Categories : Screen()

    /**
     * A category's topics. [subcategory] is the category's encoded name; [name] and [heroUrl] let the
     * redesigned screen draw its hero before anything loads (null when opened from the legacy app).
     */
    @Serializable
    data class SubCategories(
        val subcategory: String,
        val name: String? = null,
        val heroUrl: String? = null,
    ) : Screen()

    @Serializable
    data object Favorites : Screen()

    /** Redesign only: preferences, opened from Home's header. */
    @Serializable
    data object Settings : Screen()

    @Serializable
    data class DetailItem(
        val image: Image,
    ) : Screen()
}
