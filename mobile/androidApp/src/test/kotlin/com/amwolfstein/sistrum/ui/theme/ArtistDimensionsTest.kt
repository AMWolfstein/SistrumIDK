package com.amwolfstein.sistrum.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArtistDimensionsTest {
    @Test
    fun `responsive scale uses 390 baseline and clamps to Mornye range`() {
        assertEquals(0.82f, ArtistDimensions.responsiveScale(300f), 0.0001f)
        assertEquals(0.82f, ArtistDimensions.responsiveScale(390f * 0.82f), 0.0001f)
        assertEquals(1f, ArtistDimensions.responsiveScale(390f), 0.0001f)
        assertEquals(420f / 390f, ArtistDimensions.responsiveScale(420f), 0.0001f)
        assertEquals(1.08f, ArtistDimensions.responsiveScale(600f), 0.0001f)
        assertEquals(720f, ArtistDimensions.shortestSideDp(1080f, 720f))
        assertEquals(600f, ArtistDimensions.shortestSideDp(600f, 1080f))
    }

    @Test
    fun `effective text scale clamps to 1 and 1_4`() {
        assertEquals(1f, ArtistDimensions.effectiveTextScale(0.8f), 0.0001f)
        assertEquals(1.2f, ArtistDimensions.effectiveTextScale(1.2f), 0.0001f)
        assertEquals(1.4f, ArtistDimensions.effectiveTextScale(2f), 0.0001f)
    }

    @Test
    fun `header artwork uses 0_76 ratio with 240 to 340 dp clamp`() {
        assertEquals(240f, ArtistDimensions.headerArtworkHeightDp(300f), 0.0001f)
        assertEquals(296.4f, ArtistDimensions.headerArtworkHeightDp(390f), 0.0001f)
        assertEquals(340f, ArtistDimensions.headerArtworkHeightDp(500f), 0.0001f)
        assertEquals(0.76f, ArtistDimensions.headerArtworkRatio, 0.0001f)
        assertEquals(240f, ArtistDimensions.headerArtworkMinHeightDp, 0.0001f)
        assertEquals(340f, ArtistDimensions.headerArtworkMaxHeightDp, 0.0001f)
    }

    @Test
    fun `header text width and margins follow Mornye mobile layout`() {
        assertEquals(342f, ArtistDimensions.headerTextWidthDp(390f), 0.0001f)
        assertEquals(272f, ArtistDimensions.headerTextWidthDp(320f), 0.0001f)
        assertEquals(0f, ArtistDimensions.headerTextWidthDp(20f), 0.0001f)
        assertEquals(20f, ArtistDimensions.pageMarginDp(false), 0.0001f)
        assertEquals(24f, ArtistDimensions.pageMarginDp(true), 0.0001f)
        assertEquals(20f, ArtistDimensions.headerHorizontalPaddingDp, 0.0001f)
        assertEquals(32f, ArtistDimensions.headerBottomPaddingDp, 0.0001f)
    }

    @Test
    fun `action row keeps Mornye 50 74 24 geometry and 16 plus 74 rendered block`() {
        assertEquals(50f, ArtistDimensions.actionSideButtonSizeDp, 0.0001f)
        assertEquals(74f, ArtistDimensions.actionCenterButtonSizeDp, 0.0001f)
        assertEquals(74f, ArtistDimensions.actionRowHeightDp, 0.0001f)
        assertEquals(24f, ArtistDimensions.actionRowSpacingDp, 0.0001f)
        assertEquals(24f, ArtistDimensions.actionSideIconSizeDp, 0.0001f)
        assertEquals(34f, ArtistDimensions.actionCenterIconSizeDp, 0.0001f)
        assertEquals(16f, ArtistDimensions.headerActionsTopGapDp, 0.0001f)
        assertEquals(90f, ArtistDimensions.headerActionsRenderedHeightDp, 0.0001f)
        assertEquals(94f, ArtistDimensions.headerActionBlockBudgetDp, 0.0001f)
    }

    @Test
    fun `header height formula uses 94 budget while rendered actions stay 90`() {
        assertEquals(112f, ArtistDimensions.headerContentHeightDp(identityHeightDp = 80f, hasActions = false), 0.0001f)
        assertEquals(206f, ArtistDimensions.headerContentHeightDp(identityHeightDp = 80f, hasActions = true), 0.0001f)
        assertEquals(
            502.4f,
            ArtistDimensions.headerExpandedHeightDp(availableWidthDp = 390f, identityHeightDp = 80f, hasActions = true),
            0.0001f,
        )
        assertEquals(
            408.4f,
            ArtistDimensions.headerExpandedHeightDp(availableWidthDp = 390f, identityHeightDp = 80f, hasActions = false),
            0.0001f,
        )
    }

    @Test
    fun `section heading and track row rhythm match Mornye source`() {
        assertEquals(16f, ArtistDimensions.sectionHeadingStartDp, 0.0001f)
        assertEquals(16f, ArtistDimensions.sectionHeadingEndDp, 0.0001f)
        assertEquals(24f, ArtistDimensions.sectionHeadingTopDp, 0.0001f)
        assertEquals(12f, ArtistDimensions.sectionHeadingBottomDp, 0.0001f)

        assertEquals(5, ArtistDimensions.tracksPerPage)
        assertEquals(64f, ArtistDimensions.trackRowHeightDp, 0.0001f)
        assertEquals(320f, ArtistDimensions.popularPagerHeightDp, 0.0001f)
        assertEquals(20f, ArtistDimensions.trackRowStartPaddingDp, 0.0001f)
        assertEquals(8f, ArtistDimensions.trackRowTopPaddingDp, 0.0001f)
        assertEquals(10f, ArtistDimensions.trackRowEndPaddingDp, 0.0001f)
        assertEquals(8f, ArtistDimensions.trackRowBottomPaddingDp, 0.0001f)
        assertEquals(48f, ArtistDimensions.trackArtworkSizeDp, 0.0001f)
        assertEquals(12f, ArtistDimensions.trackArtworkTextGapDp, 0.0001f)
        assertEquals(80f, ArtistDimensions.trackRowDividerInsetStartDp, 0.0001f)
        assertEquals(20f, ArtistDimensions.trackRowDividerInsetEndDp, 0.0001f)
        assertEquals(0.5f, ArtistDimensions.trackRowDividerThicknessDp, 0.0001f)
        assertEquals(8f, ArtistDimensions.pagerDotTopPaddingDp, 0.0001f)
        assertEquals(3f, ArtistDimensions.pagerDotHorizontalMarginDp, 0.0001f)
        assertEquals(8f, ArtistDimensions.pagerDotActiveSizeDp, 0.0001f)
        assertEquals(6f, ArtistDimensions.pagerDotInactiveSizeDp, 0.0001f)
    }

    @Test
    fun `featured card uses Mornye 20 28 20 0 padding and 96 cover`() {
        assertEquals(20f, ArtistDimensions.featuredCardPaddingStartDp, 0.0001f)
        assertEquals(28f, ArtistDimensions.featuredCardPaddingTopDp, 0.0001f)
        assertEquals(20f, ArtistDimensions.featuredCardPaddingEndDp, 0.0001f)
        assertEquals(0f, ArtistDimensions.featuredCardPaddingBottomDp, 0.0001f)
        assertEquals(12f, ArtistDimensions.featuredCardInnerPaddingDp, 0.0001f)
        assertEquals(96f, ArtistDimensions.featuredCardCoverSizeDp, 0.0001f)
        assertEquals(12f, ArtistDimensions.featuredCardCoverTextGapDp, 0.0001f)
        assertEquals(12f, ArtistDimensions.featuredCardTrailingGapDp, 0.0001f)
        assertEquals(2f, ArtistDimensions.featuredCardLineGapDp, 0.0001f)
        assertEquals(2, ArtistDimensions.featuredCardTitleMaxLines)
    }

    @Test
    fun `album tile and section height follow Mornye responsive formula`() {
        assertEquals(140f, ArtistDimensions.albumTileSizeDp(390f, 1f), 0.0001f)
        assertEquals(114.8f, ArtistDimensions.albumTileSizeDp(300f, 1f), 0.0001f)
        assertEquals(147f, ArtistDimensions.albumTileSizeDp(600f, 1f), 0.0001f)
        assertEquals(146.72f, ArtistDimensions.albumTileSizeDp(390f, 1.4f), 0.0001f)
        assertEquals(140f, ArtistDimensions.albumTileSizeDp(390f, 0.8f), 0.0001f)
        assertEquals(146.72f, ArtistDimensions.albumTileSizeDp(390f, 2f), 0.0001f)

        assertEquals(204f, ArtistDimensions.albumSectionHeightDp(390f, 1f), 0.0001f)
        assertEquals(216.32f, ArtistDimensions.albumSectionHeightDp(390f, 1.4f), 0.0001f)
        assertEquals(
            150.528f,
            ArtistDimensions.albumTileSizeDp(420f, 1.2f),
            0.001f,
        )
    }

    @Test
    fun `album shelf pitch and overflow use tile plus margins and list padding`() {
        assertEquals(12f, ArtistDimensions.albumShelfListPaddingDp, 0.0001f)
        assertEquals(4f, ArtistDimensions.albumCardHorizontalMarginDp, 0.0001f)
        assertEquals(8f, ArtistDimensions.albumCoverCaptionGapDp, 0.0001f)
        assertEquals(2f, ArtistDimensions.albumCaptionLineGapDp, 0.0001f)
        assertEquals(2, ArtistDimensions.albumTitleMaxLines)
        assertEquals(1, ArtistDimensions.albumMetadataMaxLines)
        assertEquals(148f, ArtistDimensions.albumCardPitchDp(390f, 1f), 0.0001f)

        assertTrue(ArtistDimensions.albumShelfOverflows(3, 400f, 390f, 1f))
        assertFalse(ArtistDimensions.albumShelfOverflows(2, 400f, 390f, 1f))
        assertFalse(ArtistDimensions.albumShelfOverflows(2, 320f, 390f, 1f))
        assertTrue(ArtistDimensions.albumShelfOverflows(2, 319f, 390f, 1f))
    }
}
