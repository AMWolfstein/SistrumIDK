package com.amwolfstein.sistrum.ui.theme

/**
 * Mornye mobile online-Artist layout dimensions in Mornye Flutter logical
 * pixels, mapped 1:1 to Compose dp and sp (audit section 2.8). Values are
 * plain Kotlin floats to keep the calculations pure and unit-testable; append
 * .dp or .sp at the Compose call site.
 *
 * Source: Mornye-main/lib/utils/adaptive_layout.dart:253-263, 365-391;
 * mornye_artist_header.dart:301-630; artist_screen_widgets.dart:119-238,
 * 848-1165, 1247-1595; artist_featured_album_card.dart:77-160;
 * artist_albums_page.dart:188-300. Appearance (radii, colours, typography)
 * comes from DetailTokens instead.
 */
object ArtistDimensions {
    const val responsiveBaselineDp = 390f
    const val responsiveScaleMin = 0.82f
    const val responsiveScaleMax = 1.08f
    const val albumTileScaleMin = 0.82f
    const val albumTileScaleMax = 1.05f
    const val albumTileBaseDp = 140f
    const val albumTileTextScaleFactor = 0.12f
    const val albumSectionExtraDp = 64f
    const val albumSectionTextScaleFactor = 14f
    const val effectiveTextScaleMin = 1f
    const val effectiveTextScaleMax = 1.4f

    const val pageMarginMobileDp = 20f
    const val pageMarginExpandedDesktopDp = 24f
    const val headerHorizontalPaddingDp = 20f
    const val headerBottomPaddingDp = 32f
    const val headerTextHorizontalInsetDp = 48f
    const val headerArtworkRatio = 0.76f
    const val headerArtworkMinHeightDp = 240f
    const val headerArtworkMaxHeightDp = 340f
    const val headerActionsTopGapDp = 16f
    const val actionRowHeightDp = 74f
    const val actionRowSpacingDp = 24f
    const val actionSideButtonSizeDp = 50f
    const val actionCenterButtonSizeDp = 74f
    const val actionSideIconSizeDp = 24f
    const val actionCenterIconSizeDp = 34f

    /** Literal used by Mornye's header content-height formula (not a rendered spacer). */
    const val headerActionBlockBudgetDp = 94f
    const val headerActionsRenderedHeightDp = headerActionsTopGapDp + actionRowHeightDp

    const val sectionHeadingStartDp = 16f
    const val sectionHeadingEndDp = 16f
    const val sectionHeadingTopDp = 24f
    const val sectionHeadingBottomDp = 12f

    const val tracksPerPage = 5
    const val trackRowHeightDp = 64f
    const val popularPagerHeightDp = 320f
    const val trackRowStartPaddingDp = 20f
    const val trackRowTopPaddingDp = 8f
    const val trackRowEndPaddingDp = 10f
    const val trackRowBottomPaddingDp = 8f
    const val trackArtworkSizeDp = 48f
    const val trackArtworkTextGapDp = 12f
    const val trackRowDividerInsetStartDp = 80f
    const val trackRowDividerInsetEndDp = 20f
    const val trackRowDividerThicknessDp = 0.5f
    const val pagerDotTopPaddingDp = 8f
    const val pagerDotHorizontalMarginDp = 3f
    const val pagerDotActiveSizeDp = 8f
    const val pagerDotInactiveSizeDp = 6f

    const val featuredCardPaddingStartDp = 20f
    const val featuredCardPaddingTopDp = 28f
    const val featuredCardPaddingEndDp = 20f
    const val featuredCardPaddingBottomDp = 0f
    const val featuredCardInnerPaddingDp = 12f
    const val featuredCardCoverSizeDp = 96f
    const val featuredCardCoverTextGapDp = 12f
    const val featuredCardTrailingGapDp = 12f
    const val featuredCardLineGapDp = 2f
    const val featuredCardTitleMaxLines = 2

    const val albumShelfListPaddingDp = 12f
    const val albumCardHorizontalMarginDp = 4f
    const val albumCoverCaptionGapDp = 8f
    const val albumCaptionLineGapDp = 2f
    const val albumTitleMaxLines = 2
    const val albumMetadataMaxLines = 1

    fun shortestSideDp(
        widthDp: Float,
        heightDp: Float,
    ): Float = minOf(widthDp, heightDp)

    fun responsiveScale(
        shortestSideDp: Float,
        minScale: Float = responsiveScaleMin,
        maxScale: Float = responsiveScaleMax,
    ): Float = (shortestSideDp / responsiveBaselineDp).coerceIn(minScale, maxScale)

    fun effectiveTextScale(textScale: Float): Float = textScale.coerceIn(effectiveTextScaleMin, effectiveTextScaleMax)

    fun pageMarginDp(expandedDesktop: Boolean): Float = if (expandedDesktop) pageMarginExpandedDesktopDp else pageMarginMobileDp

    fun headerArtworkHeightDp(availableWidthDp: Float): Float =
        (availableWidthDp * headerArtworkRatio).coerceIn(headerArtworkMinHeightDp, headerArtworkMaxHeightDp)

    fun headerTextWidthDp(availableWidthDp: Float): Float = (availableWidthDp - headerTextHorizontalInsetDp).coerceAtLeast(0f)

    fun headerContentHeightDp(
        identityHeightDp: Float,
        hasActions: Boolean,
    ): Float = identityHeightDp + (if (hasActions) headerActionBlockBudgetDp else 0f) + headerBottomPaddingDp

    fun headerExpandedHeightDp(
        availableWidthDp: Float,
        identityHeightDp: Float,
        hasActions: Boolean,
    ): Float = headerArtworkHeightDp(availableWidthDp) + headerContentHeightDp(identityHeightDp, hasActions)

    fun albumTileSizeDp(
        shortestSideDp: Float,
        textScale: Float,
    ): Float {
        val scale = responsiveScale(shortestSideDp, albumTileScaleMin, albumTileScaleMax)
        val effectiveText = effectiveTextScale(textScale)
        return albumTileBaseDp * scale * (1f + (effectiveText - 1f) * albumTileTextScaleFactor)
    }

    fun albumSectionHeightDp(
        shortestSideDp: Float,
        textScale: Float,
    ): Float {
        val effectiveText = effectiveTextScale(textScale)
        return albumTileSizeDp(shortestSideDp, textScale) +
            albumSectionExtraDp +
            (effectiveText - 1f) * albumSectionTextScaleFactor
    }

    fun albumCardPitchDp(
        shortestSideDp: Float,
        textScale: Float,
    ): Float = albumTileSizeDp(shortestSideDp, textScale) + albumCardHorizontalMarginDp * 2f

    fun albumShelfOverflows(
        albumCount: Int,
        availableWidthDp: Float,
        shortestSideDp: Float,
        textScale: Float,
    ): Boolean {
        val contentWidth = albumCount * albumCardPitchDp(shortestSideDp, textScale) + albumShelfListPaddingDp * 2f
        return contentWidth > availableWidthDp
    }
}
