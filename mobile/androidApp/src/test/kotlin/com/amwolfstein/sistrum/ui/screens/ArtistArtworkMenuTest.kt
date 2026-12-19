package com.amwolfstein.sistrum.ui.screens

import android.app.Application
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.amwolfstein.sistrum.library.model.LibraryArtist
import com.amwolfstein.sistrum.library.model.LibraryTrack
import com.amwolfstein.sistrum.settings.ThemeMode
import com.amwolfstein.sistrum.ui.components.AnchoredPopupMenuHost
import com.amwolfstein.sistrum.ui.theme.SistrumTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, manifest = Config.NONE, qualifiers = "w900dp-h1600dp")
class ArtistArtworkMenuTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun editArtistArtworkMovesIntoTheArtistOverflowMenu() {
        var opened = false
        compose.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) {
                AnchoredPopupMenuHost(hazeState = null) {
                    ArtistDetailsContent(
                        uiState =
                            ArtistDetailsUiState(
                                artist = LibraryArtist("artist", "Muse"),
                                allArtists = listOf(LibraryArtist("artist", "Muse")),
                                tracks = listOf(LibraryTrack("first", "First", "Muse")),
                            ),
                        listState = rememberLazyListState(),
                        onEditArtwork = { opened = true },
                    )
                }
            }
        }

        compose.onNodeWithTag("artistArtwork.edit").assertDoesNotExist()
        compose.onNodeWithContentDescription("Artist options").performClick()
        compose.onNodeWithText("Play next").assertIsDisplayed()
        compose.onNodeWithTag("artistArtwork.edit").assertIsDisplayed()
        compose.onNodeWithTag("artistArtwork.edit").performClick()
        assertTrue(opened)
        compose.onNodeWithTag("artistArtwork.edit").assertDoesNotExist()
    }

    @Test
    fun syncOnlyArtistDoesNotOfferArtworkEditingInTheMenu() {
        compose.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) {
                AnchoredPopupMenuHost(hazeState = null) {
                    ArtistDetailsContent(
                        uiState =
                            ArtistDetailsUiState(
                                artist = LibraryArtist("artist", "Muse"),
                            ),
                        listState = rememberLazyListState(),
                    )
                }
            }
        }

        compose.onNodeWithContentDescription("Artist options").performClick()
        compose.onNodeWithText("Play next").assertIsDisplayed()
        compose.onNodeWithTag("artistArtwork.edit").assertDoesNotExist()
    }

    @Test
    fun lightArtistActionsAndExpandedSongsUseTheExistingCallbacks() {
        val actions = mutableListOf<String>()
        val artist = LibraryArtist("a", "Singer")
        val tracks = List(6) { LibraryTrack("$it", "Song $it", artist.name) }
        compose.setContent {
            SistrumTheme(themeMode = ThemeMode.Light) {
                AnchoredPopupMenuHost(hazeState = null) {
                    ArtistDetailsContent(
                        uiState = ArtistDetailsUiState(artist, tracks = tracks, allArtists = listOf(artist)),
                        listState = rememberLazyListState(),
                        onBack = { actions += "back" },
                        onShuffle = { actions += "shuffle" },
                        onPlay = { actions += "play" },
                        onTrackClick = { actions += it },
                    )
                }
            }
        }
        compose.onNodeWithContentDescription("Shuffle").performClick()
        compose.onNodeWithContentDescription("Play").performClick()
        compose.onNodeWithText("Featured on").assertDoesNotExist()
        compose.onNodeWithText("Fans might also like").assertDoesNotExist()
        compose.onNodeWithText("Song 5").assertDoesNotExist()
        compose.onNodeWithText("Show all").performClick()
        compose.onNodeWithText("Song 5").performClick()
        compose.onNodeWithContentDescription("Go back").performClick()
        compose.runOnIdle { org.junit.Assert.assertEquals(listOf("shuffle", "play", "5", "back"), actions) }
    }
}
