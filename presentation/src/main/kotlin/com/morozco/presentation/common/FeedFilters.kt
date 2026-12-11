package com.morozco.presentation.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.morozco.core.model.MediaType
import com.morozco.core.model.Rating
import com.morozco.core.ui.designsystem.components.GiphiertoFilterChip
import com.morozco.core.ui.designsystem.components.GiphiertoTonalChip
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme
import com.morozco.presentation.R

/** GIFs / Stickers toggle plus the content-rating chip that opens the rating sheet (Home, Search results). */
@Composable
internal fun FeedFilters(
    mediaType: MediaType,
    rating: Rating,
    onMediaTypeSelected: (MediaType) -> Unit,
    onRatingClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ratingDescription = stringResource(R.string.rating_chip_description, rating.rating)
    Row(
        horizontalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.s),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth(),
    ) {
        GiphiertoFilterChip(
            label = stringResource(R.string.media_gifs),
            selected = mediaType == MediaType.GIFS,
            onClick = { onMediaTypeSelected(MediaType.GIFS) },
        )
        GiphiertoFilterChip(
            label = stringResource(R.string.media_stickers),
            selected = mediaType == MediaType.STICKERS,
            onClick = { onMediaTypeSelected(MediaType.STICKERS) },
        )
        Spacer(modifier = Modifier.weight(1f))
        GiphiertoTonalChip(
            label = rating.rating,
            onClick = onRatingClick,
            trailingIcon = GiphiertoIcons.ChevronDown,
            modifier = Modifier.semantics { contentDescription = ratingDescription },
        )
    }
}
