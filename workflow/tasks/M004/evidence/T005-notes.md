# M004 T005 - Shared UI components

Scope: add only the shared Artist UI components under `ui/components`, using the T003 detail tokens and the T004 centralized Haze renderer. No existing screen/component was modified or deleted; no ViewModel/repository/business logic is inside these components; no dependency, font or rendering engine was added. No staging/commit/push or state-changing `workflow/cli.py` command was run.

Baseline: branch `UI-upgrade`, HEAD `f4aec9f` (`feat(rendering): add centralized Haze glass and blur with three modes [M004-T004]`). Inputs read: `PLAN.md` (T005), `design/01-design.md`, `design/02-implementation.md`, `evidence/T001-source-audit.md`, `evidence/artist-scope-from-screenshots.md`, and the T003/T004 files.

## 1. Files

New shared component files under `mobile/androidApp/src/main/kotlin/com/amwolfstein/sistrum/ui/components/`:
- `DetailMotion.kt`: `DetailMotionTokens`, `Modifier.detailPressScale` and `Modifier.detailEntrance` (draw-only animations).
- `DetailSectionHeader.kt`: `DetailSectionHeader`.
- `DetailGlassControls.kt`: `DetailBackButton`, `DetailShuffleButton`, `DetailPlayButton`, `DetailActionRow`.
- `DetailArtworkHeader.kt`: `DetailArtworkHeader`.
- `DetailFeaturedAlbumCard.kt`: `DetailFeaturedAlbumCard`.
- `DetailTrackRow.kt`: `DetailTrackRow`.
- `DetailShelfCards.kt`: `DetailAlbumCard`, `DetailArtistCard`.

New test under `mobile/androidApp/src/test/kotlin/com/amwolfstein/sistrum/ui/components/`:
- `DetailComponentsTest.kt`: 9 unit tests (Compose Robolectric host tests for the components in Dark and Light plus a pure motion-token check).

Edited additively for review fix:
- `mobile/androidApp/src/main/kotlin/com/amwolfstein/sistrum/ui/theme/DetailColors.kt`: added `glassControlFill`, `glassControlStroke` and `playButtonFill` tokens for Light and Dark; existing token values unchanged.
- `mobile/androidApp/src/test/kotlin/com/amwolfstein/sistrum/ui/theme/DetailTokensTest.kt`: added the Play-disc/page contrast unit test for Light and Dark tokens.

No existing screen, existing component behaviour, Gradle file, font, resource, notice or manifest was changed. No component was deleted.

## 2. Components and source mapping

| Component | API / presentation | Source mapping |
|---|---|---|
| `DetailBackButton` | 44 dp circular glass Back button; `DetailIcons.back` = `MaterialSymbols.ChevronLeft`; `detailGlassSurface(hazeState, colors, CircleShape, interactive = true)` plus `glassControlFill` overlay and 1 dp `glassControlStroke` border (Light uses a visible grey fill/stroke, Dark keeps white 7%/10%); press scale; content description defaults to `R.string.navigate_back`. | BitChord toolbar Back size 44 dp (`FrostedTopBar.kt:666`), audit 1.1/5.1; Light visibility fix for the default white page; audit says use existing Material Symbols instead of SF Symbols. |
| `DetailShuffleButton` | 50 dp circular glass button, 24 dp `DetailIcons.shuffle`; same glass renderer, `glassControlFill`/`glassControlStroke`, press/hairline; label defaults to `R.string.player_shuffle`. | Mornye side action 50 dp / icon 24 dp (`artist_screen_widgets.dart:183-197`); BitChord rim/veil (`DetailScreen.kt:1788-1826`); audit 1.5/2.3. |
| `DetailPlayButton` | 74 dp BitChord Play disc: themed opaque disc with the Play triangle cut out through an offscreen layer (`BlendMode.Clear`, 0.56 icon scale, round-joined 2-unit stroke), press scale and `R.string.player_play` semantics. Disc uses `colors.playButtonFill`: **black on Light** (visible on the white default page) and **white on Dark** (BitChord Dark look); the cutout shows the page behind. The Play disc is intentionally the solid BitChord primary control, not a Haze Glass surface. | BitChord `PlayCircle` (`DetailScreen.kt:1735-1781`), Mornye centre size 74 dp (`artist_screen_widgets.dart:202-220`); audit 1.5/2.3/6.2; review fix for Light visibility. |
| `DetailActionRow` | Full-width centred Row, height 74 dp, spacing 24 dp, `DetailShuffleButton` + `DetailPlayButton` + optional trailing slot for a future local third action; entrance animation; no layout branching by mode. | Mornye action row geometry 16 top gap + 74 row + 24 spacing; BitChord appearance; audit 2.3/7. |
| `DetailArtworkHeader` | `BoxWithConstraints` computes artwork height with `ArtistDimensions.headerArtworkHeightDp(width)` (0.76 ratio clamped 240..340 dp); full-bleed static local artwork (`rememberArtworkThumbnail`); when `hazeState != null` a duplicate image uses `detailArtworkFootBlur()` (Haze own-content 48 dp blur + 0.55/0.85 mask); wash scrim stops 0.45 transparent, 0.65 wash 0.30, 0.82 wash 0.72, 0.94 wash 0.95, 1.0 wash; fallback gradient + Person symbol; registers artwork with `detailGlassSource(hazeState, key = "artist-artwork")`; default `hazeState = rememberDetailGlassState()`; centred `displayLarge` artist name with optional subtitle; horizontal padding 20, name top 14/bottom 7 (BitChord fallback name). | Audit 1.3/1.4/2.2 and screen scope: static local artwork only, no Canvas/network; uses T004 shared blur/source helpers. |
| `DetailSectionHeader` | Row with Mornye padding start/end 16, top 24, bottom 12; title `headlineMedium` in `palette.onBackground`; optional `Show all` `titleSmall` in `palette.accent` with caller callback. `showAllLabel` defaults to `"Show all"` because Sistrum currently has no `show_all` string resource; T006 can pass a localized label. | Mornye rhythm (`artist_screen_widgets.dart:863-876, 1294`), BitChord `SectionHeading` (`DetailScreen.kt:2029-2065`); audit 1.7/2.4/2.5. |
| `DetailFeaturedAlbumCard` | Outer padding 20/28/20/0; `detailGlassSurface` with `DetailShapes.topRelease` (24 dp continuous); inner padding 12; 96 dp cover in `DetailShapes.featuredCover` (12 dp) with elevated fill + `coverHairline`; 12 dp cover-text gap; 2 dp line gap; metadata/subtitle `bodyMedium` in `colors.secondaryText` (onBackground alpha 0.55); title `titleLarge` lineHeight 22 sp, max 2 lines in `palette.onBackground`; click/long-click callbacks; press scale and entrance. | Mornye featured card layout (`artist_featured_album_card.dart:95-153`), BitChord top-release appearance (`DetailScreen.kt:2248-2367`), T003 decision; audit 1.6/2.6 and scope "newest local album" slot. No online download/save button. |
| `DetailTrackRow` | Row minimum height 64 dp; padding start 20, top 8, end 10, bottom 8; 48 dp cover in `DetailShapes.compactTrackArt` (7 dp) with elevated fill/hairline; 12 dp gap; `titleMedium` title (current track uses `palette.accent`), `bodyMedium` subtitle in `palette.onBackgroundVariant`, both single-line ellipsis; optional 20 dp overflow symbol (`DetailIcons.more`) with callback. Hooks are `onClick`, `onLongClick`, `onMoreClick`; selection (`SelectableTrackRow`), favorite/context actions (`TrackContextMenu`/`TrackContextMenuEntries`) remain existing caller plumbing for T006, with no business logic in this row. | Audit 1.7/2.4 and mapping section 4; Mornye row rhythm/cover/gap, BitChord radius/typography. |
| `DetailAlbumCard` | Horizontal shelf tile: width `ArtistDimensions.albumTileSizeDp(shortestSideDp, textScale)` and minimum height `albumSectionHeightDp`; 4 dp item horizontal margin; square cover with `DetailShapes.shelfCover` (10 dp), elevated fill/hairline/fallback Album symbol; 8 dp cover-caption gap; title `titleMedium` max 2 lines, `bodyMedium` metadata max 1 line with 2 dp gap; click/long-click callbacks, press scale and entrance. | Mornye album tile/shelf formulas (`adaptive_layout.dart:253-263`, `artist_screen_widgets.dart:1281-1595`), BitChord shelf appearance (`DetailScreen.kt:2369-2421`), T003 caption-line decision; audit 1.7/2.1/2.5. |
| `DetailArtistCard` | Circular artist card for a shelf: same responsive tile/section size, circular artwork (`CircleShape`), elevated fill/hairline, local artwork fallback Person symbol, same 8 dp caption gap, name max 2 lines and track-count subtitle max 1 line, click/long-click callbacks, press scale and entrance. | Screen scope local "Fans might also like" shelf (artist image, name, local track count); Mornye shelf sizing; BitChord circle/caption appearance; no online listener numbers. |

All components read `LocalDetailTokens.current` (`DetailColors`, `ArtworkPalette`, `DetailTypography`, `DetailShapes`, `DetailIcons`) and `ArtistDimensions`; all text uses `tokens.typography` with no `fontFamily` override (verified zero `FontFamily`/`fontFamily` occurrences in the new files), so text inherits the existing app font. No component imports a ViewModel, repository, scanner, player or database.

## 3. Central glass/mode integration

- `DetailBackButton`, `DetailShuffleButton` and `DetailFeaturedAlbumCard` call `Modifier.detailGlassSurface`, so they follow the single `DetailGlassModeSelection.mode` switch (Full / Lightweight / BlurOnly) and its API 31/32 and null-state fallbacks without per-screen branching.
- `DetailArtworkHeader` registers its artwork as the shared Haze source with `detailGlassSource(hazeState, key = "artist-artwork")`; it does not call Haze directly. `hazeState == null` leaves the source registration as a no-op and skips the foot blur.
- `DetailArtworkHeader` uses `detailArtworkFootBlur` for the foot dissolve; `detailPlayButton` is the solid BitChord primary disc with its own cutout and no Haze capture.
- Light/Dark visibility check: Play uses `playButtonFill` (`Color.Black` on Light, `Color.White` on Dark), giving 21:1 contrast against the default white/black page and >= 3:1 against derived artwork wash/background palettes; Back/Shuffle use `glassControlFill` and `glassControlStroke` (Light grey 12% fill + 55% grey hairline over the page; Dark retains white 7% fill + 10% hairline) so the circular controls stay visible on Light as well as Dark.
- `detailFrostedBar` is not used by these Artist components because the screenshot scope has no frosted top/bottom bar (existing bottom bar and mini player stay unchanged); the helper remains available in the T004 module for later detail screens/chrome.
- Layout: all components use only draw/background/border/effect/animation modifiers and fixed/layout tokens from T003; `detailPressScale` and `detailEntrance` use `graphicsLayer` only (alpha/scale/translation), never measurement. Mode changes alter effect parameters only.

## 4. Verification

Commands run with `-PlyricsHostLibrary=build/host-jni/libsistrum_lyrics.so -PhostJniDir=build/host-jni`:
- Targeted `:androidApp:testDevDebugUnitTest --tests 'com.amwolfstein.sistrum.ui.components.DetailComponentsTest' --tests 'com.amwolfstein.sistrum.ui.theme.DetailTokensTest'`: `DetailComponentsTest` **9/9**, `DetailTokensTest` **8/8** green.
- `:androidApp:testDevDebugUnitTest --rerun`: **171 suites / 1238 tests / 0 skipped / 0 failures / 0 errors**, BUILD SUCCESSFUL.
- `:androidApp:testProdDebugUnitTest --rerun`: **171 suites / 1238 tests / 0 skipped / 0 failures / 0 errors**, BUILD SUCCESSFUL.
- `@Test` counts: **1238 unit / 383 device** (baseline 1236 unit / 383 device; +9 component tests and +1 token contrast test over the original 1228 baseline, no existing test changed, disabled or weakened).
- ktlint on all changed Kotlin files: 0 findings. `git diff --check`: clean; 0 staged files; no commit/push; no state-changing `workflow/cli.py` command.

File SHA-256 at verification:
- `DetailColors.kt`: `817164d82e2772a0590fbb6451e380028169ff4328e699a9aa7f8e784a6c04c8`
- `DetailGlassControls.kt`: `110339f0bdca232d4396350225376e15be502425896bbe7acb760d75f2d90139`
- `DetailComponentsTest.kt`: `a52fe2660da36849f4fe90d446df55e088895edc1abd070ca8959add1277b251`
- `DetailTokensTest.kt`: `e7c84c88db2ccba44dc62b9ae6b540268adeebbd2a0ab00232a8deee270ea865`
- `DetailMotion.kt`: `a24490b6c60c99c4f97a7df6649cb99deaf0adfb0df26df7d6c2a162b59925ce`
- `DetailSectionHeader.kt`: `bf2be953f38459d1bd7b7c340f878caff1ea1d3444f88ac9c492ff220bf81383`
- `DetailArtworkHeader.kt`: `285b387bfff82a83be2ad95517b86f216bd8f6a8f2254044f02fc7423d74250b`
- `DetailFeaturedAlbumCard.kt`: `39a55764e6f7f6b3d8d9fa4d4f49e6d0b479cf51844f0d66fafd93ac2e31a7df`
- `DetailTrackRow.kt`: `71f182176cb98a9dd7ebd4213d473fd602941457bf661bc28a14397f5963e52f`
- `DetailShelfCards.kt`: `74368210e0114eafc489a18074c5f43829efd5c78351ea78f14c84627ffaa38c`

Not run:
- Device/instrumentation tests and real-device visual rendering in the three glass modes (T006/T007).
- Performance/frame-time measurement.
- Release build, full lint, GitHub CI, and `workflow/cli.py check` (Horus runs the check).
- T006 wiring of the Artist screen (including choosing the optional third action/favorite behavior, localized Show all text, and existing selection/favorite/context-menu plumbing).
