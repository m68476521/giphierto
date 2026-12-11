package com.morozco.presentation.quickpreview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.morozco.core.model.Image
import com.morozco.core.ui.ShareUtils
import com.morozco.core.ui.designsystem.components.GiphiertoTextButton
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoSizes
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme
import com.morozco.presentation.R
import com.morozco.presentation.common.copyToClipboard
import com.morozco.presentation.common.gridAspectRatio
import com.morozco.presentation.common.gridUrl
import com.morozco.presentation.common.heroUrl

// Never taller than 3:4 nor flatter than 16:9, so the actions stay on screen. The GIF is fitted, never cropped.
private const val MIN_MEDIA_RATIO = 0.75f
private const val MAX_MEDIA_RATIO = 1.78f
private val ActionTileHeight = 68.dp

/** "@username · PG", from whatever GIPHY sent; null when it sent neither. */
internal fun quickPreviewSubtitle(image: Image): String? {
    val username = (image.user?.username ?: image.username)?.takeIf { it.isNotBlank() }
    return listOfNotNull(username?.let { "@$it" }, image.rating?.takeIf { it.isNotBlank() }?.uppercase())
        .joinToString(" · ")
        .ifEmpty { null }
}

/**
 * Hosts the quick preview sheet for a screen: shows it while [presentation] has an image. Share and Copy link run
 * here (they need a Context); sharing uses this host's scope so closing the sheet doesn't cancel the download.
 *
 * [dismissOnUnsave] closes the sheet when the GIF is unsaved, for screens that offer Undo themselves (Saved).
 */
@Composable
fun QuickPreviewHost(
    presentation: QuickPreviewPresentation,
    dismissOnUnsave: Boolean = false,
) {
    val state by presentation.uiState.collectAsState()
    val image = state.image ?: return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboardLabel = stringResource(R.string.gif_detail_clipboard_label)
    GifQuickPreviewSheet(
        image = image,
        isSaved = state.isSaved,
        onToggleSaved = {
            presentation.toggleSaved()
            if (dismissOnUnsave && state.isSaved) presentation.dismiss()
        },
        onShare = { image.heroUrl?.let { ShareUtils.shareImage(context, scope, it, image.title) } },
        onCopyLink = { context.copyToClipboard(clipboardLabel, image.url) },
        onOpenDetails = presentation::openDetails,
        onDismiss = presentation::dismiss,
    )
}

/** ModalBottomSheet replacing the legacy fixed-size `GiphDialog`: tap opens Detail, long-press opens this. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GifQuickPreviewSheet(
    image: Image,
    isSaved: Boolean,
    onToggleSaved: () -> Unit,
    onShare: () -> Unit,
    onCopyLink: () -> Unit,
    onOpenDetails: () -> Unit,
    onDismiss: () -> Unit,
) {
    val spacing = GiphiertoTheme.spacing
    // "Copied" replaces the label until the sheet closes; a snackbar would sit under the sheet's scrim.
    var copied by remember(image.id) { mutableStateOf(false) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(spacing.m),
            modifier = Modifier.navigationBarsPadding().padding(horizontal = spacing.l).padding(bottom = spacing.s),
        ) {
            // The grid rendition: already in Coil's cache from the tile that was long-pressed.
            AsyncImage(
                model = image.gridUrl,
                contentDescription = image.title.takeIf { it.isNotBlank() },
                contentScale = ContentScale.Fit,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(image.gridAspectRatio.coerceIn(MIN_MEDIA_RATIO, MAX_MEDIA_RATIO))
                        .clip(MaterialTheme.shapes.large)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            )
            Column {
                Text(
                    text = image.title.ifBlank { stringResource(R.string.gif_fallback_description) },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                quickPreviewSubtitle(image)?.let { subtitle ->
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
                ActionTile(
                    icon = if (isSaved) GiphiertoIcons.SavedSelected else GiphiertoIcons.Saved,
                    label = stringResource(if (isSaved) R.string.quick_preview_saved else R.string.quick_preview_save),
                    selected = isSaved,
                    onClick = onToggleSaved,
                    modifier = Modifier.weight(1f),
                )
                ActionTile(
                    icon = GiphiertoIcons.Share,
                    label = stringResource(R.string.quick_preview_share),
                    onClick = onShare,
                    modifier = Modifier.weight(1f),
                )
                ActionTile(
                    icon = if (copied) GiphiertoIcons.Check else GiphiertoIcons.Link,
                    label =
                        stringResource(
                            if (copied) R.string.quick_preview_link_copied else R.string.quick_preview_copy_link,
                        ),
                    onClick = {
                        onCopyLink()
                        copied = true
                    },
                    modifier = Modifier.weight(1f),
                )
            }
            GiphiertoTextButton(
                text = stringResource(R.string.quick_preview_open_details),
                onClick = onOpenDetails,
                trailingIcon = GiphiertoIcons.ChevronRight,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

/** Icon over label in a rounded tile; [selected] uses the secondary container (Saved). */
@Composable
private fun ActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = if (selected) scheme.secondaryContainer else scheme.surfaceContainerHigh,
        contentColor = if (selected) scheme.onSecondaryContainer else scheme.onSurface,
        modifier = modifier.heightIn(min = ActionTileHeight),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(GiphiertoTheme.spacing.s),
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(GiphiertoSizes.Icon))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
