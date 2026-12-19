Task: M004-T006
Reviewer: Anubis
Snapshot: 96f467b4f3644ca8184c52095fce199fc03be3a8e496a494ebb6236f9fa1b77a
Findings: []
Notes:
Ran `workflow/cli.py fingerprint` (read-only). The output matched the expected value, and the stored checks are all 0 with `checked` equal to that snapshot. The branch is UI-upgrade at HEAD b744fbd. Nothing is staged, and only app source, tests and resources changed besides the T006 evidence files.

(1) Functions preserved. Play and Shuffle use the same onArtistPlay(id, false/true). Track tap uses the same onArtistTrackPlay. The artist options menu is the same ArtistContextMenu (Play next, queue, playlist, artwork edit gated by canEditArtistArtwork). Every track row goes through TrackContextMenu, which keeps favorite toggling, Go to album (now available on album tracks too), Go to artist and the bottom-sheet requests (info/metadata/lyrics). Selection is preserved: TrackContextMenu wraps its anchor in SelectableTrackRow, and SelectableTrackList now covers all artist tracks instead of only loose ones. The old screen had no rating callback, so nothing was lost there. Album and similar-artist navigation use the existing OpenAlbumDetails/OpenArtistDetails intents. Back uses AppIntent.NavigateBack. States: loading when the snapshot is null (initial state loading = true), the failed flag with cached rows kept, the original unavailable HeroCard, and the sync-only artwork note.

(2) Scope. There is no share/profile pill, Videos, Live performances, Playlists by artist, About or listener numbers, and nothing online. Featured on (artistReleases) requires an album owner list that excludes this artist plus a track credit for the artist. Loose tracks require this artist in the credits but not first. Jointly owned or unowned albums stay in Albums, and the section is hidden when empty. Fans might also like (similarArtists) excludes self and zero matches and sorts by shared tracks, then shared genres, then name and id. It shows the local track count only, runs on Dispatchers.Default, reads existing state only and is hidden when empty. newestAlbum orders by release date (originalDate fallback, undated last), then higher local track count, then case-insensitive title and id, as stated. Singles/EPs are merged into Albums. There is no star button. The third action is the existing options menu.

(3) Tests. 6 new real tests: 5 in ArtistShelvesTest (date/count/title rule, guest vs joint albums, loose lead-artist rule, ranking with counts and empty result, genre tie-break) and 1 Light Compose test in ArtistArtworkMenuTest (Shuffle, Play, Back callbacks, hidden empty shelves, Show all reveals the 6th song). Changed tests, all legitimate and none weakened:
- ArtistDetailsContentTest: the old divider-count asserts are replaced by shelf-card counts (2 and 1) plus "Show all/Show less" and an explicit assertDoesNotExist for the old divider. The album-click assert is kept. "Artist options" is scrolled into view before clicking, and the Play next and playlist assertions are unchanged.
- LibraryScreensDeviceTest: adds a scroll to "Song" before the same click and assert.
- LibraryBrowserActionsParityTest: vertical top order becomes horizontal left order for the shelf, plus a new distinct-positions assert.
- LibraryScreensHostTest: only the artist branch changes, because artist pages now list album tracks per scope. It asserts that Alpha/Bravo are displayed and that tapping "Inside" plays "1". The genre and composer branches keep the original assertDoesNotExist.
- ShellSelectionParityTest: drops only the fixture line albumlessTracks = presentationTracks, which mislabeled album tracks as loose. Selection now covers uiState.tracks, and every selection assertion is unchanged.
No @Test removed, no @Ignore.

(4) strings.xml: no removed lines in any locale. The 5 new keys (artist_recent_album, artist_top_songs, artist_show_all, artist_featured_on, artist_similar) appear exactly once in all 13 files. Reused keys (insight_show_less, library_menu_loading, library_phase_failed, library_search_error_description, sort_album) exist in the default and full locales. values-en is a pre-existing partial override that falls back to the default.

(5) Glue. `git diff -w` on App.kt shows only that Artist is removed from the shell hero-gradient and back-tint lists and that StackPageHeader is wrapped in `if (currentPage != ArtistDetails)`. The wrapped block holds only the header and its action buttons, and the sheets and dialogs after it are untouched. AppDestinationContent swaps onHeroColorChanged for libraryState and onBack. ArtistDetailsViewModel adds loading/failed passthrough and generalizes the private artistIds() into creditIds(key) with the same parsing. Membership and filtering logic are unchanged. No Room/schema, FFmpeg, scanning, Lua, playback service, build or other-screen changes.

(6) Removed components. Only the private ArtistAlbumDividerTag constant was removed. grep finds no remaining "ArtistAlbumDividerTag", "artist-detail-album-divider" or artist onHeroColorChanged reference in main sources. ArtworkHeroBackdrop, DetailHero, AlbumRow, albumlessTrackRows and ArtistContextMenu stay in their other consumers and were not deleted.

(7) No fontFamily in Artist*.kt. No direct Haze calls: only the pre-existing HazeState type import, and glass comes from rememberDetailGlassState and the T005 components. Colors come from LocalDetailTokens (artworkPalette, typography). No dependency or build-file change.

(8) Annotation count: 1244 unit and 383 device @Test. Existing XML reports: testDevDebugUnitTest and testProdDebugUnitTest are both 172 suites, 1244 tests, 0 failures, 0 errors, 0 skipped. Both include ArtistShelvesTest (5 tests) and the new ArtistArtworkMenuTest case.

Non-blocking: release dates compare as strings, so "2025-01-01" sorts as newer than "2025". The header album count includes Featured-on albums. "Top songs" is the first five in playback order, not a popularity ranking, as the notes say.

Not run by me: Gradle (I relied on the existing reports and the official check), device tests, on-device rendering in Light/Dark, glass modes, scrolling performance.
Verdict: PASS
