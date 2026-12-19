package com.amwolfstein.sistrum.ui.screens

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.amwolfstein.sistrum.library.model.LibraryAlbum
import com.amwolfstein.sistrum.library.model.LibraryArtist
import com.amwolfstein.sistrum.settings.ThemeMode
import com.amwolfstein.sistrum.ui.components.AnchoredPopupMenuHost
import com.amwolfstein.sistrum.ui.components.TrackContextBottomSheetRequest
import com.amwolfstein.sistrum.ui.theme.SistrumTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ArtistDetailsContentTest {
    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun displaysArtistSummaryAndOpensSelectedAlbum() {
        var selectedAlbumId: String? = null
        composeTestRule.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) {
                AnchoredPopupMenuHost(hazeState = null) {
                    ArtistDetailsContent(
                        uiState =
                            ArtistDetailsUiState(
                                artist = LibraryArtist("artist", "Muse"),
                                albums =
                                    listOf(
                                        LibraryAlbum("album", "Absolution", "Muse"),
                                        LibraryAlbum("album-2", "Origin of Symmetry", "Muse"),
                                    ),
                                tracks =
                                    List(3) { index ->
                                        com.amwolfstein.sistrum.library.model
                                            .LibraryTrack("$index", "Track $index", "Muse")
                                    },
                            ),
                        listState = rememberLazyListState(),
                        onAlbumClick = { selectedAlbumId = it.id },
                    )
                }
            }
        }

        composeTestRule.onAllNodesWithText("Muse").onFirst().assertExists()
        composeTestRule.onNodeWithText("2 albums · 3 tracks").assertExists()
        composeTestRule.onNodeWithTag("artist.detail").performScrollToNode(hasText("Recent album"))
        composeTestRule.onAllNodesWithText("Absolution").onFirst().performClick()
        composeTestRule.onNodeWithTag("artist.detail").performScrollToNode(hasTestTag("artist.albums"))
        composeTestRule.onAllNodes(hasText("Album") and hasAnyAncestor(hasTestTag("artist.albums"))).assertCountEquals(2)
        composeTestRule.onNodeWithText("Show all").performClick()
        composeTestRule.onNodeWithText("Show less").assertExists()
        assertEquals("album", selectedAlbumId)
    }

    @Test
    fun displaysUnavailableStateWhenArtistIsMissing() {
        composeTestRule.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) {
                AnchoredPopupMenuHost(hazeState = null) {
                    ArtistDetailsContent(ArtistDetailsUiState(), listState = rememberLazyListState())
                }
            }
        }

        composeTestRule.onNodeWithText("Artist unavailable").assertExists()
    }

    @Test
    fun doesNotDisplayAnAlbumDividerForOneAlbum() {
        composeTestRule.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) {
                AnchoredPopupMenuHost(hazeState = null) {
                    ArtistDetailsContent(
                        uiState =
                            ArtistDetailsUiState(
                                artist = LibraryArtist("artist", "Muse"),
                                albums = listOf(LibraryAlbum("album", "Absolution", "Muse")),
                            ),
                        listState = rememberLazyListState(),
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("artist.detail").performScrollToNode(hasTestTag("artist.albums"))
        composeTestRule.onAllNodes(hasText("Absolution") and hasAnyAncestor(hasTestTag("artist.albums"))).assertCountEquals(1)
        composeTestRule.onNodeWithTag("artist-detail-album-divider").assertDoesNotExist()
    }

    @Test
    fun artistMoreMenuUsesOrderedTracksForPlayNextAndPlaylist() {
        var nextIds: List<String>? = null
        var playlistIds: List<String>? = null
        var addOnly = false
        composeTestRule.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) {
                AnchoredPopupMenuHost(hazeState = null) {
                    ArtistDetailsContent(
                        uiState =
                            ArtistDetailsUiState(
                                artist = LibraryArtist("artist", "Muse"),
                                tracks =
                                    listOf(
                                        com.amwolfstein.sistrum.library.model
                                            .LibraryTrack("first", "First", "Muse"),
                                        com.amwolfstein.sistrum.library.model
                                            .LibraryTrack("second", "Second", "Muse"),
                                    ),
                            ),
                        listState = rememberLazyListState(),
                        onPlayNext = { nextIds = it },
                        onTrackContextBottomSheet = { request ->
                            val playlistRequest = request as TrackContextBottomSheetRequest.Playlist
                            playlistIds = playlistRequest.trackIds
                            addOnly = playlistRequest.addOnly
                        },
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("artist.detail").performScrollToNode(
            androidx.compose.ui.test
                .hasContentDescription("Artist options"),
        )
        composeTestRule.onNodeWithContentDescription("Artist options").performClick()
        composeTestRule.onNodeWithText("Play next").performClick()
        assertEquals(listOf("first", "second"), nextIds)

        composeTestRule.onNodeWithTag("artist.detail").performScrollToNode(
            androidx.compose.ui.test
                .hasContentDescription("Artist options"),
        )
        composeTestRule.onNodeWithContentDescription("Artist options").performClick()
        composeTestRule.onNodeWithText("Add to playlist").performClick()
        assertEquals(listOf("first", "second"), playlistIds)
        assertEquals(true, addOnly)
    }
}
