package com.amwolfstein.sistrum.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.sp
import com.amwolfstein.sistrum.ui.theme.ArtistDimensions
import com.amwolfstein.sistrum.ui.theme.DetailIcons
import com.amwolfstein.sistrum.ui.theme.DetailShapes
import com.amwolfstein.sistrum.ui.theme.LocalDetailTokens
import dev.chrisbanes.haze.HazeState

/**
 * Featured album card / newest local release: Mornye outer 20/28/20/0 padding,
 * 12 dp inner padding, 96 dp cover and 12 dp gap, with BitChord's 24 dp
 * continuous card, 12 dp cover shape and BitChord typography from tokens.
 */
@Composable
fun DetailFeaturedAlbumCard(
    title: String,
    metadata: String,
    subtitle: String,
    artworkPath: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    hazeState: HazeState? = null,
) {
    val tokens = LocalDetailTokens.current
    val colors = tokens.colors
    val palette = tokens.artworkPalette
    val bitmap = rememberArtworkThumbnail(artworkPath, targetPx = 288)
    val interaction = remember { MutableInteractionSource() }
    val glass =
        Modifier.detailGlassSurface(
            hazeState = hazeState,
            colors = colors,
            shape = DetailShapes.topRelease,
            fallbackColor = colors.surface,
            interactive = false,
        )
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .detailEntrance()
                .padding(
                    start = ArtistDimensions.featuredCardPaddingStartDp.dp,
                    top = ArtistDimensions.featuredCardPaddingTopDp.dp,
                    end = ArtistDimensions.featuredCardPaddingEndDp.dp,
                    bottom = ArtistDimensions.featuredCardPaddingBottomDp.dp,
                ).detailPressScale(interaction, pressedScale = 0.985f)
                .then(glass)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                    onLongClick = onLongClick,
                ).padding(ArtistDimensions.featuredCardInnerPaddingDp.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(ArtistDimensions.featuredCardCoverSizeDp.dp)
                    .clip(DetailShapes.featuredCover)
                    .background(palette.elevated)
                    .border(DetailShapes.hairlineWidth, colors.coverHairline, DetailShapes.featuredCover),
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
                    size = 36.dp,
                    tint = palette.onBackgroundVariant,
                )
            }
        }
        Spacer(Modifier.width(ArtistDimensions.featuredCardCoverTextGapDp.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(ArtistDimensions.featuredCardLineGapDp.dp),
        ) {
            if (metadata.isNotBlank()) {
                Text(
                    text = metadata,
                    style = tokens.typography.bodyMedium,
                    color = colors.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = title,
                style = tokens.typography.titleLarge.copy(lineHeight = 22.sp),
                color = palette.onBackground,
                maxLines = ArtistDimensions.featuredCardTitleMaxLines,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = tokens.typography.bodyMedium,
                    color = colors.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
