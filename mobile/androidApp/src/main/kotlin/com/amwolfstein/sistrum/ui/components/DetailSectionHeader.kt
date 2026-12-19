package com.amwolfstein.sistrum.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amwolfstein.sistrum.ui.theme.ArtistDimensions
import com.amwolfstein.sistrum.ui.theme.LocalDetailTokens

/**
 * Shared detail section heading: Mornye rhythm (16/24/16/12) with BitChord
 * headline typography and accent-coloured optional Show all action.
 */
@Composable
fun DetailSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    onShowAll: (() -> Unit)? = null,
    showAllLabel: String = "Show all",
) {
    val tokens = LocalDetailTokens.current
    val palette = tokens.artworkPalette
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .detailEntrance()
                .padding(
                    start = ArtistDimensions.sectionHeadingStartDp.dp,
                    end = ArtistDimensions.sectionHeadingEndDp.dp,
                    top = ArtistDimensions.sectionHeadingTopDp.dp,
                    bottom = ArtistDimensions.sectionHeadingBottomDp.dp,
                ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f, fill = false),
            style = tokens.typography.headlineMedium,
            color = palette.onBackground,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (onShowAll != null) {
            Text(
                text = showAllLabel,
                modifier =
                    Modifier
                        .clickable(role = Role.Button, onClick = onShowAll)
                        .padding(start = 12.dp, top = 4.dp, bottom = 4.dp),
                style = tokens.typography.titleSmall,
                color = palette.accent,
                maxLines = 1,
            )
        }
    }
}
