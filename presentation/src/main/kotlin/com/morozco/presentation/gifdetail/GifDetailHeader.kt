package com.morozco.presentation.gifdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.morozco.core.model.Image
import com.morozco.core.ui.designsystem.components.GiphiertoButton
import com.morozco.core.ui.designsystem.components.GiphiertoFilterChip
import com.morozco.core.ui.designsystem.components.GiphiertoIconButton
import com.morozco.core.ui.designsystem.components.GiphiertoIconButtonStyle
import com.morozco.core.ui.designsystem.components.GiphiertoMediaBadge
import com.morozco.core.ui.designsystem.components.GiphiertoTonalButton
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme
import com.morozco.presentation.R
import com.morozco.presentation.common.gridAspectRatio

// Hero proportions: never taller than 0.6 (w/h) nor flatter than 16:9, so it neither swallows the screen nor
// shrinks to a strip. The GIF is fitted inside, never cropped.
private const val MIN_HERO_RATIO = 0.6f
private const val MAX_HERO_RATIO = 1.78f
private val HeroCap = 28.dp
private val AvatarSize = 32.dp
private val VerifiedSize = 16.dp

/** Original-size rendition for Detail; grids use the smaller one. */
internal val Image.heroUrl: String?
    get() = images?.original?.url ?: images?.fixedWidth?.url

private val Image.heroAspectRatio: Float
    get() {
        val width =
            images
                ?.original
                ?.width
                ?.toFloatOrNull()
                ?.takeIf { it > 0f }
        val height =
            images
                ?.original
                ?.height
                ?.toFloatOrNull()
                ?.takeIf { it > 0f }
        val ratio = if (width != null && height != null) width / height else gridAspectRatio
        return ratio.coerceIn(MIN_HERO_RATIO, MAX_HERO_RATIO)
    }

/** The GIF edge to edge, rating and type badges, and the sheet's rounded top overlapping its bottom edge. */
@Composable
internal fun GifHero(
    image: Image,
    modifier: Modifier = Modifier,
) {
    val spacing = GiphiertoTheme.spacing
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .aspectRatio(image.heroAspectRatio)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        AsyncImage(
            model = image.heroUrl,
            contentDescription = image.title.takeIf { it.isNotBlank() },
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxWidth().aspectRatio(image.heroAspectRatio),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing.s),
            modifier = Modifier.align(Alignment.BottomStart).padding(start = spacing.l, bottom = HeroCap + spacing.s),
        ) {
            image.rating?.takeIf { it.isNotBlank() }?.let { GiphiertoMediaBadge(label = it.uppercase()) }
            GiphiertoMediaBadge(
                label =
                    stringResource(
                        if (image.type == "sticker") R.string.gif_detail_type_sticker else R.string.gif_detail_type_gif,
                    ),
            )
        }
        Box(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(HeroCap)
                    .background(
                        MaterialTheme.colorScheme.surface,
                        RoundedCornerShape(topStart = HeroCap, topEnd = HeroCap),
                    ),
        )
    }
}

/** Title, then the creator (avatar, @username, verified badge, source site) when GIPHY knows one. */
@Composable
internal fun GifTitleAndCreator(
    image: Image,
    onOpenProfile: ((String) -> Unit),
) {
    val spacing = GiphiertoTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.m)) {
        Text(
            text = image.title.ifBlank { stringResource(R.string.gif_fallback_description) },
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        val user = image.user
        val username = (user?.username ?: image.username)?.takeIf { it.isNotBlank() } ?: return@Column
        val profileUrl = user?.profileUrl?.takeIf { it.isNotBlank() }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .clip(MaterialTheme.shapes.small)
                    .then(if (profileUrl != null) Modifier.clickable { onOpenProfile(profileUrl) } else Modifier),
        ) {
            AsyncImage(
                model = user?.avatarUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier =
                    Modifier
                        .size(AvatarSize)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            )
            Column(modifier = Modifier.padding(start = spacing.m)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.gif_detail_creator, username),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (user?.isVerified == true) {
                        Icon(
                            imageVector = GiphiertoIcons.Verified,
                            contentDescription = stringResource(R.string.gif_detail_verified),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = spacing.xs).size(VerifiedSize),
                        )
                    }
                }
                image.sourceTld?.takeIf { it.isNotBlank() }?.let { source ->
                    Text(
                        text = source,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** Save (the one primary action), then Share, Copy link and Open source. */
@Composable
internal fun GifActions(
    isSaved: Boolean,
    hasSource: Boolean,
    onToggleSaved: () -> Unit,
    onShare: () -> Unit,
    onCopyLink: () -> Unit,
    onOpen: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.s),
    ) {
        if (isSaved) {
            GiphiertoButton(
                text = stringResource(R.string.gif_detail_saved),
                onClick = onToggleSaved,
                leadingIcon = GiphiertoIcons.SavedSelected,
            )
        } else {
            GiphiertoTonalButton(
                text = stringResource(R.string.gif_detail_save),
                onClick = onToggleSaved,
                leadingIcon = GiphiertoIcons.Saved,
            )
        }
        GiphiertoIconButton(
            icon = GiphiertoIcons.Share,
            contentDescription = stringResource(R.string.gif_detail_share),
            onClick = onShare,
            style = GiphiertoIconButtonStyle.Tonal,
        )
        GiphiertoIconButton(
            icon = GiphiertoIcons.Link,
            contentDescription = stringResource(R.string.gif_detail_copy_link),
            onClick = onCopyLink,
            style = GiphiertoIconButtonStyle.Tonal,
        )
        GiphiertoIconButton(
            icon = GiphiertoIcons.OpenExternal,
            contentDescription =
                stringResource(if (hasSource) R.string.gif_detail_open_source else R.string.gif_detail_open_on_giphy),
            onClick = onOpen,
            style = GiphiertoIconButtonStyle.Tonal,
        )
    }
}

/** "#tag" chips; tapping one searches it. */
@Composable
internal fun GifTags(
    tags: List<String>,
    onClick: (String) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.s)) {
        items(items = tags, key = { it }) { tag ->
            GiphiertoFilterChip(
                label = stringResource(R.string.gif_detail_tag, tag),
                selected = false,
                onClick = { onClick(tag) },
            )
        }
    }
}
