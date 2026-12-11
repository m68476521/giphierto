package com.morozco.presentation.gifdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.morozco.core.model.Image
import com.morozco.core.model.Screen
import com.morozco.domain.navigation.Navigator
import com.morozco.presentation.gifdetail.domain.GifDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.reflect.typeOf

@HiltViewModel
class GifDetailViewModel
    @Inject
    constructor(
        private val useCase: GifDetailUseCase,
        private val navigator: Navigator,
        savedStateHandle: SavedStateHandle,
    ) : ViewModel(),
        GifDetailPresentation {
        private val route =
            savedStateHandle.toRoute<Screen.DetailItem>(typeMap = mapOf(typeOf<Image>() to Image.NavigationType))

        private val _uiState = MutableStateFlow(GifDetailUIState(image = route.image))
        override val uiState: StateFlow<GifDetailUIState> = _uiState.asStateFlow()

        init {
            viewModelScope.launch {
                useCase.isSaved(route.image.id).collect { saved -> _uiState.update { it.copy(isSaved = saved) } }
            }
            viewModelScope.launch {
                val related = useCase.getRelated(route.image).getOrDefault(emptyList())
                _uiState.update { it.copy(related = related, isLoadingRelated = false) }
            }
            viewModelScope.launch {
                if (useCase.needsRefresh(route.image)) {
                    useCase.refresh(route.image).onSuccess { fresh -> _uiState.update { it.copy(image = fresh) } }
                }
                useCase.getTags(_uiState.value.image).onSuccess { tags -> _uiState.update { it.copy(tags = tags) } }
            }
        }

        override fun navigateBack() {
            viewModelScope.launch { navigator.navigateBack() }
        }

        override fun toggleSaved() {
            val state = _uiState.value
            viewModelScope.launch { useCase.setSaved(state.image, saved = !state.isSaved) }
        }

        override fun openGif(image: Image) {
            navigator.navigateToDetails(image)
        }

        override fun searchTag(tag: String) {
            navigator.navigateToSearch(tag)
        }
    }
