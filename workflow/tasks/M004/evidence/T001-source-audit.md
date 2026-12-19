# M004 T001 — Source audit: BitChord-based Artist screen

Status: T001 source audit only. No application code, dependencies, build files, reference files, or Git state were changed. Everything below is read from the supplied read-only references and the current `Sistrum` working tree.

Reference path conventions used in citations:

- `BitChord-main/...` = archive-relative path inside the supplied `BitChord-main -1-.zip` archive.
- `Mornye-main/...` = archive-relative path inside the supplied `Mornye-main.zip` archive.
- `SR` = `/home/amwolfstein/Documents/GitHub/Sistrum` (the current repository).

Design rule for later tasks: **BitChord supplies appearance** (palette, type, shapes, icons, components, effects, animation), **Mornye supplies mobile online-Artist dimensions/layout** (measured from source, not screenshots), **Haze 2.3.0 is the only glass/blur renderer**, and **Sistrum supplies architecture, local data, behaviour, and ViewModels**. Where appearance and layout parameters collide, the conflict is recorded in §6 rather than silently blending values.

---

## 1. BitChord Artist screen and visual dependencies

The Artist screen is the `isArtist` path in `BitChord-main/app/src/main/java/com/music/bitchord/ui/screens/DetailScreen.kt`. It is a Compose Material 3 screen, edge-to-edge under the floating chrome, with an artwork-derived palette.

### 1.1 Screen assembly, scroll and background ownership

Source: `BitChord-main/app/src/main/java/com/music/bitchord/ui/screens/DetailScreen.kt:554-888`, `1342-1609`.

- Page colour for an Artist is `palette.wash`; non-artist detail pages use `palette.background` (`:550-555`).
- The screen `BoxWithConstraints` derives:
  - `artHeight = (maxWidth / ARTIST_PHOTO_RATIO).coerceAtMost(maxHeight * 0.6f)` (`:564`; ratio `0.95` at `:195-196`).
  - `gridColumns = libraryGrid(maxWidth - PAGE_GUTTER * 2).columns` (`:569`; grid formula in `BitChord-main/sharedUi/src/jvmSharedMain/kotlin/com/music/bitchord/ui/components/Common.kt:221-256`).
- `PageBackground` is painted behind a full-size `LazyColumn`, not inside its scroll (`:575-595`). The header list item only reserves a spacer of exactly `artHeight + HEADER_DROP - ARTIST_HEADER_LIFT` (`:1360`, constants `:253-256`).
- `PageBackground` clips to bounds, is inset by the list scroll offset, and parks two artwork heights above once the first item leaves (`:1513-1519`, `:1595-1596`).
- List order for the Artist branch (`DetailScreen.kt:596-888`):
  1. `ArtistHeader` spacer/name overlay (`:596-598`).
  2. `ActionRow` when songs exist (`:633-644`), `bottomSpace = 22.dp`.
  3. `TopReleaseCard` when a release is present (`:647-661`).
  4. Top songs: at most 20 tracks, chunked 4 per horizontal column (`:191-192`, `:734-771`).
  5. Release shelves: max 5 items per row before Show All; horizontal `LazyRow` with snap (`:193`, `:855-886`).
  6. `AboutSection` closes the page (`:671-713`, `:887`), with optional stats and signature. Online/Apple content is excluded from Sistrum (§6), but its layout slot is documented here.
- Scroll/animation details:
  - The background follows `LazyListState` through `headerTop` rather than recomposing on every scroll (`:1518`, `:1595-1596`).
  - Top-song and shelf rows use `rememberSnapFlingBehavior` (`:747-753`, `:868-874`).
  - Palette crossfade is 260 ms, or snap under reduce-animation (`ArtworkPalette.kt:193-194`, `:127-142`).
  - Playing bars use a 25 ms frame gap and time-based bar heights `520 + index*130` ms periods, peaks `260 + index*50` ms, minimum heights `0.38, 0.78, 0.52` (`Common.kt:709`, `:721-737`, `:741-781`).
  - `PlayCircle` uses haptic `Resume`; side buttons use Tap/on-off haptics (`DetailScreen.kt:1636-1668`, `:1736-1781`, `:1789-1825`).
  - Artist-mounted top chrome: `BitChord-main/app/src/main/java/com/music/bitchord/MainActivity.kt:4048-4082` derives `topFadeAlpha` from the first Artist header item (`TOP_FADE_START = 0.55f`, `TOP_FADE_RAMP = 0.3f` at `:413-417`) and draws `BottomFadeScrim` or `TopFadeBlur` (`TopFadeBlur.kt:33-48`, `:78-110`: 24 dp blur, 0.33 input scale, vertical progressive). `MainActivity.kt:4084-4142` mounts `FrostedTopBar` with title/`scrolled`/`onBack`; the scroll-linked title alpha tween (220 ms) is at `FrostedTopBar.kt:187-191`, but its title block `:220-287` is commented `Temporarily hidden` in this archive. The always-available Back control (`:288-314`, `:351-375`, 44 dp control at `:666`) uses `SfIcons.ArrowBack` (§5.1).
- Online-only exclusions in this assembly: `CanvasArtworkPlayer` (`:1529-1539`), video shelves/cards (`:2357-2390`), suggested tracks (`:824-853`), Apple/signature image loads (`:420-439`, `:1361-1462`), stats (`:1829-1889`), YouTube descriptions/editorial about content (`:663-713`), and Apple key colour (`:641`, `:1648-1649`).

### 1.2 Theme, palette and typography

Source: `BitChord-main/app/src/main/java/com/music/bitchord/ui/theme/Theme.kt:20-205`; `BitChord-main/sharedUi/src/jvmSharedMain/kotlin/com/music/bitchord/ui/theme/ArtworkPalette.kt:326-415`.

| Token group | BitChord values | Source |
|---|---|---|
| Shared red | `AccentRed = 0xFFFA2D48` (not the primary accent) | `Theme.kt:23-25` |
| Dark base | `primary White`, `onPrimary Black`, `background Black`, `surface 0xFF0D0D0F`, `surfaceVariant 0xFF1C1C1E`, `onSurfaceVariant 0xFF8E8E93`, `outline 0xFF2C2C2E`, onBackground White/onSurface White | `Theme.kt:27-37` |
| Light base | `primary Black`, `onPrimary White`, `background White`, `surface 0xFFF7F7F9`, `surfaceVariant 0xFFF2F2F7`, `onSurfaceVariant 0xFF6E6E73`, `outline 0xFFE5E5EA`, onBackground Black/onSurface Black | `Theme.kt:39-49` |
| Typeface | SF Pro Display; `W400` regular, `W500` regular, `W600` medium, `W700` semibold, `W800` bold (one cut lighter than requested) | `Theme.kt:51-74` |
| Type scale | `displayLarge` W800 34sp, -0.5sp; `headlineLarge` W800 30sp, -0.4sp; `headlineMedium` W700 22sp, -0.25sp; `titleLarge` W700 20sp, -0.2sp; `titleMedium` W600 16sp, +0.05sp; `bodyLarge` W400 16sp, +0.2sp; `bodyMedium` W400 14sp, +0.3sp; `labelMedium` W600 12sp, +0.25sp; `labelSmall` W600 11sp, +0.3sp | `Theme.kt:76-95` |
| Legacy / Persian | legacy SF Pro weights/scales at `:102-121`; Vazirmatn W400–W800 at `:123-145` for Persian locale | `Theme.kt:97-145`, `:171-181` |
| System bars | light/dark icon appearance follows the `dark` content value | `Theme.kt:194-205` |

Artwork-derived palette (`ArtworkPalette.kt`):

| Role | Dark derivation | Light derivation | Source |
|---|---|---|---|
| `background` | dominant HSL S clamp(0.20,0.62), L=0.13 | dominant S clamp(0.14,0.50), L=0.91 | `:326-368` |
| `wash` | edge S clamp(0.18,0.58), L clamp(0.14,0.24) | edge S clamp(0.12,0.46), L clamp(0.78,0.90) | `:339-370` |
| `elevated` | dominant S clamp(0.20,0.62), L=0.22 | dominant S clamp(0.14,0.50), L=0.83 | `:343-375` |
| `accent` | vibrant S clamp(0.55,1), L clamp(0.62,0.78) | vibrant S clamp(0.55,1), L clamp(0.30,0.44) | `:347-379` |
| `onBackground` | White | Black | `:351`, `:380` |
| `onBackgroundVariant` | dominant S clamp(0.22,0.50), L=0.80 | dominant S clamp(0.22,0.55), L=0.34 | `:356-385` |
| `divider` | White α 0.12 | Black α 0.10 | `:360`, `:386` |

Saturation adaptation leaves near-neutral colours neutral below saturation threshold `0.12` instead of inventing a hue (`ArtworkPalette.kt:390-409`). Palette read path uses a 128 px decode, 24 swatches, bottom edge band 18% height, top luminance band 10%, a 128-entry seed cache, and a 260 ms palette crossfade that becomes `snap()` when reduce-animation is on or the palette was already cached (`:80-194`, `:249-301`).

### 1.3 Page background, artwork dissolve and blur

Source: `BitChord-main/app/src/main/java/com/music/bitchord/ui/screens/DetailScreen.kt:1496-1609`.

- Artwork is cropped to fill `artHeight`, offset with the list (`:1513-1527`), tinted background `palette.elevated` under the image.
- `softenFoot` is enabled only when there is no animated canvas, reduce-dynamic-blur is off, and API ≥ 31 (`:1509-1510`).
- The foot dissolve is a **duplicate image** in an Offscreen `graphicsLayer`, masked with DstIn by `SOFT_FOOT_MASK` gradient `0.55 transparent → 0.85 black`, blurred `48.dp` with rectangle edge treatment (`:1545-1562`, `:1598-1609`). This duplicate is a separate indirect rendering dependency and must be re-expressed using the single Haze 2.3.0 renderer rather than Compose `.blur` in the new screen.
- Wash scrim gradient over the photo: stops `0.45 transparent → 0.65 wash α0.30 → 0.82 wash α0.72 → 0.94 wash α0.95 → 1.00 wash` (`:1569-1580`).
- The page's own background is the wash colour, so art dissolves into the page without an edge.

### 1.4 Artist header and title

Source: `BitChord-main/app/src/main/java/com/music/bitchord/ui/screens/DetailScreen.kt:1342-1478`.

- The header reserves `artHeight + 44.dp - 64.dp` (`:1360`, constants `:253-256`). Note the lifted header allows the name to hang above the artwork's foot.
- Content gutter for header/name is `HEADER_GUTTER = PAGE_GUTTER + 8.dp = 24.dp`; About gutter is `PAGE_GUTTER + 6.dp = 22.dp`; artist body gutter is `PAGE_GUTTER = 16.dp` (`DetailScreen.kt:236-243`; `Common.kt:112-127`).
- Fallback name (local Sistrum has no online artist logo/signature image): `displayLarge`, `palette.onBackground`, centred, max 2 lines, padding horizontal 24 dp, top 14 dp, bottom 7 dp (`DetailScreen.kt:1463-1476`).
- Online logo/signature branch (excluded from Sistrum, recorded only because its layout affects spacer math):
  - logo max width `constraints.maxWidth * 0.82 * sizeFactor`, max height `artHeight * 0.30 * sizeFactor` (`:266-274`, `:1418-1420`, `:1446-1452`);
  - padding top 14 dp, bottom 6 dp for a signature or 20 dp for a title logo (`:1443`);
  - signature scale 0.7; decode width 1600 px for SVG; 2 retries 800 ms apart (`:273-280`, `:1406-1411`).

### 1.5 Action row, Play, Shuffle and circular glass controls

Source: `BitChord-main/app/src/main/java/com/music/bitchord/ui/screens/DetailScreen.kt:1611-1826`.

- `ActionRow` layout: full width, horizontal padding `HEADER_GUTTER = 24.dp`, centred row spacing `ARTIST_ACTION_GAP = 24.dp`, bottom spacer 22 dp (`:1620-1642`, `:1671`, constants `:253-264`).
- Controls: Shuffle side button size `52.dp`, Play centre size `70.dp`, trailing star/subscribe side button size `52.dp` (`:258-264`, `:1636-1668`). (Sistrum layout will take Mornye dimensions for this row; appearance comes from these controls; see §6.)
- `PlayCircle` (`:1735-1781`):
  - filled circle in `containerColor` (White unless Apple supplies key colour; online key colour excluded), clipped `CircleShape`, 70 dp in BitChord;
  - Offscreen compositing, triangle path in a 24-unit box scaled by `ARTIST_PLAY_ICON_SCALE = 0.56`: `(6.8,4.8) → (19.2,12) → (6.8,19.2)`; drawn twice with `BlendMode.Clear` (fill and round-joined 2-unit stroke) so the page/artwork shows through the triangle (`:1754-1778`).
- `CircleIconButton` (`:1788-1826`):
  - default size 50 dp, artist side size 52 dp; disabled alpha 0.38 (`:2363`, `:1806`);
  - background `Color.White.copy(alpha = 0.07f)` (`LIGHT_FILL_ALPHA`, `:2361`) on `CircleShape`;
  - `liquidGlassRim(CircleShape)` then 1 dp border `White α0.10` (`TOP_RELEASE_EDGE_ALPHA`, `:2366`); no backdrop blur in this control; rim is hidden when glass is unsupported/disabled (`LiquidGlass.kt:183-192`);
  - icon size `size * 0.44`, tint `MaterialTheme.colorScheme.onSurface` (`:1819-1824`).
- `ActionPill` is for release headers, not Artist; retained only as a dependency reference: height 50 dp, pill, filled white/black or white α0.07 + rim + border α0.10, horizontal padding 24 dp, icon 18 dp, gap 8 dp, `titleMedium` (`DetailScreen.kt:1674-1729`).
- Stats chips (online content excluded; appearance reference only): `lightweightLiquidGlass(CircleShape, fallback surface α0.6)`, padding 12/6 dp, icon 15 dp, gap 6 dp, `labelMedium` in `onBackgroundVariant` (`DetailScreen.kt:1829-1889`).

### 1.6 Top release card

Source: `BitChord-main/app/src/main/java/com/music/bitchord/ui/screens/DetailScreen.kt:2237-2367`; constants at `:2350-2367`.

- Outer: page horizontal padding `ARTIST_CONTENT_GUTTER = 16.dp`, bottom 22 dp (`:2263-2267`), full width.
- Shape: continuous rounded 24 dp (`TOP_RELEASE_CORNER`, `:2258`, `:2351`; `ContinuousCornerShape.kt:132-143`, smoothing `0.607`).
- Surface: white α0.07 (`LIGHT_FILL_ALPHA`, `:2271`, `:2361`), 1 dp border white α0.10 (`TOP_RELEASE_EDGE_ALPHA`, `:2272`, `:2366`), clipped to the continuous shape.
- Inner padding: 12 dp (`TOP_RELEASE_INSET`, `:2275-2279`, `:2352`); end 19 dp only when a trailing button exists, otherwise 12 dp.
- Cover: 96 dp square, continuous radius `24 - 12 = 12 dp` (`:2258-2260`, `:2283-2291`), 1 dp border white α0.215 (`TOP_RELEASE_COVER_EDGE_ALPHA`, `:2289`, `:2367`), background `palette.elevated`, 12 dp gap to text.
- Text: secondary lines `onBackground α0.55` (`:2294-2297`, `:2355`), `bodyMedium` for subtitle/recent label; title via `FadingText`, `titleLarge` with trimmed line height 22 sp, max 2 lines, no ellipsis (`:2305-2321`, `:2357-2358`).
- Trailing save button: 32 dp circle, white α0.07 fill, 1 dp border white α0.10, icon 17 dp, 10 dp gap (`:2323-2346`). Local Sistrum has no online save toggle; layout implication in §6.
- This card's visual vocabulary (white veil + hairline, continuous corners, 96 dp cover, faded 2-line title) is the BitChord appearance to map; its dimensions will defer to Mornye's featured card in §2 where they differ.

### 1.7 Section headings, shelves, album cards and track rows

Source: `BitChord-main/app/src/main/java/com/music/bitchord/ui/screens/DetailScreen.kt:2029-2200`, `2369-2421`; shared constants/layout `BitChord-main/sharedUi/src/jvmSharedMain/kotlin/com/music/bitchord/ui/components/Common.kt:112-257`, `269-807`; `SongText.kt:41-199`.

- `SectionHeading` (`DetailScreen.kt:2029-2065`): full-width Row, padding start/end `horizontalPadding` (16 dp artist), top 10 dp, bottom 8 dp; title `headlineMedium`, `palette.onBackground`, weight 1 with `fill=false`; Show All is `titleSmall`, `palette.accent`, padding start 12 dp, vertical 4 dp.
- Top songs (`DetailScreen.kt:734-771`):
  - max 20 tracks; chunk 4 per column; horizontal `LazyRow`, content padding 16 dp, spacing 12 dp, snap fling;
  - column width `trackColumnWidth(available) = min(available * 0.88, 400.dp)` (`Common.kt:184-209`);
  - row `CompactSongRow` (`DetailScreen.kt:2067-2120`): vertical padding 4 dp; 48 dp square artwork, radius 7 dp, `thumbnailBorder` (1 dp white/black α0.15 by theme, `SongText.kt:41-47`), background `palette.elevated`; 12 dp gap; title `ExplicitSongTitle` in `titleMedium`, `palette.accent` when current else `onBackground`; artist `bodyMedium`, `onBackgroundVariant`, 1 line; optional downloaded badge and `RowMoreButton`; artwork shows `SearchPlayingBars` when current and playing (`:2087-2099`).
  - Horizontal divider between rows is 0.5 dp, inset start 56 dp with track numbers or 84 dp without (`DetailScreen.kt:811-819`; `Common.kt:127-138`).
- Regular `SongRow` / `SongRowContent` (`Common.kt:269-649`):
  - Row horizontal padding `PAGE_GUTTER = 16.dp`, vertical 4 dp (`:512-523`); selected/current background `activeTint` α0.14; current title `activeTint` (`:500-507`);
  - leading number column 24 dp wide, 52 dp tall or 52 dp square artwork radius 8 dp + thumbnail border + `surfaceVariant` background (`:526-567`; constants `:127-138`); gap 14 dp without number, `PAGE_GUTTER` after a number (`:569-572`);
  - text column: `ExplicitSongTitle` `titleMedium`, 2 dp gap, `bodyMedium` subtitle, max 1 line; optional quality badge, download badge 16 dp, selection check 20 dp, current indicator 20 dp, duration `labelMedium` (`:573-638`, `:798-807`);
  - trailing `RowMoreButton`: 36 dp touch circle, 20 dp icon, extends 14 dp into gutter (`:651-695`);
  - `ExplicitBadge`: 9.5 sp W800 E cut out via Offscreen DstOut, tile share/cap constants (`SongText.kt:147-199`).
- `FadingLine` / `FadingText` (`SongText.kt:93-143`): fades overflow over 36 dp at the end instead of ellipsis. `thumbnailBorder` is `SongText.kt:41-47`.
- Recommended/online `SuggestedSongRow` (`DetailScreen.kt:2130-2200`) has add circle 36 dp, icon 20 dp, art 52 dp radius 8 dp, padding 16/4 dp, gap 14 dp; it is excluded online content, retained only as an appeal reference if an offline equivalent is ever approved.
- Shelf cards (`DetailScreen.kt:2369-2421`):
  - container width `SHELF_CARD_WIDTH = 150.dp` (`Common.kt:156-163`), vertical Column;
  - square cover aspect 1:1, radius 10 dp, `thumbnailBorder`, background `palette.elevated` (`DetailScreen.kt:2395-2404`);
  - 8 dp gap; title `titleMedium` max 1 line; subtitle `bodyMedium` `onBackgroundVariant` max 1 line (`:2405-2419`).
- Shelf row assembly (`DetailScreen.kt:855-886`): top padding 22 dp; Show All only when >5 items; max 5 displayed; horizontal content padding 16 dp; spacing 14 dp; snap fling.
- Grid `ArtistShelfGridPage` (`DetailScreen.kt:2423-2459`): `libraryGrid(maxWidth - 32.dp)` with grid spacing 12 dp, vertical 20 dp, page gutter 16 dp, card full width, top bar padding, bottom content +16 dp. Not directly needed for the first Artist screen but part of the direct shelf dependency.

### 1.8 Shapes, icons, fonts and other direct/indirect visual dependencies

- Shapes:
  - `ContinuousCornerShape`: continuous corner smoothing constant `0.607f`, extension `.continuous()` (`BitChord-main/app/src/main/java/com/music/bitchord/ui/components/ContinuousCornerShape.kt:37-155`, especially `:132-143`).
  - `SquirclePillShape`: exponent `2.1f`, 32 segments/quarter (`BitChord-main/sharedUi/src/jvmSharedMain/kotlin/com/music/bitchord/ui/components/SquirclePillShape.kt:32-101`, especially `:93-100`). Used by glass controls/chrome elsewhere; keep as an appearance reference for pills/chips if needed.
- Icons:
  - BitChord's screen imports `androidx.compose.material.icons.Icons.Rounded` vectors (`DetailScreen.kt:1-130`, e.g. Add/Check/Close/MoreVert/Person/Favorite/Star/StarBorder/Album/GraphicEq) from `androidx.compose.material:material-icons-extended` (`BitChord-main/app/build.gradle.kts:304-317`).
  - `BitChordIcons.Shuffle` is a custom lazy `ImageVector`, 24 dp viewport, stroke width `STROKE = 2.2f`, round caps/joins, broken crossing strands (`BitChord-main/sharedUi/src/jvmSharedMain/kotlin/com/music/bitchord/ui/icons/BitChordIcons.kt:15-25`, `:311-332`).
  - The Artist-mounted toolbar's Back glyph is `SfIcons.ArrowBack`, defined as `bold(SfSymbols.Monochrome.SFChevronBackward)` (`BitChord-main/app/src/main/java/com/music/bitchord/ui/icons/SfIcons.kt:119-136`), used at `FrostedTopBar.kt:307-310` and `:371-374`; provenance/terms are recorded in §5.1 and it should be replaced by Sistrum's existing `MaterialSymbols.ChevronLeft`.
  - Material Symbols font is not used by `DetailScreen`; the Android Material icon dependency and custom BitChord icons are the icon sources.
- Fonts: resources under `BitChord-main/app/src/main/res/font/` are `sf_pro_display_{regular,medium,semibold,bold,heavy}.otf` and `vazirmatn_{regular,medium,semibold,bold,extrabold}.ttf` (from theme resource references `Theme.kt:68-74`, `:102-108`, `:127-132`).
- Dependencies declared by BitChord:
  - Compose BOM `2024.12.01`, Material 3, material-icons-extended, foundation 1.10.0 (`BitChord-main/app/build.gradle.kts:304-317`);
  - Coil 3.0.4 for artwork loading (`:363-368`);
  - AndroidX Palette (`:376`);
  - Haze 1.3.1 + haze-materials 1.3.1 (`:378-380`);
  - sharedUi uses Material 3 1.7.3, material-icons-extended 1.7.3, Coil 3.0.4, Haze 1.3.1 + haze-materials 1.3.1 (`BitChord-main/sharedUi/build.gradle.kts:68-82`).
- `ArtworkPalette` extraction/palette is a visual dependency of the Artist screen; Sistrum must implement equivalent behaviour using its local artwork provider and not Coil network fetching.

### 1.9 BitChord glass/backdrop engine: what cannot be vendored

BitChord currently has **two** glass-related mechanisms:

1. **Haze 1.3.1** for frosted bars/menus:
   - `optimizedHazeEffect` fixes `inputScale = HazeInputScale.Fixed(0.33f)` (`BitChord-main/sharedUi/src/jvmSharedMain/kotlin/com/music/bitchord/ui/components/OptimizedHaze.kt:14-35`);
   - `menuFrost`: fill/tints, `blurRadius = 24.dp`, `noiseFactor = 0f`, fallback tint, menu-frost alpha 0.80 (`:37-52`, `:88-92`);
   - live menu frost uses 0.10 input scale (`:54-86`);
   - `artworkPageSurface` prefers liquid glass, else solid container under reduce blur / missing HazeState, else `HazeMaterials.regular(container)` (`BitChord-main/app/src/main/java/com/music/bitchord/ui/components/FrostedTopBar.kt:486-513`).
   This is conceptually movable to **Haze 2.3.0**, subject to T002 verifying the exact Haze 2.3.0 API/behaviour.

2. **Kyant0/backdrop**, vendored at `BitChord-main/app/src/main/java/com/music/bitchord/ui/components/backdrop/` (35 source files: `Backdrop.kt`, `DrawBackdropModifier.kt`, `backdrops/*`, `effects/{Blur,ColorFilter,Lens,RenderEffect}.kt`, `highlight/*`, `shadow/*`, `internal/*`, shader/runtime cache):
   - header records Kyant0/backdrop v2.0.0, Copyright 2025 Kyant0, Apache-2.0 (`backdrop/Backdrop.kt:1-9`); integration glue notes adaptation from EchoMusicApp/Echo-Music GPL-3.0 (`BitChord-main/app/src/main/java/com/music/bitchord/ui/components/LiquidGlass.kt:1-9`);
   - `LiquidGlass.kt` constants: `VIBRANCY 1f`, `BLUR_RADIUS_DP 8f`, lens height/amount 0.5, max 48 dp, surface opacity 0.4, resolution scale 0.33; frost performance mode blur 16 dp / resolution 0.25; edge `.5.dp` White α0.10 (`LiquidGlass.kt:56-101`);
   - `liquidGlass` (`:215-265`): requires API 31 RenderEffect; under reduce-dynamic-blur falls back to solid `surface` + edge border; captures backdrop with saturation `1.5`, blur, API 33+ lens (refraction height/amount, depth effect, chromatic aberration), Highlights/Shadow, theme tint `#FAFAFA` (light) or `#121212` (dark) α0.4;
   - `lightweightLiquidGlass` (`:143-171`): same tint α0.4 + directional Highlight + hairline edge, intentionally no capture/blur/lens/shadow; fallback colour when disabled/unsupported;
   - `liquidGlassRim` (`:183-192`): Highlight only, no fill/blur;
   - `isGlassSupported` is API 31+ (`:56-60`).
   This entire package is **read-only reference only** under the M004 design constraint “No Kyant0/backdrop, no vendored Haze”. Its visual parameters must be re-expressed through Haze 2.3.0's single shared renderer; the vendored files, shaders, and Echo glue are not to be copied.

---

## 2. Mornye mobile online Artist screen under the Mornye theme

Scope identification: the mobile online Artist path is the `context.isMornye` branch in `Mornye-main/lib/screens/artist_screen.dart:771-782`, which builds `MornyeArtistHeader` and online artist widgets. This is **not** `Mornye-main/lib/screens/library_artist_screen.dart` (the separate local-library artist screen). Only layout/dimension/positioning/responsive formulas are extracted here; Mornye's Flutter rendering, online data, discography download, concerts, lyrics, streaming and Media3 media are not adopted.

Theme/surface context: `MornyeArtistSurface` forces a dark artwork-derived surface while loading and after metadata arrives (`Mornye-main/lib/widgets/mornye_artist_header.dart:19-20`, `:114-120`, `:141-157`), and `MornyeTheme` defines base dark surfaces/grouped surfaces and tokens (`Mornye-main/lib/theme/mornye_theme.dart:278-344`, `:113-139`). Sistrum's M004 constraint is Light/Dark following the existing system theme, so the **forced dark surface is not copied**; BitChord's light/dark appearance palette governs colour. Mornye values below describe the reference layout under its own theme.

### 2.1 Global responsive formulas, breakpoints and token overrides

Sources: `Mornye-main/lib/utils/adaptive_layout.dart:8-17`, `:243-263`, `:365-391`; `Mornye-main/lib/theme/app_tokens.dart:54-95`; `Mornye-main/lib/theme/mornye_theme.dart:113-139`.

| Quantity | Source formula/value | Citation |
|---|---|---|
| Navigation rail breakpoint | `1440` | `adaptive_layout.dart:8-11` |
| Expanded layout breakpoint | `840` | `:13-16` |
| Default wide content max | `840` | `:17` |
| Desktop content max | `1600` | `:247` |
| Desktop Material content max | `1280` | `:251` |
| Mornye page margin | desktop `24`, else `20` (phone/tablet) | `:243-245` |
| `responsiveScale` | `(shortestSide / 390).clamp(0.82, 1.08)` | `:371-383` |
| `effectiveTextScale` | system text scale clamped `[1.0, 1.4]` | `:385-391` |
| `artistAlbumTileSize` | `140 * responsiveScale(min=0.82, max=1.05) * (1 + (effectiveTextScale - 1) * 0.12)` | `:253-258` |
| `artistAlbumSectionHeight` | `artistAlbumTileSize + 64 + (effectiveTextScale - 1) * 14` | `:260-263` |
| Desktop highlight column | `max((paneWidth - 2*mornyePageMargin - 16) / 2, 260)` | `artist_screen_widgets.dart:4-13` |
| Desktop highlight tile | `(column - 16) / 2`, gap `16` | `artist_screen_widgets.dart:10-13`, `:1250-1266` |

Base tokens (`AppTokens.standard`, `app_tokens.dart:54-78`): radii badge 6, thumb 8, cover 12, control 16, card 20, sheet 28; gaps xs4/sm8/md12/lg16/xl24; cover mini44/compact48/list56; badge font 11, badge padding h6/v2; min touch target 48; header expanded height 120; collapsed title 20; expanded title 28; motion fast150/medium250/slow400 ms.

Mornye-theme token overrides (`mornye_theme.dart:113-139`): badge 5, thumb 6, cover 10, control 12, card 12, sheet 32; cover mini 38; header expanded title 34; collapsed title 17; motion 180/220/380 ms; row padding h16/v10/compact8; row icon gap 12; divider indent 52; chevron 18; row min height 28; track row padding V 12; header subtitle 20; lyrics line height 1.3 / vertical padding 16; player control gap 12; dialog inset 24.

Mornye typography relevant to the Artist source (`mornye_theme.dart:345-405`): default family Inter unless Apple/useSystemFont; `titleLarge` 20sp W600 tracking 0.38; `titleMedium` W500; `titleSmall` 15sp W600 tracking -0.23; `bodyMedium` 15sp tracking -0.23; `bodySmall` 13sp tracking -0.08 with secondary colour; `labelMedium` 13sp W500 tracking -0.08; `labelSmall` 11sp W500 tracking -0.24. These are layout references; Sistrum's BitChord typography takes the appearance role.

### 2.2 Collapsing header: artwork, height formula, title/logo/listeners/actions

Source: `Mornye-main/lib/widgets/mornye_artist_header.dart:301-630`; `Mornye-main/lib/screens/artist_screen_widgets.dart:119-238`.

Given expanded width `w` (constraints cross-axis extent) and text scaler:

- `textWidth = max(w - 48, 0)` (`:330-331`).
- `nameHeight = TextPainter(name, fontSize: _nameSize, fontWeight: bold).height` laid out at `textWidth` (`:348-351`).
- `hasLogo` present:
  - mobile name size `_nameSize = 30` (desktop 44) (`:472-473`);
  - mobile logo max box `_logoSize = Size(320, 96)` (desktop 440×128) (`:474-475`);
  - `identityHeight = hasLogo ? max(nameHeight, logoSize.height=96) : nameHeight` (using `clamp(96, ∞)`) (`:352-355`);
  - fallback name is centred bold white, optionally constrained by `BoxConstraints(maxHeight: identityHeight)` (`:431-436`, `:477-489`); logo `BoxFit.contain`, loose constraints `logoSize` (`:490-511`).
- Listeners line (if present): `listenersHeight = 7 + textHeight(listeners, fontSize 13)` (`:356-358`); rendered 7 dp below identity, 13 sp, white α0.7, centred (`:437-447`).
- Actions block: the content-height formula adds a literal `94` when actions are non-empty (`:360-364`), while the rendered block uses only `SizedBox(height: 16)` + `SizedBox(height: 74)` with `Row(mainAxisAlignment: center, spacing: 24)` (`:448-458`), totalling 90 dp. The formula's remaining 4 dp is not represented by a rendered spacer in this source; keep the `94` height-budget literal and the 16 + 74 rendered geometry distinct, without inventing a 4 dp spacer.
- Artwork/photo height: `photoHeight = (w * 0.76).clamp(240, 340)` (`:359`); `contentHeight = identityHeight + listenersHeight + (actions.isEmpty ? 0 : 94) + 32` (`:360-364`); `expandedHeight = photoHeight + contentHeight` on mobile (`:365-371`).
- `SliverAppBar`: pinned, stretch unless `MediaQuery.disableAnimationsOf`, `expandedHeight = expandedHeight - statusBarTopInset` (`:372-376`), `backgroundColor = surface`; `leadingWidth = 64` (`:378`); back leading padding start 12 dp mobile / 8 desktop (`:309-320`, `:378-379`); toolbar actions capsule with end padding 12 dp mobile / 8 desktop (`:380-385`).
- Mobile toolbar title (when collapsed): `headerToolbarTitle`, 17 sp W600, one line, ellipsis, opacity animation 180 ms linear from effects motion; `showTitle` listens to collapse state (`:301-308`, `:387-405`).
- FlexibleSpaceBar: `CollapseMode.pin`, background stack; artwork is `_ArtistCollapsingArtwork`; bottom-centre content padded `fromLTRB(mornyePageMargin(), 0, mornyePageMargin(), 32)` — horizontal 20 dp mobile, bottom 32 dp (`:407-422`). Optional badge sits bottom 8 dp above identity (`:426-430`).
- Artwork collapse behaviour (`_ArtistCollapsingArtwork`, `:517-625`):
  - collapse fraction `c = ((maxExtent - currentExtent) / (maxExtent - minExtent)).clamp(0,1)` (`:545-555`);
  - fade interval `Interval(0.30, 0.88, easeInOut)` transformed over `c` (`:556-560`); surface-colour overlay alpha = `fade` (`:618-621`);
  - blur sigma `18 * easeOut(c)`; enabled only when animations enabled, Mornye liquid glass provider on, blur > 0 and fade < 1; quantised in 0.5 steps, max 36, cached (`:523-540`, `:561-566`);
  - zoom `= (constraints.maxHeight / height).clamp(1, ∞)`, top-centre scale around top edge on photo only; identity/actions are outside the transform (`:579-599`);
  - gradient over artwork stops `[0, 0.48, 0.82, 1]` colours `[black α0.15, surface α0, surface α0.55, surface]` (`:603-617`).

### 2.3 Action row and online-only title/action controls

Source: `Mornye-main/lib/screens/artist_screen_widgets.dart:146-238`; button sizes also `Mornye-main/lib/theme/app_tokens.dart:66-75` and `mornye_theme.dart:120-125`; `Mornye-main/lib/widgets/album_detail_header.dart:793-846`, `:1249-1340`.

- Mobile action row is a centred Row: **height 74 dp**, **spacing 24 dp**, inside header content with **16 dp top gap** (`artist_screen_widgets.dart:183-237`; header `:448-457`).
- Side buttons: Shuffle and favorite are `HeaderCircleButton(buttonSize: 50, iconSize: 24, iconColor: white, glassTintColor: white, glassTintOpacity: 0.10)`; selected favorite tint uses primary at α0.45 instead of white α0.10 (`:185-197`, `:221-236`). When no player/loading, a 50 dp placeholder balances the row (`:185-186`); loading center placeholder is 74×74 radius 37 (`:198-201`).
- Centre action: **74×74 dp**, radius 37, primary fill, icon 34 dp onPrimary (`:202-220`). In the online screen this is the **discography download** action; that online feature is excluded from Sistrum. The dimension is still the mobile action-row centre-size reference; Sistrum substitutes its local Play action's appearance (BitChord Play circle) at the reference handoff point (see §6).
- The online toolbar actions also include share and overflow; Mornye `HeaderCircleButton` action capsule geometry uses radius `(extent ?? 44) / 2`, inset 2 (`album_detail_header.dart:793-846`, `:1249-1340`). These are reference/or excluded actions; Sistrum Artist does not acquire share/online overflow functionality from Mornye.

### 2.4 Popular/top tracks section (layout reference)

Source: `Mornye-main/lib/screens/artist_screen_widgets.dart:848-1165`.

- Section title: padding start16/top24/end16/bottom12 for Mornye mobile; style `titleLarge` bold (`:863-876`). (`connectedRunTitleInset` is non-Mornye branch.)
- Pager geometry (`:855-910`):
  - `tracksPerPage = 5`;
  - `rowGap = 0` for `context.isMornye` (`:857-858`);
  - pager height `5 * 64 + (5 - 1) * 0 = 320 dp` (`:877-879`);
  - each page is a Column of rows (`:895-907`).
- Row geometry for Mornye mobile (`:938-1165`):
  - outer row padding start 20, top 8, end 10, bottom 8 (`:1000-1010`, Mornye branch; no rank column because `if (!context.isMornye)` is skipped at `:1013-1025`);
  - cover: 48×48 dp, radius 4 dp, background `surfaceContainerHighest`, placeholder icon 24 dp (`:1026-1063`);
  - gap cover→text 12 dp (`:1064`);
  - title: Mornye `fontSize = 17`, `FontWeight.w400` (on bodyMedium base), max 1 line (`:1069-1084`); compact branch uses 14, non-Mornye default (`:1073-1080`);
  - album line: 15 sp Mornye, `onSurfaceVariant`, max 1 (`:1090-1110`); optional library badge (`:1111-1116`);
  - no joined Material row for Mornye (`joined = !context.isMornye && !compact`, `:948-950`; `:1130-1147`);
  - divider overlay: start 80 dp, end 20 dp, bottom 0, 1 dp box with 0.5 dp thickness, white α0.12 (`:1147-1161`).
- Page dots (`:911-933`): shown when pageCount >1; padding top 8; horizontal margin 3 dp; active 8×8 circle primary, inactive 6×6 circle `onSurfaceVariant` α0.3.
- Online-only content: track ranking/queue/local history checks and online fetching are not Sistrum behaviour.

### 2.5 Album shelf and album card geometry

Source: `Mornye-main/lib/screens/artist_screen_widgets.dart:1247-1595`; `Mornye-main/lib/screens/artist_albums_page.dart:188-300`; `Mornye-main/lib/utils/adaptive_layout.dart:253-263`; `Mornye-main/lib/screens/artist_screen.dart:921-977`.

- Mobile/default Mornye shelf branch (`artist_screen_widgets.dart:1281-1296`):
  - heading text is `titleLarge` bold; padding `fromLTRB(16, 24, 16, 12)` (mobile fallback; the desktop-Mornye special branch at `:1250-1277` uses inset/max-column formulas noted §2.1 and is not the mobile reference);
  - `tileSize = artistAlbumTileSize(context)` = `140 * responsiveScale(0.82..1.05) * (1 + (textScale-1)*0.12)`;
  - `sectionHeight = artistAlbumSectionHeight(context)` = `tileSize + 64 + (textScale-1)*14`;
  - horizontal list padding `12`; card item horizontal margin 4 dp (`:1289-1295`, `:1531-1534`) → visible shelf edge 16 dp; card pitch = tile + 8 dp (margin×2), used in overflow test `albums.length*(tileSize+8) + listPadding*2 > maxWidth` (`:1319-1321`);
  - overflow/Show All chevron in Mornye branch is an inline chevron heading in heading padding; show-all condition uses overflow or next page (`:1322-1337`); for Sistrum local list, mapping uses BitChord Show All text styling + Mornye spacing.
  - horizontal `ListView.builder`, padding symmetric horizontal 12, inside fixed-height `SizedBox(height: sectionHeight)` (`:1359-1393`).
- Card body (`artist_screen_widgets.dart:1485-1595`):
  - container width `tileSize`, height `sectionHeight`, horizontal margin 4 dp (`:1531-1534`);
  - `MornyeZoomSource(radius: 8)` press/zoom wrapper (`:1535-1536`; desktop-only hover overlay at `:1550` is skipped on mobile path);
  - square cover `tileSize × tileSize`, radius 8 dp (`:1540-1549`; cover implementation `artist_albums_page.dart:188-230`: `SizedBox.square`, `ClipRRect(8)`, fallback `surfaceContainerHighest` + album icon 40 dp);
  - 8 dp gap cover→caption (`:1587`);
  - caption `_ArtistAlbumCaption` (`artist_albums_page.dart:261-300`): title `bodyMedium` W500 max 2 lines ellipsis; 2 dp gap; metadata year/track count `bodySmall` `onSurfaceVariant` max 1 line ellipsis; no explicit fixed caption height, `Expanded` inside fixed sectionHeight (`artist_screen_widgets.dart:1588`);
  - selection overlay (only while selection mode/shows selection): tint primary α0.3 selected or black α0.1 unselected, selected border primary 3 dp, radius 8, 200 ms linear effects spring (`:1495-1499`, `:1551-1569`), checkbox 28 dp top8/end8 (`:1570-1582`), optional type badge (`:1583`; badge style `artist_albums_page.dart:232-259`: start6/bottom6, padding 6×2, black α0.7, radius 4, 11 sp W600 white).
  - Type badge is only requested for Singles/EPs shelves via `showTypeBadge: true` (`artist_screen.dart:944-954`).

### 2.6 Featured album card (online branch layout)

Source: `Mornye-main/lib/widgets/artist_featured_album_card.dart:77-160`; shown on mobile Mornye when albums exist and not selecting (`artist_screen.dart:896-908`).

- Outer padding `fromLTRB(20, 28, 20, 0)` (`:95-96`).
- Card `Material` white α0.10, radius 18 (`:97-100`), clip antiAlias.
- Inner padding all 12 dp (`:103-104`).
- Row: cover 96×96 dp, radius 6 dp (`:107-118`); gap 12 dp (`:119`); `Expanded` text Column (`:120-144`); trailing gap 12 dp and `HeaderCircleButton` size 44 mobile / 32 desktop, icon 16 dp, tonal (`:145-153`; the icon is online download, excluded).
- Caption base style: 13 sp, height 1.25, white α0.7 (`:81-85`).
- Text lines: caption (latest release), 2 dp gap, album name 15 sp W600 max 2 lines ellipsis (`:124-134`), 2 dp gap, note/summary caption max 2 lines (`:135-141`).
- Sistrum maps this online card to the local newest release card; no online metadata fetch or download button (§6).

### 2.7 Screen assembly, states and bottom spacing

Source: `Mornye-main/lib/screens/artist_screen.dart:784-1010`.

- `Scaffold` → `NotificationListener` → `CustomScrollView` with slivers (`:811-820`, `:1008-1010`).
- Header slivers then a sliver group padded horizontally only on desktop (`:821-834`).
- Loading: `ArtistScreenSkeleton(showCoverHeader..., showPopularSection...)` (`:836-851`); error: `ErrorCard` padded 16 (`:852-862`); saved-copy notice padded `fromLTRB(16,12,16,0)` `bodySmall` `onSurfaceVariant` (`:863-882`).
- Mobile Mornye content: featured card + popular section when not desktop (`:895-920`), then releases/albums/singles/compilations shelves when non-empty (`:921-966`), empty state if no albums/releases/top tracks (`:967-977`), loading-more/error footer (`:979-995`), bottom spacer `32 dp` mobile (`:999-1006`; desktop `desktopDetailBottomInset` from `detail_header.dart:19` is 90; not used for mobile reference).
- Selection mode bottom spacer `120` (`:1001-1002`); desktop content horizontal inset uses `wideListInset` (`:828-833`), mobile zero.

### 2.8 Mornye px → Sistrum dp/sp conversion rule

- 1 Flutter logical pixel → **1 Compose dp** for every dimension, padding, radius, size, and position.
- 1 Flutter font logical pixel → **1 Compose sp**; retain Flutter line-height multipliers as Compose `lineHeight`/`lineHeightStyle` with the BitChord type scale when appearance typography is applied.
- Keep derived layout values as expressions over Compose constraints/window size/density/font scale, not hard-coded screen-specific values:
  - `mornyePageMargin()` → `if (expanded desktop) 24.dp else 20.dp` in the shared dimension object; mobile reference uses 20 dp.
  - `photoHeight` → `((availableWidthDp * 0.76f).coerceIn(240.dp, 340.dp))` (or equivalent Dp arithmetic in `BoxWithConstraints`).
  - album tile formula uses shortest screen side / 390 baseline clamped 0.82..1.05 (mobile Mornye branch) and `fontScale` clamped 1..1.4 with the exact `0.12` and `0.14` factors from `adaptive_layout.dart:253-263`, `:371-391`.
  - header `textWidth = (availableWidth - 48.dp).coerceAtLeast(0.dp)` and height calculations remain runtime measures (text painter/constraints), not assumed device widths.
- Do not convert Mornye's forced dark palette or its online-only states into Sistrum architecture; colour/theme appearance comes from §1 and §4 tokens.

---

## 3. Sistrum side: existing Artist code, reusable pieces and replace/remove candidates

### 3.1 Current Artist screen and data flow

- Route glue: `SR/mobile/androidApp/src/main/kotlin/com/amwolfstein/sistrum/ui/navigation/AppDestinationContent.kt:667-687` supplies `ArtistDetailsContent` with `selectedArtistDetails`, `artistDetailsListState`, content padding, `hazeState`, hero colour callback, play/shuffle/track/menu/album/favorite/artist/edit-artwork callbacks and playback queue.
- Current UI composable: `SR/mobile/androidApp/src/main/kotlin/com/amwolfstein/sistrum/ui/screens/ArtistDetailsContent.kt:42-160`:
  - empty state `HeroCard` with Person symbol and strings (`:62-71`);
  - `SelectableTrackList("artist:${artist.id}", uiState.albumlessTracks)` wrapper (`:73`);
  - `LazyColumn` with hero item: `ArtworkHeroBackdrop` + `ArtistContextMenu` + `DetailHero` (`:79-122`); hero sizes artwork 144 dp circle, padding start/end 24, top content padding, bottom 20; subtitle is album/track count plural strings, metadata null, Play pill/Shuffle/More glass actions, fallback Person;
  - sync-only artwork notice when `!canEditArtistArtwork` (`:123-135`, test tag `artistArtwork.syncOnly`);
  - album list rows with `InsetListDivider` before first/after each row + `AlbumRow` (`:136-145`);
  - `albumlessTrackRows(...)` after album rows (`:146-157`).
- ViewModel/state to preserve unchanged:
  - `ArtistDetailsUiState(artist, albums, tracks, albumlessTracks, allArtists, allAlbums, artistTrackIds)` (`SR/.../ui/screens/ArtistDetailsViewModel.kt:19-29`);
  - local snapshot mapping (`:43-52`), `play(artistId, shuffle)` via `PlaybackRequest`/`PlaybackController` (`:54-63`), `playTrack` (`:65-71`), `orderedTrackIds` (`:73-75`), `artistArtworkTarget` (`:77-81`), `canEditArtistArtwork` (`:83-87`), `artistDetailsUiStateFor` grouping filter (`:89-108`), metadata artist JSON parsing (`:110-121`).
  - `LocalDetailSnapshots.kt` local snapshot maps (artists/artworks ~`:34`, `:129-184`, `:208-217`) and grouping logic in `AlbumlessTracks.kt:65-118` remain Sistrum-owned.
- Existing Artist tests that must remain/update in T006 (from repository grep): `mobile/androidApp/src/androidTest/.../ArtistDetailsContentTest.kt`, `LibraryScreensDeviceTest.kt:199`, `LyricsDeviceTest.kt:124`; unit tests `ArtistDetailsViewModelTest.kt`, `ArtistArtworkMenuTest.kt`, `LibraryBrowserActionsParityTest.kt`, `LibraryScreensHostTest.kt`, `ShellSelectionParityTest.kt`, `SearchAlbumlessRowsTest.kt`, `SearchParityTest.kt`, `LibraryScreensViewModelParityTest.kt`, `ArtistArtwork*ParityTest.kt`, `LiquidGlassTest.kt`. ViewModel tests stay; content tests are expected to be updated for new UI, not deleted wholesale.

### 3.2 Existing shared/reusable components and consumers

Exact consumer counts were grep-verified against `SR/mobile/androidApp/src/main/kotlin`; this is the removal gate baseline.

| Existing Sistrum file / API | Current role and consumers | T005/T006 disposition |
|---|---|---|
| `ui/theme/SistrumTheme.kt:16-165` | `SistrumColors` light/dark/OLED palettes; one `SistrumTheme` with system/dark/light/OLED and accent override; MaterialTheme receives colorScheme only (default Material typography/shapes) | Keep single theme architecture and existing system-theme resolution. New Artist token set/typography/shapes should live centrally (T003), not in a screen or second theme. Do not change other screens' appearance. |
| `ui/components/LiquidGlass.kt:16-36` | Existing shared `Modifier.liquidGlassBackground(hazeState, colors, blurRadius=16.dp, tint)`; solid `glassOpaque` fallback when `hazeState == null`, else Haze 2.3 `hazeBlur` with `HazeInput.Sources`, `HazeColorEffect.tint`, `HazePerformanceMode.Quality`. Used by navigation/chrome/other screens | Keep as compatibility surface initially; T004 must centralize all Haze ownership into the one shared renderer and route this through it (no second engine), then T005 adapt where needed. Do not change other screen appearance. |
| `ui/components/MaterialSymbols.kt:1-70` and `res/font/material_symbols_rounded.ttf` | Shared Material Symbols font helper; used across app and Artist currently via `DetailHero`/`HeroCard` | Reuse icon resources for untouched components. New Artist components should use shared icon tokens; BitChord custom Shuffle path can be recreated as a vector in the new component with attribution noted. |
| `ui/components/DetailHero.kt:48-229` (`ArtworkHeroBackdrop`, `DetailHero`, `DetailHeroGlassAction`) | Reusable detail hero/backdrop; consumed by Album, Artist, Composer, Genre, Playlist details | Keep for other screens. Artist replaces its hero with new BitChord/Mornye Artist header/background; do not delete `DetailHero` or `ArtworkHeroBackdrop` while other consumers remain. |
| `ui/components/TrackRow.kt:47-206` | Local thumbnail cache + 48 dp radius 8 artwork row; padding 24/6/8/6, text + trailing 48 dp MoreVert; consumed by AlbumlessTracks, InsightContent, LibraryBrowse, LibrarySearchContent, LibraryTracksContent, PlaylistDetailsContent | Shared; keep untouched consumers. Artist-only track row can wrap/reuse `rememberArtworkThumbnail` and menu/selection glue, but visual row itself is BitChord-based new component. |
| `ui/components/AlbumRow.kt:32-124` | 48 dp radius 8 cover + title/subtitle + chevron; consumed by LibraryAlbumsContent, LibraryBrowse, AlbumlessTracks, Composer/Genre/Artist details | Shared; keep for untouched screens and other detail pages. Artist albums use new shelf/featured card components, not this row; no removal until zero consumers. |
| `ui/components/ArtistRow.kt:30-109` | Circular 48 dp artist art row; only consumer `LibraryArtistsContent`; not used by Artist screen | Keep; outside Artist scope. |
| `ui/components/InsetListDivider.kt:15-25` | 24 dp inset, 1 dp `borderGlass` divider; consumed by AlbumlessTracks, Artist/Composer/GenreDetails | Keep shared; new Artist dividers can use new visual divider token if needed, but do not change this shared divider. |
| `ui/screens/AlbumlessTracks.kt:65-161` | Shared local grouping + `albumlessTrackRows` built from `TrackContextMenu` + `TrackRow` + `InsetListDivider`; used by Artist/Composer/GenreDetails | Reuse grouping/data and context-menu wiring. For Artist refresh, avoid changing shared row appearance for other detail pages; add Artist-specific row styling at call site or new Artist component while keeping callbacks. |
| `ui/components/TrackSelection.kt:34-160` | Shared selection state/saver/host/selectable list; consumed by Album/Artist/Composer/Genre/Playlist details, LibraryTracksContent, FullScreenPlayerQueuePanel | Reuse selection logic, not a new state machine; new Artist UI can keep `SelectableTrackList`/wrap rows using shared selection state. |
| `ArtistContextMenu.kt` / `TrackContextMenuEntries.kt` / context-sheet plumbing | Local context actions, play next/add to queue/edit artwork/list add; shared across detail pages | Reuse callbacks and local-only actions; add-to-playlist behavior stays local. No online/YouTube actions. |
| `ui/components/SistrumIconButton.kt:23-95`, `SistrumPillButton.kt`, `SistrumPlayingIndicator.kt` | Shared controls for other screens/player/settings; not currently Artist screen core | Keep; outside Artist scope. Do not pull unrelated design changes into them. `SistrumPillButton` consumers include FindLyrics, FindLyricsPreview, SistrumDialog, TrackInfo, ArtistArtworkContent, IntegrationContent, LibrarySettings, MetadataEdit. |
| `ui/screens/ArtistArtworkContent.kt`, `ArtistArtworkViewModels.kt` | Local/manual artist artwork editor and settings flows; referenced by `MainActivity.kt:174-176,375-376,982,1050-1054,1222` and `IntegrationContent.kt:43,51` (`artist_artwork_title`); ViewModels tests exist | Keep intact; not Artist screen visuals. Do not delete or fold into new UI. |
| `ui/screens/ArtistDetailsContent.kt` | Current Artist screen UI; only consumer is `AppDestinationContent.kt:667-687` (plus tests) | Replace in T006 with new Artist composable over same `ArtistDetailsUiState`; keep old file only until tests/navigation are migrated, then remove if zero consumers (likely the only screen-uperseded file). |
| `ArtistArtworkContent` / `IntegrationContent` strings | Not part of Artist layout; settings entry remains | Keep. |

**Artist-only components with consumers potentially removable:** after inspecting the tree, there is no shared component that is used *only* by the current Artist screen. The Artist-specific visual unit is `ArtistDetailsContent.kt` itself; all components it currently calls have other consumers (`AlbumRow`, `DetailHero`, `ArtworkHeroBackdrop`, `InsetListDivider`, `TrackRow`, `TrackSelection`, `HeroCard`, `MaterialSymbols`, `ArtworkHeroBackdrop`). Therefore T006 must not delete any shared component merely because the new Artist screen stops calling it. Removal candidates require a fresh zero-consumer grep at T006; currently none beyond superseded internal Artist UI code/tests. `ArtistArtworkContent.kt` is **not** removable.

---

## 4. Mapping: BitChord visual component → Sistrum/new shared component (Artist needs only)

New shared components belong under `SR/mobile/androidApp/src/main/kotlin/com/amwolfstein/sistrum/ui/...` per M004; reuse Sistrum data and local providers. “New” here is a mapping target, not an implementation claim for T001.

| BitChord appearance source | Mapping target in Sistrum | Reused Sistrum behaviour / data | Notes / exclusions |
|---|---|---|---|
| Artist top toolbar as mounted in `BitChord-main/app/src/main/java/com/music/bitchord/MainActivity.kt:4050-4142` (top-fade inputs `:4048-4082`; `BitChord-main/app/src/main/java/com/music/bitchord/ui/components/TopFadeBlur.kt:33-48`, `:78-110`), title/scroll state (`MainActivity.kt:4084-4134`; `BitChord-main/app/src/main/java/com/music/bitchord/ui/components/FrostedTopBar.kt:157-191`; title body `:220-287` is commented `Temporarily hidden`), always-available Back control (`FrostedTopBar.kt:288-314`, `:348-376`, 44 dp at `:666`) | Reuse Sistrum's existing stack header and glass back control instead of adding a second global toolbar: `SR/mobile/androidApp/src/main/kotlin/com/amwolfstein/sistrum/ui/components/StackPageLayout.kt:253-321` (`SistrumBackButton`/`SistrumGlassIconButton`) with `MaterialSymbols.ChevronLeft`, mounted through `SR/mobile/androidApp/src/main/kotlin/com/amwolfstein/sistrum/App.kt:493-518`; Back remains existing offline `onIntent(AppIntent.NavigateBack)` (`App.kt:346`, `:497-499`; `SR/mobile/androidApp/src/main/kotlin/com/amwolfstein/sistrum/MainViewModel.kt:198-210`) | Existing stack navigation, `onBackClick`, status-bar padding, `hazeState` and system back handling (`App.kt:145`, `:346`) | `MainActivity.kt:4050-4065` computes `topFadeAlpha` from the first Artist header item (`TOP_FADE_START = 0.55f`, `TOP_FADE_RAMP = 0.3f` at `:413-417`); `:4066-4082` draws `BottomFadeScrim` or `TopFadeBlur` (`TopFadeBlur.kt:78-110`: 24 dp blur, 0.33 input scale, vertical progressive). `FrostedTopBar.kt:288-314`/`:351-375` keeps Back visible whenever `onBack != null`; its `SfIcons.ArrowBack` glyph comes from Jetpack SF Symbols and is not for reuse (§5.1), so use `MaterialSymbols.ChevronLeft`. Any adopted top-fade blur is re-expressed through the single Haze 2.3.0 renderer (§6); do not vendor Haze 1.3. |
| `PageBackground` and `rememberArtworkPalette` (`DetailScreen.kt:1496-1583`; `ArtworkPalette.kt:80-415`) | New shared `ArtistArtworkBackdrop` + shared `ArtworkPalette`/palette extractor in `ui/theme` (appearance tokens from BitChord, local source only) | `ArtistDetailsUiState.artist.artworkPath`; existing local `rememberArtworkThumbnail` engine or local artwork loader; `ArtworkHeroBackdrop` remains for other screens | Static local artwork only. No CanvasArtwork, no network artwork fetch, no animated artwork. Keep palette crossfade 260 ms/snap reduce motion if adopted; no second renderer. Apply BitChord dark/light palette, not Mornye forced dark. |
| `ArtistHeader` fallback name + header spacer (`DetailScreen.kt:1342-1478`); Mornye header geometry (`mornye_artist_header.dart:301-630`) | New shared/Artist `ArtistHeader` with local name fallback and collapsing/lifted layout tokens | `artist.name`, local counts for subtitle, local artwork path, `contentPadding`/status insets | No Apple logo/signature URLs/retries; no online image/badge. Use Mornye mobile width formulas (photo height `(w*0.76).clamp(240,340)`, gutter 20, etc.) and BitChord name typography / wash dissolve. Header toolbar actions only if mapped to existing local actions; don't add online share/discography. |
| `ActionRow`, `PlayCircle`, `CircleIconButton` (`DetailScreen.kt:1618-1672`, `1735-1826`); Mornye row size/spacing (`artist_screen_widgets.dart:180-237`, header `:448-457`) | New shared `ArtistActionRow`, `GlassPlayButton`, `GlassCircleButton` in `ui/components` using T004 renderer | Local Play (`onPlay`), Shuffle (`onShuffle`), local favorite track/selection callbacks only where existing architecture provides them; `PlaybackController` through ViewModel | Use Mornye dimensions for row (height 74, gap 24, side 50, center 74) with BitChord appearance (white veil, rim, hairline, punched-out Play triangle, SF-like weight/haptics); do not add subscription/online guest disable logic. BitChord's 52/70 are reference appearance proportions, flag conflict §6. |
| `TopReleaseCard` (`DetailScreen.kt:2248-2367`) + Mornye featured card dimensions (`artist_featured_album_card.dart:95-153`) | New shared `ArtistFeaturedReleaseCard` / `FeaturedAlbumCard` | Local newest `LibraryAlbum` from `uiState.albums` (ordering must be approved, see §6); album click → `onAlbumClick` | BitChord visual veil/hairline/continuous corner/cover treatment with Mornye mobile outer padding 20/28/20/0, inner 12, cover 96, gap 12; omit online download/save button unless a local equivalent exists; preserve full local album open. |
| `SectionHeading` (`DetailScreen.kt:2029-2065`), Mornye shelf heading spacing (`artist_screen_widgets.dart:1281-1296`) | New shared `SectionHeading` token in `ui/components` | Local section titles and Show All callback only when local overflow; no online “Show All” page invention | Mornye mobile padding 16/24/16/12 vs BitChord 10/8 vertical; decide/shape appearance conflict §6. Show All only when actual local overflow per existing list behavior (or omit if no navigation destination). |
| `ArtistShelfGridPage`/`SectionCard` (`DetailScreen.kt:2369-2459`) + Mornye album card (`artist_screen_widgets.dart:1485-1595`; `artist_albums_page.dart:188-300`) | New shared `ArtistAlbumCard` + shelf row/lazy row in Artist components | `LibraryAlbum` local list, artwork path, title/artist/year metadata, `onAlbumClick`; no online download; optional local selection only if current behaviour requires | Mornye tile `140*responsiveScale(.82..1.05)*(1+(textScale-1)*.12)`, section height `tile+64+(textScale-1)*14`, horizontal padding 12 + item margin 4, gap 8, radius 8; BitChord square cover border/elevated surface, 1-line vs 2-line title conflict §6. |
| `CompactSongRow` (`DetailScreen.kt:2067-2120`), `SongRow`/`SongRowContent` (`Common.kt:269-649`), `ExplicitSongTitle`/`FadingText`/`ExplicitBadge` (`SongText.kt:41-199`) | New shared `ArtistTrackRow` variants (compact/compact-list + albumless row) plus shared faded-text/explicit-badge/playing-bars primitives in `ui/components` | Local `LibraryTrack` fields, `rememberArtworkThumbnail`, `TrackContextMenu`, `TrackContextMenuEntries`, `TrackSelection`, playback queue, favorite callback, `onTrackClick`; local artist/album fields | Keep offline actions only: play/queue/add-to-queue/play next/edit artwork/favorite, local context sheet. No downloads badge/YouTube online status; explicit metadata badge and local playing bars may be retained visually. Reuse existing track selection/context plumbing instead of copying. |
| `SearchPlayingBars` (`Common.kt:709-781`), `FadingText`/`FadingLine` (`SongText.kt:93-145`), `thumbnailBorder` (`SongText.kt:41-47`) | New shared animation/text/artwork primitives or extend existing Sistrum shared primitives; no direct screen copy | Existing local playback/queue/current-track state, local artwork loader | Motion respects reduce-animation; 25 ms frame gap and 0.38/0.78/0.52 minimum-height specs (`BitChord-main/sharedUi/src/jvmSharedMain/kotlin/com/music/bitchord/ui/components/Common.kt:721`) if adopted; no new renderer. |
| `BiChord Theme` palette/typography (`Theme.kt:23-95`), shape utility (`ContinuousCornerShape.kt:132-155`, `SquirclePillShape.kt:93-100`), Material/SF-like icons (`BitChordIcons.kt:311-332`, material-icons-extended dependency) | One shared Artist/theme token file under `ui/theme` (T003) and shared shape/icon primitives | Existing `SistrumTheme` single theme and system theme behaviour; existing `MaterialSymbols` resources; current local `String`/plural resources | Do not add a second theme or per-screen theme. Copy/adapt values with attribution and license checks; see §5. Material Symbols/SF Pro licensing constraints. |
| `lightweightLiquidGlass`, `liquidGlassRim`, `liquidGlass`, `OptimizedHaze`/`menuFrost` (`LiquidGlass.kt:56-265`; `OptimizedHaze.kt:27-92`) | One shared Haze 2.3.0 renderer module (T004); T005 glass components call it, never Haze directly | Existing `SistrumTheme` colors, theme luminance, `HazeState` plumbing in `App.kt:145` and screens | No Kyant0/backdrop vendoring, no direct Haze calls from Artist screen, no second glass/blur engine. Parameters expressed through renderer mode enum (Full/Lightweight/BlurOnly) changing only effect params, identical layout. |
| `ArtistStatsRow`/`StatChip`, `AboutSection` (`DetailScreen.kt:1829-2028`), `SuggestedSongRow` (`:2130-2200`), `SectionCard` video branch (`:2378-2390`), `ActionPill` (`:1680-1729`) | Excluded from Sistrum Artist scope; no new shared component for these | None | Online stats/bio/suggestions/video/Apple actions excluded by M004. `ArtistDetailsContent` has no equivalent local data. |

---

## 5. Licenses, copyright and attribution to preserve

### 5.1 Upstream references

| Upstream / component | License text location / evidence | Attribution to preserve in Sistrum | Notes |
|---|---|---|---|
| **BitChord** | `BitChord-main/LICENSE` (GPL-3.0 full text; root LICENSE). `BitChord-main/README.md:15` license badge and `:140-157` GPLv3 legal/license notice; `BitChord-main/CONTRIBUTING.md:73-75` GPLv3 contribution statement. | BitChord is licensed GPL-3.0; upstream repository `kushagrasinghx/BitChord` (README badge/link). Preserve GPL-3.0 notice and source attribution in Sistrum `NOTICES`/README/credits. | Sistrum is GPL-3.0 (`SR/LICENSE`, `SR/README.md:125-127`), compatible. No BitChord source was copied in T001. |
| **BitChord Vazirmatn font** | `BitChord-main/licenses/Vazirmatn-OFL.txt` (SIL OFL 1.1; Copyright 2015 The Vazirmatn Project Authors). | Include OFL text/notice if any Vazirmatn font is carried into Sistrum; project authors credit. | Existing Sistrum does not currently ship Vazirmatn; only import if needed and license text included. |
| **BitChord SF Pro Display fonts** | No SF Pro license text found in the `BitChord-main` root `licenses/` (only `Vazirmatn-OFL.txt`), README, or BITCHORD font resources; `Theme.kt:51-74` says SF Pro Display but license is not present in the supplied tree. | **Open question / do not copy binary until rights confirmed.** | Apple SF Pro is proprietary; BitChord reference does not supply redistribution terms. T003 must not copy `sf_pro_display_*.otf` into Sistrum without verified license. Use an existing licensed/available fallback or obtain permission; record decision. |
| **Material icons / Material Symbols (BitChord)** | AndroidX `material-icons-extended` dependency (`BitChord-main/app/build.gradle.kts:304-317`; sharedUi `:74-80`), Apache-2.0 AndroidX artifact; custom `BitChordIcons` source under BitChord GPL-3.0. | Preserve AndroidX Apache-2.0 notice if material icon vectors copied; BitChord custom Shuffle remains GPL-3.0 attribution if recreated/ported. | Sistrum already bundles `material_symbols_rounded.ttf`; preserve its Apache-2.0/Material Symbols attribution and add/verify notices (see §5.2). |
| **Jetpack SF Symbols / `SfIcons.ArrowBack` (BitChord toolbar)** | `BitChord-main/app/src/main/java/com/music/bitchord/ui/icons/SfIcons.kt:136` defines `ArrowBack` as `bold(SfSymbols.Monochrome.SFChevronBackward)`; `SfIcons.kt:119-121` says the symbols come from Jetpack_SF_Symbols and that Apple licenses SF Symbols for apps on its own platforms. Dependency: `BitChord-main/app/build.gradle.kts:369-375` (`com.github.cosmictaserdev-creator.Jetpack_SF_Symbols:sfsymbols-android:1.1.1`, `isTransitive=false`). No SF Symbols/port license or notice file was found in the supplied BitChord tree. | **Do not reuse `SfIcons` or add the Jetpack SF Symbols dependency unless reuse terms are verified and documented in T003/T005.** Use Sistrum's existing approved icon instead: `MaterialSymbols.ChevronLeft` via `SistrumBackButton` (`SR/mobile/androidApp/src/main/kotlin/com/amwolfstein/sistrum/ui/components/StackPageLayout.kt:303-321`). | Consumed by `FrostedTopBar.kt:308` and `:372`. Recorded so this Apple-style glyph is not confused with Apache-2.0 Material Symbols or AndroidX material icons. |
| **Kyant0/backdrop** | `BitChord-main/app/src/main/java/com/music/bitchord/ui/components/backdrop/Backdrop.kt:1-9`: vendored Kyant0/backdrop v2.0.0, Copyright 2025 Kyant0, Apache License 2.0, github.com/Kyant0/backdrop. | Record attribution if any reference/design/text is retained; **do not vendor code** under M004. | Its glass parameters may be independently re-expressed in Haze 2.3.0; any copied code would need Apache-2.0 notice and license text. |
| **EchoMusicApp/Echo-Music integration glue** | `BitChord-main/.../LiquidGlass.kt:1-9`: adapted from EchoMusicApp/Echo-Music, GPL-3.0. | Attribute if copied/adapted; M004 plan is re-expression, not copy. | GPL-3.0 compatible with Sistrum; no vendoring required. |
| **Haze 1.3.1 (BitChord reference)** | `BitChord-main/app/build.gradle.kts:378-380`, `BitChord-main/sharedUi/build.gradle.kts:79-80` dependency declaration; Maven/Gradle metadata for Haze declares Apache-2.0 (see Haze 2.3.0 below). | Record Haze version/attribution once adapter code uses Haze 2.3.0. | BitChord's own use is reference only. |
| **Mornye** | `Mornye-main/LICENSE` (LGPL-3.0 full text), `Mornye-main/COPYING` (GPL-3.0 full text), `Mornye-main/NOTICE:1-11` (“Mornye Copyright 2026 zarzet”, SPDX LGPL-3.0-only, third-party notices paths), `Mornye-main/README.md:492` LGPL-3.0-only + incorporated GPL-3.0 terms. | Add Mornye attribution: “Mornye, Copyright 2026 zarzet, LGPL-3.0-only; layout/dimension reference; source https://github.com/mornyeapp/Mornye” in Sistrum notices/credits. Preserve `LICENSE`/`COPYING`/`NOTICE` text if any Mornye file/code is reused. | T001 uses source values, no Flutter file copied. Because Mornye is LGPL-3.0-only and Sistrum GPL-3.0, keep attribution and do not claim endorsement. |
| **Mornye third-party Material Symbols subset** | `Mornye-main/third_party/mornye_symbols/LICENSE` (Apache-2.0, Copyright 2023 Google LLC; derived from Google Material Symbols/material_symbols_icons). | Preserve Apache-2.0 notice if any Mornye icon subset/assets are reused. | Mornye also has `third_party/*/LICENSE` for audioplayers/audio_service/bonsoir/ffmpeg_kit/media_kit; not adopted in Artist UI. `rust_backend/NOTICE` (Go/Material Color Utilities) not relevant unless backend copied. |
| **Haze 2.3.0** | `SR/mobile/gradle/libs.versions.toml:19` (`haze = "2.3.0"`), `:55-56` (`dev.chrisbanes.haze:haze`, `dev.chrisbanes.haze:haze-blur`); `SR/mobile/androidApp/build.gradle.kts:137-138` implementation. Cached POM `/home/amwolfstein/.gradle/caches/.../haze-2.3.0.pom:15-22` declares Apache-2.0 (`The Apache Software License, Version 2.0`), URL `https://github.com/chrisbanes/haze/`. | Add Haze 2.3.0 / Chris Banes attribution and Apache-2.0 notice to `SR/NOTICES` and bundled `assets/licenses/` as part of dependency-compliance work (T002/T004 or T006); verify upstream NOTICE requirements in T002. | **Gap found:** `SR/NOTICES` currently has no Haze entry (`rg -i haze` no match), and `SR/mobile/androidApp/src/main/assets/licenses/NOTICES` is a byte-identical copy of root `SR/NOTICES` (diff was empty). Adding notice text later must update both root and APK copy. |

### 5.2 Sistrum current license/notice state

- Root `SR/LICENSE` is GPL-3.0; `SR/README.md:125-127` states: “GPL-3.0. Copyright © misa198 (Airmedy). Sistrum changes © AMWolfstein. Sistrum is based on Airmedy by misa198; LICENSE holds the license text and NOTICES lists third-party notices. The Android APK also bundles the license texts under `assets/licenses/`.”
- Root `SR/NOTICES` is the third-party notice file; the Android APK copy is `SR/mobile/androidApp/src/main/assets/licenses/NOTICES`. `README`/`NOTICES` currently contain no BitChord, Mornye, Haze, Kyant0, or Backdrop attribution (regex search empty for these terms).
- Preserve existing Sistrum notices and copyright; do not replace them. When T003/T005/T006 introduce BitChord-derived visual code/values or Mornye-derived dimension code, add corresponding notices to both `NOTICES` and `assets/licenses/NOTICES` (and bundle required license texts under `assets/licenses/`). Keep `README` credits updated if upstream attribution policy requires.

---

## 6. Haze 2.3.0 check and upcoming compatibility work

### 6.1 Dependency check (present, not verified in T001)

- **Already declared in Sistrum**:
  - `SR/mobile/gradle/libs.versions.toml:19`: `haze = "2.3.0"`;
  - `:55`: `haze-core = { module = "dev.chrisbanes.haze:haze", version.ref = "haze" }`;
  - `:56`: `haze-blur = { module = "dev.chrisbanes.haze:haze-blur", version.ref = "haze" }`;
  - `SR/mobile/androidApp/build.gradle.kts:137-138`: `implementation(libs.haze.core)`, `implementation(libs.haze.blur)`.
- Current shared wrapper `SR/.../ui/components/LiquidGlass.kt:16-36` already imports `dev.chrisbanes.haze.*` and `dev.chrisbanes.haze.blur.{HazeBlurStyle,HazeColorEffect,hazeBlur}` and calls `hazeBlur` with `HazeInput.Sources`, `HazeBlurStyle{blurRadius; colorEffects}, HazePerformanceMode.Quality`. This is evidence Haze 2.3.0 blur API is wired in the tree, but **T001 does not compile or verify compatibility**.
- T002 must verify Haze 2.3.0 glass/blur APIs, dependency/version alignment and build requirements against the current toolchain; if an unrelated toolchain upgrade is required, T002 stops and reports the blocker. T001 does not add dependencies or build.

### 6.2 BitChord effects that need re-expression through the single Haze 2.3.0 renderer

| BitChord effect | BitChord parameters / source | Re-expression requirement for T004 |
|---|---|---|
| Full liquid glass backdrop | `liquidGlass`: API31+ RenderEffect; vibrancy/saturation `1 + 0.5*1 = 1.5`; blur 8 dp at .33 resolution; lens height/amount 0.5 of 48 dp, depthEffect + chromaticAberration on API33+; Highlight.Default + Shadow.Default; surface tint `#FAFAFA`/`#121212` α0.4; edge `.5.dp` white α0.10; reduce-dynamic-blur solid `surface`+edge; performance mode frost blur16 dp/.25 scale without lens (`LiquidGlass.kt:56-101`, `:214-265`) | Implement through Haze 2.3.0 glass/blur APIs in one shared module; mode `Full` uses glass capture/blur/refraction/highlight/shadow as supported. No Kyant0 source/shader/vendoring. |
| Lightweight liquid glass | Tint `#FAFAFA`/`#121212` α0.4 + directional Highlight + hairline edge, no capture/blur/lens/shadow; fallback passed by caller (e.g. surface α0.6) (`LiquidGlass.kt:134-171`) | Same renderer with mode `Lightweight` parameters only; layout/fill geometry unchanged; no backdrop pass. |
| Glass rim only | `liquidGlassRim`: Highlight only, no fill/blur (`LiquidGlass.kt:173-192`) | Renderer highlight primitive; used by circle controls/cards; no capture. |
| Background foot dissolve | Duplicate artwork, Offscreen DstIn mask `0.55 transparent → 0.85 black`, `SOFT_FOOT_BLUR = 48.dp`, rectangle/clamped edge; conditional on no canvas, !reduceDynamicBlur, API31+ (`DetailScreen.kt:1509-1510`, `:1545-1562`, `:1598-1609`) | Re-express blur/mask via Haze 2.3.0 blur renderer or approved shared blur primitive; no Compose `.blur` duplicate engine on Artist screen; mode changes parameters not layout. |
| Frosted top bars / menus | Haze 1.3 `inputScale = 0.33`, `menuFrost` blur 24 dp, fill/tint, fallback tint, menu alpha .80, live menu scale .10; `artworkPageSurface` fallback order (`OptimizedHaze.kt:27-92`; `FrostedTopBar.kt:486-513`) | T002/T004 port/collapse into centralized Haze 2.3.0 renderer; verify input-scale/fallback semantics in 2.3.0. Existing Sistrum screens using `liquidGlassBackground` must route through centralized wrapper without appearance regression. |
| Lightweight stat chips | `lightweightLiquidGlass(CircleShape, fallback surface α0.6)` + padding/icon/text (`DetailScreen.kt:1865-1889`) | Same lightweight renderer mode; not used for online stats in Sistrum, but shared primitive covers chips if needed. |
| Offscreen Clear/DstOut shape effects | `PlayCircle` Clear triangle (`DetailScreen.kt:1754-1778`); `ExplicitBadge` DstOut cut (`SongText.kt:158-199`); not backdrop glass | These are vector/mask shape effects, not glass/blur engine calls; may remain Compose drawing primitives if approved, but do not introduce a second blur/backdrop implementation. |

### 6.3 Existing Haze usage map for centralization

`SR/App.kt:145` remembers `HazeState` unless reduceTransparency. Existing shared/screens use `hazeState` in `LiquidGlass.kt` and many untouched areas (Album/Artist/Composer/Genre/Playlist details, AlbumlessTracks, Library*Content, menus, navigation, player panels — from repository grep). T004 is expected to make the shared module the sole owner of `HazeState`/`hazeBlur`/`hazeEffect` calls and move `liquidGlassBackground` behind it; T001 does not edit those files. T004's mode enum must alter only effect parameters; layout must remain identical across Full/Lightweight/BlurOnly.

---

## 7. Open questions, conflicts and exclusions

1. **Appearance vs dimension conflicts to resolve explicitly before implementation**
   - **Action row:** BitChord uses side buttons 52 dp, Play 70 dp, gap 24 dp (`DetailScreen.kt:258-264`); Mornye mobile uses side 50 dp, centre 74 dp, gap 24 dp, row height 74 dp (`artist_screen_widgets.dart:180-237`; header `:448-457`). Decision says Mornye wins dimensions/layout, BitChord wins appearance; proposed implementation is Mornye 50/74/24 row geometry with BitChord surface/rim/veil/Play-cutout appearance. Needs to be recorded as the chosen reading in T003/T005 because the raw sources disagree.
   - **Corner radii:** BitChord top-release continuous 24 dp / cover 12 dp / shelf cover 10 dp / track art 7–8 dp (`DetailScreen.kt:2258-2260`, `:2401`, `:2094`; `ContinuousCornerShape.kt:132-143`) vs Mornye featured card radius 18, album card 8, cover 6 (`artist_featured_album_card.dart:99`, `artist_screen_widgets.dart:1535-1536`, `artist_featured_album_card.dart:108`). Proposed: BitChord shapes/radii are appearance; Mornye padding/sizes/gaps are layout. Confirm if “shape radius” is intended as appearance rather than dimension.
   - **Featured/top-release card:** BitChord outer horizontal 16 dp, top 0/bottom 22, cover 96, inner 12, end 19 with button (`DetailScreen.kt:2263-2279`) vs Mornye outer 20/28/20/0, card radius 18, inner 12, cover 96 radius 6 (`artist_featured_album_card.dart:95-118`). Proposed layout uses Mornye outer/inner positions and cover 96; appearance uses BitChord white α0.07/A-0.10 hairline, continuous corner and typography. Mornye's download button is online-only and should be omitted, which also changes end padding to 12 or 19 per local layout choice — needs explicit decision.
   - **Section heading padding:** BitChord 10/8 vertical (`DetailScreen.kt:2039-2043`) vs Mornye 24/12 vertical (`artist_screen_widgets.dart:1294`). Proposed layout Mornye vertical rhythm, BitChord heading typography/colour and Show All appearance. Confirm.
   - **Album caption lines:** BitChord shelf card title max 1 line (`DetailScreen.kt:2406-2419`) vs Mornye album card title max 2 lines with `bodyMedium` W500 + metadata `bodySmall` (`artist_albums_page.dart:275-297`). Appearance typography BitChord supports max 1 line naturally, but Mornye layout reserves `sectionHeight = tile+64` and allows 2 lines. Need decide line cap so cards don't clip; proposed keep Mornye 2-line layout allowance while using BitChord `titleMedium`/`bodyMedium` appearance, and document expected difference.
2. **Local data mapping — no invented online fields.** `ArtistDetailsUiState` exposes only `artist`, `albums`, `tracks`, `albumlessTracks`, `allArtists`, `allAlbums`, `artistTrackIds` (`ArtistDetailsViewModel.kt:19-29`). There is no local listener count, bio, artist logo/signature, subscription state, online top-song ranking, concerts, or video data. Do not fabricate stats/About/stat chips/Share/discography/suggestions. For the Mornye “Featured album” slot, choose the newest local album from `uiState.albums`; ordering/date tie-break needs confirmation (current snapshot ordering? local metadata release date?). For the Mornye “Popular” slot, Sistrum has `albumlessTracks` only; decide whether to present them as a vertical local track list using Mornye row measurements (20/8/10/8 padding, 48 cover, 12 gap, 64 row rhythm) or as a 5-per-page pager. No online rank; `tracks` already provides albumless handling and local playback. This is the main unresolved information architecture question.
3. **Current Artist behavior to preserve.** Local empty state (`HeroCard` Person + strings) must remain accessible in new visual language or existing empty-state contract; current subtitle uses album/track plural strings (`ArtistDetailsContent.kt:95-100`); sync-only artwork notice (`:123-135`); edit artwork availability (`ArtistDetailsViewModel.kt:83-87`, `MainActivity`/`IntegrationContent` still own editor flows); album click opens Album; albumless tracks can be selected, favorited (where callback exists), played next/added to queue/context sheet, and artist-edited via existing local flows (`AppDestinationContent.kt:667-687`; `ArtistDetailsContent.kt:136-157`). `canEditArtistArtwork` sync-only notice should remain visible where applicable. No online favorite-artist/subscription action exists in `ArtistDetailsUiState`; do not add one from Mornye.
4. **Mornye forced dark surface vs Sistrum theme.** Mornye `MornyeArtistSurface` always resolves a dark palette even if app is light (`mornye_artist_header.dart:19-20`, `:114-120`), while M004 says Light/Dark follows existing system theme and BitChord palette defines both (Theme.kt:27-49; ArtworkPalette light/dark :326-388). Use BitChord dark/light artwork palette; do not copy Mornye forced dark. This intentionally differs from Mornye's visual theme while retaining its dimensions.
5. **Font licensing block.** SF Pro Display files are present in BitChord reference (`Theme.kt:68-74`) with no SF Pro license text in the supplied tree. Do not copy these proprietary font binaries into Sistrum until licensing is verified; T003 must choose an allowed substitute (or existing platform/available font) and record attribution. Vazirmatn has clear OFL at `BitChord-main/licenses/Vazirmatn-OFL.txt`; only include if needed. Material Symbols/SF symbol assets also need notice verification; BitChord's toolbar Back glyph is an SF Symbols port and Sistrum should use existing `MaterialSymbols.ChevronLeft` instead (§5.1).
6. **Haze 2.3.0 API uncertainty.** T001 confirms dependency coordinates only; T002 must verify Haze 2.3.0 glass/blur capacity, `HazeInputScale`/`HazeMaterials` availability, API compatibility and build. If Haze 2.3.0 cannot express an element (e.g. lens refraction), that is a T002 blocker to report, not a reason to vendor Kyant0/backdrop or add another engine. Do not claim build/device/performance verification in this task.
7. **License notice gap.** `SR/NOTICES` and `assets/licenses/NOTICES` currently have no BitChord/Mornye/Haze entries; add them with exact upstream notices when code/values are introduced, keeping both copies in sync. Haze 2.3.0 POM says Apache-2.0; check whether upstream ships a NOTICE file in T002 and preserve it if required.
8. **Excluded online-only scope (must stay excluded).** BitChord Apple artist logos/signatures/Apple key colour/metadata, YouTube streaming/downloading, Canvas/animated artwork, video shelves/cards, suggested YouTube tracks, artist bio/stats, online top songs, subscription/save shared library; Mornye online discography, download, concerts, streaming audio, share/online toolbar actions, Flutter rendering. No Media3/player implementation is added for this UI task. Keep static local artwork only.
9. **Testing / removal gate.** T006 updates existing Artist content tests; ViewModel and local snapshot tests stay. No listed shared component has zero consumers before T006; run a fresh consumer grep before deleting anything. `DetailHero`, `ArtworkHeroBackdrop`, `AlbumRow`, `TrackRow`, `InsetListDivider`, `TrackSelection`, `ArtistArtworkContent`, `LiquidGlass` and other untouched-screen components are not Artist-only removals right now.
10. **Measurement/verification status.** This document contains source values only — no screenshot estimates. Physical-device rendering, frame timing, three Haze modes, and final visual/dimensional diff are T007 evidence and were not executed here. T001 has no tests to run and does not run state-changing build/tests.

---

## Traceability quick index

- BitChord Artist assembly/background/header: `BitChord-main/app/src/main/java/com/music/bitchord/ui/screens/DetailScreen.kt:191-280`, `:554-888`, `:1342-1609`.
- BitChord Artist-mounted toolbar/top fade/Back: `BitChord-main/app/src/main/java/com/music/bitchord/MainActivity.kt:4048-4142`; `BitChord-main/app/src/main/java/com/music/bitchord/ui/components/FrostedTopBar.kt:157-191`, `:220-314`, `:348-376`, `:486-513`; `BitChord-main/app/src/main/java/com/music/bitchord/ui/components/TopFadeBlur.kt:78-110`; `BitChord-main/app/src/main/java/com/music/bitchord/ui/icons/SfIcons.kt:119-136`. Sistrum handoff: `SR/mobile/androidApp/src/main/kotlin/com/amwolfstein/sistrum/ui/components/StackPageLayout.kt:253-321`; `SR/mobile/androidApp/src/main/kotlin/com/amwolfstein/sistrum/App.kt:493-518`; `SR/mobile/androidApp/src/main/kotlin/com/amwolfstein/sistrum/MainViewModel.kt:198-210`.
- BitChord actions/controls/cards/rows: `DetailScreen.kt:1618-1826`, `:2029-2200`, `:2237-2367`, `:2369-2459`.
- BitChord theme/type/shapes/icons: `Theme.kt:23-145`, `ContinuousCornerShape.kt:132-155`, `SquirclePillShape.kt:93-100`, `BitChordIcons.kt:15-25`, `:311-332`.
- BitChord palette/effects: `ArtworkPalette.kt:80-415`, `LiquidGlass.kt:56-265`, `OptimizedHaze.kt:14-92`, `FrostedTopBar.kt:486-513`, vendored `backdrop/Backdrop.kt:1-9`.
- Mornye header: `Mornye-main/lib/widgets/mornye_artist_header.dart:301-630`; widgets/actions/sections `Mornye-main/lib/screens/artist_screen_widgets.dart:119-238`, `:848-1165`, `:1247-1595`; album card `Mornye-main/lib/screens/artist_albums_page.dart:188-300`; featured card `Mornye-main/lib/widgets/artist_featured_album_card.dart:77-160`; screen assembly `Mornye-main/lib/screens/artist_screen.dart:771-1010`; formulas `Mornye-main/lib/utils/adaptive_layout.dart:8-17`, `:243-263`, `:365-391`; tokens/theme `app_tokens.dart:54-95`, `mornye_theme.dart:113-139`, `:278-405`.
- Sistrum Artist/data: `SR/mobile/androidApp/src/main/kotlin/com/amwolfstein/sistrum/ui/screens/ArtistDetailsContent.kt:42-160`, `ArtistDetailsViewModel.kt:19-121`, navigation `AppDestinationContent.kt:667-687`, shared `ui/components/*`, `ui/theme/SistrumTheme.kt`, `ui/components/LiquidGlass.kt`, `App.kt:145`.
- Dependency/license: `SR/mobile/gradle/libs.versions.toml:19`, `:55-56`; `SR/mobile/androidApp/build.gradle.kts:137-138`; `SR/LICENSE`, `SR/README.md:125-127`, `SR/NOTICES`, `SR/mobile/androidApp/src/main/assets/licenses/NOTICES`; Haze POM cache; BitChord/Mornye license paths in §5.
