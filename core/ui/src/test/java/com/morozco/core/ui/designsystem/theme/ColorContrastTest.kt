package com.morozco.core.ui.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the plan's accessibility rule: text and icons on their container meet WCAG AA (4.5:1),
 * and outlines used as component boundaries meet 3:1 against the surface.
 */
class ColorContrastTest {
    @Test
    fun lightSchemeMeetsContrast() = assertSchemeContrast("light", GiphiertoLightColorScheme)

    @Test
    fun darkSchemeMeetsContrast() = assertSchemeContrast("dark", GiphiertoDarkColorScheme)

    private fun assertSchemeContrast(
        name: String,
        scheme: ColorScheme,
    ) {
        val textPairs =
            mapOf(
                "onPrimary/primary" to (scheme.onPrimary to scheme.primary),
                "onPrimaryContainer/primaryContainer" to (scheme.onPrimaryContainer to scheme.primaryContainer),
                "onSecondary/secondary" to (scheme.onSecondary to scheme.secondary),
                "onSecondaryContainer/secondaryContainer" to (scheme.onSecondaryContainer to scheme.secondaryContainer),
                "onTertiary/tertiary" to (scheme.onTertiary to scheme.tertiary),
                "onTertiaryContainer/tertiaryContainer" to (scheme.onTertiaryContainer to scheme.tertiaryContainer),
                "onError/error" to (scheme.onError to scheme.error),
                "onErrorContainer/errorContainer" to (scheme.onErrorContainer to scheme.errorContainer),
                "onSurface/surface" to (scheme.onSurface to scheme.surface),
                "onSurfaceVariant/surface" to (scheme.onSurfaceVariant to scheme.surface),
                "onSurfaceVariant/surfaceContainer" to (scheme.onSurfaceVariant to scheme.surfaceContainer),
                "onSurfaceVariant/surfaceContainerHigh" to (scheme.onSurfaceVariant to scheme.surfaceContainerHigh),
                "onSurface/surfaceContainerHighest" to (scheme.onSurface to scheme.surfaceContainerHighest),
                "primary/surface" to (scheme.primary to scheme.surface),
                "secondary/surface" to (scheme.secondary to scheme.surface),
                "tertiary/surface" to (scheme.tertiary to scheme.surface),
                "inverseOnSurface/inverseSurface" to (scheme.inverseOnSurface to scheme.inverseSurface),
                "inversePrimary/inverseSurface" to (scheme.inversePrimary to scheme.inverseSurface),
            )
        val failures =
            textPairs.mapNotNull { (pair, colors) ->
                val ratio = contrast(colors.first, colors.second)
                if (ratio < TEXT_MIN) "$pair = ${"%.2f".format(ratio)}" else null
            } +
                listOfNotNull(
                    contrast(scheme.outline, scheme.surface).takeIf { it < NON_TEXT_MIN }?.let {
                        "outline/surface = ${"%.2f".format(it)}"
                    },
                )

        assertTrue("$name scheme below WCAG AA: $failures", failures.isEmpty())
    }

    private fun contrast(
        a: Color,
        b: Color,
    ): Double {
        val lighter = maxOf(a.luminance(), b.luminance()) + LUMINANCE_OFFSET
        val darker = minOf(a.luminance(), b.luminance()) + LUMINANCE_OFFSET
        return (lighter / darker).toDouble()
    }

    private companion object {
        const val TEXT_MIN = 4.5
        const val NON_TEXT_MIN = 3.0
        const val LUMINANCE_OFFSET = 0.05f
    }
}
