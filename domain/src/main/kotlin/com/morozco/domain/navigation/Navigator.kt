package com.morozco.domain.navigation

import com.morozco.core.model.Image
import kotlinx.coroutines.flow.Flow

interface Navigator {
    val navigationEvents: Flow<NavigationEvent>

    suspend fun navigateBack()

    fun navigateToDashboard()

    fun navigateToSearch(word: String)

    /** The Search tab (field, recent and trending searches). Redesign only. */
    fun navigateToSearchHome()

    fun navigateToCategories()

    fun navigateToSubCategories(
        subcategory: String,
        name: String? = null,
        heroUrl: String? = null,
    )

    fun navigateToFavorites()

    fun navigateToDetails(image: Image)
}

sealed class NavigationEvent {
    data object NavigateBack : NavigationEvent()

    data class NavigateTo(
        val screen: Any,
    ) : NavigationEvent()
}
