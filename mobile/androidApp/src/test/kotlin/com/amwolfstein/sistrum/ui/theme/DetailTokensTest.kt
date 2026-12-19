package com.amwolfstein.sistrum.ui.theme

import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amwolfstein.sistrum.ui.components.MaterialSymbols
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

class DetailTokensTest {
    @Test
    fun `light and dark tokens match BitChord base palette and system selection`() {
        val light = DetailTokens.forDarkTheme(false)
        val dark = DetailTokens.forDarkTheme(true)

        assertEquals(DetailTokens.Light, light)
        assertEquals(DetailTokens.Dark, dark)
        assertTrue(!light.colors.isDark)
        assertTrue(dark.colors.isDark)

        assertEquals(Color.Black, light.colors.primary)
        assertEquals(Color.White, light.colors.onPrimary)
        assertEquals(Color.White, light.colors.background)
        assertEquals(Color.Black, light.colors.onBackground)
        assertEquals(Color(0xFFF7F7F9), light.colors.surface)
        assertEquals(Color.Black, light.colors.onSurface)
        assertEquals(Color(0xFFF2F2F7), light.colors.surfaceVariant)
        assertEquals(Color(0xFF6E6E73), light.colors.onSurfaceVariant)
        assertEquals(Color(0xFFE5E5EA), light.colors.outline)

        assertEquals(Color.White, dark.colors.primary)
        assertEquals(Color.Black, dark.colors.onPrimary)
        assertEquals(Color.Black, dark.colors.background)
        assertEquals(Color.White, dark.colors.onBackground)
        assertEquals(Color(0xFF0D0D0F), dark.colors.surface)
        assertEquals(Color.White, dark.colors.onSurface)
        assertEquals(Color(0xFF1C1C1E), dark.colors.surfaceVariant)
        assertEquals(Color(0xFF8E8E93), dark.colors.onSurfaceVariant)
        assertEquals(Color(0xFF2C2C2E), dark.colors.outline)

        assertEquals(Color(0xFFFA2D48), light.colors.accentRed)
        assertEquals(Color(0xFFFA2D48), dark.colors.accentRed)
        assertEquals(Color(0xFFFAFAFA), light.colors.glassTint.copy(alpha = 1f))
        assertEquals(0.4f, light.colors.glassTint.alpha, 0.001f)
        assertEquals(Color(0xFF121212), dark.colors.glassTint.copy(alpha = 1f))
        assertEquals(0.4f, dark.colors.glassTint.alpha, 0.001f)
        assertEquals(Color.White.copy(alpha = 0.10f), light.colors.glassHairline)
        assertEquals(Color.White.copy(alpha = 0.07f), light.colors.glassButtonFill)
        assertEquals(Color.White.copy(alpha = 0.215f), light.colors.coverHairline)
    }

    @Test
    fun `fallback artwork palettes follow theme colors`() {
        val light = DetailTokens.Light.artworkPalette
        assertEquals(Color.White, light.background)
        assertEquals(Color.White, light.wash)
        assertEquals(Color(0xFFF2F2F7), light.elevated)
        assertEquals(Color.Black, light.accent)
        assertEquals(Color.Black, light.onBackground)
        assertEquals(Color(0xFF6E6E73), light.onBackgroundVariant)
        assertEquals(Color(0xFFE5E5EA), light.divider)

        val dark = DetailTokens.Dark.artworkPalette
        assertEquals(Color.Black, dark.background)
        assertEquals(Color.Black, dark.wash)
        assertEquals(Color(0xFF1C1C1E), dark.elevated)
        assertEquals(Color.White, dark.accent)
        assertEquals(Color.White, dark.onBackground)
        assertEquals(Color(0xFF8E8E93), dark.onBackgroundVariant)
        assertEquals(Color(0xFF2C2C2E), dark.divider)
    }

    @Test
    fun `artwork palette keeps hue and applies BitChord lightness and saturation bands`() {
        val dominant = Color(0xFF0033FF)
        val vibrant = Color(0xFFFF6600)
        val edge = Color(0xFF102040)

        val dark = ArtworkPalette.fromSeed(dominant, vibrant, edge, dark = true)
        val darkBackground = dark.background.toTestHsl()
        val darkWash = dark.wash.toTestHsl()
        val darkElevated = dark.elevated.toTestHsl()
        val darkAccent = dark.accent.toTestHsl()
        val darkVariant = dark.onBackgroundVariant.toTestHsl()

        assertEquals(dominant.toTestHsl().hue, darkBackground.hue, 1.5f)
        assertEquals(0.62f, darkBackground.saturation, 0.02f)
        assertEquals(0.13f, darkBackground.lightness, 0.02f)
        assertEquals(0.58f, darkWash.saturation, 0.02f)
        assertEquals(edge.toTestHsl().lightness, darkWash.lightness, 0.02f)
        assertEquals(0.62f, darkElevated.saturation, 0.02f)
        assertEquals(0.22f, darkElevated.lightness, 0.02f)
        assertEquals(0.62f, darkAccent.lightness, 0.02f)
        assertEquals(0.50f, darkVariant.saturation, 0.02f)
        assertEquals(0.80f, darkVariant.lightness, 0.02f)
        assertEquals(Color.White, dark.onBackground)
        assertEquals(Color.White.copy(alpha = 0.12f), dark.divider)

        val light = ArtworkPalette.fromSeed(dominant, vibrant, edge, dark = false)
        val lightBackground = light.background.toTestHsl()
        val lightWash = light.wash.toTestHsl()
        val lightElevated = light.elevated.toTestHsl()
        val lightAccent = light.accent.toTestHsl()
        val lightVariant = light.onBackgroundVariant.toTestHsl()

        assertEquals(0.50f, lightBackground.saturation, 0.02f)
        assertEquals(0.91f, lightBackground.lightness, 0.02f)
        assertEquals(0.46f, lightWash.saturation, 0.02f)
        assertEquals(0.78f, lightWash.lightness, 0.02f)
        assertEquals(0.50f, lightElevated.saturation, 0.02f)
        assertEquals(0.83f, lightElevated.lightness, 0.02f)
        assertEquals(0.44f, lightAccent.lightness, 0.02f)
        assertEquals(0.55f, lightVariant.saturation, 0.02f)
        assertEquals(0.34f, lightVariant.lightness, 0.02f)
        assertEquals(Color.Black, light.onBackground)
        assertEquals(Color.Black.copy(alpha = 0.10f), light.divider)
    }

    @Test
    fun `neutral artwork keeps neutral saturation instead of inventing a hue`() {
        val grey = Color(0xFF808080)
        val dark = ArtworkPalette.fromSeed(grey, grey, grey, dark = true)
        val light = ArtworkPalette.fromSeed(grey, grey, grey, dark = false)
        for (color in listOf(dark.background, dark.wash, dark.elevated, dark.accent, light.background, light.wash, light.elevated)) {
            assertEquals(color.red, color.green, 0.001f)
            assertEquals(color.green, color.blue, 0.001f)
        }
    }

    @Test
    fun `detail typography carries BitChord scale with licensed sans-serif substitute`() {
        val typography = DetailTokens.Light.typography

        assertEquals(34.sp, typography.displayLarge.fontSize)
        assertEquals(FontWeight.W800, typography.displayLarge.fontWeight)
        assertEquals((-0.5).sp, typography.displayLarge.letterSpacing)
        assertEquals(30.sp, typography.headlineLarge.fontSize)
        assertEquals(FontWeight.W800, typography.headlineLarge.fontWeight)
        assertEquals((-0.4).sp, typography.headlineLarge.letterSpacing)
        assertEquals(22.sp, typography.headlineMedium.fontSize)
        assertEquals(FontWeight.W700, typography.headlineMedium.fontWeight)
        assertEquals((-0.25).sp, typography.headlineMedium.letterSpacing)
        assertEquals(20.sp, typography.titleLarge.fontSize)
        assertEquals(FontWeight.W700, typography.titleLarge.fontWeight)
        assertEquals((-0.2).sp, typography.titleLarge.letterSpacing)
        assertEquals(16.sp, typography.titleMedium.fontSize)
        assertEquals(FontWeight.W600, typography.titleMedium.fontWeight)
        assertEquals(0.05.sp, typography.titleMedium.letterSpacing)
        assertEquals(16.sp, typography.bodyLarge.fontSize)
        assertEquals(FontWeight.W400, typography.bodyLarge.fontWeight)
        assertEquals(0.2.sp, typography.bodyLarge.letterSpacing)
        assertEquals(14.sp, typography.bodyMedium.fontSize)
        assertEquals(FontWeight.W400, typography.bodyMedium.fontWeight)
        assertEquals(0.3.sp, typography.bodyMedium.letterSpacing)
        assertEquals(12.sp, typography.labelMedium.fontSize)
        assertEquals(FontWeight.W600, typography.labelMedium.fontWeight)
        assertEquals(0.25.sp, typography.labelMedium.letterSpacing)
        assertEquals(11.sp, typography.labelSmall.fontSize)
        assertEquals(FontWeight.W600, typography.labelSmall.fontWeight)
        assertEquals(0.3.sp, typography.labelSmall.letterSpacing)

        val customStyles =
            listOf(
                typography.displayLarge,
                typography.headlineLarge,
                typography.headlineMedium,
                typography.titleLarge,
                typography.titleMedium,
                typography.bodyLarge,
                typography.bodyMedium,
                typography.labelMedium,
                typography.labelSmall,
            )
        for (style in customStyles) {
            assertNull(style.fontFamily)
        }

        val materialDefaults = Typography()
        assertEquals(materialDefaults.titleSmall.fontFamily, typography.titleSmall.fontFamily)
        assertEquals(materialDefaults.bodySmall.fontFamily, typography.bodySmall.fontFamily)
        assertEquals(materialDefaults.labelLarge.fontFamily, typography.labelLarge.fontFamily)
    }

    @Test
    fun `detail shapes use BitChord continuous corners and radii`() {
        assertEquals(0.607f, DetailShapes.continuousSmoothing, 0.0001f)
        assertEquals(24.dp, DetailShapes.topReleaseRadius)
        assertEquals(12.dp, DetailShapes.featuredCoverRadius)
        assertEquals(10.dp, DetailShapes.shelfCoverRadius)
        assertEquals(7.dp, DetailShapes.compactTrackArtRadius)
        assertEquals(8.dp, DetailShapes.trackArtRadius)
        assertEquals(0.5.dp, DetailShapes.glassEdgeWidth)
        assertEquals(1.dp, DetailShapes.hairlineWidth)

        assertEquals(0.607f, DetailShapes.topRelease.smoothing, 0.0001f)
        assertEquals(0.607f, DetailShapes.featuredCover.smoothing, 0.0001f)
        assertEquals(0.607f, DetailShapes.shelfCover.smoothing, 0.0001f)
        assertEquals(0.607f, DetailShapes.compactTrackArt.smoothing, 0.0001f)
        assertEquals(0.607f, DetailShapes.trackArt.smoothing, 0.0001f)
        assertEquals(CornerSize(DetailShapes.topReleaseRadius), DetailShapes.topRelease.topStart)
        assertEquals(CornerSize(DetailShapes.featuredCoverRadius), DetailShapes.featuredCover.topStart)
        assertEquals(CornerSize(DetailShapes.shelfCoverRadius), DetailShapes.shelfCover.topStart)
        assertEquals(CornerSize(DetailShapes.compactTrackArtRadius), DetailShapes.compactTrackArt.topStart)
        assertEquals(CornerSize(DetailShapes.trackArtRadius), DetailShapes.trackArt.topStart)
    }

    @Test
    fun `detail icons reuse Sistrum material symbols`() {
        assertEquals(MaterialSymbols.ChevronLeft, DetailIcons.back)
        assertEquals(MaterialSymbols.PlayArrow, DetailIcons.play)
        assertEquals(MaterialSymbols.Shuffle, DetailIcons.shuffle)
        assertEquals(MaterialSymbols.MoreVert, DetailIcons.more)
        assertEquals(MaterialSymbols.Star, DetailIcons.favorite)
        assertEquals(MaterialSymbols.StarMinus, DetailIcons.removeFavorite)
        assertEquals(MaterialSymbols.Album, DetailIcons.album)
        assertEquals(MaterialSymbols.Person, DetailIcons.artist)
        assertEquals(MaterialSymbols.Add, DetailIcons.add)
        assertEquals(MaterialSymbols.Check, DetailIcons.check)
        assertEquals(MaterialSymbols.Close, DetailIcons.close)
        assertTrue(DetailIcons.back.isNotBlank())
    }

    @Test
    fun `play disc keeps contrast against page background in light and dark`() {
        assertEquals(Color.Black, DetailColors.Light.playButtonFill)
        assertEquals(Color.White, DetailColors.Dark.playButtonFill)
        assertTrue(DetailColors.Light.glassControlStroke != DetailColors.Light.glassHairline)

        val dominant = Color(0xFF3366CC)
        val vibrant = Color(0xFFFF6600)
        val edge = Color(0xFF102040)
        for (tokens in listOf(DetailTokens.Light, DetailTokens.Dark)) {
            val derived =
                if (tokens.colors.isDark) {
                    ArtworkPalette.fromSeed(dominant, vibrant, edge, dark = true)
                } else {
                    ArtworkPalette.fromSeed(dominant, vibrant, edge, dark = false)
                }
            val surfaces =
                listOf(
                    tokens.colors.background,
                    tokens.artworkPalette.background,
                    tokens.artworkPalette.wash,
                    derived.background,
                    derived.wash,
                )
            for (surface in surfaces) {
                val ratio = contrastRatio(tokens.colors.playButtonFill, surface)
                assertTrue(
                    "Play disc contrast ${if (tokens.colors.isDark) "dark" else "light"} " +
                        "against $surface was $ratio:1 (need >= 3:1)",
                    ratio >= 3f,
                )
            }
        }
    }
}

private fun relativeLuminance(color: Color): Float {
    fun linear(channel: Float): Float = if (channel <= 0.04045f) channel / 12.92f else ((channel + 0.055f) / 1.055f).pow(2.4f)

    return 0.2126f * linear(color.red) + 0.7152f * linear(color.green) + 0.0722f * linear(color.blue)
}

private fun contrastRatio(
    first: Color,
    second: Color,
): Float {
    val a = relativeLuminance(first)
    val b = relativeLuminance(second)
    val lighter = maxOf(a, b)
    val darker = minOf(a, b)
    return (lighter + 0.05f) / (darker + 0.05f)
}

private data class TestHsl(
    val hue: Float,
    val saturation: Float,
    val lightness: Float,
)

private fun Color.toTestHsl(): TestHsl {
    val maximum = maxOf(red, green, blue)
    val minimum = minOf(red, green, blue)
    val delta = maximum - minimum
    val lightness = (maximum + minimum) / 2f
    if (delta == 0f) return TestHsl(0f, 0f, lightness)
    val saturation = delta / (1f - kotlin.math.abs(2f * lightness - 1f))
    val hue =
        when (maximum) {
            red -> 60f * (((green - blue) / delta) % 6f)
            green -> 60f * (((blue - red) / delta) + 2f)
            else -> 60f * (((red - green) / delta) + 4f)
        }.let { if (it < 0f) it + 360f else it }
    return TestHsl(hue, saturation, lightness)
}
