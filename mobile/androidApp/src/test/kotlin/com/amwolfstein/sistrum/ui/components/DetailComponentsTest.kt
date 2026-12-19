package com.amwolfstein.sistrum.ui.components

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.amwolfstein.sistrum.settings.ThemeMode
import com.amwolfstein.sistrum.ui.theme.SistrumTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, manifest = Config.NONE, qualifiers = "w411dp-h891dp")
class DetailComponentsTest {
    @get:Rule val compose = createComposeRule()

    private fun setContent(
        darkTheme: Boolean = true,
        content: @androidx.compose.runtime.Composable () -> Unit,
    ) {
        compose.setContent {
            SistrumTheme(themeMode = if (darkTheme) ThemeMode.Dark else ThemeMode.Light) {
                content()
            }
        }
    }

    @Test
    fun `section header shows title and optional show all action`() {
        var clicks = 0
        setContent {
            DetailSectionHeader(title = "Albums", onShowAll = { clicks++ }, showAllLabel = "Show all")
        }
        compose.onNodeWithText("Albums").assertIsDisplayed()
        compose.onNodeWithText("Show all").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(1, clicks) }
    }

    @Test
    fun `section header omits show all without a callback`() {
        setContent {
            DetailSectionHeader(title = "Top songs")
        }
        compose.onNodeWithText("Top songs").assertIsDisplayed()
        compose.onNodeWithText("Show all").assertDoesNotExist()
    }

    @Test
    fun `glass controls use Mornye sizes and invoke callbacks`() {
        var back = 0
        var shuffle = 0
        var play = 0
        setContent {
            Column {
                DetailBackButton(onClick = { back++ }, contentDescription = "Back")
                DetailActionRow(
                    onShuffle = { shuffle++ },
                    onPlay = { play++ },
                    hazeState = null,
                )
            }
        }
        compose
            .onNodeWithContentDescription("Back")
            .assertIsDisplayed()
            .assertWidthIsEqualTo(44.dp)
            .assertHeightIsEqualTo(44.dp)
            .performClick()
        compose
            .onNodeWithContentDescription("Shuffle")
            .assertIsDisplayed()
            .assertWidthIsEqualTo(50.dp)
            .assertHeightIsEqualTo(50.dp)
            .performClick()
        compose
            .onNodeWithContentDescription("Play")
            .assertIsDisplayed()
            .assertWidthIsEqualTo(74.dp)
            .assertHeightIsEqualTo(74.dp)
            .performClick()
        compose.runOnIdle {
            assertEquals(1, back)
            assertEquals(1, shuffle)
            assertEquals(1, play)
        }
    }

    @Test
    fun `glass controls and play remain clickable in light mode`() {
        var back = 0
        var shuffle = 0
        var play = 0
        setContent(darkTheme = false) {
            Column {
                DetailBackButton(onClick = { back++ }, contentDescription = "Back")
                DetailActionRow(
                    onShuffle = { shuffle++ },
                    onPlay = { play++ },
                    hazeState = null,
                )
            }
        }
        compose
            .onNodeWithContentDescription("Back")
            .assertIsDisplayed()
            .assertWidthIsEqualTo(44.dp)
            .assertHeightIsEqualTo(44.dp)
            .performClick()
        compose
            .onNodeWithContentDescription("Shuffle")
            .assertIsDisplayed()
            .assertWidthIsEqualTo(50.dp)
            .assertHeightIsEqualTo(50.dp)
            .performClick()
        compose
            .onNodeWithContentDescription("Play")
            .assertIsDisplayed()
            .assertWidthIsEqualTo(74.dp)
            .assertHeightIsEqualTo(74.dp)
            .performClick()
        compose.runOnIdle {
            assertEquals(1, back)
            assertEquals(1, shuffle)
            assertEquals(1, play)
        }
    }

    @Test
    fun `featured album card shows metadata and invokes click and long click`() {
        var clicks = 0
        var longClicks = 0
        setContent {
            DetailFeaturedAlbumCard(
                title = "Mesh Hatkarar",
                metadata = "Album · 2026",
                subtitle = "Recent Album",
                artworkPath = null,
                onClick = { clicks++ },
                onLongClick = { longClicks++ },
                hazeState = null,
            )
        }
        compose.onNodeWithText("Mesh Hatkarar").assertIsDisplayed()
        compose.onNodeWithText("Album · 2026").assertIsDisplayed()
        compose.onNodeWithText("Recent Album").assertIsDisplayed()
        compose.onNodeWithText("Mesh Hatkarar").performClick()
        compose.onNodeWithText("Mesh Hatkarar").performTouchInput { longClick() }
        compose.runOnIdle {
            assertEquals(1, clicks)
            assertEquals(1, longClicks)
        }
    }

    @Test
    fun `track row exposes click long click and overflow hooks`() {
        var clicks = 0
        var longClicks = 0
        var moreClicks = 0
        setContent {
            DetailTrackRow(
                title = "180 Darga",
                artist = "Tamer Hosny",
                artworkPath = null,
                onClick = { clicks++ },
                onLongClick = { longClicks++ },
                onMoreClick = { moreClicks++ },
                moreContentDescription = "Track options",
            )
        }
        compose.onNodeWithText("180 Darga").assertIsDisplayed()
        compose.onNodeWithText("Tamer Hosny").assertIsDisplayed()
        compose.onNodeWithText("180 Darga").performClick()
        compose.onNodeWithText("180 Darga").performTouchInput { longClick() }
        compose.onNodeWithContentDescription("Track options").performClick()
        compose.runOnIdle {
            assertEquals(1, clicks)
            assertEquals(1, longClicks)
            assertEquals(1, moreClicks)
        }
    }

    @Test
    fun `album and artist shelf cards show captions and invoke click hooks`() {
        var albumClicks = 0
        var artistClicks = 0
        setContent {
            Column {
                DetailAlbumCard(
                    title = "Mesh Hatkarar",
                    subtitle = "Album · 2026",
                    artworkPath = null,
                    shortestSideDp = 390f,
                    onClick = { albumClicks++ },
                )
                DetailArtistCard(
                    name = "Amal Maher",
                    subtitle = "3 tracks",
                    artworkPath = null,
                    shortestSideDp = 390f,
                    onClick = { artistClicks++ },
                )
            }
        }
        compose.onNodeWithText("Mesh Hatkarar").assertIsDisplayed().performClick()
        compose.onNodeWithText("Album · 2026").assertIsDisplayed()
        compose.onNodeWithText("Amal Maher").assertIsDisplayed().performClick()
        compose.onNodeWithText("3 tracks").assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(1, albumClicks)
            assertEquals(1, artistClicks)
        }
    }

    @Test
    fun `artwork header shows artist name and subtitle`() {
        setContent {
            DetailArtworkHeader(
                artistName = "Tamer Hosny",
                artworkPath = null,
                hazeState = null,
                subtitle = "2 albums · 10 tracks",
            )
        }
        compose.onNodeWithText("Tamer Hosny").assertIsDisplayed()
        compose.onNodeWithText("2 albums · 10 tracks").assertIsDisplayed()
    }

    @Test
    fun `motion tokens keep short entrance and press feedback values`() {
        assertTrue(DetailMotionTokens.standardDurationMillis in 1..400)
        assertTrue(DetailMotionTokens.fastDurationMillis in 1..DetailMotionTokens.standardDurationMillis)
        assertTrue(DetailMotionTokens.entranceOffsetDp > 0f)
        assertTrue(DetailMotionTokens.pressedScale in 0.8f..1f)
    }
}
