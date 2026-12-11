package com.morozco.core.ui.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

private val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }
private val LocalSpacing = staticCompositionLocalOf { GiphiertoSpacing() }

/**
 * Theme for the redesign. [darkTheme] will come from Settings (System / Light / Dark) once it exists.
 * Dynamic colour is opt-in and off by default so the brand stays consistent.
 */
@Composable
fun GiphiertoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            darkTheme -> GiphiertoDarkColorScheme
            else -> GiphiertoLightColorScheme
        }

    CompositionLocalProvider(
        LocalExtendedColors provides if (darkTheme) DarkExtendedColors else LightExtendedColors,
        LocalSpacing provides GiphiertoSpacing(),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GiphiertoTypography,
            shapes = GiphiertoShapes,
            content = content,
        )
    }
}

/** Design-system values that `MaterialTheme` doesn't carry. */
object GiphiertoTheme {
    val extendedColors: GiphiertoExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalExtendedColors.current

    val spacing: GiphiertoSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalSpacing.current
}
