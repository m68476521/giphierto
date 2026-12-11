package com.morozco.presentation.common

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp

/** Lets a full-line grid item ignore the grid's horizontal content padding, so the hero is edge to edge. */
internal fun Modifier.bleedHorizontally(bleed: Dp): Modifier =
    layout { measurable, constraints ->
        val extra = (bleed * 2).roundToPx()
        val width = constraints.maxWidth + extra
        val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
        layout(constraints.maxWidth, placeable.height) { placeable.place(-extra / 2, 0) }
    }
