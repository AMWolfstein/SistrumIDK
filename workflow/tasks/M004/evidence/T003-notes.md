# M004 T003 - Theme and design tokens

Scope: add the shared BitChord appearance tokens and Mornye Artist dimensions under the existing `ui/theme` package, with unit tests, attribution updates, and no changes to existing screens' look or behaviour. No staging/commit/push and no state-changing `workflow/cli.py` commands were run.

Baseline: branch `UI-upgrade`, HEAD `0929b5d` (`build(haze): add Haze glass and blur materials modules [M004-T002]`). Inputs read: `PLAN.md`, `design/01-design.md`, `design/02-implementation.md`, all of `evidence/T001-source-audit.md`, `evidence/T002-haze.md`, and `M004-T002-review.md`.

## 1. Files

New shared files under `mobile/androidApp/src/main/kotlin/com/amwolfstein/sistrum/ui/theme/`:
- `DetailColors.kt`: `DetailColors` (light/dark semantic colours and glass/hairline tokens) and `ArtworkPalette` (`fromSeed`, `fallback`, HSL/saturation derivation).
- `DetailTypography.kt`: `DetailTypography` (BitChord type scale; no fontFamily set, so the app's existing font is inherited).
- `DetailShapes.kt`: `DetailShapes` (continuous corner shapes, radii, hairline widths).
- `DetailIcons.kt`: `DetailIcons` (existing Sistrum `MaterialSymbols` constants).
- `DetailTokens.kt`: `DetailTokens` aggregate, `Light`/`Dark`/`forDarkTheme`, `LocalDetailTokens`.
- `ArtistDimensions.kt`: pure Kotlin `ArtistDimensions` object (no Compose imports; raw dp/sp `Float`s).

New tests under `mobile/androidApp/src/test/kotlin/com/amwolfstein/sistrum/ui/theme/`:
- `DetailTokensTest.kt` (7 tests): light/dark selection, fallback palettes, artwork palette HSL bands/saturation adaptation, neutral preservation, typography, shapes, icons.
- `ArtistDimensionsTest.kt` (10 tests): responsive scale baseline/clamps, text scale clamps, artwork ratio/clamps, header geometry, action-row geometry and 94-vs-90 distinction, section/track-row rhythm, featured card, album tile/section, shelf pitch/overflow.

Edited:
- `mobile/androidApp/src/main/kotlin/com/amwolfstein/sistrum/ui/theme/SistrumTheme.kt`: one additive line providing `LocalDetailTokens provides DetailTokens.forDarkTheme(darkTheme)` inside the existing `CompositionLocalProvider`. Existing `SistrumColors`, `LocalSistrumColors`, `LocalSistrumDarkTheme`, `MaterialTheme`, accent override and all existing screen look are unchanged.
- `NOTICES` and `mobile/androidApp/src/main/assets/licenses/NOTICES`: added BitChord, Mornye and Haze 2.3.0 attribution entries; both files are byte-identical (`cmp` clean).

No existing screen or component file was changed.

## 2. Appearance tokens transferred (BitChord)

All values live in `ui/theme` and are exposed through `DetailTokens` / `LocalDetailTokens`. They are additive and currently read by no existing screen; the Artist screen consumes them in T006.

### 2.1 Semantic colours and artwork palette (`DetailColors.kt`)

| Token | Light | Dark | Source |
|---|---|---|---|
| `primary` / `onPrimary` | Black / White | White / Black | BitChord `Theme.kt:27-49` |
| `background` / `onBackground` | White / Black | Black / White | `Theme.kt:27-49` |
| `surface` / `onSurface` | `0xFFF7F7F9` / Black | `0xFF0D0D0F` / White | `Theme.kt:27-49` |
| `surfaceVariant` / `onSurfaceVariant` | `0xFFF2F2F7` / `0xFF6E6E73` | `0xFF1C1C1E` / `0xFF8E8E93` | `Theme.kt:27-49` |
| `outline` | `0xFFE5E5EA` | `0xFF2C2C2E` | `Theme.kt:27-49` |
| `accentRed` | `0xFFFA2D48` | `0xFFFA2D48` | `Theme.kt:23-25` |
| `glassTint` | `0xFFFAFAFA` at alpha 0.4 | `0xFF121212` at alpha 0.4 | BitChord `LiquidGlass.kt:56-101, 215-265`; audit 1.9 |
| `glassHairline` | White at alpha 0.10 | White at alpha 0.10 | `LiquidGlass.kt` edge hairline; audit 1.5/1.6/1.9 |
| `glassButtonFill` | White at alpha 0.07 | White at alpha 0.07 | `DetailScreen.kt:1788-1826`; audit 1.5 |
| `coverHairline` | White at alpha 0.215 | White at alpha 0.215 | `DetailScreen.kt:2283-2291`; audit 1.6 |
| `secondaryText` | Black at alpha 0.55 | White at alpha 0.55 | `DetailScreen.kt:2294-2297`; audit 1.6 |

`ArtworkPalette` has BitChord's seven roles: `background`, `wash`, `elevated`, `accent`, `onBackground`, `onBackgroundVariant`, `divider`. `ArtworkPalette.fromSeed(dominant, vibrant, edge, dark)` ports `ArtworkPalette.kt:326-415` exactly:

| Role | Dark | Light |
|---|---|---|
| `background` | dominant S clamp 0.20..0.62, L 0.13 | dominant S clamp 0.14..0.50, L 0.91 |
| `wash` | edge S clamp 0.18..0.58, L clamp 0.14..0.24 | edge S clamp 0.12..0.46, L clamp 0.78..0.90 |
| `elevated` | dominant S clamp 0.20..0.62, L 0.22 | dominant S clamp 0.14..0.50, L 0.83 |
| `accent` | vibrant S clamp 0.55..1.0, L clamp 0.62..0.78 | vibrant S clamp 0.55..1.0, L clamp 0.30..0.44 |
| `onBackground` | White | Black |
| `onBackgroundVariant` | dominant S clamp 0.22..0.50, L 0.80 | dominant S clamp 0.22..0.55, L 0.34 |
| `divider` | White alpha 0.12 | Black alpha 0.10 |

Saturation adaptation preserves near-neutral colours (source saturation `< 0.12` is kept) instead of inventing a hue, matching `ArtworkPalette.kt:390-409`. `ArtworkPalette.fallback(colors)` matches BitChord's no-artwork theme fallback (`ArtworkPalette.kt:164-173`): background/wash = theme background, elevated = surfaceVariant, accent = primary, onBackground, onBackgroundVariant = onSurfaceVariant, divider = outline.

System-theme behaviour: `SistrumTheme` already resolves `darkTheme` from `ThemeMode.System` (`isSystemInDarkTheme`), `Light`, `Dark` and `OLED`; `LocalDetailTokens` is provided with `DetailTokens.forDarkTheme(darkTheme)`, so tokens follow the existing in-app theme resolution (OLED resolves dark; Mornye's forced-dark surface is not copied). The accent override still only changes `SistrumColors`/`MaterialTheme`, not the artwork palette accent (the palette accent derives from artwork/vibrant seed as in BitChord).

### 2.2 Typography (`DetailTypography.kt`)

BitChord's `Theme.kt:76-95` scale is transferred exactly (weights, sizes, letter spacing):
- `displayLarge` W800 34sp -0.5sp; `headlineLarge` W800 30sp -0.4sp; `headlineMedium` W700 22sp -0.25sp; `titleLarge` W700 20sp -0.2sp; `titleMedium` W600 16sp +0.05sp; `bodyLarge` W400 16sp +0.2sp; `bodyMedium` W400 14sp +0.3sp; `labelMedium` W600 12sp +0.25sp; `labelSmall` W600 11sp +0.3sp.
- Unspecified Material 3 styles (for example `titleSmall`, `bodySmall`, `labelLarge`) keep Material 3 defaults with the same family applied, as in BitChord's `.withFamily(...)` helper.

Font decision: SF Pro Display binaries are proprietary and no license text is present in the BitChord reference; **no SF Pro file and no new font file or font family was added**. `DetailTypography` sets only sizes, weights and letter spacing from BitChord and leaves `fontFamily` unset (`null`) on all nine custom styles. Unspecified Material 3 styles keep the same default family as the app's existing `MaterialTheme` typography. Sistrum's theme (`SistrumTheme.kt`) does not set a custom typography/family, so Detail text inherits the app's existing font exactly like the rest of Sistrum; only isolated monospace editor fields and `MaterialSymbols` set a family explicitly.

### 2.3 Shapes and radii (`DetailShapes.kt`)

BitChord continuous corners use smoothing `0.607` (`ContinuousCornerShape.kt:132-143`, audit 1.8) with Haze 2.3.0's `ContinuousRoundedCornerShape` (already a shared dependency from T002):
- top release card: 24 dp (`DetailScreen.kt:2258-2260`);
- featured card cover: 12 dp (24 - 12 inner inset, `DetailScreen.kt:2258-2260`);
- shelf album cover: 10 dp (`DetailScreen.kt:2395-2404`);
- compact track art: 7 dp (`DetailScreen.kt:2067-2120`);
- regular track art: 8 dp (`Common.kt:526-567`).
- Stroke tokens: glass edge 0.5 dp, hairline 1 dp (`LiquidGlass.kt:56-101`, `DetailScreen.kt` controls/cards).

These radii are the BitChord appearance side of the audit's resolution; Mornye's dimensions/positions are not used for corner radii.

### 2.4 Icons (`DetailIcons.kt`)

Mapped to existing Sistrum `MaterialSymbols` only (no `SfIcons`, no SF Symbols dependency):
- `back = MaterialSymbols.ChevronLeft` (the audit's recommended replacement for `SfIcons.ArrowBack`);
- `play = PlayArrow`, `shuffle = Shuffle`, `more = MoreVert`, `favorite = Star`, `removeFavorite = StarMinus`, `album = Album`, `artist = Person`, `add = Add`, `check = Check`, `close = Close`.

## 3. Mornye Artist dimensions (`ArtistDimensions.kt`)

`ArtistDimensions` is plain Kotlin (only `kotlin` stdlib, no Compose imports); values are dp/sp `Float`s, converted with `.dp`/`.sp` at the call site. The 20 dp mobile page margin is `pageMarginDp(false) = 20`, expanded desktop is `24` (`adaptive_layout.dart:243-245`). All source values come from the T001 audit section 2 and were not estimated from screenshots.

| Group | Values / formulas | Source (audit cites) |
|---|---|---|
| Responsive scale | `(shortestSide / 390).coerceIn(0.82, 1.08)`; album tile variant clamps `0.82..1.05`; `effectiveTextScale = textScale.coerceIn(1.0, 1.4)` | `adaptive_layout.dart:253-263, 365-391`; audit 2.1 |
| Header | artwork height `width * 0.76` clamped `240..340`; text width `width - 48` (min 0); horizontal padding 20; bottom padding 32; actions top gap 16; row height 74; side button 50; centre button 74; spacing 24; side icon 24; centre icon 34; header height formula uses action block budget 94 (rendered block is 16 + 74 = 90) | `mornye_artist_header.dart:330-385, 448-458`; `artist_screen_widgets.dart:183-237`; audit 2.2/2.3 |
| Section heading | start/end 16, top 24, bottom 12 | `artist_screen_widgets.dart:863-876, 1294`; audit 2.4/2.5 |
| Track rows / pager | 5 tracks per page; row height 64; pager height 320; row padding start 20, top 8, end 10, bottom 8; cover 48; text gap 12; divider inset start 80, end 20, thickness 0.5; pager dot top 8, horizontal margin 3, active 8, inactive 6 | `artist_screen_widgets.dart:855-1161`; audit 2.4 |
| Featured card | outer padding start 20, top 28, end 20, bottom 0; inner padding 12; cover 96; cover-text gap 12; trailing gap 12; line gap 2; title max 2 lines | `artist_featured_album_card.dart:95-153`; audit 2.6 |
| Album shelf | tile `140 * responsiveScale(0.82..1.05) * (1 + (textScale - 1) * 0.12)`; section height `tile + 64 + (textScale - 1) * 14`; list padding 12; card horizontal margin 4; card pitch `tile + 8`; cover-caption gap 8; caption line gap 2; title max 2 lines; metadata max 1 line; overflow `count * pitch + 2 * listPadding > availableWidth` | `adaptive_layout.dart:253-263`; `artist_screen_widgets.dart:1281-1595`; `artist_albums_page.dart:188-300`; audit 2.1/2.5 |

Decisions recorded (audit resolution "Mornye wins dimensions/positioning, BitChord wins appearance"):
- **Action row:** Mornye 50 / 74 / 24 geometry and 74 dp row height with 16 dp top gap; appearance (rim, veil, circle fill, Play cutout) comes from BitChord tokens/components. The header height formula keeps Mornye's literal 94 dp action-block budget distinct from the rendered 16 + 74 = 90 dp block; no 4 dp spacer was invented.
- **Featured/top-release card:** Mornye outer/inner positions, cover 96, gaps 12/12/2; BitChord radii (24 dp card, 12 dp cover), surface veil/hairline and typography. Mornye's online trailing download button is excluded; `featuredCardTrailingGapDp` documents the measured gap when a trailing control exists but no button is added. End padding remains 12 dp when the local card has no trailing control.
- **Section headings:** Mornye rhythm (24 top / 12 bottom, 16 side); BitChord heading typography/colour and Show All appearance are tokens for T005/T006.
- **Album captions:** Mornye layout allowance (2-line title, 1-line metadata, section height with +64/+14) is kept; BitChord typography tokens apply. T005/T006 must avoid clipping in that reserved height.
- **Mornye forced dark surface:** not copied; Light/Dark uses existing Sistrum theme behaviour and BitChord light/dark tokens.
- **Online-only data:** no listener count, logo/signature, stats, bio, concerts or download fields were invented; `headerContentHeightDp` takes only measured identity height and whether actions exist. Local data mapping choices (newest-album ordering for featured slot, albumless-tracks list vs pager) remain open for T006 per audit section 7.2.

## 4. Licence and attribution updates

Both `NOTICES` and `mobile/androidApp/src/main/assets/licenses/NOTICES` now include, byte-identical (SHA-256 `bb957f4688c694cfc6a24993b8b45f3972c827ee6e2e9454702d4d1c3a4918ac`):
- **BitChord** (`https://github.com/kushagrasinghx/BitChord`, GPL-3.0): shared detail tokens adapt BitChord theme colours, artwork palette, typography metrics, continuous corner shapes and glass/control appearance values; notes BitChord's `LiquidGlass.kt` is adapted from EchoMusicApp/Echo-Music and that no Kyant0/backdrop or Echo source was copied.
- **Mornye** (`https://github.com/mornyeapp/Mornye`, Copyright 2026 zarzet, LGPL-3.0-only with incorporated GPL-3.0 terms): Artist layout dimensions/formulas adapt Mornye's mobile Artist screen; no Flutter file copied; no endorsement implied.
- **Haze 2.3.0** (`https://github.com/chrisbanes/haze/`, Copyright 2024-2026 Christopher Banes and the Haze project contributors, Apache-2.0, https://www.apache.org/licenses/LICENSE-2.0): blur/glass rendering (`haze`, `haze-blur`, `haze-blur-materials`, `haze-glass` 2.3.0); notes upstream Haze 2.3.0 ships no NOTICE file (confirmed in T002).

No font file or font family was added; no SF Symbols dependency or file was added; no Kyant0/backdrop dependency or code was added.

## 5. Verification and not run

Commands run with the required host JNI flags (`-PlyricsHostLibrary=build/host-jni/libsistrum_lyrics.so -PhostJniDir=build/host-jni`):
- Targeted `:androidApp:testDevDebugUnitTest --tests 'com.amwolfstein.sistrum.ui.theme.*'`: `ArtistDimensionsTest` 10/10, `DetailTokensTest` 7/7, existing `SistrumThemeTest` 1/1 green (18 tests).
- `:androidApp:testDevDebugUnitTest --rerun`: **168 suites / 1220 tests / 0 skipped / 0 failures / 0 errors**, BUILD SUCCESSFUL.
- `:androidApp:testProdDebugUnitTest --rerun`: **168 suites / 1220 tests / 0 skipped / 0 failures / 0 errors**, BUILD SUCCESSFUL.
- `@Test` counts: **1220 unit / 383 device** (baseline was 1203 unit / 383 device; +17 new tests, no existing test deleted, disabled or weakened).
- ktlint on all new/changed Kotlin files: 0 findings. `git diff --check`: clean; 0 staged files; no commit/push; no state-changing `workflow/cli.py` command.
- `cmp NOTICES mobile/androidApp/src/main/assets/licenses/NOTICES`: identical.

Not run:
- Device/instrumentation tests and real-device visual rendering (T006/T007).
- Release build, full lint, GitHub CI, and official `workflow/cli.py check` (Horus runs the check).
- Any Haze renderer implementation (T004) or shared component/Artist screen changes (T005/T006).

Decisions the user may want to confirm later: for T006, the local data mapping for the featured album slot (newest album ordering) and albumless tracks presentation (vertical row list vs pager). The typography decision is settled: Detail text inherits Sistrum's existing app font; no new font or family is added.
