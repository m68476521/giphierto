package com.morozco.presentation.quickpreview

import com.morozco.core.model.Image
import kotlinx.coroutines.flow.StateFlow

/**
 * The long-press quick preview sheet (mocks/08-quick-preview-sheet.svg), shared by every GIF grid: a screen takes
 * one of these next to its own presentation, calls [show] on long-press and hosts [QuickPreviewHost].
 */
interface QuickPreviewPresentation :
    QuickPreviewUIActions,
    QuickPreviewUIStateProvider

interface QuickPreviewUIActions {
    fun show(image: Image)

    fun dismiss()

    fun toggleSaved()

    /** Closes the sheet and opens the GIF's Detail. */
    fun openDetails()
}

interface QuickPreviewUIStateProvider {
    val uiState: StateFlow<QuickPreviewUIState>
}

data class QuickPreviewUIState(
    /** The GIF being previewed; null while the sheet is closed. */
    val image: Image? = null,
    val isSaved: Boolean = false,
)
