package com.amwolfstein.sistrum.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amwolfstein.sistrum.R
import com.amwolfstein.sistrum.ui.theme.ArtistDimensions
import com.amwolfstein.sistrum.ui.theme.DetailIcons
import com.amwolfstein.sistrum.ui.theme.DetailShapes
import com.amwolfstein.sistrum.ui.theme.LocalDetailTokens

/**
 * Artist track row in the BitChord/Mornye appearance: 48 dp cover, 12 dp gap,
 * Mornye row padding 20/8/10/8 and 64 dp minimum rhythm. Hooks are caller
 * lambdas only; selection, favorite and context-menu plumbing stay in T006.
 */
@Composable
fun DetailTrackRow(
    title: String,
    artist: String,
    artworkPath: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    onMoreClick: (() -> Unit)? = null,
    isCurrent: Boolean = false,
    moreContentDescription: String? = null,
) {
    val tokens = LocalDetailTokens.current
    val colors = tokens.colors
    val palette = tokens.artworkPalette
    val bitmap = rememberArtworkThumbnail(artworkPath, targetPx = 192)
    val interaction = remember { MutableInteractionSource() }
    val moreDescription = moreContentDescription ?: stringResource(R.string.track_row_more_options)
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = ArtistDimensions.trackRowHeightDp.dp)
                .detailEntrance()
                .detailPressScale(interaction, pressedScale = 0.99f)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                    onLongClick = onLongClick,
                ).padding(
                    start = ArtistDimensions.trackRowStartPaddingDp.dp,
                    top = ArtistDimensions.trackRowTopPaddingDp.dp,
                    end = ArtistDimensions.trackRowEndPaddingDp.dp,
                    bottom = ArtistDimensions.trackRowBottomPaddingDp.dp,
                ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(ArtistDimensions.trackArtworkSizeDp.dp)
                    .clip(DetailShapes.compactTrackArt)
                    .background(palette.elevated)
                    .border(DetailShapes.hairlineWidth, colors.glassHairline, DetailShapes.compactTrackArt),
            contentAlignment = Alignment.Center,
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
            } else {
                MaterialSymbol(
                    symbol = MaterialSymbols.MusicNote,
                    contentDescription = null,
                    size = 22.dp,
                    tint = palette.onBackgroundVariant,
                )
            }
        }
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .padding(start = ArtistDimensions.trackArtworkTextGapDp.dp, end = 8.dp),
        ) {
            Text(
                text = title,
                style = tokens.typography.titleMedium,
                color = if (isCurrent) palette.accent else palette.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = artist,
                modifier = Modifier.padding(top = 2.dp),
                style = tokens.typography.bodyMedium,
                color = palette.onBackgroundVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (onMoreClick != null) {
            IconButton(onClick = onMoreClick, modifier = Modifier.size(40.dp)) {
                MaterialSymbol(
                    symbol = DetailIcons.more,
                    contentDescription = moreDescription,
                    size = 20.dp,
                    tint = palette.onBackgroundVariant,
                )
            }
        }
    }
}
