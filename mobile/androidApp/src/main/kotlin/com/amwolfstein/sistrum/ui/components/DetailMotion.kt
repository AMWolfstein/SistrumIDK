package com.amwolfstein.sistrum.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** BitChord-derived motion values for simple Detail entrance and press feedback. */
object DetailMotionTokens {
    const val standardDurationMillis = 260
    const val fastDurationMillis = 180
    const val entranceOffsetDp = 12f
    const val pressedScale = 0.94f
}

/** Subtle press scale for glass controls and clickable cards; draw-only, no layout change. */
@Composable
fun Modifier.detailPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = DetailMotionTokens.pressedScale,
    enabled: Boolean = true,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "detail-press-scale",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** Short fade and upward settle for Detail sections and cards; draw-only, no layout change. */
@Composable
fun Modifier.detailEntrance(
    visible: Boolean = true,
    offset: Dp = DetailMotionTokens.entranceOffsetDp.dp,
): Modifier {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        entered = true
    }
    val progress by animateFloatAsState(
        targetValue = if (visible && entered) 1f else 0f,
        animationSpec = tween(DetailMotionTokens.standardDurationMillis, easing = FastOutSlowInEasing),
        label = "detail-entrance",
    )
    val offsetPx = with(LocalDensity.current) { offset.toPx() }
    return graphicsLayer {
        alpha = progress
        translationY = (1f - progress) * offsetPx
    }
}
