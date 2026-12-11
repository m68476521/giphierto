package com.morozco.core.ui.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// "Neon Pop" palette, see design/redesign/REDESIGN_PLAN.md §3.1 and mocks/00-design-system.svg.
// Every Material 3 role is mapped explicitly so nothing silently falls back to the baseline purple.

val GiphiertoLightColorScheme =
    lightColorScheme(
        primary = Color(0xFF6A3DE8),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFE9DDFF),
        onPrimaryContainer = Color(0xFF22005D),
        secondary = Color(0xFFC2185B),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFFD9E2),
        onSecondaryContainer = Color(0xFF3E0019),
        tertiary = Color(0xFF00687A),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFA9EDFF),
        onTertiaryContainer = Color(0xFF001F26),
        error = Color(0xFFBA1A1A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        background = Color(0xFFFCF8FF),
        onBackground = Color(0xFF1C1B20),
        surface = Color(0xFFFCF8FF),
        onSurface = Color(0xFF1C1B20),
        surfaceVariant = Color(0xFFE7E0EB),
        onSurfaceVariant = Color(0xFF49454F),
        surfaceTint = Color(0xFF6A3DE8),
        surfaceBright = Color(0xFFFCF8FF),
        surfaceDim = Color(0xFFDDD8E0),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF6F2FA),
        surfaceContainer = Color(0xFFF1ECF4),
        surfaceContainerHigh = Color(0xFFEBE6EE),
        surfaceContainerHighest = Color(0xFFE5E1E9),
        outline = Color(0xFF7A757F),
        outlineVariant = Color(0xFFCAC4CF),
        inverseSurface = Color(0xFF313036),
        inverseOnSurface = Color(0xFFF4EFF7),
        inversePrimary = Color(0xFFCBBEFF),
        scrim = Color(0xFF000000),
    )

val GiphiertoDarkColorScheme =
    darkColorScheme(
        primary = Color(0xFFCBBEFF),
        onPrimary = Color(0xFF2D0A8C),
        primaryContainer = Color(0xFF4A23C4),
        onPrimaryContainer = Color(0xFFE9DDFF),
        secondary = Color(0xFFFFB1C8),
        onSecondary = Color(0xFF650033),
        secondaryContainer = Color(0xFF8E1550),
        onSecondaryContainer = Color(0xFFFFD9E2),
        tertiary = Color(0xFF54D7F3),
        onTertiary = Color(0xFF003640),
        tertiaryContainer = Color(0xFF004E5C),
        onTertiaryContainer = Color(0xFFA9EDFF),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        // Violet-tinted near-black instead of pure black keeps GIF edges visible and avoids OLED smearing.
        background = Color(0xFF0F0D15),
        onBackground = Color(0xFFE6E1E9),
        surface = Color(0xFF0F0D15),
        onSurface = Color(0xFFE6E1E9),
        surfaceVariant = Color(0xFF49454F),
        onSurfaceVariant = Color(0xFFCAC4CF),
        surfaceTint = Color(0xFFCBBEFF),
        surfaceBright = Color(0xFF3A3840),
        surfaceDim = Color(0xFF0F0D15),
        surfaceContainerLowest = Color(0xFF0A0910),
        surfaceContainerLow = Color(0xFF17151D),
        surfaceContainer = Color(0xFF1C1A22),
        surfaceContainerHigh = Color(0xFF26242D),
        surfaceContainerHighest = Color(0xFF312F38),
        outline = Color(0xFF948F99),
        outlineVariant = Color(0xFF49454F),
        inverseSurface = Color(0xFFE6E1E9),
        inverseOnSurface = Color(0xFF313036),
        inversePrimary = Color(0xFF6A3DE8),
        scrim = Color(0xFF000000),
    )

/** Tokens the redesign needs that have no Material 3 role. Read them through `GiphiertoTheme.extendedColors`. */
@Immutable
data class GiphiertoExtendedColors(
    val skeleton: Color,
    val skeletonHighlight: Color,
    /** Translucent black behind icons and badges that sit on top of GIFs. */
    val onMediaContainer: Color,
    /** Content drawn on top of GIFs (always white, in both themes). */
    val onMedia: Color,
)

internal val LightExtendedColors =
    GiphiertoExtendedColors(
        skeleton = Color(0xFFE5E1E9),
        skeletonHighlight = Color(0xFFF1ECF4),
        onMediaContainer = Color(0x59000000),
        onMedia = Color(0xFFFFFFFF),
    )

internal val DarkExtendedColors =
    GiphiertoExtendedColors(
        skeleton = Color(0xFF26242D),
        skeletonHighlight = Color(0xFF312F38),
        onMediaContainer = Color(0x59000000),
        onMedia = Color(0xFFFFFFFF),
    )
