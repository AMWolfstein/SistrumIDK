package com.amwolfstein.sistrum.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.amwolfstein.sistrum.R
import com.amwolfstein.sistrum.library.model.LibraryAlbum
import com.amwolfstein.sistrum.library.model.LibraryTrack
import com.amwolfstein.sistrum.player.PlaybackQueueSnapshot
import com.amwolfstein.sistrum.ui.components.AlbumRow
import com.amwolfstein.sistrum.ui.components.ArtistContextMenu
import com.amwolfstein.sistrum.ui.components.DetailActionRow
import com.amwolfstein.sistrum.ui.components.DetailAlbumCard
import com.amwolfstein.sistrum.ui.components.DetailArtistCard
import com.amwolfstein.sistrum.ui.components.DetailArtworkHeader
import com.amwolfstein.sistrum.ui.components.DetailBackButton
import com.amwolfstein.sistrum.ui.components.DetailFeaturedAlbumCard
import com.amwolfstein.sistrum.ui.components.DetailSectionHeader
import com.amwolfstein.sistrum.ui.components.DetailTrackRow
import com.amwolfstein.sistrum.ui.components.HeroCard
import com.amwolfstein.sistrum.ui.components.MaterialSymbol
import com.amwolfstein.sistrum.ui.components.MaterialSymbols
import com.amwolfstein.sistrum.ui.components.SelectableTrackList
import com.amwolfstein.sistrum.ui.components.TrackContextArtist
import com.amwolfstein.sistrum.ui.components.TrackContextBottomSheetRequest
import com.amwolfstein.sistrum.ui.components.TrackContextMenu
import com.amwolfstein.sistrum.ui.components.TrackContextMenuActions
import com.amwolfstein.sistrum.ui.components.rememberDetailGlassState
import com.amwolfstein.sistrum.ui.theme.ArtistDimensions
import com.amwolfstein.sistrum.ui.theme.DetailIcons
import com.amwolfstein.sistrum.ui.theme.LocalDetailTokens
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun ArtistDetailsContent(
    uiState: ArtistDetailsUiState,
    modifier: Modifier = Modifier,
    listState: LazyListState,
    contentPadding: PaddingValues = PaddingValues(),
    hazeState: HazeState? = null,
    libraryState: ArtistDetailsUiState = uiState,
    onBack: () -> Unit = {},
    onPlay: () -> Unit = {},
    onShuffle: () -> Unit = {},
    onPlayNext: (List<String>) -> Unit = {},
    onAddToQueue: (List<String>) -> Unit = {},
    onTrackContextBottomSheet: (TrackContextBottomSheetRequest) -> Unit = {},
    onAlbumClick: (LibraryAlbum) -> Unit = {},
    onTrackClick: (String) -> Unit = {},
    onEditArtwork: () -> Unit = {},
    playbackQueue: PlaybackQueueSnapshot = PlaybackQueueSnapshot(),
    onTrackFavoriteToggle: ((String, Boolean) -> Unit)? = null,
    onTrackArtistClick: ((TrackContextArtist) -> Unit)? = null,
) {
    val artist = uiState.artist
    val tokens = LocalDetailTokens.current
    val glass = rememberDetailGlassState(reduceTransparency = hazeState == null)
    Box(modifier.fillMaxSize().background(tokens.artworkPalette.background)) {
        if (artist == null) {
            when {
                uiState.loading -> {
                    Text(
                        stringResource(R.string.library_menu_loading),
                        Modifier.align(androidx.compose.ui.Alignment.Center),
                        color = tokens.artworkPalette.onBackground,
                    )
                }

                else -> {
                    HeroCard(
                        symbol = MaterialSymbols.Person,
                        title = stringResource(if (uiState.failed) R.string.library_phase_failed else R.string.artist_details_empty_title),
                        description =
                            stringResource(
                                if (uiState.failed) {
                                    R.string.library_search_error_description
                                } else {
                                    R.string.artist_details_empty_description
                                },
                            ),
                        modifier = Modifier.fillMaxSize().padding(contentPadding),
                    )
                }
            }
        } else {
            var similar by remember(artist.id) { mutableStateOf(emptyList<SimilarArtist>()) }
            LaunchedEffect(libraryState, artist.id) {
                similar = withContext(Dispatchers.Default) { similarArtists(libraryState, artist.id) }
            }
            val releases = remember(uiState) { artistReleases(uiState) }
            val recent = remember(uiState) { newestAlbum(releases.albums, uiState.tracks) }
            val albumsById = remember(uiState.albums) { uiState.albums.associateBy { it.id } }
            val editable = canEditArtistArtwork(uiState, artist.id)
            val shortest = LocalConfiguration.current.run { minOf(screenWidthDp, screenHeightDp).toFloat() }
            val scale = LocalDensity.current.fontScale
            val shelfPadding = PaddingValues(horizontal = ArtistDimensions.albumShelfListPaddingDp.dp)
            var menu by remember(artist.id) { mutableStateOf(false) }
            var allSongs by rememberSaveable(artist.id) { mutableStateOf(false) }
            var allAlbums by rememberSaveable(artist.id) { mutableStateOf(false) }
            val trackRow: @Composable (LibraryTrack) -> Unit = { track ->
                var expanded by remember(track.id) { mutableStateOf(false) }
                val album = albumsById[track.albumKey()]
                TrackContextMenu(
                    track = track,
                    expanded = expanded,
                    onDismiss = { expanded = false },
                    actions =
                        TrackContextMenuActions(
                            favorite = onTrackFavoriteToggle != null,
                            goToAlbum = album != null,
                            goToArtists = onTrackArtistClick != null,
                        ),
                    playbackQueue = playbackQueue,
                    onPlayNext = { onPlayNext(listOf(it.id)) },
                    onAddToQueue = { onAddToQueue(listOf(it.id)) },
                    onFavoriteChange = { item, favorite -> onTrackFavoriteToggle?.invoke(item.id, favorite) },
                    onGoToAlbum = { album?.let(onAlbumClick) },
                    onGoToArtist = { onTrackArtistClick?.invoke(it) },
                    onBottomSheetRequested = onTrackContextBottomSheet,
                ) {
                    DetailTrackRow(
                        title = track.title,
                        artist = track.artists,
                        artworkPath = track.artworkPath ?: album?.artworkPath,
                        onClick = { onTrackClick(track.id) },
                        onMoreClick = { expanded = true },
                        onLongClick = { expanded = true },
                        isCurrent = playbackQueue.currentTrackId == track.id,
                    )
                }
            }
            SelectableTrackList("artist:${artist.id}", uiState.tracks) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().testTag("artist.detail"),
                    state = listState,
                    contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding()),
                ) {
                    item("hero") {
                        DetailArtworkHeader(
                            artistName = artist.name,
                            artworkPath = artist.artworkPath,
                            hazeState = glass,
                            subtitle =
                                stringResource(
                                    R.string.artist_details_summary,
                                    pluralStringResource(R.plurals.artist_details_album_count, uiState.albums.size, uiState.albums.size),
                                    pluralStringResource(R.plurals.artist_details_track_count, uiState.tracks.size, uiState.tracks.size),
                                ),
                        )
                        DetailActionRow(onShuffle, onPlay, hazeState = glass) {
                            ArtistContextMenu(
                                trackIds = remember(uiState.tracks) { uiState.tracks.map { it.id } },
                                expanded = menu,
                                onDismiss = { menu = false },
                                onPlayNext = onPlayNext,
                                onAddToQueue = onAddToQueue,
                                onBottomSheetRequested = onTrackContextBottomSheet,
                                addToPlaylistOnly = true,
                                onEditArtwork = if (editable) onEditArtwork else null,
                                hazeState = hazeState,
                                playbackQueue = playbackQueue,
                            ) {
                                IconButton(onClick = { menu = true }) {
                                    MaterialSymbol(
                                        DetailIcons.more,
                                        stringResource(R.string.artist_row_more_options),
                                        size = 24.dp,
                                        tint = tokens.artworkPalette.onBackground,
                                    )
                                }
                            }
                        }
                        if (!editable || uiState.failed) {
                            Text(
                                stringResource(
                                    if (uiState.failed) R.string.library_search_error_description else R.string.artist_artwork_sync_only,
                                ),
                                modifier = Modifier.padding(horizontal = 24.dp).testTag("artistArtwork.syncOnly"),
                                style = tokens.typography.bodySmall,
                                color = tokens.artworkPalette.onBackgroundVariant,
                            )
                        }
                    }
                    if (recent != null) {
                        item("recent") {
                            DetailFeaturedAlbumCard(
                                title = recent.title,
                                metadata = albumLabel(recent),
                                subtitle = stringResource(R.string.artist_recent_album),
                                artworkPath = recent.artworkPath,
                                onClick = { onAlbumClick(recent) },
                                hazeState = glass,
                            )
                        }
                    }
                    if (uiState.tracks.isNotEmpty()) {
                        item("songs") {
                            DetailSectionHeader(
                                title = stringResource(R.string.artist_top_songs),
                                onShowAll = if (uiState.tracks.size > ArtistDimensions.tracksPerPage) ({ allSongs = !allSongs }) else null,
                                showAllLabel = expandLabel(allSongs),
                            )
                        }
                        items(
                            if (allSongs) uiState.tracks else uiState.tracks.take(ArtistDimensions.tracksPerPage),
                            key = { "song:${it.id}" },
                        ) { trackRow(it) }
                    }
                    if (releases.albums.isNotEmpty()) {
                        item("albums") {
                            DetailSectionHeader(
                                title = stringResource(R.string.library_albums),
                                onShowAll = { allAlbums = !allAlbums },
                                showAllLabel = expandLabel(allAlbums),
                            )
                        }
                        if (allAlbums) {
                            items(releases.albums, key = { "album:${it.id}" }) { album ->
                                AlbumRow(
                                    title = album.title,
                                    artist = album.artist.ifBlank { artist.name },
                                    artworkPath = album.artworkPath,
                                    onClick = { onAlbumClick(album) },
                                )
                            }
                        } else {
                            item("shelf") {
                                AlbumShelf(releases.albums, shortest, scale, shelfPadding, onAlbumClick)
                            }
                        }
                    }
                    if (releases.featured.isNotEmpty() || releases.guests.isNotEmpty()) {
                        item("features") {
                            DetailSectionHeader(stringResource(R.string.artist_featured_on))
                            if (releases.featured.isNotEmpty()) AlbumShelf(releases.featured, shortest, scale, shelfPadding, onAlbumClick)
                        }
                        items(releases.guests, key = { "guest:${it.id}" }) { trackRow(it) }
                    }
                    if (similar.isNotEmpty()) {
                        item("similar") {
                            DetailSectionHeader(stringResource(R.string.artist_similar))
                            LazyRow(contentPadding = shelfPadding) {
                                items(similar, key = { it.artist.id }) { match ->
                                    val other = match.artist
                                    DetailArtistCard(
                                        name = other.name,
                                        subtitle = pluralStringResource(R.plurals.artist_details_track_count, match.count, match.count),
                                        artworkPath = other.artworkPath,
                                        shortestSideDp = shortest,
                                        textScale = scale,
                                        onClick = { onTrackArtistClick?.invoke(TrackContextArtist(other.id, other.name)) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        DetailBackButton(onBack, Modifier.statusBarsPadding().padding(start = 16.dp, top = 8.dp), glass)
    }
}

@Composable
private fun expandLabel(expanded: Boolean) = stringResource(if (expanded) R.string.insight_show_less else R.string.artist_show_all)

@Composable
private fun albumLabel(album: LibraryAlbum): String {
    val label = stringResource(R.string.sort_album)
    return if (album.year > 0) "$label · ${album.year}" else label
}

@Composable
private fun AlbumShelf(
    albums: List<LibraryAlbum>,
    shortest: Float,
    scale: Float,
    padding: PaddingValues,
    onAlbumClick: (LibraryAlbum) -> Unit,
) {
    LazyRow(Modifier.testTag("artist.albums"), contentPadding = padding) {
        items(albums, key = { it.id }) { album ->
            DetailAlbumCard(
                title = album.title,
                subtitle = albumLabel(album),
                artworkPath = album.artworkPath,
                shortestSideDp = shortest,
                textScale = scale,
                onClick = { onAlbumClick(album) },
            )
        }
    }
}
