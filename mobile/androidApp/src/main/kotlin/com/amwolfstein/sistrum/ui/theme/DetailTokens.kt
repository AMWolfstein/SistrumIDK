package com.amwolfstein.sistrum.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Shared M004 BitChord-derived appearance tokens. Additive: existing screens
 * keep using [LocalSistrumColors]; the new Artist screen consumes this set.
 */
@Immutable
data class DetailTokens(
    val colors: DetailColors,
    val artworkPalette: ArtworkPalette,
    val typography: Typography = DetailTypography,
    val shapes: DetailShapes = DetailShapes,
    val icons: DetailIcons = DetailIcons,
) {
    companion object {
        val Light =
            DetailTokens(
                colors = DetailColors.Light,
                artworkPalette = ArtworkPalette.fallback(DetailColors.Light),
            )

        val Dark =
            DetailTokens(
                colors = DetailColors.Dark,
                artworkPalette = ArtworkPalette.fallback(DetailColors.Dark),
            )

        fun forDarkTheme(darkTheme: Boolean): DetailTokens = if (darkTheme) Dark else Light
    }
}

/** Follows [SistrumTheme]'s resolved dark/light state; defaults to light outside the theme. */
val LocalDetailTokens = staticCompositionLocalOf { DetailTokens.Light }
