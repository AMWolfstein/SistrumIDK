package com.amwolfstein.sistrum.ui.components

/** Temporary M004 rendering modes; all three must keep identical layout. */
enum class DetailGlassMode {
    /** Full Liquid Glass: Haze Glass optics when the runtime supports them. */
    Full,

    /** Lightweight Liquid Glass: static tint, highlight and hairline; no capture or blur. */
    Lightweight,

    /** Blur Only: Haze Blur without glass refraction. */
    BlurOnly,
}

/** Which shared renderer implements a mode on a given device/API level. */
enum class DetailGlassRenderer {
    HazeGlassFull,
    HazeGlassLegacyFallback,
    HazeBlurOnly,
    StaticLightweight,
    StaticSolidFallback,
}

/** Explicit reason when a mode cannot use its primary renderer. */
enum class DetailGlassFallback {
    None,
    HazeUnavailable,
    Api31To32GlassFallback,
    PreApi31Fallback,
}

/**
 * Pure parameters for one rendering decision. Values are plain Kotlin floats
 * (dp or Haze quality fraction) so they can be unit tested without Compose.
 */
data class DetailGlassPlan(
    val mode: DetailGlassMode,
    val renderer: DetailGlassRenderer,
    val fallback: DetailGlassFallback,
    val performanceQuality: Float?,
    val blurRadiusDp: Float,
    val refractionStrength: Float,
    val refractionHeightFraction: Float,
    val refractionDisplacementDp: Float,
    val refractionEdgeDp: Float,
    val depth: Float,
    val chromaticAberrationStrength: Float,
    val chromaMultiplier: Float,
    val rimHighlightIntensity: Float,
    val rimHighlightWidthDp: Float,
    val edgeOutlineWidthDp: Float,
    val staticHighlight: Boolean,
    val usesBackdropCapture: Boolean,
)

/**
 * Single source of the three temporary M004 mode parameters (T002/T003 audit
 * values). Rendering modes change these parameters only; no layout values live
 * here. Haze's built-in modes cannot select the legacy 0.33/0.25 input scales,
 * so quality 0f (HazePerformanceMode.Performance, input scale 0.5) is the
 * closest supported approximation for the capture modes.
 */
object DetailGlassParameters {
    const val FullGlassMinApi = 33
    const val LegacyGlassMinApi = 31

    const val FullBlurRadiusDp = 8f
    const val BlurOnlyBlurRadiusDp = 16f
    const val FullRefractionStrength = 0.7f
    const val FullRefractionHeightFraction = 0.5f
    const val FullRefractionDisplacementDp = 48f
    const val FullRefractionEdgeDp = 20f
    const val FullDepth = 0.5f
    const val FullChromaticAberrationStrength = 0.2f
    const val FullChromaMultiplier = 1.5f
    const val StaticChromaMultiplier = 1f

    const val RimHighlightIntensity = 0.7f
    const val RimHighlightWidthDp = 1f
    const val EdgeOutlineWidthDp = 0.5f
    const val PerformanceQuality = 0f

    fun plan(
        mode: DetailGlassMode,
        apiLevel: Int,
        hasHazeState: Boolean = true,
    ): DetailGlassPlan {
        if (!hasHazeState) {
            return solidFallback(mode, DetailGlassFallback.HazeUnavailable)
        }
        return when (mode) {
            DetailGlassMode.Full -> {
                when {
                    apiLevel >= FullGlassMinApi -> fullGlassPlan(mode)
                    apiLevel >= LegacyGlassMinApi -> legacyGlassFallbackPlan(mode)
                    else -> solidFallback(mode, DetailGlassFallback.PreApi31Fallback)
                }
            }

            DetailGlassMode.Lightweight -> {
                DetailGlassPlan(
                    mode = mode,
                    renderer = DetailGlassRenderer.StaticLightweight,
                    fallback = DetailGlassFallback.None,
                    performanceQuality = null,
                    blurRadiusDp = 0f,
                    refractionStrength = 0f,
                    refractionHeightFraction = 0f,
                    refractionDisplacementDp = 0f,
                    refractionEdgeDp = 0f,
                    depth = 0f,
                    chromaticAberrationStrength = 0f,
                    chromaMultiplier = StaticChromaMultiplier,
                    rimHighlightIntensity = RimHighlightIntensity,
                    rimHighlightWidthDp = RimHighlightWidthDp,
                    edgeOutlineWidthDp = EdgeOutlineWidthDp,
                    staticHighlight = true,
                    usesBackdropCapture = false,
                )
            }

            DetailGlassMode.BlurOnly -> {
                if (apiLevel >= LegacyGlassMinApi) {
                    blurOnlyPlan(mode)
                } else {
                    solidFallback(mode, DetailGlassFallback.PreApi31Fallback)
                }
            }
        }
    }

    private fun fullGlassPlan(mode: DetailGlassMode): DetailGlassPlan =
        DetailGlassPlan(
            mode = mode,
            renderer = DetailGlassRenderer.HazeGlassFull,
            fallback = DetailGlassFallback.None,
            performanceQuality = PerformanceQuality,
            blurRadiusDp = FullBlurRadiusDp,
            refractionStrength = FullRefractionStrength,
            refractionHeightFraction = FullRefractionHeightFraction,
            refractionDisplacementDp = FullRefractionDisplacementDp,
            refractionEdgeDp = FullRefractionEdgeDp,
            depth = FullDepth,
            chromaticAberrationStrength = FullChromaticAberrationStrength,
            chromaMultiplier = FullChromaMultiplier,
            rimHighlightIntensity = RimHighlightIntensity,
            rimHighlightWidthDp = RimHighlightWidthDp,
            edgeOutlineWidthDp = EdgeOutlineWidthDp,
            staticHighlight = false,
            usesBackdropCapture = true,
        )

    private fun legacyGlassFallbackPlan(mode: DetailGlassMode): DetailGlassPlan =
        DetailGlassPlan(
            mode = mode,
            renderer = DetailGlassRenderer.HazeGlassLegacyFallback,
            fallback = DetailGlassFallback.Api31To32GlassFallback,
            performanceQuality = PerformanceQuality,
            blurRadiusDp = FullBlurRadiusDp,
            // API 31/32 has no RuntimeShader: keep Haze Glass tint/blur/rim but
            // explicitly disable refraction, depth and chromatic aberration.
            refractionStrength = 0f,
            refractionHeightFraction = 0f,
            refractionDisplacementDp = 0f,
            refractionEdgeDp = 0f,
            depth = 0f,
            chromaticAberrationStrength = 0f,
            chromaMultiplier = FullChromaMultiplier,
            rimHighlightIntensity = RimHighlightIntensity,
            rimHighlightWidthDp = RimHighlightWidthDp,
            edgeOutlineWidthDp = EdgeOutlineWidthDp,
            staticHighlight = false,
            usesBackdropCapture = true,
        )

    private fun blurOnlyPlan(mode: DetailGlassMode): DetailGlassPlan =
        DetailGlassPlan(
            mode = mode,
            renderer = DetailGlassRenderer.HazeBlurOnly,
            fallback = DetailGlassFallback.None,
            performanceQuality = PerformanceQuality,
            blurRadiusDp = BlurOnlyBlurRadiusDp,
            refractionStrength = 0f,
            refractionHeightFraction = 0f,
            refractionDisplacementDp = 0f,
            refractionEdgeDp = 0f,
            depth = 0f,
            chromaticAberrationStrength = 0f,
            chromaMultiplier = StaticChromaMultiplier,
            rimHighlightIntensity = RimHighlightIntensity,
            rimHighlightWidthDp = RimHighlightWidthDp,
            edgeOutlineWidthDp = EdgeOutlineWidthDp,
            staticHighlight = true,
            usesBackdropCapture = true,
        )

    private fun solidFallback(
        mode: DetailGlassMode,
        fallback: DetailGlassFallback,
    ): DetailGlassPlan =
        DetailGlassPlan(
            mode = mode,
            renderer = DetailGlassRenderer.StaticSolidFallback,
            fallback = fallback,
            performanceQuality = null,
            blurRadiusDp = 0f,
            refractionStrength = 0f,
            refractionHeightFraction = 0f,
            refractionDisplacementDp = 0f,
            refractionEdgeDp = 0f,
            depth = 0f,
            chromaticAberrationStrength = 0f,
            chromaMultiplier = StaticChromaMultiplier,
            rimHighlightIntensity = RimHighlightIntensity,
            rimHighlightWidthDp = RimHighlightWidthDp,
            edgeOutlineWidthDp = EdgeOutlineWidthDp,
            staticHighlight = false,
            usesBackdropCapture = false,
        )
}

/** Shared non-glass Haze Blur parameters from the T001 audit. */
object DetailBlurParameters {
    const val FrostedBlurRadiusDp = 24f
    const val ArtworkFootBlurRadiusDp = 48f
    const val ArtworkFootMaskStart = 0.55f
    const val ArtworkFootMaskEnd = 0.85f
    const val PerformanceQuality = 0f
}
