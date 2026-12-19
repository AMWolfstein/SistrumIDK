package com.amwolfstein.sistrum.ui.screens

import com.amwolfstein.sistrum.library.model.LibraryAlbum
import com.amwolfstein.sistrum.library.model.LibraryArtist
import com.amwolfstein.sistrum.library.model.LibraryTrack
import org.junit.Assert.assertEquals
import org.junit.Test

class ArtistShelvesTest {
    private val artist = LibraryArtist("a", "Singer")
    private val record = LibraryAlbum("one", "Z", releaseDate = "2025-06")
    private val second = record.copy(id = "two", title = "A")

    @Test
    fun newestDateWinsThenTrackCountThenTitle() {
        val albums = listOf(record, second)
        val tracks = listOf(LibraryTrack("1", "Song", "Singer", albumId = "one"))
        assertEquals(second, newestAlbum(albums, emptyList()))
        assertEquals(record, newestAlbum(albums, tracks))
        val newer = second.copy(releaseDate = "2025-07")
        assertEquals(newer, newestAlbum(listOf(record, newer), tracks))
        assertEquals(null, newestAlbum(emptyList(), tracks))
    }

    private fun track(
        id: String,
        credits: String,
        genre: String = "pop",
    ) = LibraryTrack(
        id,
        id,
        "Singer",
        metadataJson =
            """{"artists":[${credits.map { """{"id":"$it"}""" }.joinToString()}],"genres":[{"id":"$genre"}]}""",
    )

    @Test
    fun guestAlbumsRequireTrackCreditAndExcludeJointlyOwnedReleases() {
        val guest = record.copy(artistLinks = listOf("b" to "Singer"))
        val own = second.copy(artistLinks = guest.artistLinks + ("a" to "Singer"))
        val song = track("1", "ba")
        val page =
            ArtistDetailsUiState(artist, listOf(guest, own), listOf(song.copy(albumId = "one"), song.copy(id = "2", albumId = "two")))
        assertEquals(listOf(guest), artistReleases(page).featured)
        assertEquals(listOf(own), artistReleases(page).albums)
        assertEquals(emptyList<LibraryAlbum>(), artistReleases(page.copy(tracks = listOf(track("3", "b").copy(albumId = "one")))).featured)
    }

    @Test
    fun looseGuestSongsRespectLeadArtistAndIgnoreMissingCredits() {
        val songs = listOf(track("1", "ba"), track("2", "ab"), track("3", ""))
        assertEquals(listOf(songs.first()), artistReleases(ArtistDetailsUiState(artist, tracks = songs, albumlessTracks = songs)).guests)
    }

    @Test
    fun sharedTracksRankBeforeDistinctGenresAndCountAllLocalCredits() {
        val library =
            ArtistDetailsUiState(
                tracks =
                    listOf(
                        track("1", "abc"),
                        track("2", "ac", "rock"),
                        track("3", "d", "rock"),
                        track("4", "b"),
                        track("5", "e", "jazz"),
                    ),
                allArtists = "abcde".map { LibraryArtist(it.toString(), it.toString()) },
                artistTrackIds =
                    mapOf(
                        "a" to setOf("1", "2"),
                        "b" to setOf("1", "4"),
                        "c" to setOf("1", "2"),
                        "d" to setOf("3"),
                        "e" to setOf("5"),
                    ),
            )
        assertEquals(listOf("c" to 2, "b" to 2, "d" to 1), similarArtists(library, "a").map { it.artist.id to it.count })
        assertEquals(emptyList<SimilarArtist>(), similarArtists(library, "e"))
        assertEquals(listOf("c", "b"), similarArtists(library.copy(tracks = emptyList()), "a").map { it.artist.id })
    }

    @Test
    fun equalSharedTrackCountsUseGenreOverlapBeforeName() {
        val library =
            ArtistDetailsUiState(
                tracks = listOf(track("1", "abc"), track("2", "a", "rock"), track("3", "c", "rock")),
                allArtists = listOf(artist, LibraryArtist("b", "Alpha"), LibraryArtist("c", "Zulu")),
                artistTrackIds = mapOf("a" to setOf("1", "2"), "b" to setOf("1"), "c" to setOf("1", "3")),
            )
        assertEquals(listOf("c", "b"), similarArtists(library, "a").map { it.artist.id })
    }
}
