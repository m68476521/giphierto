package com.morozco.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.morozco.core.model.Image
import com.morozco.core.model.MediaType
import com.morozco.core.model.Rating
import com.morozco.domain.navigation.Navigator
import com.morozco.presentation.home.domain.HomeFeedUseCase
import com.morozco.presentation.settings.domain.SettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val PAGE_SIZE = 25

@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        private val useCase: HomeFeedUseCase,
        private val settings: SettingsUseCase,
        private val navigator: Navigator,
    ) : ViewModel(),
        HomePresentation {
        private val _uiState = MutableStateFlow(HomeUIState(rating = settings.settings.value.rating))
        override val uiState: StateFlow<HomeUIState> = _uiState.asStateFlow()

        // A new Pager per filter; cachedIn keeps the current feed across configuration changes.
        @OptIn(ExperimentalCoroutinesApi::class)
        override val trendingGifs: Flow<PagingData<Image>> =
            _uiState
                .map { it.mediaType to it.rating }
                .distinctUntilChanged()
                .flatMapLatest { (mediaType, rating) ->
                    Pager(config = PagingConfig(pageSize = PAGE_SIZE)) {
                        useCase.trendingPagingSource(mediaType, rating)
                    }.flow
                }.cachedIn(viewModelScope)

        init {
            loadTrendingSearches()
            // The rating is the app-wide setting: the chip here and Settings change the same value.
            viewModelScope.launch {
                settings.settings.collect { app -> _uiState.update { it.copy(rating = app.rating) } }
            }
        }

        override fun selectMediaType(mediaType: MediaType) {
            _uiState.update { it.copy(mediaType = mediaType) }
        }

        override fun selectRating(rating: Rating) {
            settings.setRating(rating)
        }

        override fun openSearch() {
            navigator.navigateToSearchHome()
        }

        override fun openTrendingSearch(term: String) {
            navigator.navigateToSearch(term)
        }

        override fun openGif(image: Image) {
            navigator.navigateToDetails(image)
        }

        override fun openSaved() {
            navigator.navigateToFavorites()
        }

        override fun retry() {
            if (_uiState.value.trendingSearches.isEmpty()) loadTrendingSearches()
        }

        // Loaded once per ViewModel (and on retry) to stay within GIPHY's rate limits. On failure the section
        // stays hidden.
        private fun loadTrendingSearches() {
            viewModelScope.launch {
                val terms = useCase.getTrendingSearches().getOrDefault(emptyList())
                _uiState.update { it.copy(trendingSearches = terms, isLoadingTrendingSearches = false) }
            }
        }
    }
