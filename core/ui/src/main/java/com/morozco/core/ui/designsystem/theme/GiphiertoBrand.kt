package com.morozco.core.ui.designsystem.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Brand gradient (Violet → Pop pink → Mango). It's not a Material role: use it only for the wordmark,
 * splash and moments of delight, never behind text.
 */
object GiphiertoBrand {
    val Violet = Color(0xFF7C4DFF)
    val PopPink = Color(0xFFFF4D8D)
    val Mango = Color(0xFFFFB547)

    val gradient: Brush =
        Brush.linearGradient(
            0f to Violet,
            0.55f to PopPink,
            1f to Mango,
        )

    /** Legible scrim for labels drawn on top of GIFs (category cards, hero images). */
    val mediaScrim: Brush =
        Brush.verticalGradient(
            0.35f to Color.Black.copy(alpha = 0f),
            1f to Color.Black.copy(alpha = 0.72f),
        )
}
