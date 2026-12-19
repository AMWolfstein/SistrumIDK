# M004-T006 Artist screen

Base `UI-upgrade` at `b744fbd`. Implementation and self-check only. No index, history, workflow state or plan edits.

## Presentation and interaction

- Replaced the contents of `ArtistDetailsContent.kt` in place. T005 supplies the static artwork and fade, centered name and local summary, circular Back, Shuffle, cutout Play, recent release, section titles, rows and shelves. The screen uses app typography, Light/Dark tokens and the central glass helpers. The artwork has its own detail glass state, disabled when the app passes null for reduced transparency. Five new labels are supplied in the default and 12 existing localized strings files.
- Artist alone skips the shell's duplicate header and gradient in `App.kt`. The large indentation diff wraps the existing header. Inspect with `git diff -w`. `AppDestinationContent.kt` passes the existing Back intent and already collected aggregate artist state. Other routes, stack logic, mini player and bottom padding are unchanged.
- The third action is the existing artist options menu for ordered Play next, queue, playlist and permitted manual artwork editing. No artist favorite action exists. Track favorites stay in TrackContextMenu. The previous Artist UI exposes no separate rating callback. Track info, metadata, lyrics, artist links and other existing actions use the same complete LibraryTrack and sheet request path. Album tracks also link to their album.
- Top songs uses the first five tracks in existing grouped playback order, then Show all / Show less. No inferred popularity. Both album and loose rows use the same selection host, context menu (including long press) and playTrack callback. The existing albumGroupRequest already plays the appropriate album or loose group. Header Play and Shuffle keep the whole ordered queue. Albums expands in place to the complete vertical list.
- Initial null snapshot shows loading. A failed read uses the failure flag and keeps cached rows when available. A missing artist after loading uses the original unavailable card. The sync-only artwork message remains for an artist outside the library.

## Local projections

- `ArtistDetailsViewModel.kt` forwards snapshot loading/failure and shares its metadata ID reader. No new reads. `LocalDetailSnapshots.load` builds artistTrackIds from track artists, track album artists and album credits. This union establishes membership but cannot alone prove a guest appearance. The existing mapper writes ordered artists and genres arrays into metadataJson and album artist IDs into LibraryAlbum.artistLinks. The selected page holds only one artist, so `ArtistShelves.kt` uses the aggregate for similar artists.
- Featured on requires a track artist credit and a known album owner list excluding the selected ID. Jointly owned albums stay in Albums. Without album ownership evidence, albums stay in Albums. Loose guest tracks require another first artist and this artist later in the ordered credits. Guest albums appear once, separate from Albums. Empty sections are hidden.
- Recent album chooses the latest local non-guest release date (canonical partial ISO, original date fallback, undated last), then higher local track count, case-insensitive title ascending and ID. No reliable single/EP field exists in LibraryAlbum. All formats share Albums.
- Similar artists run on Dispatchers.Default. Sort descending by distinct shared track count, then distinct shared genre IDs, then name and ID ascending. Exclude self and zero matches. No genres means track overlap alone. Count all local tracks credited to each match. Use existing local artwork and artist navigation. No online data, listener estimates, schema, repository, scanner or playback changes.

## Consumer check

Source searches scoped to mobile/androidApp/src/main before replacement found ArtistAlbumDividerTag only in ArtistDetailsContent.kt (declaration and two divider sites). After replacement neither that symbol nor artist-detail-album-divider has a production reference. The device test checks the old divider is absent and verifies the new shelf cards. No standalone component or file qualified for deletion.

- ArtworkHeroBackdrop and DetailHero remain in Album, Composer, Genre and Playlist details.
- AlbumRow remains in LibraryAlbumsContent and Composer/Genre details. albumlessTrackRows remains in Composer/Genre details.
- ArtistContextMenu remains in LibraryArtistsContent. ArtistArtworkEditor and ArtistArtworkContent remain in MainActivity and integration settings. ArtistDetailsContent remains the navigation entry point.
- CGC was unavailable on PATH. Used source searches and compilation.

## Verification

- Added five JVM projection tests covering date/count/title ordering, guest and joint credits, loose lead order, local counts, empty results and genre tie-breaking, plus a Light Compose test for actions, hidden shelves and expanding the fifth-song cutoff. Kept existing test methods. Updated Artist assertions for horizontal album position, card counts, expansion, album-track clicks and selection, with device scrolling to offscreen rows. Other entity expectations remain.
- Initial red compile confirmed the missing projection helpers. An early filtered run overlapped another Gradle invocation and failed with EOF while reading results. Stopped that overlapping run. Only the subsequent single invocation with the host libraries counts below.
- From mobile, ran `./gradlew -PlyricsHostLibrary=build/host-jni/libsistrum_lyrics.so -PhostJniDir=build/host-jni --no-parallel :androidApp:testDevDebugUnitTest :androidApp:testProdDebugUnitTest :androidApp:compileDevDebugAndroidTestKotlin --continue`. Build successful. XML totals per variant were 172 suites, 1,244 tests, zero failures, errors or skips. Source annotation counts rose from 1,238 to 1,244 unit tests and stayed at 383 device tests. Device sources compiled only.
- ktlint clean on all 12 changed/new Kotlin files. All 13 strings files parse with exactly one of each new key. Git diff whitespace check clean. No staged changes.
- No device tests, visual comparison on hardware, frame timing, API fallback measurements, full Android lint, CI, independent review or workflow CLI checks performed here.
- Additional design verification: `./gradlew :androidApp:assembleProdRelease -x lintVitalAnalyzeProdRelease` succeeded. Output is an unsigned build artifact. No signing, installation or distribution.
