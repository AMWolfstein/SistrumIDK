package com.amwolfstein.sistrum.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amwolfstein.sistrum.R
import com.amwolfstein.sistrum.ui.theme.ArtistDimensions
import com.amwolfstein.sistrum.ui.theme.DetailIcons
import com.amwolfstein.sistrum.ui.theme.DetailShapes
import com.amwolfstein.sistrum.ui.theme.LocalDetailTokens
import dev.chrisbanes.haze.HazeState

private val BackButtonSize = 44.dp
private const val PlayIconScale = 0.56f

/** Circular glass back control (BitChord 44 dp) using the central glass renderer. */
@Composable
fun DetailBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    contentDescription: String? = null,
) {
    val tokens = LocalDetailTokens.current
    val colors = tokens.colors
    val description = contentDescription ?: stringResource(R.string.navigate_back)
    val interaction = remember { MutableInteractionSource() }
    val glass =
        Modifier.detailGlassSurface(
            hazeState = hazeState,
            colors = colors,
            shape = CircleShape,
            fallbackColor = colors.surface,
            interactive = true,
        )
    Box(
        modifier =
            modifier
                .size(BackButtonSize)
                .detailPressScale(interaction)
                .then(glass)
                .background(colors.glassControlFill, CircleShape)
                .border(DetailShapes.hairlineWidth, colors.glassControlStroke, CircleShape)
                .semantics { this.contentDescription = description }
                .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        MaterialSymbol(DetailIcons.back, null, size = 22.dp, tint = colors.onSurface)
    }
}

/** Circular glass Shuffle button (Mornye 50 dp side geometry, BitChord rim/veil look). */
@Composable
fun DetailShuffleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    contentDescription: String? = null,
) {
    val tokens = LocalDetailTokens.current
    val colors = tokens.colors
    val description = contentDescription ?: stringResource(R.string.player_shuffle)
    val interaction = remember { MutableInteractionSource() }
    val glass =
        Modifier.detailGlassSurface(
            hazeState = hazeState,
            colors = colors,
            shape = CircleShape,
            fallbackColor = colors.surface,
            interactive = true,
        )
    Box(
        modifier =
            modifier
                .size(ArtistDimensions.actionSideButtonSizeDp.dp)
                .detailPressScale(interaction)
                .then(glass)
                .background(colors.glassControlFill, CircleShape)
                .border(DetailShapes.hairlineWidth, colors.glassControlStroke, CircleShape)
                .semantics { this.contentDescription = description }
                .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        MaterialSymbol(
            DetailIcons.shuffle,
            null,
            size = ArtistDimensions.actionSideIconSizeDp.dp,
            tint = colors.onSurface,
        )
    }
}

/**
 * Large BitChord Play circle: themed disc with the Play triangle punched out
 * through an offscreen layer, sized by Mornye's 74 dp centre action. The disc
 * is black on Light (visible on the white default page) and white on Dark.
 */
@Composable
fun DetailPlayButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val tokens = LocalDetailTokens.current
    val discColor = tokens.colors.playButtonFill
    val description = contentDescription ?: stringResource(R.string.player_play)
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier =
            modifier
                .size(ArtistDimensions.actionCenterButtonSizeDp.dp)
                .detailPressScale(interaction)
                .semantics { this.contentDescription = description }
                .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick)
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent { drawPlayCutout(discColor) },
    )
}

/** Shuffle, Play and an optional local third action in Mornye's 50/74/24 row. */
@Composable
fun DetailActionRow(
    onShuffle: () -> Unit,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(ArtistDimensions.actionRowHeightDp.dp)
                .detailEntrance(),
        horizontalArrangement = Arrangement.spacedBy(ArtistDimensions.actionRowSpacingDp.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DetailShuffleButton(onClick = onShuffle, hazeState = hazeState)
        DetailPlayButton(onClick = onPlay)
        trailing?.invoke()
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPlayCutout(discColor: Color) {
    drawCircle(discColor)
    val box = size.minDimension * PlayIconScale
    val unit = box / 24f
    val origin = Offset((size.width - box) / 2f, (size.height - box) / 2f)
    val triangle =
        Path().apply {
            moveTo(origin.x + 6.8f * unit, origin.y + 4.8f * unit)
            lineTo(origin.x + 19.2f * unit, origin.y + 12f * unit)
            lineTo(origin.x + 6.8f * unit, origin.y + 19.2f * unit)
            close()
        }
    drawPath(triangle, Color.Black, blendMode = BlendMode.Clear)
    drawPath(
        triangle,
        Color.Black,
        style = Stroke(width = 2f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round),
        blendMode = BlendMode.Clear,
    )
}
