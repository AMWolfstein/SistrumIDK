package com.amwolfstein.sistrum.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amwolfstein.sistrum.ui.theme.ArtistDimensions
import com.amwolfstein.sistrum.ui.theme.DetailIcons
import com.amwolfstein.sistrum.ui.theme.LocalDetailTokens
import dev.chrisbanes.haze.HazeState

/**
 * Static Artist artwork header: full-bleed local artwork with the BitChord
 * wash scrim and 48 dp foot dissolve into the page background, then the centred
 * artist name (and optional local count subtitle) in the existing app font.
 * The artwork registers as the shared Haze source for glass surfaces above it.
 */
@Composable
fun DetailArtworkHeader(
    artistName: String,
    artworkPath: String?,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = rememberDetailGlassState(),
    subtitle: String? = null,
    fallbackSymbol: String = DetailIcons.artist,
) {
    val tokens = LocalDetailTokens.current
    val palette = tokens.artworkPalette
    val bitmap = rememberArtworkThumbnail(artworkPath, targetPx = 720)
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val artworkHeight = ArtistDimensions.headerArtworkHeightDp(maxWidth.value).dp
        Column(modifier = Modifier.fillMaxWidth().background(palette.wash)) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(artworkHeight)
                        .detailGlassSource(hazeState = hazeState, key = "artist-artwork"),
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize(),
                    )
                    if (hazeState != null) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize().detailArtworkFootBlur(),
                        )
                    }
                } else {
                    Box(
                        modifier =
                            Modifier.matchParentSize().background(
                                Brush.verticalGradient(listOf(palette.elevated, palette.wash)),
                            ),
                    )
                    MaterialSymbol(
                        symbol = fallbackSymbol,
                        contentDescription = null,
                        modifier = Modifier.align(Alignment.Center),
                        size = 72.dp,
                        tint = palette.onBackgroundVariant.copy(alpha = 0.7f),
                    )
                }
                Box(
                    modifier =
                        Modifier.matchParentSize().background(
                            Brush.verticalGradient(
                                0.45f to Color.Transparent,
                                0.65f to palette.wash.copy(alpha = 0.30f),
                                0.82f to palette.wash.copy(alpha = 0.72f),
                                0.94f to palette.wash.copy(alpha = 0.95f),
                                1f to palette.wash,
                            ),
                        ),
                )
            }
            Text(
                text = artistName,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .detailEntrance()
                        .padding(
                            start = ArtistDimensions.headerHorizontalPaddingDp.dp,
                            end = ArtistDimensions.headerHorizontalPaddingDp.dp,
                            top = 14.dp,
                            bottom = if (subtitle.isNullOrBlank()) 7.dp else 0.dp,
                        ),
                style = tokens.typography.displayLarge,
                color = palette.onBackground,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                start = ArtistDimensions.headerHorizontalPaddingDp.dp,
                                end = ArtistDimensions.headerHorizontalPaddingDp.dp,
                                top = 2.dp,
                                bottom = 14.dp,
                            ),
                    style = tokens.typography.bodyMedium,
                    color = palette.onBackgroundVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
