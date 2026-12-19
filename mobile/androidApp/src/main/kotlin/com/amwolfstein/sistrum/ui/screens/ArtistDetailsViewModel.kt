package com.amwolfstein.sistrum.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amwolfstein.sistrum.library.model.LibraryAlbum
import com.amwolfstein.sistrum.library.model.LibraryArtist
import com.amwolfstein.sistrum.library.model.LibraryTrack
import com.amwolfstein.sistrum.library.model.metadataObject
import com.amwolfstein.sistrum.player.PlaybackController
import com.amwolfstein.sistrum.player.PlaybackRequest
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

data class ArtistDetailsUiState(
    val artist: LibraryArtist? = null,
    val albums: List<LibraryAlbum> = emptyList(),
    val tracks: List<LibraryTrack> = emptyList(),
    /** Tracks with no album row, retained as a playback group. */
    val albumlessTracks: List<LibraryTrack> = emptyList(),
    internal val allArtists: List<LibraryArtist> = emptyList(),
    internal val allAlbums: List<LibraryAlbum> = emptyList(),
    /** Desktop `artistDetails` membership, by artist ID. */
    internal val artistTrackIds: Map<String, Set<String>> = emptyMap(),
    val loading: Boolean = false,
    val failed: Boolean = false,
)

internal class ArtistDetailsViewModel(
    private val local: LocalDetailSnapshots,
    private val playbackController: PlaybackController,
) : ViewModel() {
    class Factory(
        private val local: LocalDetailSnapshots,
        private val playback: PlaybackController,
    ) : androidx.lifecycle.ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = ArtistDetailsViewModel(local, playback) as T
    }

    val uiState: StateFlow<ArtistDetailsUiState> =
        local.state
            .map { snapshot ->
                ArtistDetailsUiState(
                    loading = snapshot == null,
                    failed = snapshot?.failed == true,
                    tracks = snapshot?.tracks.orEmpty(),
                    allArtists = snapshot?.artists.orEmpty(),
                    allAlbums = snapshot?.albums.orEmpty(),
                    artistTrackIds = snapshot?.artistTrackIds.orEmpty(),
                )
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ArtistDetailsUiState(loading = true))

    fun play(
        artistId: String,
        shuffle: Boolean,
    ) {
        val tracks = artistDetailsUiStateFor(uiState.value, artistId).tracks
        if (tracks.isNotEmpty()) {
            val request = PlaybackRequest(tracks.map { it.id }, 0)
            if (shuffle) playbackController.shuffle(request) else playbackController.play(request)
        }
    }

    fun playTrack(
        artistId: String,
        trackId: String,
    ) {
        val page = artistDetailsUiStateFor(uiState.value, artistId)
        albumGroupRequest(page.tracks, page.albumlessTracks, trackId)?.let(playbackController::play)
    }

    /** For the browser menus: read when asked, as the detail page may never have loaded. */
    suspend fun orderedTrackIds(artistId: String): List<String> = local.artistTrackIds(artistId)
}

/** The artist whose details page is open, even when the aggregate `artist` field is empty. */
internal fun artistArtworkTarget(
    state: ArtistDetailsUiState,
    artistId: String,
): LibraryArtist? = artistDetailsUiStateFor(state, artistId).artist

/** Only an artist the library holds can take a manual artwork key. */
internal fun canEditArtistArtwork(
    state: ArtistDetailsUiState,
    artistId: String,
): Boolean = artistId.isNotEmpty() && state.allArtists.any { it.id == artistId }

internal fun artistDetailsUiStateFor(
    state: ArtistDetailsUiState,
    artistId: String,
): ArtistDetailsUiState {
    val artist = state.allArtists.firstOrNull { it.id == artistId }
    val credited = state.artistTrackIds[artistId]
    val artistTracks =
        state.tracks.filter { track ->
            if (credited != null) track.id in credited else artistId in track.creditIds("artists")
        }
    val albumIds = artistTracks.mapNotNullTo(mutableSetOf()) { it.albumKey() }
    val page = groupedEntityPage(artistTracks, state.allAlbums.filter { it.id in albumIds })
    return ArtistDetailsUiState(
        loading = state.loading,
        failed = state.failed,
        artist = artist,
        albums = page.albums,
        tracks = page.tracks,
        albumlessTracks = page.albumlessTracks,
        allArtists = listOfNotNull(artist),
    )
}

internal fun LibraryTrack.creditIds(key: String): Set<String> =
    metadataObject()
        ?.get(key)
        ?.let { it as? JsonArray }
        .orEmpty()
        .mapNotNull { value ->
            (value as? JsonObject)
                ?.get("id")
                ?.let { it as? JsonPrimitive }
                ?.content
                ?.takeIf(String::isNotBlank)
        }.toSet()
