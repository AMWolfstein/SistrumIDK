package com.amwolfstein.sistrum.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import kotlin.math.abs

/**
 * Colours derived from artwork, transferred from BitChord's ArtworkPalette
 * (sharedUi ArtworkPalette.kt:326-415). Values are theme-aware: the same
 * artwork seed yields a dark page or a light wash of the same hue.
 */
@Immutable
data class ArtworkPalette(
    val background: Color,
    val wash: Color,
    val elevated: Color,
    val accent: Color,
    val onBackground: Color,
    val onBackgroundVariant: Color,
    val divider: Color,
) {
    companion object {
        private const val CHROMATIC_SATURATION_THRESHOLD = 0.12f

        /** Builds the dark or light palette from three artwork seed colours. */
        fun fromSeed(
            dominant: Color,
            vibrant: Color,
            edge: Color,
            dark: Boolean,
        ): ArtworkPalette =
            if (dark) {
                ArtworkPalette(
                    background =
                        dominant.withHsl(
                            saturation = { adaptedSaturation(it, minimum = 0.20f, maximum = 0.62f) },
                            lightness = { 0.13f },
                        ),
                    wash =
                        edge.withHsl(
                            saturation = { adaptedSaturation(it, minimum = 0.18f, maximum = 0.58f) },
                            lightness = { it.coerceIn(0.14f, 0.24f) },
                        ),
                    elevated =
                        dominant.withHsl(
                            saturation = { adaptedSaturation(it, minimum = 0.20f, maximum = 0.62f) },
                            lightness = { 0.22f },
                        ),
                    accent =
                        vibrant.withHsl(
                            saturation = { adaptedSaturation(it, minimum = 0.55f, maximum = 1f) },
                            lightness = { it.coerceIn(0.62f, 0.78f) },
                        ),
                    onBackground = Color.White,
                    onBackgroundVariant =
                        dominant.withHsl(
                            saturation = { adaptedSaturation(it, minimum = 0.22f, maximum = 0.50f) },
                            lightness = { 0.80f },
                        ),
                    divider = Color.White.copy(alpha = 0.12f),
                )
            } else {
                ArtworkPalette(
                    background =
                        dominant.withHsl(
                            saturation = { adaptedSaturation(it, minimum = 0.14f, maximum = 0.50f) },
                            lightness = { 0.91f },
                        ),
                    wash =
                        edge.withHsl(
                            saturation = { adaptedSaturation(it, minimum = 0.12f, maximum = 0.46f) },
                            lightness = { it.coerceIn(0.78f, 0.90f) },
                        ),
                    elevated =
                        dominant.withHsl(
                            saturation = { adaptedSaturation(it, minimum = 0.14f, maximum = 0.50f) },
                            lightness = { 0.83f },
                        ),
                    accent =
                        vibrant.withHsl(
                            saturation = { adaptedSaturation(it, minimum = 0.55f, maximum = 1f) },
                            lightness = { it.coerceIn(0.30f, 0.44f) },
                        ),
                    onBackground = Color.Black,
                    onBackgroundVariant =
                        dominant.withHsl(
                            saturation = { adaptedSaturation(it, minimum = 0.22f, maximum = 0.55f) },
                            lightness = { 0.34f },
                        ),
                    divider = Color.Black.copy(alpha = 0.10f),
                )
            }

        /** Fallback palette used until artwork colours are extracted. */
        fun fallback(colors: DetailColors): ArtworkPalette =
            ArtworkPalette(
                background = colors.background,
                wash = colors.background,
                elevated = colors.surfaceVariant,
                accent = colors.primary,
                onBackground = colors.onBackground,
                onBackgroundVariant = colors.onSurfaceVariant,
                divider = colors.outline,
            )

        internal fun adaptedSaturation(
            source: Float,
            minimum: Float,
            maximum: Float,
        ): Float {
            val saturation = source.coerceIn(0f, 1f)
            return if (saturation < CHROMATIC_SATURATION_THRESHOLD) {
                saturation
            } else {
                saturation.coerceIn(minimum, maximum)
            }
        }
    }
}

/** BitChord semantic colours needed by the Artist screen. */
@Immutable
data class DetailColors(
    val isDark: Boolean,
    val primary: Color,
    val onPrimary: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val accentRed: Color,
    val glassTint: Color,
    val glassHairline: Color,
    val glassButtonFill: Color,
    /** Fill for glass circular controls; visible on the default Light and Dark pages. */
    val glassControlFill: Color,
    /** Hairline for glass circular controls; stronger than the white veil on Light. */
    val glassControlStroke: Color,
    /** Opaque Play disc behind the punched-out triangle; black on Light, white on Dark. */
    val playButtonFill: Color,
    val coverHairline: Color,
    val secondaryText: Color,
) {
    companion object {
        val AccentRed = Color(0xFFFA2D48)

        val Light =
            DetailColors(
                isDark = false,
                primary = Color.Black,
                onPrimary = Color.White,
                background = Color.White,
                onBackground = Color.Black,
                surface = Color(0xFFF7F7F9),
                onSurface = Color.Black,
                surfaceVariant = Color(0xFFF2F2F7),
                onSurfaceVariant = Color(0xFF6E6E73),
                outline = Color(0xFFE5E5EA),
                accentRed = AccentRed,
                glassTint = Color(0xFFFAFAFA).copy(alpha = 0.4f),
                glassHairline = Color.White.copy(alpha = 0.10f),
                glassButtonFill = Color.White.copy(alpha = 0.07f),
                glassControlFill = Color(0xFF6E6E73).copy(alpha = 0.12f),
                glassControlStroke = Color(0xFF6E6E73).copy(alpha = 0.55f),
                playButtonFill = Color.Black,
                coverHairline = Color.White.copy(alpha = 0.215f),
                secondaryText = Color.Black.copy(alpha = 0.55f),
            )

        val Dark =
            DetailColors(
                isDark = true,
                primary = Color.White,
                onPrimary = Color.Black,
                background = Color.Black,
                onBackground = Color.White,
                surface = Color(0xFF0D0D0F),
                onSurface = Color.White,
                surfaceVariant = Color(0xFF1C1C1E),
                onSurfaceVariant = Color(0xFF8E8E93),
                outline = Color(0xFF2C2C2E),
                accentRed = AccentRed,
                glassTint = Color(0xFF121212).copy(alpha = 0.4f),
                glassHairline = Color.White.copy(alpha = 0.10f),
                glassButtonFill = Color.White.copy(alpha = 0.07f),
                glassControlFill = Color.White.copy(alpha = 0.07f),
                glassControlStroke = Color.White.copy(alpha = 0.10f),
                playButtonFill = Color.White,
                coverHairline = Color.White.copy(alpha = 0.215f),
                secondaryText = Color.White.copy(alpha = 0.55f),
            )

        fun forDarkTheme(darkTheme: Boolean): DetailColors = if (darkTheme) Dark else Light
    }
}

private data class Hsl(
    val hue: Float,
    val saturation: Float,
    val lightness: Float,
)

private fun Color.withHsl(
    saturation: (Float) -> Float = { it },
    lightness: (Float) -> Float = { it },
): Color {
    val hsl = toHsl()
    return hslToColor(
        Hsl(
            hue = hsl.hue,
            saturation = saturation(hsl.saturation).coerceIn(0f, 1f),
            lightness = lightness(hsl.lightness).coerceIn(0f, 1f),
        ),
    )
}

private fun Color.toHsl(): Hsl {
    val r = red
    val g = green
    val b = blue
    val maximum = maxOf(r, g, b)
    val minimum = minOf(r, g, b)
    val delta = maximum - minimum
    val lightness = (maximum + minimum) / 2f
    if (delta == 0f) return Hsl(hue = 0f, saturation = 0f, lightness = lightness)
    val saturation = (delta / (1f - abs(2f * lightness - 1f))).coerceIn(0f, 1f)
    val hue =
        when (maximum) {
            r -> 60f * (((g - b) / delta) % 6f)
            g -> 60f * (((b - r) / delta) + 2f)
            else -> 60f * (((r - g) / delta) + 4f)
        }.let { if (it < 0f) it + 360f else it }
    return Hsl(hue = hue, saturation = saturation, lightness = lightness)
}

private fun hslToColor(hsl: Hsl): Color {
    val h = ((hsl.hue % 360f) + 360f) % 360f
    val s = hsl.saturation.coerceIn(0f, 1f)
    val l = hsl.lightness.coerceIn(0f, 1f)
    val c = (1f - abs(2f * l - 1f)) * s
    val x = c * (1f - abs(((h / 60f) % 2f) - 1f))
    val m = l - c / 2f
    val (r, g, b) =
        when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
    return Color(
        red = (r + m).coerceIn(0f, 1f),
        green = (g + m).coerceIn(0f, 1f),
        blue = (b + m).coerceIn(0f, 1f),
        alpha = 1f,
    )
}
