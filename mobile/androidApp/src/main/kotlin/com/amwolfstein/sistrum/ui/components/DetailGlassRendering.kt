package com.amwolfstein.sistrum.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amwolfstein.sistrum.ui.theme.DetailColors
import com.amwolfstein.sistrum.ui.theme.DetailShapes
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeSourceSelection
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape
import dev.chrisbanes.haze.glass.GlassOptics
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.GlassStyleScope
import dev.chrisbanes.haze.glass.OpticalSizeValue
import dev.chrisbanes.haze.glass.RefractionProfile
import dev.chrisbanes.haze.glass.hazeGlass
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/**
 * The one temporary mode switch for the Artist milestone. All Detail glass
 * surfaces read this switch; screens never branch on the mode. Default is Full
 * Liquid Glass; T007 can change this single value after device testing.
 */
object DetailGlassModeSelection {
    var mode: DetailGlassMode by mutableStateOf(DetailGlassMode.Full)
}

/**
 * Creates the shared Haze state for Detail surfaces, or null when reduce
 * transparency disables backdrops.
 */
@Composable
fun rememberDetailGlassState(reduceTransparency: Boolean = false): HazeState? = if (reduceTransparency) null else rememberHazeState()

/**
 * Registers a composable as a Haze source for the detail glass/blur renderer.
 * Screens call this instead of Haze directly; a null state leaves content
 * untouched on the reduce-transparency path.
 */
fun Modifier.detailGlassSource(
    hazeState: HazeState?,
    zIndex: Float = 0f,
    key: Any? = null,
): Modifier =
    if (hazeState == null) {
        this
    } else {
        hazeSource(state = hazeState, zIndex = zIndex, key = key)
    }

/**
 * Centralized Haze 2.3.0 glass renderer for the M004 detail family. Modes
 * change effect parameters only; no layout, padding or size is touched.
 *
 * Fallbacks are explicit:
 * - API 33+: Full uses Haze Glass with refraction and chromatic aberration.
 * - API 31/32: Full uses the legacy Glass style with those optics disabled;
 *   Haze's Android 12/12L fallback keeps tint, blur approximation and rim.
 * - hazeState == null (reduce transparency / no backdrop): solid fallback.
 */
@Composable
fun Modifier.detailGlassSurface(
    hazeState: HazeState?,
    colors: DetailColors,
    shape: CornerBasedShape,
    fallbackColor: Color = colors.surface,
    interactive: Boolean = false,
): Modifier {
    val plan =
        DetailGlassParameters.plan(
            mode = DetailGlassModeSelection.mode,
            apiLevel = Build.VERSION.SDK_INT,
            hasHazeState = hazeState != null,
        )
    return when (plan.renderer) {
        DetailGlassRenderer.HazeGlassFull,
        DetailGlassRenderer.HazeGlassLegacyFallback,
        -> {
            val state = requireNotNull(hazeState)
            val style =
                remember(plan, colors, shape, interactive, fallbackColor) {
                    glassStyle(
                        plan = plan,
                        colors = colors,
                        shape = shape,
                        interactive = interactive,
                        fallbackColor = fallbackColor,
                    )
                }
            val performanceMode = plan.performanceQuality?.let { HazePerformanceMode.Fixed(it) }
            hazeGlass(
                input = HazeInput.Sources(state),
                style = style,
                performanceMode = performanceMode,
            )
        }

        DetailGlassRenderer.HazeBlurOnly -> {
            val state = requireNotNull(hazeState)
            val style =
                remember(plan, colors, fallbackColor) {
                    HazeBlurStyle {
                        blurRadius(plan.blurRadiusDp.dp)
                        noiseFactor(0f)
                        colorEffects(listOf(HazeColorEffect.tint(colors.glassTint)))
                        fallbackColorEffect(HazeColorEffect.tint(fallbackColor))
                    }
                }
            val performanceMode = plan.performanceQuality?.let { HazePerformanceMode.Fixed(it) }
            clip(shape)
                .hazeBlur(
                    input = HazeInput.Sources(state),
                    style = style,
                    performanceMode = performanceMode,
                ).background(colors.glassTint, shape)
                .detailGlassRim(colors, shape)
        }

        DetailGlassRenderer.StaticLightweight -> {
            background(colors.glassTint, shape)
                .detailGlassRim(colors, shape)
        }

        DetailGlassRenderer.StaticSolidFallback -> {
            background(fallbackColor, shape)
                .border(DetailShapes.glassEdgeWidth, colors.glassHairline, shape)
        }
    }
}

/** Shared no-capture glass highlight and hairline used by Lightweight/Blur Only/controls. */
fun Modifier.detailGlassRim(
    colors: DetailColors,
    shape: Shape,
    hairlineWidth: Dp = DetailShapes.glassEdgeWidth,
): Modifier =
    background(
        brush =
            Brush.linearGradient(
                colors = listOf(colors.glassHairline.copy(alpha = 0.18f), Color.Transparent),
            ),
        shape = shape,
    ).border(hairlineWidth, colors.glassHairline, shape)

/** Shared glass hairline for cards that keep their own fill. */
fun Modifier.detailGlassHairline(
    colors: DetailColors,
    shape: Shape,
    width: Dp = DetailShapes.glassEdgeWidth,
): Modifier = border(width, colors.glassHairline, shape)

/**
 * Shared frosted bar/menu surface: Haze Blur with the BitChord frosted-bar blur
 * radius and HazeMaterials.regular(container), or a solid surface without a
 * backdrop (reduce transparency). Always the same box geometry.
 */
@Composable
fun Modifier.detailFrostedBar(
    hazeState: HazeState?,
    colors: DetailColors,
    blurRadius: Dp = DetailBlurParameters.FrostedBlurRadiusDp.dp,
    shape: Shape = RectangleShape,
    selection: HazeSourceSelection = HazeSourceSelection.Behind,
): Modifier {
    val clipped = clip(shape)
    if (hazeState == null) {
        return clipped.background(colors.surface, shape)
    }
    val material =
        HazeMaterials.regular(containerColor = colors.surface).then {
            blurRadius(blurRadius)
            fallbackColorEffect(HazeColorEffect.tint(colors.surface))
        }
    return clipped.hazeBlur(
        input = HazeInput.Sources(hazeState, selection = selection),
        style = material,
        performanceMode = HazePerformanceMode.Fixed(DetailBlurParameters.PerformanceQuality),
    )
}

/**
 * Shared artwork-foot dissolve blur (BitChord duplicate image + 48 dp blur +
 * 0.55 transparent -> 0.85 black mask, rectangle edge), expressed through
 * Haze 2.3.0 own-content Blur instead of Compose Modifier.blur.
 */
@Composable
fun Modifier.detailArtworkFootBlur(blurRadius: Dp = DetailBlurParameters.ArtworkFootBlurRadiusDp.dp): Modifier {
    val style =
        remember(blurRadius) {
            HazeBlurStyle {
                blurRadius(blurRadius)
                noiseFactor(0f)
                mask(
                    Brush.verticalGradient(
                        DetailBlurParameters.ArtworkFootMaskStart to Color.Transparent,
                        DetailBlurParameters.ArtworkFootMaskEnd to Color.Black,
                    ),
                )
                blurredEdgeTreatment(BlurredEdgeTreatment.Rectangle)
            }
        }
    return hazeBlur(
        input = HazeInput.Content,
        style = style,
        performanceMode = HazePerformanceMode.Fixed(DetailBlurParameters.PerformanceQuality),
    )
}

private fun glassStyle(
    plan: DetailGlassPlan,
    colors: DetailColors,
    shape: CornerBasedShape,
    interactive: Boolean,
    fallbackColor: Color,
): GlassStyle =
    GlassStyle {
        applyDetailShape(shape)
        tint(colors.glassTint)
        backgroundColor(Color.Transparent)
        fallbackColor(fallbackColor)
        optics(
            GlassOptics.regular.copy(
                blurRadius = OpticalSizeValue.Fixed(plan.blurRadiusDp.dp),
                refractionStrength = plan.refractionStrength,
                refractionHeightFraction = plan.refractionHeightFraction,
                refractionDisplacement = plan.refractionDisplacementDp.dp,
                depth = OpticalSizeValue.Fixed(plan.depth),
                refractionProfile = RefractionProfile.Edge(plan.refractionEdgeDp.dp),
            ),
        )
        chromaMultiplier(plan.chromaMultiplier)
        chromaticAberrationStrength(plan.chromaticAberrationStrength)
        rimHighlight(plan.rimHighlightIntensity, plan.rimHighlightWidthDp.dp, sides = 0f)
        edgeOutline(colors.glassHairline, plan.edgeOutlineWidthDp.dp)
        if (interactive) {
            pressed {
                lightingIntensity(1f)
                refractionMultiplier(1.08f)
                scale(0.98f)
            }
        }
    }

private fun GlassStyleScope.applyDetailShape(shape: CornerBasedShape) {
    when (shape) {
        is ContinuousRoundedCornerShape -> {
            shape(shape)
        }

        is RoundedCornerShape -> {
            shape(shape)
        }

        else -> {
            shape(
                RoundedCornerShape(
                    topStart = shape.topStart,
                    topEnd = shape.topEnd,
                    bottomEnd = shape.bottomEnd,
                    bottomStart = shape.bottomStart,
                ),
            )
        }
    }
}
