package com.amwolfstein.sistrum.ui.theme

import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape

/**
 * BitChord continuous corner shapes for the Artist screen (Theme.kt /
 * ContinuousCornerShape.kt:132-143). Radii are appearance tokens, so they
 * stay with the BitChord side of the Mornye/BitChord split.
 */
object DetailShapes {
    const val continuousSmoothing = 0.607f

    val topReleaseRadius = 24.dp
    val featuredCoverRadius = 12.dp
    val shelfCoverRadius = 10.dp
    val compactTrackArtRadius = 7.dp
    val trackArtRadius = 8.dp

    val glassEdgeWidth = 0.5.dp
    val hairlineWidth = 1.dp

    val topRelease = ContinuousRoundedCornerShape(topReleaseRadius, continuousSmoothing)
    val featuredCover = ContinuousRoundedCornerShape(featuredCoverRadius, continuousSmoothing)
    val shelfCover = ContinuousRoundedCornerShape(shelfCoverRadius, continuousSmoothing)
    val compactTrackArt = ContinuousRoundedCornerShape(compactTrackArtRadius, continuousSmoothing)
    val trackArt = ContinuousRoundedCornerShape(trackArtRadius, continuousSmoothing)
}
