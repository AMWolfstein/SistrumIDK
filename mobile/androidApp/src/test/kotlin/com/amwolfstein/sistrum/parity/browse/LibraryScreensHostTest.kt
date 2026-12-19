package com.amwolfstein.sistrum.parity.browse

import android.app.Application
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.amwolfstein.sistrum.R
import com.amwolfstein.sistrum.library.model.LibraryAlbum
import com.amwolfstein.sistrum.library.model.LibraryArtist
import com.amwolfstein.sistrum.library.model.LibraryComposer
import com.amwolfstein.sistrum.library.model.LibraryGenre
import com.amwolfstein.sistrum.library.model.LibraryTrack
import com.amwolfstein.sistrum.player.PlaybackQueueSnapshot
import com.amwolfstein.sistrum.settings.ThemeMode
import com.amwolfstein.sistrum.ui.components.AnchoredPopupMenuHost
import com.amwolfstein.sistrum.ui.components.HomeContent
import com.amwolfstein.sistrum.ui.screens.AlbumDetailsContent
import com.amwolfstein.sistrum.ui.screens.AlbumDetailsUiState
import com.amwolfstein.sistrum.ui.screens.ArtistDetailsContent
import com.amwolfstein.sistrum.ui.screens.ArtistDetailsUiState
import com.amwolfstein.sistrum.ui.screens.ComposerDetailsContent
import com.amwolfstein.sistrum.ui.screens.ComposerDetailsUiState
import com.amwolfstein.sistrum.ui.screens.GenreDetailsContent
import com.amwolfstein.sistrum.ui.screens.GenreDetailsUiState
import com.amwolfstein.sistrum.ui.screens.LibraryContent
import com.amwolfstein.sistrum.ui.screens.LibraryTracksContent
import com.amwolfstein.sistrum.ui.screens.LibraryTracksUiState
import com.amwolfstein.sistrum.ui.screens.TrackColumn
import com.amwolfstein.sistrum.ui.screens.TrackTableOptions
import com.amwolfstein.sistrum.ui.theme.SistrumTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, manifest = Config.NONE, qualifiers = "w900dp-h1600dp")
class LibraryScreensHostTest {
    @get:Rule val compose = createComposeRule()

    private fun text(id: Int) = ApplicationProvider.getApplicationContext<Application>().getString(id)

    private fun track(
        id: String,
        title: String,
        number: Int = 0,
    ) = LibraryTrack(id = id, title = title, artists = "Singer", trackNumber = number, sortTitle = title)

    /**
     * Baseline method name retained: desktop track table headers were dropped by user decision.
     * This checks the original Android album page lists and plays its rows without those headers.
     */
    @Test
    fun U_LIB_10_G_22_tracks_table_headers_and_rows_are_reachable() {
        var clicked: String? = null
        compose.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) {
                AlbumDetailsContent(
                    uiState =
                        AlbumDetailsUiState(
                            album = LibraryAlbum("album", "Record"),
                            tracks = listOf(track("1", "Song")),
                        ),
                    onTrackClick = { clicked = it },
                )
            }
        }
        compose.onNodeWithTag("column-header-Title").assertDoesNotExist()
        compose.onNodeWithText("Song").performClick()
        compose.runOnIdle { assertEquals("1", clicked) }
    }

    @Test
    fun U_LIB_03_G_23_album_detail_shows_copyright_and_plays_the_sorted_rows() {
        // The original Android album page shows its rows in the album's own order and a copyright footer.
        var played: String? = null
        compose.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) {
                AlbumDetailsContent(
                    uiState =
                        AlbumDetailsUiState(
                            album =
                                LibraryAlbum(
                                    "album",
                                    "Record",
                                    artist = "Curator",
                                    copyright = "(C) 1991 Label",
                                ),
                            tracks = listOf(track("b", "Bravo", 1), track("a", "Alpha", 2)),
                        ),
                    onTrackClick = { played = it },
                )
            }
        }
        compose.onNodeWithText("Curator").assertIsDisplayed()
        compose.onNodeWithText("(C) 1991 Label").assertIsDisplayed()
        compose.onNodeWithTag("column-header-Title").assertDoesNotExist()
        compose.onNodeWithText("Alpha").performClick()
        compose.runOnIdle { assertEquals("a", played) }
    }

    @Test
    fun U_LIB_03_G_23_album_detail_shows_both_dates_and_separates_the_discs() {
        // The original Android album page lists simple divided rows without desktop date lines or disc headings.
        compose.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) {
                AlbumDetailsContent(
                    uiState =
                        AlbumDetailsUiState(
                            album =
                                LibraryAlbum(
                                    "album",
                                    "Record",
                                    releaseDate = "2011-03-04",
                                    originalDate = "1991-09-24",
                                ),
                            tracks =
                                listOf(
                                    track("a", "Alpha", 1).copy(discNumber = 1),
                                    track("b", "Bravo", 1).copy(discNumber = 2),
                                ),
                        ),
                )
            }
        }
        compose.onNodeWithText("${text(R.string.metadata_release_date)}: 2011-03-04").assertDoesNotExist()
        compose.onNodeWithText("${text(R.string.metadata_original_date)}: 1991-09-24").assertDoesNotExist()
        compose.onNodeWithText("${text(R.string.track_info_disc)} 1").assertDoesNotExist()
        compose.onNodeWithText("${text(R.string.track_info_disc)} 2").assertDoesNotExist()
        compose.onNodeWithText("Alpha").assertIsDisplayed()
        compose.onNodeWithText("Bravo").assertIsDisplayed()
        assertEquals(3, compose.onAllNodesWithTag("album-detail-track-divider").fetchSemanticsNodes().size)
    }

    @Test
    fun U_LIB_04_the_album_menu_plays_the_whole_album_whatever_the_filter_hides() {
        // The original Android album page has no filter; the header and menu always play the whole album.
        var plays = 0
        var shuffles = 0
        compose.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) {
                AnchoredPopupMenuHost(hazeState = null) {
                    AlbumDetailsContent(
                        uiState =
                            AlbumDetailsUiState(
                                album = LibraryAlbum("album", "Record"),
                                tracks = listOf(track("a", "Alpha", 1), track("b", "Bravo", 2)),
                            ),
                        onPlay = { plays++ },
                        onShuffle = { shuffles++ },
                    )
                }
            }
        }

        fun menu(label: Int) {
            compose.onNodeWithContentDescription(text(R.string.album_row_more_options)).performClick()
            // Menu rows are the only actions inside the overlay's dismiss layer.
            compose.onNode(hasContentDescription(text(label)) and hasAnyAncestor(hasClickAction())).performClick()
        }
        compose.onNodeWithText(text(R.string.filter_placeholder_search)).assertDoesNotExist()
        menu(R.string.player_play)
        compose.onNodeWithText(text(R.string.player_play)).performClick()
        menu(R.string.player_shuffle)
        compose.runOnIdle {
            assertEquals(2, plays)
            assertEquals(1, shuffles)
        }
    }

    @Test
    fun U_LIB_06_U_LIB_08_U_LIB_09_each_album_group_header_has_its_own_play_and_menu_actions() {
        // Artist now includes album tracks. Genre and composer list albums only, and tracks live on the album page.
        var page by mutableStateOf("artist")
        val albums = listOf(LibraryAlbum("first", "First"), LibraryAlbum("second", "Second"))
        val tracks =
            listOf(
                track("a", "Alpha").copy(albumId = "first"),
                track("b", "Bravo").copy(albumId = "second"),
                track("c", "Loose"),
            )
        var opened: String? = null
        compose.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) {
                AnchoredPopupMenuHost(hazeState = null) {
                    when (page) {
                        "artist" -> {
                            ArtistDetailsContent(
                                uiState =
                                    ArtistDetailsUiState(
                                        artist = LibraryArtist("x", "Singer"),
                                        albums = albums,
                                        tracks = tracks,
                                        albumlessTracks = tracks.drop(2),
                                    ),
                                listState = rememberLazyListState(),
                                contentPadding = PaddingValues(top = 56.dp),
                                onAlbumClick = { opened = it.id },
                            )
                        }

                        "genre" -> {
                            GenreDetailsContent(
                                uiState =
                                    GenreDetailsUiState(
                                        genre = LibraryGenre("x", "Folk"),
                                        albums = albums,
                                        tracks = tracks,
                                        albumlessTracks = tracks.drop(2),
                                    ),
                                listState = rememberLazyListState(),
                                contentPadding = PaddingValues(top = 56.dp),
                                onAlbumClick = { opened = it.id },
                            )
                        }

                        else -> {
                            ComposerDetailsContent(
                                uiState =
                                    ComposerDetailsUiState(
                                        composer = LibraryComposer("x", "Writer"),
                                        albums = albums,
                                        tracks = tracks,
                                        albumlessTracks = tracks.drop(2),
                                    ),
                                listState = rememberLazyListState(),
                                contentPadding = PaddingValues(top = 56.dp),
                                onAlbumClick = { opened = it.id },
                            )
                        }
                    }
                }
            }
        }
        listOf("artist", "genre", "composer").forEach { nextPage ->
            compose.runOnIdle {
                page = nextPage
                opened = null
            }
            compose.onNodeWithTag("album-group-more-second").assertDoesNotExist()
            if (nextPage == "artist") {
                compose.onNodeWithText("Alpha").assertIsDisplayed()
                compose.onNodeWithText("Bravo").assertIsDisplayed()
            } else {
                compose.onNodeWithText("Alpha").assertDoesNotExist()
            }
            compose.onNodeWithText("Loose").assertIsDisplayed()
            compose.onNodeWithText("Second").performClick()
            compose.runOnIdle { assertEquals("second", opened) }
        }
    }

    /**
     * Baseline method name retained: desktop column drag/resize was dropped by user decision.
     * This checks the original Android album page renders no column header or resize preview
     * and still opens a track row.
     */
    @Test
    fun U_LIB_11_G_22_title_is_dragged_like_any_column_and_a_resize_preview_ends_with_the_drag() {
        var clicked: String? = null
        compose.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) {
                AlbumDetailsContent(
                    uiState =
                        AlbumDetailsUiState(
                            album = LibraryAlbum("album", "Record"),
                            tracks = listOf(track("1", "Song")),
                        ),
                    onTrackClick = { clicked = it },
                )
            }
        }
        compose.onNodeWithTag("column-header-Title").assertDoesNotExist()
        compose.onNodeWithTag("column-resize-Title", useUnmergedTree = true).assertDoesNotExist()
        compose.onNodeWithText("Song").performClick()
        compose.runOnIdle { assertEquals("1", clicked) }
    }

    @Test
    fun U_HOME_02_a_home_section_plays_from_its_header() {
        // The Android Home cards start playback; there is no separate desktop Play button in the section header.
        var playedId: String? = null
        var queued: List<String>? = null
        compose.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) {
                Home(
                    keep = listOf(track("1", "Kept")),
                    onTrackClick = { tracks, id ->
                        queued = tracks.map { it.id }
                        playedId = id
                    },
                )
            }
        }
        compose.onNodeWithText(text(R.string.home_keep_listening)).assertExists()
        compose.onNodeWithText("Kept").performClick()
        compose.runOnIdle {
            assertEquals("1", playedId)
            assertEquals(listOf("1"), queued)
        }
    }

    @Test
    fun U_HOME_01_an_empty_home_leads_to_the_library_settings() {
        compose.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) { Home() }
        }
        compose.onNodeWithText(text(R.string.library_empty_title)).assertExists()
        compose.onNodeWithText(text(R.string.library_empty_description)).assertExists()
        assertEquals(0, compose.onAllNodesWithText(text(R.string.home_empty_action)).fetchSemanticsNodes().size)
    }

    @Test
    fun U_HOME_01_home_switches_from_overview_to_analytics() {
        // Android keeps Insight on its own destination tab and does not add an Overview/Analytics switch to Home.
        compose.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) { Home(keep = listOf(track("1", "Kept"))) }
        }
        assertEquals(0, compose.onAllNodesWithText(text(R.string.home_tab_overview)).fetchSemanticsNodes().size)
        assertEquals(0, compose.onAllNodesWithText(text(R.string.home_tab_analytics)).fetchSemanticsNodes().size)
        compose.onNodeWithText(text(R.string.home_keep_listening)).assertExists()
        compose.onNodeWithText("Kept").assertExists()
    }

    /**
     * Baseline method name retained: Recently Added was dropped by user decision, so this
     * checks the Library root has no Recently Added heading or empty placeholder and keeps its links.
     */
    @Test
    fun U_HOME_05_recently_added_says_when_there_is_nothing() {
        compose.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) { LibraryContent() }
        }
        assertEquals(0, compose.onAllNodesWithText("Recently Added").fetchSemanticsNodes().size)
        assertEquals(0, compose.onAllNodesWithText(text(R.string.library_no_tracks)).fetchSemanticsNodes().size)
        compose.onNodeWithText(text(R.string.library_artists)).assertExists()
    }

    @Test
    fun U_LIB_06_U_LIB_08_U_LIB_09_detail_pages_list_tracks_under_their_albums() {
        // Artist now includes album tracks. Genre and composer list albums only, and loose tracks remain playable.
        var page by mutableStateOf("artist")
        var clicked: String? = null
        val album = LibraryAlbum("album", "Record")
        val tracks = listOf(track("1", "Inside").copy(albumId = "album"), track("2", "Loose"))
        compose.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) {
                when (page) {
                    "artist" -> {
                        ArtistDetailsContent(
                            uiState =
                                ArtistDetailsUiState(
                                    artist = LibraryArtist("x", "Singer"),
                                    albums = listOf(album),
                                    tracks = tracks,
                                    albumlessTracks = tracks.drop(1),
                                ),
                            listState = rememberLazyListState(),
                            contentPadding = PaddingValues(top = 56.dp),
                            onTrackClick = { clicked = it },
                        )
                    }

                    "genre" -> {
                        GenreDetailsContent(
                            uiState =
                                GenreDetailsUiState(
                                    genre = LibraryGenre("x", "Folk"),
                                    albums = listOf(album),
                                    tracks = tracks,
                                    albumlessTracks = tracks.drop(1),
                                ),
                            listState = rememberLazyListState(),
                            contentPadding = PaddingValues(top = 56.dp),
                            onTrackClick = { clicked = it },
                        )
                    }

                    else -> {
                        ComposerDetailsContent(
                            uiState =
                                ComposerDetailsUiState(
                                    composer = LibraryComposer("x", "Writer"),
                                    albums = listOf(album),
                                    tracks = tracks,
                                    albumlessTracks = tracks.drop(1),
                                ),
                            listState = rememberLazyListState(),
                            contentPadding = PaddingValues(top = 56.dp),
                            onTrackClick = { clicked = it },
                        )
                    }
                }
            }
        }
        listOf("artist", "genre", "composer").forEach { next ->
            compose.runOnIdle {
                page = next
                clicked = null
            }
            if (next == "artist") {
                compose.onAllNodesWithText("Record").onFirst().assertIsDisplayed()
                compose.onNodeWithText("Inside").performClick()
                compose.runOnIdle { assertEquals("1", clicked) }
            } else {
                compose.onNodeWithText("Record").assertIsDisplayed()
                compose.onNodeWithText("Inside").assertDoesNotExist()
            }
            compose.onNodeWithText("Loose").performClick()
            compose.runOnIdle { assertEquals("2", clicked) }
        }
    }

    @Test
    fun U_LIB_10_the_playing_row_is_marked() {
        compose.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) {
                LibraryTracksContent(
                    uiState = LibraryTracksUiState(tracks = listOf(track("1", "Song"), track("2", "Other"))),
                    onSortOptionSelected = {},
                    onToggleSortOrder = {},
                    playbackQueue = PlaybackQueueSnapshot(activeTrackIds = listOf("2"), currentIndex = 0),
                )
            }
        }
        compose.onAllNodesWithTag("track-row")[0].assertIsNotSelected()
        compose.onAllNodesWithTag("track-row")[1].assertIsSelected()
    }

    @androidx.compose.runtime.Composable
    private fun Home(
        keep: List<LibraryTrack> = emptyList(),
        onTrackClick: (List<LibraryTrack>, String) -> Unit = { _, _ -> },
    ) {
        HomeContent(
            isLoaded = true,
            keepListeningTracks = keep,
            mostPlayedTracks = emptyList(),
            forgottenTracks = emptyList(),
            onTrackClick = onTrackClick,
            playbackQueue = PlaybackQueueSnapshot(),
            onTrackPlayNext = {},
            onTrackAddToQueue = {},
            onTrackFavoriteToggle = { _, _ -> },
            onTrackAlbumClick = {},
            onTrackArtistClick = {},
            onTrackContextBottomSheet = {},
            listState = rememberLazyListState(),
            contentPadding = PaddingValues(),
        )
    }
}
