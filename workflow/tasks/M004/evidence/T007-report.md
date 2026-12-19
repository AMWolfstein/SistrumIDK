# M004-T007 Artist milestone validation

Source under test is `UI-upgrade` at `db2f3dc`. T007 leaves the reviewed app code intact. This is a local validation report. The mission remains open for review and user approval.

## Screen and dependencies

- `ArtistDetailsContent` uses DetailArtworkHeader, DetailBackButton, DetailActionRow (Shuffle, Play, existing ArtistContextMenu), DetailFeaturedAlbumCard, DetailSectionHeader, DetailTrackRow, DetailAlbumCard and DetailArtistCard. Static local images, existing app font, theme tokens, draw-only entrance and press animation. The Artist route suppresses the redundant shell header and gradient. No replacement navigation, player or bottom bar.
- The only new library coordinates in M004 are `dev.chrisbanes.haze:haze-glass:2.3.0` and `dev.chrisbanes.haze:haze-blur-materials:2.3.0`. Haze core and blur were already present. No new screenshot library. DetailGlassRendering owns Haze integration. Full is the default with legacy fallback on API 31/32. Lightweight draws static tint and rim. Blur Only clips the blur to the control shape. Reduced transparency disables the detail capture state.
- Consumer proof from production sources: `git grep -n ArtistAlbumDividerTag b744fbd -- mobile/androidApp/src/main` found only the private declaration and two usages at ArtistDetailsContent.kt lines 40, 137 and 144. Searching the current main source for both the symbol and `artist-detail-album-divider` returns zero. The old Artist body and divider sites were replaced in place. No standalone shared component was deleted. Album, Composer, Genre and Playlist retain DetailHero and ArtworkHeroBackdrop. Composer and Genre use albumlessTrackRows. LibraryAlbumsContent uses AlbumRow. LibraryArtistsContent uses ArtistContextMenu. The artwork editor remains in MainActivity.

## Offline behavior and outstanding review observations

- LocalDetailSnapshots builds artistTrackIds from track, track album-artist and album credits. ArtistShelves uses the already loaded snapshot. Featured on requires a track credit and a known album owner list excluding this artist. Joint ownership stays in Albums. Loose songs require a different first artist and the selected artist later in the credits. Empty shelves are hidden.
- Similar artists exclude self and unrelated rows. Rank by shared tracks descending, then distinct shared genre IDs descending, then name and ID. Without genres, shared tracks suffice. Cards show local track counts. No listener estimates, online sections, profile/share pill, video, live appearances, artist playlists or About.
- Singles and EPs share Albums because LibraryAlbum provides no reliable release type. No artist favorite action exists, so the existing options menu occupies the third slot. Track favorites, metadata, navigation, artwork editing, selection and queue actions retain their original handlers. There was no separate Artist rating action. Top songs preserves grouped playback order. Tapping a track uses its album or loose-track group. Loading, failed read with cached data and unavailable states remain distinct.
- Recent release excludes guest albums. Compare canonical release date descending, original date as fallback, then local track count descending, title ignoring case ascending and ID. Two T006 review observations remain open by design. Text sorting places a more specific date after a bare year chronologically, so 2025-01-01 wins over 2025. The summary counts all associated albums including Featured on, while the main Albums shelf excludes guests. Changing either policy requires deciding the meaning of incomplete dates and the scope of the summary. No silent change to the approved snapshot.

## Source comparison

Values below come from T001-source-audit sections 1 and 2, T003 through T005 notes and the actual Kotlin call sites. They are not measurements from screenshots.

| Area | Reference | Sistrum |
|---|---|---|
| Artwork and name | BitChord lifts the title over the artwork foot with a 64 dp offset and 44 dp allowance. Mornye uses a collapsing header, 30 logical-pixel mobile name and width minus 48. | Static scrolling header with a fixed 44 dp Back button. Photo height clamps 0.76 × width to 240–340 dp. The 34 sp, weight 800 name sits below the image with 20 dp side padding, then a local summary. No online signature, listener block or stretch. |
| Controls | BitChord side/center 52/70 dp. Mornye 50/74 dp, 24 dp spacing, 16 dp top gap and 94 dp action budget. | Shuffle 50 dp, Play 74 dp, 24 dp spacing, 74 dp row. The summary ends with 14 dp padding instead of a separate 16 dp spacer and 94 dp budget. Overflow is the app IconButton. Play has a clear triangle, white disc in Dark and black in Light for contrast. Haze replaces BitChord backdrop optics. |
| Recent card | Mornye 20/28/20/0 outer padding, 12 dp inner padding, 96 dp cover with 6 dp corners and 44 dp download action. | Matches padding and cover size. BitChord continuous 24 dp card and 12 dp cover corners. No download control or trailing gap. |
| Songs and headings | Mornye 16/24/16/12 title padding, five 64 dp rows in a 320 dp pager with page dots. | Same heading padding. Rows have 64 dp minimum, 20/8/10/8 padding, 48 dp artwork and 12 dp gap. Five initially with inline expansion, no fixed pager, dots or inset dividers. |
| Shelves | Mornye 12 dp list inset, 4 dp card margins, responsive 140 dp baseline at 390 dp shortest side, overflow chevron. | Same inset and margins. Tile scale clamps to 0.82–1.05, adjusted for font scale. Height is a minimum of tile + 64 dp + text adjustment. Albums always offers text Show all and expands vertically. BitChord 10 dp cover corners and circular related artist images. |

## Local APK

- Directory `/home/amwolfstein/OpenBot/Shared/Transfers/M004/`
- File `Sistrum-M004-db2f3dc-prod-release-debug-signed.apk`, 11,557,848 bytes. Adjacent `.sha256` and `.size.txt` files record the digest and byte count.
- SHA-256 `1a25f787b801a347c894b851c4c2a4ab6920772473119761b72db647fced9320`. Verified the copied artifact with `sha256sum -c`.
- From mobile, ran `./gradlew --no-configuration-cache -I /tmp/m004-t007-sign.gradle :androidApp:assembleProdRelease -x lintVitalAnalyzeProdRelease`. Successful. A temporary Gradle init script used the Android application plugin's finalizeDsl hook to assign the existing debug signing configuration to release for this invocation only. No project signing changes.
- Android build tools 36.0.0: `apksigner verify --verbose --print-certs` verified one Android Debug signer and APK v2 signature. `zipalign -c 4` passed. `aapt2 dump badging` confirms com.amwolfstein.sistrum, 1.0.0 (10000), MainActivity, arm64-v8a, min API 31, target 37. Local testing only. Updating an installed app requires compatible signing. Installation was not verified.

## Host captures and interaction

- Existing Robolectric API 35, native graphics, Dev Debug and Compose captureToImage. The temporary test mounted ArtistDetailsContent, the app theme, anchored menu host and active detail glass state. It supplied a synthetic local library (Lumen, four albums, five tracks, generated static sample covers), not private media. The shell, mini player and bottom bar are outside this capture. No mock screen or postprocessing.
- At 390 × 1860 dp, xhdpi, all six host renders completed with the similar-artist heading visible. Each PNG is 780 × 3720 px. This extra-tall viewport shows the whole screen content in one render. The separate 390 × 844 dp checks scrolled to the similar-artist heading, verified Back was still visible, returned to index zero and checked Play. All six passed. The temporary probes were moved outside the source tree before the full suites.
- Files in the APK directory are also bundled in `Artist-host-screenshots.zip` with `screenshots.sha256`. Checksums verified. A pixel comparison of each mode against Full within each theme detected changes in the upper screen and none below row 1210. Host output does not establish hardware shader behavior or device performance.

| Theme | Full | Lightweight | Blur Only |
|---|---|---|---|
| Light | Artist-Light-Full.png | Artist-Light-Lightweight.png | Artist-Light-BlurOnly.png |
| Dark | Artist-Dark-Full.png | Artist-Dark-Lightweight.png | Artist-Dark-BlurOnly.png |

## Review and tests

The checked-in independent reviews T001 through T006 all record PASS. T006 had no blocking findings. T007 has not received independent review. No workflow CLI checks or state changes were run for this assignment. The two non-blocking observations above remain visible for review. Host fixtures illustrate the inclusive count with three main albums and one guest album.

Ran from mobile with the existing host JNI libraries:

```sh
./gradlew -PlyricsHostLibrary=build/host-jni/libsistrum_lyrics.so -PhostJniDir=build/host-jni :androidApp:testDevDebugUnitTest --rerun :androidApp:testProdDebugUnitTest --rerun --continue
```

Build successful. Aggregated fresh XML reports, excluding no tests. The temporary capture probes were absent. Baseline source counts unchanged at 1,244 unit and 383 device tests.

| Variant | Suites | Tests | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|---:|
| Dev Debug | 172 | 1244 | 0 | 0 | 0 |
| Prod Debug | 172 | 1244 | 0 | 0 | 0 |

Git diff whitespace check passed. Only this report is new in the repository. Nothing staged, committed or pushed.

## NOT EXECUTED

- Device tests (383), APK installation, startup or an end-to-end real-library walkthrough. `adb devices` listed no attached devices.
- On-device rendering of Full, Lightweight or Blur Only in either theme, including API 31/32 fallbacks.
- Moto G75 performance, frame timing, memory or GPU measurements. No mode recommendation based on speed.
- Full Android lint and the excluded release lint analysis.
- GitHub CI, official workflow check and independent T007 review.
