package com.morozco.presentation.quickpreview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.morozco.core.model.Image
import com.morozco.domain.navigation.Navigator
import com.morozco.domain.repository.SaveImageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** One per screen (scoped to its back-stack entry, like the screen's own ViewModel). */
@HiltViewModel
class QuickPreviewViewModel
    @Inject
    constructor(
        private val savedGifs: SaveImageUseCase,
        private val navigator: Navigator,
    ) : ViewModel(),
        QuickPreviewPresentation {
        private val _uiState = MutableStateFlow(QuickPreviewUIState())
        override val uiState: StateFlow<QuickPreviewUIState> = _uiState.asStateFlow()

        private var savedJob: Job? = null

        override fun show(image: Image) {
            _uiState.value = QuickPreviewUIState(image = image)
            savedJob?.cancel()
            savedJob =
                viewModelScope.launch {
                    savedGifs
                        .getAll()
                        .map { saved -> saved.any { it.id == image.id } }
                        .distinctUntilChanged()
                        .collect { isSaved -> _uiState.update { it.copy(isSaved = isSaved) } }
                }
        }

        override fun dismiss() {
            savedJob?.cancel()
            _uiState.value = QuickPreviewUIState()
        }

        override fun toggleSaved() {
            val state = _uiState.value
            val image = state.image ?: return
            viewModelScope.launch {
                if (state.isSaved) savedGifs.deleteById(image.id) else savedGifs.insert(image)
            }
        }

        override fun openDetails() {
            val image = _uiState.value.image ?: return
            dismiss()
            navigator.navigateToDetails(image)
        }
    }
