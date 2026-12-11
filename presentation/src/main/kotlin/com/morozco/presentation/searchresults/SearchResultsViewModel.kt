package com.morozco.presentation.searchresults

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.morozco.core.model.Image
import com.morozco.core.model.MediaType
import com.morozco.core.model.Rating
import com.morozco.core.model.Screen
import com.morozco.domain.navigation.Navigator
import com.morozco.presentation.searchresults.domain.SearchResultsUseCase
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

// The query can change in place (related tags, edits), so it's kept across process death apart from the route.
private const val KEY_QUERY = "query"

/** What a feed is for: a change means a new Pager. */
private data class ResultsRequest(
    val query: String,
    val mediaType: MediaType,
    val rating: Rating,
)

@HiltViewModel
class SearchResultsViewModel
    @Inject
    constructor(
        private val useCase: SearchResultsUseCase,
        private val settings: SettingsUseCase,
        private val navigator: Navigator,
        private val savedStateHandle: SavedStateHandle,
    ) : ViewModel(),
        SearchResultsPresentation {
        private val _uiState =
            MutableStateFlow(
                SearchResultsUIState(
                    query =
                        savedStateHandle.get<String>(KEY_QUERY)
                            ?: savedStateHandle.toRoute<Screen.Search>().word.let { useCase.normalizeQuery(it) ?: it },
                    rating = settings.settings.value.rating,
                ),
            )
        override val uiState: StateFlow<SearchResultsUIState> = _uiState.asStateFlow()

        // A new Pager per request; cachedIn keeps the current results across configuration changes.
        @OptIn(ExperimentalCoroutinesApi::class)
        override val results: Flow<PagingData<Image>> =
            _uiState
                .map { ResultsRequest(it.query, it.mediaType, it.rating) }
                .distinctUntilChanged()
                .flatMapLatest { request ->
                    _uiState.update { it.copy(totalCount = null) }
                    Pager(config = PagingConfig(pageSize = PAGE_SIZE)) {
                        useCase.resultsPagingSource(request.query, request.mediaType, request.rating) { total ->
                            // Ignore a count from a request that has since been replaced.
                            _uiState.update { state ->
                                val current = ResultsRequest(state.query, state.mediaType, state.rating)
                                if (current == request) state.copy(totalCount = total) else state
                            }
                        }
                    }.flow
                }.cachedIn(viewModelScope)

        init {
            loadRelatedTags()
            // The rating is the app-wide setting: the chip here and Settings change the same value.
            viewModelScope.launch {
                settings.settings.collect { app -> _uiState.update { it.copy(rating = app.rating) } }
            }
        }

        override fun navigateBack() {
            viewModelScope.launch { navigator.navigateBack() }
        }

        override fun search(query: String) {
            val normalized = useCase.normalizeQuery(query) ?: return
            viewModelScope.launch { useCase.recordSearch(normalized) }
            if (normalized == _uiState.value.query) return
            savedStateHandle[KEY_QUERY] = normalized
            _uiState.update { it.copy(query = normalized, relatedTags = emptyList()) }
            loadRelatedTags()
        }

        override fun selectMediaType(mediaType: MediaType) {
            _uiState.update { it.copy(mediaType = mediaType) }
        }

        override fun selectRating(rating: Rating) {
            settings.setRating(rating)
        }

        override fun openGif(image: Image) {
            navigator.navigateToDetails(image)
        }

        override fun openSaved() {
            navigator.navigateToFavorites()
        }

        override fun retry() {
            if (_uiState.value.relatedTags.isEmpty()) loadRelatedTags()
        }

        // Once per query (and on retry). On failure the related row stays hidden.
        private fun loadRelatedTags() {
            val query = _uiState.value.query
            viewModelScope.launch {
                useCase.getRelatedTags(query).onSuccess { tags ->
                    _uiState.update { if (it.query == query) it.copy(relatedTags = tags) else it }
                }
            }
        }
    }
