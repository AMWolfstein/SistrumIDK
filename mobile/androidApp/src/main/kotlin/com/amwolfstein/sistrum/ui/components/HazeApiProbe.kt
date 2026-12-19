package com.amwolfstein.sistrum.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeSampling
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape
import dev.chrisbanes.haze.glass.GlassOptics
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.OpticalSizeValue
import dev.chrisbanes.haze.glass.hazeGlass
import dev.chrisbanes.haze.glass.hazeGlassContainer

/**
 * Compile-only probe for M004-T002: proves the Haze 2.3.0 Glass, Blur, Materials and
 * performance-mode APIs resolve against the app toolchain. No screen calls it; T004
 * replaces it with the shared renderer.
 */
@Composable
internal fun HazeApiProbe(
    hazeState: HazeState,
    containerColor: Color,
    modifier: Modifier = Modifier,
): Modifier {
    val glassStyle =
        GlassStyle {
            shape(ContinuousRoundedCornerShape(24.dp))
            tint(Color.White.copy(alpha = 0.4f))
            backgroundColor(Color.Transparent)
            optics(
                GlassOptics.regular.copy(
                    blurRadius = OpticalSizeValue.Fixed(8.dp),
                    refractionHeightFraction = 0.5f,
                    refractionDisplacement = 48.dp,
                ),
            )
            chromaticAberrationStrength(0.2f)
            specularIntensity(0.48f)
            ambientResponse(0.15f)
            rimHighlight(0.7f, 1.dp, 0f)
            edgeOutline(Color.White.copy(alpha = 0.1f), 0.5.dp)
            fallbackColor(containerColor)
            pressed {
                lightingIntensity(1f)
                refractionMultiplier(1.08f)
                scale(0.98f)
            }
        }
    val blurStyle =
        HazeBlurStyle {
            blurRadius(24.dp)
            noiseFactor(0f)
            colorEffects(listOf(HazeColorEffect.tint(containerColor.copy(alpha = 0.8f))))
            fallbackColorEffect(HazeColorEffect.tint(containerColor))
        }
    val performance = HazePerformanceMode.Fixed(0.5f)
    return modifier
        .hazeGlassContainer()
        .hazeGlass(
            input = HazeInput.Sources(hazeState),
            style = glassStyle,
            performanceMode = performance,
        ).hazeBlur(
            input = HazeInput.Sources(hazeState),
            style = blurStyle,
            performanceMode = HazePerformanceMode.Quality,
        ).hazeBlur(
            input = HazeInput.Backdrop(hazeState),
            style = HazeMaterials.regular(containerColor),
            performanceMode = performance,
        )
}

@Suppress("unused")
private val hazeSamplingProbe: HazeSampling = HazeSampling.Fixed(0.33f)
