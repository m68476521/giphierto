package com.morozco.core.ui.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** XS 4 · S 8 · M 14 (GIF tiles) · L 20 (cards) · XL 28 (sheets). Chips and buttons use `CircleShape`. */
val GiphiertoShapes =
    Shapes(
        extraSmall = RoundedCornerShape(4.dp),
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(14.dp),
        large = RoundedCornerShape(20.dp),
        extraLarge = RoundedCornerShape(28.dp),
    )

/** 4dp spacing grid. Read through `GiphiertoTheme.spacing`. */
@Immutable
data class GiphiertoSpacing(
    val xxs: Dp = 2.dp,
    val xs: Dp = 4.dp,
    val s: Dp = 8.dp,
    val m: Dp = 12.dp,
    val l: Dp = 16.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    val screenMargin: Dp = 16.dp,
    val gridGutter: Dp = 8.dp,
    val sectionGap: Dp = 24.dp,
)

/** Component sizes shared across the design system. */
object GiphiertoSizes {
    /** Minimum touch target (accessibility). */
    val MinTouchTarget = 48.dp
    val ButtonHeight = 48.dp
    val ChipHeight = 32.dp
    val IconButtonContainer = 40.dp
    val Icon = 22.dp
    val SmallIcon = 18.dp
    val SearchPillHeight = 48.dp
}

/** Motion durations in milliseconds. */
object GiphiertoMotion {
    const val STANDARD_MS = 200
    const val EMPHASIZED_MS = 300
    const val SHIMMER_LOOP_MS = 1200
}
