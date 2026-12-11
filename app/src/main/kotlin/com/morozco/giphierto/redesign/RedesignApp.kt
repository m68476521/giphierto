package com.morozco.giphierto.redesign

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import com.m68476521.giphiertwo.giphierApp
import com.m68476521.giphiertwo.ui.theme.GiphiertwoTheme
import com.morozco.domain.navigation.Navigator

/**
 * Root of the redesign (design/redesign/REDESIGN_PLAN.md), shown when FeatureFlag.NEW_DESIGN is on.
 * Every redesign phase lands behind this entry point (Phase 1 theme, Phase 2 app shell, then screens),
 * so the legacy tree stays untouched and flipping the flag off always restores it.
 *
 * TODO(redesign): replace with the new theme and shell. Until then it renders the legacy shell so the
 *  app stays usable with the flag on.
 */
@Composable
fun RedesignApp(
    navigator: Navigator,
    onToggleDesign: (() -> Unit)?,
) {
    GiphiertwoTheme {
        giphierApp(navigator = navigator, onToggleDesign = onToggleDesign, isNewDesign = true)
    }
}

/** Debug-only top bar action that flips FeatureFlag.NEW_DESIGN. A filled icon means the redesign is on. */
@Composable
fun DesignToggleAction(
    isNewDesign: Boolean,
    onToggle: () -> Unit,
) {
    IconButton(onClick = onToggle) {
        Icon(
            imageVector = if (isNewDesign) Icons.Filled.Palette else Icons.Outlined.Palette,
            contentDescription = if (isNewDesign) "Switch to legacy design" else "Switch to new design",
        )
    }
}
