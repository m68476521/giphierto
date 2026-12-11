package com.morozco.core.ui.designsystem.preview

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme

/** Light, dark and 1.5x font scale. Put it on every design-system and redesign screen preview. */
@Preview(name = "Light", group = "Theme")
@Preview(name = "Dark", group = "Theme", uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL)
@Preview(name = "Font 1.5x", group = "Font scale", fontScale = 1.5f)
annotation class ThemePreviews

/** Wraps preview content in [GiphiertoTheme] on a themed surface. */
@Composable
fun GiphiertoPreview(content: @Composable () -> Unit) {
    GiphiertoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Box(modifier = Modifier.padding(GiphiertoTheme.spacing.l)) {
                content()
            }
        }
    }
}
