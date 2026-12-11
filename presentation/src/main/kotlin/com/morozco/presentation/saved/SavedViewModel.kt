package com.morozco.presentation.saved

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.morozco.core.model.Image
import com.morozco.domain.navigation.Navigator
import com.morozco.domain.repository.SavedGif
import com.morozco.domain.repository.SavedSort
import com.morozco.presentation.saved.domain.SavedGifsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val KEY_SORT = "sort"

@HiltViewModel
class SavedViewModel
    @Inject
    constructor(
        private val useCase: SavedGifsUseCase,
        private val navigator: Navigator,
        private val savedStateHandle: SavedStateHandle,
    ) : ViewModel(),
        SavedPresentation {
        private val sort = MutableStateFlow(savedStateHandle.get<SavedSort>(KEY_SORT) ?: SavedSort.RECENT)

        private val _uiState = MutableStateFlow(SavedUIState(sort = sort.value))
        override val uiState: StateFlow<SavedUIState> = _uiState.asStateFlow()

        init {
            observeSaved()
        }

        override fun selectSort(sort: SavedSort) {
            savedStateHandle[KEY_SORT] = sort
            this.sort.value = sort
            _uiState.update { it.copy(sort = sort) }
        }

        override fun openGif(image: Image) {
            navigator.navigateToDetails(image)
        }

        override fun undoRemove() {
            val removed = _uiState.value.recentlyRemoved ?: return
            _uiState.update { it.copy(recentlyRemoved = null) }
            viewModelScope.launch { useCase.restore(removed) }
        }

        override fun dismissRemoved() {
            _uiState.update { it.copy(recentlyRemoved = null) }
        }

        override fun browseTrending() {
            navigator.navigateToDashboard()
        }

        // Removals happen elsewhere (the quick preview sheet, Detail); comparing emissions finds them, with their
        // original save time, so undo can put them back in place.
        @OptIn(ExperimentalCoroutinesApi::class)
        private fun observeSaved() {
            var previous: List<SavedGif>? = null
            viewModelScope.launch {
                sort.flatMapLatest { useCase.observe(it) }.collect { current ->
                    val removed = previous?.let { useCase.removedBetween(it, current) }
                    previous = current
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            gifs = current.map(SavedGif::image),
                            recentlyRemoved = removed ?: it.recentlyRemoved,
                        )
                    }
                }
            }
        }
    }
