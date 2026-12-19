package com.amwolfstein.sistrum.ui.screens

import com.amwolfstein.sistrum.library.model.LibraryAlbum
import com.amwolfstein.sistrum.library.model.LibraryArtist
import com.amwolfstein.sistrum.library.model.LibraryTrack

internal data class ArtistReleases(
    val albums: List<LibraryAlbum>,
    val featured: List<LibraryAlbum>,
    val guests: List<LibraryTrack>,
)

internal fun artistReleases(page: ArtistDetailsUiState): ArtistReleases {
    val id = page.artist?.id
    val byAlbum = page.tracks.groupBy { it.albumKey() }
    val (featured, albums) =
        page.albums.partition { album ->
            val owners = album.artistLinks.map { it.first }.filter(String::isNotBlank)
            owners.isNotEmpty() && id !in owners && byAlbum[album.id].orEmpty().any { id in it.creditIds("artists") }
        }
    val guests =
        page.albumlessTracks.filter {
            val credits = it.creditIds("artists")
            id in credits && credits.first() != id
        }
    return ArtistReleases(albums, featured, guests)
}

internal fun newestAlbum(
    albums: List<LibraryAlbum>,
    tracks: List<LibraryTrack>,
): LibraryAlbum? {
    val counts = tracks.groupingBy { it.albumKey() }.eachCount()
    return albums.minWithOrNull(
        compareByDescending<LibraryAlbum> { it.releaseDate.ifBlank { it.originalDate } }
            .thenByDescending { counts[it.id] ?: 0 }
            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.title }
            .thenBy { it.id },
    )
}

internal data class SimilarArtist(
    val artist: LibraryArtist,
    val count: Int,
    val sharedTracks: Int,
    val sharedGenres: Int,
)

// Only the Artist composition requests this projection, off the UI thread.
internal fun similarArtists(
    library: ArtistDetailsUiState,
    id: String,
): List<SimilarArtist> {
    val own = library.artistTrackIds[id].orEmpty()
    if (own.isEmpty()) return emptyList()
    val genres = library.tracks.associate { it.id to it.creditIds("genres") }

    fun genresOf(ids: Set<String>) = ids.flatMapTo(mutableSetOf()) { genres[it].orEmpty() }
    val ownGenres = genresOf(own)
    return library.allArtists
        .mapNotNull { artist ->
            if (artist.id == id) return@mapNotNull null
            val ids = library.artistTrackIds[artist.id].orEmpty()
            val tracks = ids.count(own::contains)
            val overlap = if (ownGenres.isEmpty()) 0 else genresOf(ids).count(ownGenres::contains)
            if (tracks == 0 && overlap == 0) null else SimilarArtist(artist, ids.size, tracks, overlap)
        }.sortedWith(
            compareByDescending<SimilarArtist> { it.sharedTracks }
                .thenByDescending { it.sharedGenres }
                .thenBy(String.CASE_INSENSITIVE_ORDER) { it.artist.name }
                .thenBy { it.artist.id },
        )
}
