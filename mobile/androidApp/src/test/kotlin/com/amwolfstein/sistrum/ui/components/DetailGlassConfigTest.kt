package com.amwolfstein.sistrum.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DetailGlassConfigTest {
    @Test
    fun `default mode is Full and one selector switch changes it`() {
        try {
            assertEquals(DetailGlassMode.Full, DetailGlassModeSelection.mode)
            DetailGlassModeSelection.mode = DetailGlassMode.Lightweight
            assertEquals(DetailGlassMode.Lightweight, DetailGlassModeSelection.mode)
            DetailGlassModeSelection.mode = DetailGlassMode.BlurOnly
            assertEquals(DetailGlassMode.BlurOnly, DetailGlassModeSelection.mode)
        } finally {
            DetailGlassModeSelection.mode = DetailGlassMode.Full
        }
        assertEquals(
            listOf(DetailGlassMode.Full, DetailGlassMode.Lightweight, DetailGlassMode.BlurOnly),
            DetailGlassMode.entries,
        )
    }

    @Test
    fun `Full on API 33 plus uses Haze Glass with refraction and chromatic optics`() {
        for (api in listOf(33, 34, 35)) {
            val plan = DetailGlassParameters.plan(DetailGlassMode.Full, api)
            assertEquals(DetailGlassRenderer.HazeGlassFull, plan.renderer)
            assertEquals(DetailGlassFallback.None, plan.fallback)
            assertEquals(0f, plan.performanceQuality)
            assertEquals(8f, plan.blurRadiusDp, 0f)
            assertEquals(0.7f, plan.refractionStrength, 0f)
            assertEquals(0.5f, plan.refractionHeightFraction, 0f)
            assertEquals(48f, plan.refractionDisplacementDp, 0f)
            assertEquals(20f, plan.refractionEdgeDp, 0f)
            assertEquals(0.5f, plan.depth, 0f)
            assertEquals(0.2f, plan.chromaticAberrationStrength, 0f)
            assertEquals(1.5f, plan.chromaMultiplier, 0f)
            assertEquals(0.7f, plan.rimHighlightIntensity, 0f)
            assertEquals(1f, plan.rimHighlightWidthDp, 0f)
            assertEquals(0.5f, plan.edgeOutlineWidthDp, 0f)
            assertFalse(plan.staticHighlight)
            assertTrue(plan.usesBackdropCapture)
        }
    }

    @Test
    fun `Full on API 31 and 32 explicitly disables refraction depth and chromatic aberration`() {
        for (api in listOf(31, 32)) {
            val plan = DetailGlassParameters.plan(DetailGlassMode.Full, api)
            assertEquals(DetailGlassRenderer.HazeGlassLegacyFallback, plan.renderer)
            assertEquals(DetailGlassFallback.Api31To32GlassFallback, plan.fallback)
            assertEquals(0f, plan.performanceQuality)
            assertEquals(8f, plan.blurRadiusDp, 0f)
            assertEquals(0f, plan.refractionStrength, 0f)
            assertEquals(0f, plan.refractionHeightFraction, 0f)
            assertEquals(0f, plan.refractionDisplacementDp, 0f)
            assertEquals(0f, plan.refractionEdgeDp, 0f)
            assertEquals(0f, plan.depth, 0f)
            assertEquals(0f, plan.chromaticAberrationStrength, 0f)
            assertEquals(1.5f, plan.chromaMultiplier, 0f)
            assertEquals(0.5f, plan.edgeOutlineWidthDp, 0f)
            assertFalse(plan.staticHighlight)
            assertTrue(plan.usesBackdropCapture)
        }
        val pre31 = DetailGlassParameters.plan(DetailGlassMode.Full, 30)
        assertEquals(DetailGlassRenderer.StaticSolidFallback, pre31.renderer)
        assertEquals(DetailGlassFallback.PreApi31Fallback, pre31.fallback)
        assertFalse(pre31.usesBackdropCapture)
    }

    @Test
    fun `Lightweight is static no-capture and uses no Haze effect on every API`() {
        for (api in listOf(30, 31, 32, 33, 35)) {
            val plan = DetailGlassParameters.plan(DetailGlassMode.Lightweight, api)
            assertEquals(DetailGlassRenderer.StaticLightweight, plan.renderer)
            assertEquals(DetailGlassFallback.None, plan.fallback)
            assertNull(plan.performanceQuality)
            assertEquals(0f, plan.blurRadiusDp, 0f)
            assertEquals(0f, plan.refractionStrength, 0f)
            assertEquals(0f, plan.refractionHeightFraction, 0f)
            assertEquals(0f, plan.refractionDisplacementDp, 0f)
            assertEquals(0f, plan.refractionEdgeDp, 0f)
            assertEquals(0f, plan.depth, 0f)
            assertEquals(0f, plan.chromaticAberrationStrength, 0f)
            assertEquals(1f, plan.chromaMultiplier, 0f)
            assertEquals(0.5f, plan.edgeOutlineWidthDp, 0f)
            assertTrue(plan.staticHighlight)
            assertFalse(plan.usesBackdropCapture)
        }
    }

    @Test
    fun `Blur Only uses Haze Blur without Glass optics and has explicit pre-31 fallback`() {
        for (api in listOf(31, 32, 33, 35)) {
            val plan = DetailGlassParameters.plan(DetailGlassMode.BlurOnly, api)
            assertEquals(DetailGlassRenderer.HazeBlurOnly, plan.renderer)
            assertEquals(DetailGlassFallback.None, plan.fallback)
            assertEquals(0f, plan.performanceQuality)
            assertEquals(16f, plan.blurRadiusDp, 0f)
            assertEquals(0f, plan.refractionStrength, 0f)
            assertEquals(0f, plan.refractionHeightFraction, 0f)
            assertEquals(0f, plan.refractionDisplacementDp, 0f)
            assertEquals(0f, plan.refractionEdgeDp, 0f)
            assertEquals(0f, plan.depth, 0f)
            assertEquals(0f, plan.chromaticAberrationStrength, 0f)
            assertEquals(1f, plan.chromaMultiplier, 0f)
            assertEquals(0.5f, plan.edgeOutlineWidthDp, 0f)
            assertTrue(plan.staticHighlight)
            assertTrue(plan.usesBackdropCapture)
        }
        val pre31 = DetailGlassParameters.plan(DetailGlassMode.BlurOnly, 30)
        assertEquals(DetailGlassRenderer.StaticSolidFallback, pre31.renderer)
        assertEquals(DetailGlassFallback.PreApi31Fallback, pre31.fallback)
        assertFalse(pre31.usesBackdropCapture)
    }

    @Test
    fun `missing Haze state forces the solid fallback for every mode`() {
        for (mode in DetailGlassMode.entries) {
            val plan = DetailGlassParameters.plan(mode, apiLevel = 35, hasHazeState = false)
            assertEquals(mode, plan.mode)
            assertEquals(DetailGlassRenderer.StaticSolidFallback, plan.renderer)
            assertEquals(DetailGlassFallback.HazeUnavailable, plan.fallback)
            assertNull(plan.performanceQuality)
            assertEquals(0f, plan.blurRadiusDp, 0f)
            assertEquals(0f, plan.refractionStrength, 0f)
            assertEquals(0f, plan.chromaticAberrationStrength, 0f)
            assertEquals(0.5f, plan.edgeOutlineWidthDp, 0f)
            assertFalse(plan.staticHighlight)
            assertFalse(plan.usesBackdropCapture)
        }
    }

    @Test
    fun `shared blur parameters match the BitChord frosted bar and foot dissolve`() {
        assertEquals(24f, DetailBlurParameters.FrostedBlurRadiusDp, 0f)
        assertEquals(48f, DetailBlurParameters.ArtworkFootBlurRadiusDp, 0f)
        assertEquals(0.55f, DetailBlurParameters.ArtworkFootMaskStart, 0f)
        assertEquals(0.85f, DetailBlurParameters.ArtworkFootMaskEnd, 0f)
        assertEquals(0f, DetailBlurParameters.PerformanceQuality, 0f)
    }
}
