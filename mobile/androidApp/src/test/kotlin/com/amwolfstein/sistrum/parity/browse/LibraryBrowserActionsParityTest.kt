package com.amwolfstein.sistrum.parity.browse

import android.app.Application
import android.os.Looper
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.db.SupportSQLiteDatabase
import com.amwolfstein.sistrum.R
import com.amwolfstein.sistrum.domain.Album
import com.amwolfstein.sistrum.domain.LibraryPolicy
import com.amwolfstein.sistrum.domain.LibrarySettings
import com.amwolfstein.sistrum.domain.MetadataRead
import com.amwolfstein.sistrum.domain.Track
import com.amwolfstein.sistrum.library.Md5LibraryIdentity
import com.amwolfstein.sistrum.library.metadata.DiskArtworkCache
import com.amwolfstein.sistrum.library.scan.LibrarySnapshot
import com.amwolfstein.sistrum.library.storage.LocalLibraryRepository
import com.amwolfstein.sistrum.library.storage.SistrumStorage
import com.amwolfstein.sistrum.parity.support.awaitConditionSuspend
import com.amwolfstein.sistrum.player.MaxCommandTracks
import com.amwolfstein.sistrum.player.PlaybackController
import com.amwolfstein.sistrum.player.PlaybackService
import com.amwolfstein.sistrum.settings.ThemeMode
import com.amwolfstein.sistrum.ui.components.AnchoredPopupMenuHost
import com.amwolfstein.sistrum.ui.components.TrackContextBottomSheetRequest
import com.amwolfstein.sistrum.ui.screens.AlbumDetailsContent
import com.amwolfstein.sistrum.ui.screens.AlbumDetailsViewModel
import com.amwolfstein.sistrum.ui.screens.ArtistDetailsContent
import com.amwolfstein.sistrum.ui.screens.ArtistDetailsViewModel
import com.amwolfstein.sistrum.ui.screens.ComposerDetailsViewModel
import com.amwolfstein.sistrum.ui.screens.GenreDetailsViewModel
import com.amwolfstein.sistrum.ui.screens.LibraryAlbumsContent
import com.amwolfstein.sistrum.ui.screens.LibraryAlbumsViewModel
import com.amwolfstein.sistrum.ui.screens.LibraryArtistsContent
import com.amwolfstein.sistrum.ui.screens.LibraryArtistsViewModel
import com.amwolfstein.sistrum.ui.screens.LibraryComposersContent
import com.amwolfstein.sistrum.ui.screens.LibraryComposersViewModel
import com.amwolfstein.sistrum.ui.screens.LibraryDisplayPreferences
import com.amwolfstein.sistrum.ui.screens.LibraryGenresContent
import com.amwolfstein.sistrum.ui.screens.LibraryGenresViewModel
import com.amwolfstein.sistrum.ui.screens.LibraryTracksContent
import com.amwolfstein.sistrum.ui.screens.LibraryTracksViewModel
import com.amwolfstein.sistrum.ui.screens.LocalDetailSnapshots
import com.amwolfstein.sistrum.ui.screens.TrackColumn
import com.amwolfstein.sistrum.ui.screens.albumDetailsUiStateFor
import com.amwolfstein.sistrum.ui.screens.artistDetailsUiStateFor
import com.amwolfstein.sistrum.ui.screens.composerDetailsUiStateFor
import com.amwolfstein.sistrum.ui.screens.genreDetailsUiStateFor
import com.amwolfstein.sistrum.ui.theme.SistrumTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File

/** The library browsers over a real local database, with no detail page ever opened. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, manifest = Config.NONE, qualifiers = "w900dp-h1600dp")
class LibraryBrowserActionsParityTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var root: File
    private lateinit var storage: SistrumStorage
    private lateinit var library: LocalLibraryRepository
    private lateinit var db: SupportSQLiteDatabase
    private lateinit var snapshots: LocalDetailSnapshots
    private lateinit var preferences: LibraryDisplayPreferences
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var storeJob: Job = SupervisorJob()
    private val playback = PlaybackController(RuntimeEnvironment.getApplication()) { null }
    private val started = shadowOf(RuntimeEnvironment.getApplication())

    @Before
    fun setUp() {
        root = File(System.getProperty("java.io.tmpdir"), "sistrum-browsers-${System.nanoTime()}").apply { mkdirs() }
        storage = SistrumStorage(RuntimeEnvironment.getApplication(), root, false, Dispatchers.IO)
        runBlocking { storage.start() }
        db = storage.database.openHelper.writableDatabase
        library = LocalLibraryRepository(storage.database)
        snapshots =
            LocalDetailSnapshots(
                library,
                DiskArtworkCache(File(root, "artwork"), Dispatchers.IO),
                MutableStateFlow(LibrarySnapshot()),
            )
        preferences = openPreferences()
    }

    @After
    fun tearDown() {
        scope.cancel()
        storeJob.cancel()
        storage.close()
        root.deleteRecursively()
    }

    @Test
    fun U_LIB_01_U_LIB_04_U_LIB_05_album_menu_plays_and_shuffles_on_the_first_visit() =
        runBlocking {
            add("One", album = "Record", number = 1)
            val albums = LibraryAlbumsViewModel(snapshots, playback, preferences)
            // Never subscribed, as when the album page has not been opened yet.
            val details = AlbumDetailsViewModel(snapshots, playback)
            show {
                val state by albums.uiState.collectAsState()
                LibraryAlbumsContent(uiState = state, onAlbumPlay = details::play)
            }
            val albumId = id("albums", "title", "Record")

            for ((label, shuffled) in listOf(R.string.player_play to false, R.string.player_shuffle to true)) {
                longPress("Record")
                choose(label)
                val intent = checkNotNull(started.nextStartedService) { "the menu choice was ignored" }
                assertEquals(PlaybackService.ActionPlayAlbum, intent.action)
                assertEquals(albumId, intent.getStringExtra(PlaybackService.AlbumIdExtra))
                assertEquals(shuffled, intent.getBooleanExtra(PlaybackService.ShuffledExtra, false))
            }
        }

    @Test
    fun U_LIB_06_U_LIB_08_U_LIB_09_browser_menus_act_on_the_tracks_on_the_first_visit() =
        runBlocking {
            val first = add("One", artist = "Singer", composer = "Writer", genre = "Folk", number = 1)
            val second = add("Two", artist = "Singer", composer = "Writer", genre = "Folk", number = 2)
            val artists = LibraryArtistsViewModel(snapshots, preferences.artistSort)
            val genres = LibraryGenresViewModel(snapshots, preferences.genreSort)
            val composers = LibraryComposersViewModel(snapshots, preferences.composerSort)
            val artistDetails = ArtistDetailsViewModel(snapshots, playback)
            val genreDetails = GenreDetailsViewModel(snapshots, playback)
            val composerDetails = ComposerDetailsViewModel(snapshots, playback)
            val page = mutableStateOf(0)
            val next = mutableListOf<List<String>>()
            val queued = mutableListOf<List<String>>()
            val playlist = mutableListOf<List<String>>()
            val sheet: (TrackContextBottomSheetRequest) -> Unit = {
                playlist += (it as TrackContextBottomSheetRequest.Playlist).trackIds
            }
            show {
                when (page.value) {
                    0 -> {
                        val state by artists.uiState.collectAsState()
                        LibraryArtistsContent(
                            uiState = state,
                            orderedTrackIdsForArtist = artistDetails::orderedTrackIds,
                            onArtistPlayNext = { next += it },
                            onArtistAddToQueue = { queued += it },
                            onTrackContextBottomSheet = sheet,
                        )
                    }

                    1 -> {
                        val state by genres.uiState.collectAsState()
                        LibraryGenresContent(
                            uiState = state,
                            orderedTrackIdsForGenre = genreDetails::orderedTrackIds,
                            onGenrePlayNext = { next += it },
                            onGenreAddToQueue = { queued += it },
                            onTrackContextBottomSheet = sheet,
                        )
                    }

                    else -> {
                        val state by composers.uiState.collectAsState()
                        LibraryComposersContent(
                            uiState = state,
                            orderedTrackIdsForComposer = composerDetails::orderedTrackIds,
                            onComposerPlayNext = { next += it },
                            onComposerAddToQueue = { queued += it },
                            onTrackContextBottomSheet = sheet,
                        )
                    }
                }
            }

            listOf("Singer", "Folk", "Writer").forEachIndexed { index, name ->
                compose.runOnIdle { page.value = index }
                for (label in listOf(
                    R.string.track_context_play_next,
                    R.string.track_context_add_to_queue,
                    R.string.track_context_add_to_playlist,
                )) {
                    longPress(name)
                    choose(label)
                }
            }

            compose.runOnIdle {
                val all = List(3) { listOf(first, second) }
                assertEquals(all, next)
                assertEquals(all, queued)
                assertEquals(all, playlist)
            }
        }

    @Test
    fun U_LIB_06_U_LIB_08_U_LIB_09_entity_pages_and_queues_follow_the_desktop_album_order() =
        runBlocking {
            fun song(
                title: String,
                album: String,
                number: Int,
                disc: Int = 0,
            ) = runBlocking {
                add(title, artist = "Singer", album = album, composer = "Writer", genre = "Folk", disc = disc, number = number)
            }
            // Names and years disagree: Alpha is the oldest, Undated has no year.
            val old = song("Old", "Alpha", 1)
            val zulu = song("Zulu song", "Zulu", 1)
            val third = song("Third", "Beta", 3, disc = 1)
            // No disc number counts as disc 1.
            val second = song("Second", "Beta", 2)
            val lastDisc = song("Encore", "Beta", 1, disc = 2)
            val first = song("First", "Beta", 1, disc = 1)
            val undated = song("Undated song", "Aardvark", 1)
            val loose = song("Loose", "", 0)
            for ((album, date) in listOf("Alpha" to "2001", "Zulu" to "2020-01-01", "Beta" to "2020-06", "Aardvark" to "")) {
                db.execSQL("UPDATE albums SET release_date=? WHERE title=?", arrayOf(date, album))
            }
            val expected = listOf(first, second, third, lastDisc, zulu, old, undated, loose)
            val albumOrder = listOf("Beta", "Zulu", "Alpha", "Aardvark")
            val artists = ArtistDetailsViewModel(snapshots, playback)
            val genres = GenreDetailsViewModel(snapshots, playback)
            val composers = ComposerDetailsViewModel(snapshots, playback)
            val singer = id("artists", "name", "Singer")
            val folk = id("genres", "name", "Folk")
            val writer = id("composers", "name", "Writer")

            // The browser menu queue, read before any page has loaded.
            assertEquals(expected, artists.orderedTrackIds(singer))
            assertEquals(expected, genres.orderedTrackIds(folk))
            assertEquals(expected, composers.orderedTrackIds(writer))

            val artistState = artists.uiState.collected()
            val genreState = genres.uiState.collected()
            val composerState = composers.uiState.collected()
            await {
                artistState.value.tracks.size == 8 && genreState.value.tracks.size == 8 &&
                    composerState.value.tracks.size == 8
            }
            val artist = artistDetailsUiStateFor(artistState.value, singer)
            val genre = genreDetailsUiStateFor(genreState.value, folk)
            val composer = composerDetailsUiStateFor(composerState.value, writer)
            for (albums in listOf(artist.albums, genre.albums, composer.albums)) {
                assertEquals(albumOrder, albums.map { it.title })
            }
            for (tracks in listOf(artist.tracks, genre.tracks, composer.tracks)) {
                assertEquals(expected, tracks.map { it.id })
            }
            // Header Play of each page hands the player the same order.
            for (play in listOf({ artists.play(singer, false) }, { genres.play(folk, false) }, { composers.play(writer, false) })) {
                play()
                val intent = checkNotNull(started.nextStartedService)
                assertArrayEquals(expected.toTypedArray(), intent.getStringArrayExtra(PlaybackService.TrackIdsExtra))
            }

            show { ArtistDetailsContent(uiState = artist, listState = rememberLazyListState()) }
            val positions =
                albumOrder.map {
                    compose
                        .onNode(hasText(it) and hasAnyAncestor(hasTestTag("artist.albums")))
                        .getUnclippedBoundsInRoot()
                        .left.value
                }
            assertEquals(positions.sorted(), positions)
            assertEquals(albumOrder.size, positions.distinct().size)
        }

    @Test
    fun U_LIB_01_D_PLAY_01_albums_header_play_leaves_the_ui_thread_free_on_a_large_library() =
        runBlocking {
            val perAlbum = 8
            val albumCount = MaxCommandTracks / perAlbum + 25
            val seed = add("Seed", album = "Seed album")
            val seedAlbum = id("albums", "title", "Seed album")
            clone(
                "albums",
                seedAlbum,
                albumCount,
                mapOf(
                    "id" to "'album-' || n.i",
                    "title" to "printf('Album %04d', n.i)",
                    "sort_title" to "printf('Album %04d', n.i)",
                    "normalization_key" to "'key-' || n.i",
                ),
            )
            // Stored backwards, so only the track number gives the album order.
            clone(
                "tracks",
                seed,
                albumCount * perAlbum,
                mapOf(
                    "id" to "printf('t-%04d-%d', (n.i - 1) / $perAlbum + 1, $perAlbum - (n.i - 1) % $perAlbum)",
                    "path" to "'/Music/' || n.i",
                    "album_id" to "'album-' || ((n.i - 1) / $perAlbum + 1)",
                    "track_number" to "$perAlbum - (n.i - 1) % $perAlbum",
                ),
            )
            db.execSQL("DELETE FROM tracks WHERE id=?", arrayOf(seed))
            db.execSQL("DELETE FROM albums WHERE id=?", arrayOf(seedAlbum))
            val albums = LibraryAlbumsViewModel(snapshots, playback, preferences)
            val state = albums.uiState.collected()
            await { state.value.tracks.size == albumCount * perAlbum && state.value.albums.size == albumCount }
            val visible = (1..albumCount).flatMap { album -> (1..perAlbum).map { "t-%04d-%d".format(album, it) } }

            albums.playAll(false)

            // Grouping and sorting run elsewhere, so nothing has started inside the tap.
            assertNull(started.nextStartedService)
            var ids: Array<String>? = null
            await {
                ids = ids ?: started.nextStartedService?.getStringArrayExtra(PlaybackService.TrackIdsExtra)
                ids != null
            }
            assertEquals(visible.take(MaxCommandTracks), ids?.toList())
        }

    /**
     * Baseline method name retained: desktop resizable columns were dropped by user decision.
     * This checks the original Android album page shows a simple numbered row, no table
     * header or resize preview, and still plays the row.
     */
    @Test
    fun G_22_U_LIB_11_the_number_column_resizes_in_place_and_keeps_its_width() =
        runBlocking {
            val only = add("Only", number = 1)
            val albumId = id("albums", "title", "Album")
            val details = AlbumDetailsViewModel(snapshots, playback)
            val state = details.uiState.collected()
            await { state.value.tracks.size == 1 }
            var clicked: String? = null
            show {
                AlbumDetailsContent(
                    uiState = albumDetailsUiStateFor(state.value, albumId),
                    onTrackClick = { clicked = it },
                )
            }
            compose.waitUntil(10_000) { compose.onAllNodesWithText("Only").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithTag("column-header-Number").assertDoesNotExist()
            compose.onNodeWithTag("column-resize-Number", useUnmergedTree = true).assertDoesNotExist()
            compose.onNodeWithText("Only").performClick()
            compose.runOnIdle { assertEquals(only, clicked) }
        }

    @Test
    fun U_LIB_03_U_LIB_04_album_page_and_menus_follow_the_playback_order() =
        runBlocking {
            // Untagged and repeated numbers, added out of order.
            val encore = add("Encore", album = "Record", disc = 2, number = 1)
            val two = add("Second", album = "Record", number = 2)
            val bravo = add("Bravo", album = "Record", number = 1)
            val lead = add("Lead", album = "Record", disc = 1, number = 1)
            val alpha = add("Alpha", album = "Record", number = 1)
            val intro = add("Intro", album = "Record")
            val expected = listOf(intro, alpha, bravo, two, lead, encore)
            val albumId = id("albums", "title", "Record")
            assertEquals(expected, library.albumPlaybackTracks(albumId).map { it.id })
            val albums = LibraryAlbumsViewModel(snapshots, playback, preferences)
            val details = AlbumDetailsViewModel(snapshots, playback)
            val albumsState = albums.uiState.collected()
            val detailsState = details.uiState.collected()
            await { detailsState.value.tracks.size == 6 && albumsState.value.tracks.size == 6 }
            val page = mutableStateOf(0)
            val next = mutableListOf<List<String>>()
            val queued = mutableListOf<List<String>>()
            show {
                if (page.value == 0) {
                    val state by albums.uiState.collectAsState()
                    LibraryAlbumsContent(uiState = state, onAlbumPlayNext = { next += it }, onAlbumAddToQueue = { queued += it })
                } else {
                    AlbumDetailsContent(
                        uiState = albumDetailsUiStateFor(detailsState.value, albumId),
                        onPlay = {
                            details.playDisplayed(
                                albumDetailsUiStateFor(detailsState.value, albumId).tracks.map { it.id },
                            )
                        },
                        onShuffle = { details.play(albumId, true) },
                        onAlbumPlayNext = { next += it },
                        onAlbumAddToQueue = { queued += it },
                    )
                }
            }
            for (label in listOf(R.string.track_context_play_next, R.string.track_context_add_to_queue)) {
                longPress("Record")
                choose(label)
            }

            compose.runOnIdle { page.value = 1 }
            val tops =
                listOf("Intro", "Alpha", "Bravo", "Second", "Lead", "Encore")
                    .map {
                        compose
                            .onNodeWithText(it)
                            .getUnclippedBoundsInRoot()
                            .top.value
                    }
            assertEquals(tops.sorted(), tops)
            compose.onNodeWithContentDescription(text(R.string.player_play)).performClick()
            compose.waitForIdle()
            assertArrayEquals(
                expected.toTypedArray(),
                checkNotNull(started.nextStartedService).getStringArrayExtra(PlaybackService.TrackIdsExtra),
            )
            for (label in listOf(R.string.track_context_play_next, R.string.track_context_add_to_queue)) {
                compose.onNodeWithContentDescription(text(R.string.album_row_more_options)).performClick()
                choose(label)
            }
            compose.runOnIdle {
                assertEquals(List(2) { expected }, next)
                assertEquals(List(2) { expected }, queued)
            }
        }

    /**
     * Baseline method name retained: desktop movable columns were dropped by user decision.
     * This checks the original Android album page renders plain rows with the track artist,
     * no column header, and still opens the row.
     */
    @Test
    fun G_22_U_LIB_03_album_detail_columns_move_with_their_cells() =
        runBlocking {
            val only = add("Only", artist = "Singer", album = "Record", number = 1)
            val albumId = id("albums", "title", "Record")
            val details = AlbumDetailsViewModel(snapshots, playback)
            val state = details.uiState.collected()
            await { state.value.tracks.size == 1 }
            var clicked: String? = null
            show {
                AlbumDetailsContent(
                    uiState = albumDetailsUiStateFor(state.value, albumId),
                    onTrackClick = { clicked = it },
                )
            }
            compose.onNodeWithTag("column-header-Artist").assertDoesNotExist()
            assertTrue(compose.onAllNodesWithText("Singer").fetchSemanticsNodes().isNotEmpty())
            compose.onNodeWithText("Only").performClick()
            compose.runOnIdle { assertEquals(only, clicked) }
        }

    /**
     * Baseline method name retained: desktop scrolling table columns were dropped by user decision.
     * This checks the original Android album page has no horizontal column table and keeps its row.
     */
    @Test
    fun G_22_U_LIB_11_the_number_column_stays_pinned_while_the_others_scroll() =
        runBlocking {
            add("Only", number = 1)
            val albumId = id("albums", "title", "Album")
            val details = AlbumDetailsViewModel(snapshots, playback)
            val state = details.uiState.collected()
            await { state.value.tracks.size == 1 }
            show { AlbumDetailsContent(uiState = albumDetailsUiStateFor(state.value, albumId)) }
            compose.waitUntil(10_000) { compose.onAllNodesWithText("Only").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithTag("column-header-Number").assertDoesNotExist()
            compose.onNodeWithTag("column-header-Title").assertDoesNotExist()
            assertTrue(compose.onAllNodesWithText("Only").fetchSemanticsNodes().isNotEmpty())
        }

    @Test
    fun U_LIB_05_U_LIB_08_U_LIB_09_a_tap_outside_a_loading_menu_keeps_it_closed() =
        runBlocking {
            add("One", artist = "Singer", composer = "Writer", genre = "Folk")
            val artists = LibraryArtistsViewModel(snapshots, preferences.artistSort)
            val genres = LibraryGenresViewModel(snapshots, preferences.genreSort)
            val composers = LibraryComposersViewModel(snapshots, preferences.composerSort)
            var answer = CompletableDeferred<List<String>>()
            var cancelled = 0
            val read: suspend (String) -> List<String> = {
                try {
                    answer.await()
                } catch (stopped: CancellationException) {
                    cancelled++
                    throw stopped
                }
            }
            val page = mutableStateOf(0)
            show {
                when (page.value) {
                    0 -> {
                        val state by artists.uiState.collectAsState()
                        LibraryArtistsContent(uiState = state, orderedTrackIdsForArtist = read)
                    }

                    1 -> {
                        val state by genres.uiState.collectAsState()
                        LibraryGenresContent(uiState = state, orderedTrackIdsForGenre = read)
                    }

                    else -> {
                        val state by composers.uiState.collectAsState()
                        LibraryComposersContent(uiState = state, orderedTrackIdsForComposer = read)
                    }
                }
            }

            fun shown(label: Int) = compose.onAllNodes(hasContentDescription(text(label))).fetchSemanticsNodes().isNotEmpty()

            fun tapOutside() {
                compose.onRoot().performTouchInput { click(Offset(width - 5f, height - 5f)) }
                compose.waitForIdle()
            }

            fun assertStaysClosed() {
                answer.complete(listOf("late"))
                compose.waitForIdle()
                assertTrue(!shown(R.string.library_menu_loading))
                assertTrue(!shown(R.string.track_context_play_next))
            }

            listOf("Singer", "Folk", "Writer").forEachIndexed { index, name ->
                compose.runOnIdle { page.value = index }
                cancelled = 0
                answer = CompletableDeferred()
                longPress(name)
                compose.waitForIdle()
                assertTrue(shown(R.string.library_menu_loading))
                tapOutside()
                assertEquals(1, cancelled)
                assertStaysClosed()

                // The same while a retry is reading.
                answer = CompletableDeferred<List<String>>().apply { completeExceptionally(IllegalStateException()) }
                longPress(name)
                compose.waitForIdle()
                answer = CompletableDeferred()
                choose(R.string.storage_retry)
                assertTrue(shown(R.string.library_menu_loading))
                tapOutside()
                assertEquals(2, cancelled)
                assertStaysClosed()
            }
        }

    /**
     * Baseline method name retained: desktop resizable columns were dropped by user decision.
     * This checks the original Android album page keeps its simple row and actions on screen
     * at phone width and still plays the row.
     */
    @Test
    @Config(qualifiers = "w360dp-h800dp")
    fun G_22_U_LIB_11_a_wide_number_column_leaves_a_narrow_screen_usable() =
        runBlocking {
            val only = add("Only", number = 1)
            val albumId = id("albums", "title", "Album")
            val details = AlbumDetailsViewModel(snapshots, playback)
            val state = details.uiState.collected()
            await { state.value.tracks.size == 1 }
            var clicked: String? = null
            show {
                AlbumDetailsContent(
                    uiState = albumDetailsUiStateFor(state.value, albumId),
                    onTrackClick = { clicked = it },
                )
            }
            compose.waitUntil(10_000) { compose.onAllNodesWithText("Only").fetchSemanticsNodes().isNotEmpty() }
            val screen = compose.onRoot().getUnclippedBoundsInRoot().right
            val actions =
                compose
                    .onNodeWithContentDescription(text(R.string.album_track_row_more_options))
                    .getUnclippedBoundsInRoot()
            assertTrue("the actions button left the screen", actions.right <= screen)
            compose.onNodeWithTag("column-header-Number").assertDoesNotExist()
            compose.onNodeWithText("Only").performClick()
            compose.runOnIdle { assertEquals(only, clicked) }
        }

    @Test
    fun U_LIB_05_U_LIB_08_U_LIB_09_a_reopened_menu_waits_for_its_own_read_and_can_retry() =
        runBlocking {
            add("One", artist = "Singer", composer = "Writer", genre = "Folk")
            val artists = LibraryArtistsViewModel(snapshots, preferences.artistSort)
            val genres = LibraryGenresViewModel(snapshots, preferences.genreSort)
            val composers = LibraryComposersViewModel(snapshots, preferences.composerSort)
            var answer = CompletableDeferred(listOf("first"))
            val read: suspend (String) -> List<String> = { answer.await() }
            val page = mutableStateOf(0)
            val next = mutableListOf<List<String>>()
            show {
                when (page.value) {
                    0 -> {
                        val state by artists.uiState.collectAsState()
                        LibraryArtistsContent(uiState = state, orderedTrackIdsForArtist = read, onArtistPlayNext = { next += it })
                    }

                    1 -> {
                        val state by genres.uiState.collectAsState()
                        LibraryGenresContent(uiState = state, orderedTrackIdsForGenre = read, onGenrePlayNext = { next += it })
                    }

                    else -> {
                        val state by composers.uiState.collectAsState()
                        LibraryComposersContent(uiState = state, orderedTrackIdsForComposer = read, onComposerPlayNext = { next += it })
                    }
                }
            }

            fun shown(label: Int) = compose.onAllNodes(hasContentDescription(text(label))).fetchSemanticsNodes().isNotEmpty()

            listOf("Singer", "Folk", "Writer").forEachIndexed { index, name ->
                compose.runOnIdle { page.value = index }
                next.clear()
                answer = CompletableDeferred(listOf("first"))
                longPress(name)
                choose(R.string.track_context_play_next)

                // The second opening is still reading: nothing from the first is offered.
                answer = CompletableDeferred()
                longPress(name)
                compose.waitForIdle()
                assertTrue(shown(R.string.library_menu_loading))
                assertTrue(!shown(R.string.track_context_play_next))
                answer.complete(listOf("first", "second"))
                choose(R.string.track_context_play_next)

                answer = CompletableDeferred<List<String>>().apply { completeExceptionally(IllegalStateException()) }
                longPress(name)
                compose.waitUntil(10_000) { shown(R.string.storage_retry) }
                assertTrue(shown(R.string.library_phase_failed))
                assertTrue(!shown(R.string.track_context_play_next))
                answer = CompletableDeferred(listOf("third"))
                choose(R.string.storage_retry)
                choose(R.string.track_context_play_next)

                compose.runOnIdle {
                    assertEquals(listOf(listOf("first"), listOf("first", "second"), listOf("third")), next)
                }
            }
        }

    private fun text(label: Int) = RuntimeEnvironment.getApplication().getString(label)

    private fun openPreferences(): LibraryDisplayPreferences {
        storeJob = SupervisorJob()
        val store =
            PreferenceDataStoreFactory.create(scope = CoroutineScope(storeJob + Dispatchers.IO)) {
                File(root, "display.preferences_pb")
            }
        return LibraryDisplayPreferences(store)
    }

    private fun show(content: @Composable () -> Unit) =
        compose.setContent {
            SistrumTheme(themeMode = ThemeMode.Dark) { AnchoredPopupMenuHost(hazeState = null) { content() } }
        }

    private fun longPress(name: String) {
        compose.waitUntil(10_000) { compose.onAllNodesWithText(name).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText(name).performTouchInput { longClick() }
    }

    /** Menu rows are the only actions inside the overlay's dismiss layer. */
    private fun choose(label: Int) {
        val text = RuntimeEnvironment.getApplication().getString(label)
        val row = hasContentDescription(text) and hasAnyAncestor(hasClickAction())
        compose.waitUntil(10_000) { compose.onAllNodes(row).fetchSemanticsNodes().isNotEmpty() }
        compose.onNode(row).performClick()
        compose.waitForIdle()
    }

    private fun clone(
        table: String,
        source: String,
        count: Int,
        overrides: Map<String, String>,
    ) {
        val columns =
            db.query("PRAGMA table_info($table)").use { cursor ->
                buildList { while (cursor.moveToNext()) add(cursor.getString(1)) }
            }
        val values = columns.joinToString { overrides[it] ?: "s.\"$it\"" }
        db.execSQL(
            "WITH RECURSIVE n(i) AS (SELECT 1 UNION ALL SELECT i+1 FROM n WHERE i<$count) " +
                "INSERT INTO $table (${columns.joinToString { "\"$it\"" }}) " +
                "SELECT $values FROM $table s, n WHERE s.id=?",
            arrayOf(source),
        )
    }

    private fun id(
        table: String,
        column: String,
        value: String,
    ): String =
        db.query("SELECT id FROM $table WHERE $column=?", arrayOf<Any?>(value)).use {
            check(it.moveToFirst())
            it.getString(0)
        }

    private suspend fun add(
        title: String,
        artist: String = "Artist",
        album: String = "Album",
        genre: String = "",
        composer: String = "",
        disc: Int = 0,
        number: Int = 0,
    ): String {
        val value =
            LibraryPolicy.build(
                MetadataRead(
                    track =
                        Track(
                            path = "/Music/$title.flac",
                            title = title,
                            rawArtistNames = artist,
                            rawGenreNames = genre,
                            rawComposerNames = composer,
                            mtime = 1,
                            trackNumber = number,
                            discNumber = disc,
                        ),
                    album = Album(title = album),
                ),
                LibrarySettings(),
                Md5LibraryIdentity::id,
            )
        library.persist(value)
        return value.track.id
    }

    private fun <T> StateFlow<T>.collected(): StateFlow<T> = also { flow -> scope.launch { flow.collect {} } }

    private suspend fun await(condition: () -> Boolean) =
        awaitConditionSuspend(
            timeoutMs = 30_000,
            message = "condition did not become true",
            pumpMain = true,
            pollMs = 10,
            condition = condition,
        )
}
