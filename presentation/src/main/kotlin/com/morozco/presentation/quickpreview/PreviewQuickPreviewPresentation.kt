package com.morozco.presentation.quickpreview

import com.morozco.core.model.Image
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** A closed (or fixed) quick preview for screen previews, where Hilt isn't available. */
internal class PreviewQuickPreviewPresentation(
    state: QuickPreviewUIState = QuickPreviewUIState(),
) : QuickPreviewPresentation {
    override val uiState: StateFlow<QuickPreviewUIState> = MutableStateFlow(state)

    override fun show(image: Image) = Unit

    override fun dismiss() = Unit

    override fun toggleSaved() = Unit

    override fun openDetails() = Unit
}
