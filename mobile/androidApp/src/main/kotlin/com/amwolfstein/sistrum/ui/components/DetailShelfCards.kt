package com.amwolfstein.sistrum.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amwolfstein.sistrum.ui.theme.ArtistDimensions
import com.amwolfstein.sistrum.ui.theme.DetailIcons
import com.amwolfstein.sistrum.ui.theme.DetailShapes
import com.amwolfstein.sistrum.ui.theme.LocalDetailTokens

/**
 * Album tile for horizontal shelves: Mornye responsive tile/section formulas
 * (140 * scale * text-scale factor; tile + 64 + 14 * text-scale) with BitChord
 * 10 dp continuous cover, two-line title and one-line metadata allowance.
 */
@Composable
fun DetailAlbumCard(
    title: String,
    subtitle: String,
    artworkPath: String?,
    shortestSideDp: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    textScale: Float = 1f,
) {
    val tokens = LocalDetailTokens.current
    val colors = tokens.colors
    val palette = tokens.artworkPalette
    val bitmap = rememberArtworkThumbnail(artworkPath, targetPx = 420)
    val interaction = remember { MutableInteractionSource() }
    val tileSize = ArtistDimensions.albumTileSizeDp(shortestSideDp, textScale).dp
    val sectionHeight = ArtistDimensions.albumSectionHeightDp(shortestSideDp, textScale).dp
    Column(
        modifier =
            modifier
                .padding(horizontal = ArtistDimensions.albumCardHorizontalMarginDp.dp)
                .detailEntrance()
                .width(tileSize)
                .heightIn(min = sectionHeight)
                .detailPressScale(interaction, pressedScale = 0.97f)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                    onLongClick = onLongClick,
                ),
    ) {
        Box(
            modifier =
                Modifier
                    .size(tileSize)
                    .clip(DetailShapes.shelfCover)
                    .background(palette.elevated)
                    .border(DetailShapes.hairlineWidth, colors.glassHairline, DetailShapes.shelfCover),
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
                    symbol = DetailIcons.album,
                    contentDescription = null,
                    size = 40.dp,
                    tint = palette.onBackgroundVariant,
                )
            }
        }
        Spacer(Modifier.height(ArtistDimensions.albumCoverCaptionGapDp.dp))
        Text(
            text = title,
            style = tokens.typography.titleMedium,
            color = palette.onBackground,
            maxLines = ArtistDimensions.albumTitleMaxLines,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = subtitle,
            modifier = Modifier.padding(top = ArtistDimensions.albumCaptionLineGapDp.dp),
            style = tokens.typography.bodyMedium,
            color = palette.onBackgroundVariant,
            maxLines = ArtistDimensions.albumMetadataMaxLines,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Circular artist card for a shelf: same Mornye shelf tile/section sizing as
 * the album tile, with a BitChord circular local artist image and name/count
 * caption.
 */
@Composable
fun DetailArtistCard(
    name: String,
    subtitle: String,
    artworkPath: String?,
    shortestSideDp: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    textScale: Float = 1f,
) {
    val tokens = LocalDetailTokens.current
    val colors = tokens.colors
    val palette = tokens.artworkPalette
    val bitmap = rememberArtworkThumbnail(artworkPath, targetPx = 420)
    val interaction = remember { MutableInteractionSource() }
    val tileSize = ArtistDimensions.albumTileSizeDp(shortestSideDp, textScale).dp
    val sectionHeight = ArtistDimensions.albumSectionHeightDp(shortestSideDp, textScale).dp
    Column(
        modifier =
            modifier
                .padding(horizontal = ArtistDimensions.albumCardHorizontalMarginDp.dp)
                .detailEntrance()
                .width(tileSize)
                .heightIn(min = sectionHeight)
                .detailPressScale(interaction, pressedScale = 0.97f)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                    onLongClick = onLongClick,
                ),
    ) {
        Box(
            modifier =
                Modifier
                    .size(tileSize)
                    .clip(CircleShape)
                    .background(palette.elevated)
                    .border(DetailShapes.hairlineWidth, colors.glassHairline, CircleShape),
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
                    symbol = DetailIcons.artist,
                    contentDescription = null,
                    size = 44.dp,
                    tint = palette.onBackgroundVariant,
                )
            }
        }
        Spacer(Modifier.height(ArtistDimensions.albumCoverCaptionGapDp.dp))
        Text(
            text = name,
            style = tokens.typography.titleMedium,
            color = palette.onBackground,
            maxLines = ArtistDimensions.albumTitleMaxLines,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = subtitle,
            modifier = Modifier.padding(top = ArtistDimensions.albumCaptionLineGapDp.dp),
            style = tokens.typography.bodyMedium,
            color = palette.onBackgroundVariant,
            maxLines = ArtistDimensions.albumMetadataMaxLines,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
