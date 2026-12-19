package com.amwolfstein.sistrum.parity.shell

import android.app.Application
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.amwolfstein.sistrum.R
import com.amwolfstein.sistrum.library.model.LibraryAlbum
import com.amwolfstein.sistrum.library.model.LibraryArtist
import com.amwolfstein.sistrum.library.model.LibraryPlaylist
import com.amwolfstein.sistrum.library.model.LibraryTrack
import com.amwolfstein.sistrum.player.PlaybackQueueSnapshot
import com.amwolfstein.sistrum.settings.ThemeMode
import com.amwolfstein.sistrum.ui.components.AnchoredPopupMenuHost
import com.amwolfstein.sistrum.ui.components.LocalTrackSelectionHost
import com.amwolfstein.sistrum.ui.components.SelectableTrackList
import com.amwolfstein.sistrum.ui.components.SelectableTrackRow
import com.amwolfstein.sistrum.ui.components.TrackSelection
import com.amwolfstein.sistrum.ui.components.TrackSelectionBar
import com.amwolfstein.sistrum.ui.components.TrackSelectionBarTestTag
import com.amwolfstein.sistrum.ui.components.TrackSelectionHost
import com.amwolfstein.sistrum.ui.components.TrackSelectionList
import com.amwolfstein.sistrum.ui.components.reconcileSelection
import com.amwolfstein.sistrum.ui.components.trackSelectionActions
import com.amwolfstein.sistrum.ui.screens.AlbumDetailsContent
import com.amwolfstein.sistrum.ui.screens.AlbumDetailsUiState
import com.amwolfstein.sistrum.ui.screens.ArtistDetailsContent
import com.amwolfstein.sistrum.ui.screens.ArtistDetailsUiState
import com.amwolfstein.sistrum.ui.theme.SistrumTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Selection mode, the phone form of desktop's multi-selection track menu. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w900dp-h1600dp")
class ShellSelectionParityTest {
    @get:Rule
    val compose = createComposeRule()

    private val tracks = listOf("a", "b", "c").map { LibraryTrack(it, "Title $it", "Artist") }
    private val selection = mutableStateOf(TrackSelection())
    private val calls = mutableListOf<String>()

    private fun text(id: Int) = RuntimeEnvironment.getApplication().getString(id)

    private fun show(
        queue: PlaybackQueueSnapshot = PlaybackQueueSnapshot(),
        playlist: LibraryPlaylist? = null,
    ) {
        val host = TrackSelectionHost(selection)
        compose.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) {
                CompositionLocalProvider(LocalTrackSelectionHost provides host) {
                    AnchoredPopupMenuHost(hazeState = null) {
                        Column {
                            SelectableTrackList("list", tracks, playlist) {
                                tracks.forEach { track -> SelectableTrackRow(track) { Text(track.title) } }
                            }
                            TrackSelectionBar(
                                host = host,
                                queue = queue,
                                onPlayNext = { calls += "next $it" },
                                onAddToQueue = { calls += "add $it" },
                                onFavorite = { id, favorite -> calls += "favorite $id $favorite" },
                                onAddToPlaylist = { calls += "playlist $it" },
                                onRemoveFromPlaylist = { id, ids -> calls += "remove $id $ids" },
                            )
                        }
                    }
                }
            }
        }
    }

    private fun openMenu() = compose.onNodeWithTag("track.selection.actions").performClick()

    @Test
    fun D_22_rows_toggle_and_batch_actions_use_list_order_then_leave_selection() {
        selection.value = TrackSelection("list", setOf("c"))
        show()
        compose
            .onNodeWithTag("track.selection.row.a")
            .assertIsOff()
            .performClick()
            .assertIsOn()
        compose.onNodeWithTag(TrackSelectionBarTestTag).assertIsDisplayed()
        openMenu()
        compose.onNodeWithText(text(R.string.track_context_play_next)).performClick()
        compose.runOnIdle {
            assertEquals(listOf("next [a, c]"), calls)
            assertEquals(TrackSelection(), selection.value)
        }
        compose.onNodeWithTag(TrackSelectionBarTestTag).assertDoesNotExist()
        compose.onNodeWithTag("track.selection.row.a").assertDoesNotExist()
    }

    @Test
    fun U_LIB_18_the_selection_can_be_sent_to_a_playlist() {
        selection.value = TrackSelection("list", setOf("a", "b"))
        show()
        openMenu()
        compose.onNodeWithText(text(R.string.track_context_add_to_playlist)).performClick()
        compose.runOnIdle { assertEquals(listOf("playlist [a, b]"), calls) }
    }

    @Test
    fun D_22_queued_tracks_are_not_appended_twice() {
        selection.value = TrackSelection("list", setOf("a"))
        show(queue = PlaybackQueueSnapshot(activeTrackIds = listOf("a"), currentIndex = 0))
        openMenu()
        compose.onNodeWithText(text(R.string.track_context_already_in_queue)).assertIsNotEnabled()
    }

    @Test
    fun D_22_inside_a_manual_playlist_the_selection_removes_instead_of_adding() {
        val playlist = LibraryPlaylist("p", "Mine", listOf("a", "b", "c"), "{}")
        val list = TrackSelectionList("list", tracks, playlist)
        val actions = trackSelectionActions(list, TrackSelection("list", setOf("b")), PlaybackQueueSnapshot())
        assertEquals("p", actions.removeFromPlaylistId)
        assertTrue(!actions.canAddToPlaylist)
        val smart =
            trackSelectionActions(
                TrackSelectionList("list", tracks, playlist.copy(isSmart = true)),
                TrackSelection("list", setOf("b")),
                PlaybackQueueSnapshot(),
            )
        assertNull(smart.removeFromPlaylistId)
    }

    @Test
    fun D_22_selection_belongs_to_one_list_and_ends_with_it() {
        val picked = TrackSelection().toggle("one", "a").toggle("one", "b")
        assertEquals(setOf("a", "b"), picked.ids)
        assertEquals(TrackSelection("two", setOf("c")), picked.toggle("two", "c"))
        assertEquals(TrackSelection(), picked.toggle("one", "a").toggle("one", "b"))
        assertEquals(TrackSelection(), picked.leave("one"))
        assertEquals(picked, picked.leave("two"))
    }

    @Test
    fun D_22_U_LIB_12_album_rows_on_an_artist_page_select_and_show_the_bar() {
        val album = LibraryAlbum("album", "Album")
        val presentationTracks =
            listOf(
                LibraryTrack("a", "Track A", "Artist", album = "Album", albumId = "album", trackNumber = 1),
                LibraryTrack("b", "Track B", "Artist", album = "Album", albumId = "album", trackNumber = 2),
            )
        val selected = mutableStateOf(TrackSelection())
        val host = TrackSelectionHost(selected)
        val actions = mutableListOf<String>()
        compose.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) {
                CompositionLocalProvider(LocalTrackSelectionHost provides host) {
                    AnchoredPopupMenuHost(hazeState = null) {
                        Box {
                            ArtistDetailsContent(
                                uiState =
                                    ArtistDetailsUiState(
                                        artist = LibraryArtist("artist", "Artist"),
                                        albums = listOf(album),
                                        tracks = presentationTracks,
                                    ),
                                listState = rememberLazyListState(),
                                onPlayNext = { actions += "next $it" },
                            )
                            TrackSelectionBar(
                                host = host,
                                queue = PlaybackQueueSnapshot(),
                                onPlayNext = { actions += "next $it" },
                                onAddToQueue = { actions += "add $it" },
                                onFavorite = { id, favorite -> actions += "favorite $id $favorite" },
                                onAddToPlaylist = { actions += "playlist $it" },
                                onRemoveFromPlaylist = { id, ids -> actions += "remove $id $ids" },
                                modifier = Modifier.align(Alignment.BottomCenter),
                            )
                        }
                    }
                }
            }
        }
        compose.onAllNodesWithContentDescription(text(R.string.track_row_more_options))[0].performClick()
        compose.onNodeWithText(text(R.string.selection_start)).performClick()
        compose.onNodeWithTag("track.selection.row.b").performClick()
        compose.onNodeWithTag(TrackSelectionBarTestTag).assertIsDisplayed()
        compose.onNodeWithTag("track.selection.actions").performClick()
        compose.onNodeWithText(text(R.string.track_context_play_next)).performClick()
        compose.runOnIdle {
            assertEquals("next [a, b]", actions.single())
            assertEquals(TrackSelection(), selected.value)
        }
    }

    @Test
    fun D_22_U_LIB_12_filtering_out_the_selection_ends_it_and_unlocks_rows() {
        val album = LibraryAlbum("album", "Album")
        val presentationTracks =
            listOf(
                LibraryTrack("a", "Alpha", "Artist", album = "Album", albumId = "album", trackNumber = 1),
                LibraryTrack("b", "Bravo", "Artist", album = "Album", albumId = "album", trackNumber = 2),
                LibraryTrack("c", "Gamma", "Artist", album = "Album", albumId = "album", trackNumber = 3),
            )
        val visibleTracks = mutableStateOf(presentationTracks)
        val selected = mutableStateOf(TrackSelection())
        val host = TrackSelectionHost(selected)
        val clicked = mutableListOf<String>()
        compose.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) {
                CompositionLocalProvider(LocalTrackSelectionHost provides host) {
                    AnchoredPopupMenuHost(hazeState = null) {
                        Box {
                            AlbumDetailsContent(
                                uiState = AlbumDetailsUiState(album = album, tracks = visibleTracks.value),
                                onTrackClick = { clicked += it },
                            )
                            TrackSelectionBar(
                                host = host,
                                queue = PlaybackQueueSnapshot(),
                                onPlayNext = {},
                                onAddToQueue = {},
                                onFavorite = { _, _ -> },
                                onAddToPlaylist = {},
                                onRemoveFromPlaylist = { _, _ -> },
                                modifier = Modifier.align(Alignment.BottomCenter),
                            )
                        }
                    }
                }
            }
        }
        compose.onAllNodesWithContentDescription(text(R.string.album_track_row_more_options))[0].performClick()
        compose.onNodeWithText(text(R.string.selection_start)).performClick()
        compose.onNodeWithTag("track.selection.row.b").performClick()
        compose.onNodeWithTag(TrackSelectionBarTestTag).assertIsDisplayed()
        compose.runOnIdle { visibleTracks.value = presentationTracks.filter { it.id == "c" } }
        compose.waitForIdle()
        compose.runOnIdle { assertEquals(TrackSelection(), selected.value) }
        compose.onNodeWithTag(TrackSelectionBarTestTag).assertDoesNotExist()
        compose.onNodeWithTag("track.selection.row.c").assertDoesNotExist()
        compose.onNodeWithText("Gamma").performClick()
        compose.runOnIdle { assertEquals(listOf("c"), clicked) }
    }

    @Test
    fun D_22_deleting_the_selected_rows_clears_selection_and_unlocks_remaining_rows() {
        val visible = mutableStateOf(tracks)
        val selected = mutableStateOf(TrackSelection("list", setOf("a", "b")))
        val host = TrackSelectionHost(selected)
        val clicked = mutableListOf<String>()
        compose.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) {
                CompositionLocalProvider(LocalTrackSelectionHost provides host) {
                    AnchoredPopupMenuHost(hazeState = null) {
                        Box(Modifier.fillMaxSize()) {
                            Column {
                                SelectableTrackList("list", visible.value) {
                                    visible.value.forEach { track ->
                                        SelectableTrackRow(track) {
                                            Text(track.title, Modifier.clickable { clicked += track.id })
                                        }
                                    }
                                }
                            }
                            TrackSelectionBar(
                                host = host,
                                queue = PlaybackQueueSnapshot(),
                                onPlayNext = {},
                                onAddToQueue = {},
                                onFavorite = { _, _ -> },
                                onAddToPlaylist = {},
                                onRemoveFromPlaylist = { _, _ -> },
                                modifier = Modifier.align(Alignment.BottomCenter),
                            )
                        }
                    }
                }
            }
        }
        compose.runOnIdle { visible.value = tracks.filterNot { it.id == "a" || it.id == "b" } }
        compose.waitForIdle()
        compose.runOnIdle { assertEquals(TrackSelection(), selected.value) }
        compose.onNodeWithTag(TrackSelectionBarTestTag).assertDoesNotExist()
        compose.onNodeWithTag("track.selection.row.c").assertDoesNotExist()
        compose.onNodeWithText("Title c").performClick()
        compose.runOnIdle { assertEquals(listOf("c"), clicked) }
    }

    @Test
    fun D_22_reconciliation_drops_hidden_ids_and_keeps_visible_picks() {
        val selection = TrackSelection("list", setOf("a", "b"))
        assertEquals(TrackSelection("list", setOf("b")), reconcileSelection(selection, "list", listOf("b", "c")))
        assertEquals(TrackSelection(), reconcileSelection(selection, "list", listOf("c")))
        assertEquals(selection, reconcileSelection(selection, "other", listOf("c")))
    }
}
