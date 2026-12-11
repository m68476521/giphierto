package com.morozco.presentation.common

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.morozco.core.model.Rating
import com.morozco.core.ui.designsystem.theme.GiphiertoSizes
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme
import com.morozco.presentation.R

@StringRes
internal fun Rating.labelRes(): Int =
    when (this) {
        Rating.G -> R.string.rating_g
        Rating.PG -> R.string.rating_pg
        Rating.PG_13 -> R.string.rating_pg13
        Rating.R -> R.string.rating_r
    }

/** Bottom sheet that picks the content rating (G · PG · PG-13 · R). [bodyRes] says what the rating applies to. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RatingSheet(
    selected: Rating,
    onSelect: (Rating) -> Unit,
    onDismiss: () -> Unit,
    @StringRes bodyRes: Int = R.string.rating_sheet_body,
) {
    val spacing = GiphiertoTheme.spacing
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.navigationBarsPadding().padding(bottom = spacing.l)) {
            Text(
                text = stringResource(R.string.rating_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = spacing.xl),
            )
            Text(
                text = stringResource(bodyRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = spacing.xl, vertical = spacing.xs),
            )
            Column(modifier = Modifier.selectableGroup().padding(top = spacing.s)) {
                Rating.entries.forEach { rating ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = GiphiertoSizes.MinTouchTarget)
                                .selectable(
                                    selected = rating == selected,
                                    role = Role.RadioButton,
                                    onClick = { onSelect(rating) },
                                ).padding(horizontal = spacing.xl),
                    ) {
                        // The row handles the click, so the radio button is decorative.
                        RadioButton(selected = rating == selected, onClick = null)
                        Spacer(modifier = Modifier.width(spacing.l))
                        Text(text = stringResource(rating.labelRes()), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}
