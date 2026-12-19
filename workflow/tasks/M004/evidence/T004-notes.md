# M004 T004 - Centralized rendering

Scope: add one centralized Haze 2.3.0 glass/blur rendering system under `ui/components` for the Artist milestone, with three temporary modes that change effect parameters only and keep layout identical. Existing screens/components were not changed; the superseded `HazeApiProbe.kt` was removed. No new dependencies, fonts, engines or vendored Haze code were added; no staging/commit/push or state-changing `workflow/cli.py` command was run.

Baseline: branch `UI-upgrade`, HEAD `f736010` (`feat(theme): add BitChord detail tokens and Artist dimensions [M004-T003]`). Inputs read: `PLAN.md` (T004), `design/01-design.md`, `design/02-implementation.md`, `evidence/T002-haze.md`, and the T003 theme tokens.

## 1. Files

New shared module files under `mobile/androidApp/src/main/kotlin/com/amwolfstein/sistrum/ui/components/`:
- `DetailGlassConfig.kt`: pure Kotlin mode/plan definitions and parameters (no Compose or Haze imports):
  - `enum DetailGlassMode { Full, Lightweight, BlurOnly }`;
  - `enum DetailGlassRenderer` and `enum DetailGlassFallback`;
  - `data class DetailGlassPlan`;
  - `object DetailGlassParameters` with `plan(mode, apiLevel, hasHazeState)`;
  - `object DetailBlurParameters` (frosted bar and foot blur values).
- `DetailGlassRendering.kt`: the single Compose/Haze renderer module:
  - `DetailGlassModeSelection` (the one temporary mode switch, default `DetailGlassMode.Full`, backed by `mutableStateOf` so a future debug selector can recompose);
  - `rememberDetailGlassState(reduceTransparency)` (shared `HazeState` creation wrapper, returns null under reduce transparency);
  - `Modifier.detailGlassSource(hazeState, zIndex, key)` (shared `hazeSource` registration so later Artist code never calls Haze directly);
  - `Modifier.detailGlassSurface(hazeState, colors, shape, fallbackColor, interactive)` (mode-aware glass/blur surface);
  - `Modifier.detailGlassRim(colors, shape, hairlineWidth)` (no-capture static highlight + hairline);
  - `Modifier.detailGlassHairline(colors, shape, width)` (shared hairline for cards);
  - `Modifier.detailFrostedBar(hazeState, colors, blurRadius, shape, selection)` (Haze Blur + `HazeMaterials.regular`, solid fallback without a backdrop);
  - `Modifier.detailArtworkFootBlur(blurRadius)` (Haze own-content Blur with the 0.55/0.85 mask, rectangle edge).

New tests under `mobile/androidApp/src/test/kotlin/com/amwolfstein/sistrum/ui/components/`:
- `DetailGlassConfigTest.kt`: 7 pure unit tests covering the single switch/default, all three modes, API 33+ vs API 31/32 fallback parameters, pre-31 fallback, missing-Haze-state fallback, and shared blur constants.
- `DetailGlassRenderingTest.kt`: 1 unit test verifying `detailGlassSource` is a no-op for a null state and registers the Haze source (inspectable `hazeSource` properties including `zIndex`/`key`) for a non-null state.

Removed:
- `mobile/androidApp/src/main/kotlin/com/amwolfstein/sistrum/ui/components/HazeApiProbe.kt` (T002 compile probe, now superseded by the real module).

No existing screen/component file was modified. Existing `ui/components/LiquidGlass.kt` and direct Haze usages in untouched legacy screens remain as they were; new Artist work must consume only `DetailGlassRendering.kt`.

## 2. Modes and parameters

One switch controls every Detail glass surface; no screen takes a mode parameter or branches on the mode:

```kotlin
object DetailGlassModeSelection {
    var mode: DetailGlassMode by mutableStateOf(DetailGlassMode.Full)
}
```

`detailGlassSurface` reads `DetailGlassModeSelection.mode` and calls `DetailGlassParameters.plan(mode, Build.VERSION.SDK_INT, hazeState != null)`. Changing the one `mode` value (or replacing this temporary switch in T007) changes all surfaces. Default is Full Liquid Glass.

| Parameter (pure plan) | Full (API 33+) | Full (API 31/32 legacy fallback) | Lightweight | Blur Only (API 31+) |
|---|---|---|---|---|
| Renderer | `HazeGlassFull` | `HazeGlassLegacyFallback` | `StaticLightweight` | `HazeBlurOnly` |
| Fallback reason | None | `Api31To32GlassFallback` | None | None |
| Haze performance quality | `0f` (`Fixed(0f)` = Performance, input scale 0.5) | `0f` | null (no Haze effect) | `0f` |
| Blur radius | 8 dp | 8 dp | 0 | 16 dp |
| Refraction strength / height fraction | 0.7 / 0.5 | 0 / 0 | 0 / 0 | 0 / 0 |
| Refraction displacement / edge | 48 dp / 20 dp | 0 dp / 0 dp | 0 / 0 | 0 / 0 |
| Depth | 0.5 | 0 | 0 | 0 |
| Chromatic aberration strength / mode | 0.2 / Simple (Haze default mode) | 0 / Simple | 0 | 0 |
| Chroma multiplier | 1.5 | 1.5 | 1.0 | 1.0 |
| Rim highlight intensity / width | 0.7 / 1 dp | 0.7 / 1 dp | static highlight | static highlight |
| Edge outline width | 0.5 dp | 0.5 dp | 0.5 dp border | 0.5 dp border |
| Static highlight | false (Haze rim/outline) | false (Haze fallback rim/outline) | true | true |
| Uses backdrop capture | true | true | false | true |

Source of the numeric appearance values: T001 audit sections 1.5, 1.6, 1.9 and 6.2, and T002 Haze API findings:
- Full Glass: BitChord's liquid glass uses blur 8 dp, lens height/amount 0.5 of max 48 dp, depth/chromatic aberration on API 33+, vibrancy 1.5, theme tint at alpha 0.4, highlight/shadow and hairline edge. Haze 2.3.0 maps these to a custom style constructed with `GlassStyle { ... }` and `GlassOptics.regular.copy(blurRadius = Fixed(8.dp), refractionStrength = 0.7f, refractionHeightFraction = 0.5f, refractionDisplacement = 48.dp, depth = Fixed(0.5f), refractionProfile = Edge(20.dp))`, `chromaMultiplier(1.5f)`, `chromaticAberrationStrength(0.2f)`, `rimHighlight(0.7f, 1.dp, 0f)`, `edgeOutline(colors.glassHairline, 0.5.dp)`, `tint(colors.glassTint)`, and `fallbackColor(fallbackColor)` (caller value, default `colors.surface`). Haze evaluates every `GlassStyle` block on top of the built-in Regular response, so untouched specular/ambient/edge-shadow values remain Haze Regular. `interactive = true` adds the optional `pressed` lighting/refraction/scale response for controls.
- Lightweight: BitChord's lightweight glass is tint alpha 0.4 + directional highlight + hairline edge with no capture/blur/lens/shadow. There is no standalone Haze rim API without an input (T002), so this mode is an explicit static Compose material using `colors.glassTint`, a static highlight gradient, and the 0.5 dp `colors.glassHairline` border. It uses no Haze effect and performs no capture.
- Blur Only: Haze Blur with 16 dp radius (BitChord's frost performance radius), `noiseFactor(0f)`, `HazeColorEffect.tint(colors.glassTint)`, `fallbackColorEffect(HazeColorEffect.tint(fallbackColor))`, followed by the same tint background and static rim/hairline; no refraction/depth/chromatic aberration.
- Input-scale note (from T002): `HazeInputScale` is gone in 2.3.0; the built-in modes' minimum input scale is 0.5. `performanceQuality = 0f` selects `HazePerformanceMode.Fixed(0f)` (Performance), the closest supported approximation to BitChord's legacy 0.33 (glass) and 0.25 (frost) scales. Parameter values are centralized for later device tuning.

Layout invariance: `detailGlassSurface`, `detailGlassRim`, `detailGlassHairline`, `detailFrostedBar` and `detailArtworkFootBlur` only add draw/background/border/effect modifiers; they add no padding, size, weight or layout modifier. All modes share the same caller-provided shape/size and the same T003 layout tokens.

## 3. Explicit fallback behaviour on API 31/32 (and other fallbacks)

- **Full, API 33+**: `HazeGlassFull` with the full optics above (Haze's RenderEffect/RuntimeShader path).
- **Full, API 31/32**: `HazeGlassLegacyFallback` with `Api31To32GlassFallback`: the shared `GlassStyle { ... }` builder receives the legacy plan with refraction strength 0, refraction displacement 0, refraction edge 0 (Haze `RefractionProfile.Edge(0.dp)` disables refraction), depth 0, chromatic aberration 0. Keeps blur 8 dp, tint alpha 0.4, rim highlight, 0.5 dp hairline and `fallbackColor(fallbackColor)` (default `colors.surface`). Haze's Android 12/12L hardware fallback approximates blur/tone and omits refraction/chromatic aberration (T002); it does not require API 33 RuntimeShader. This branch is selected in code by `Build.VERSION.SDK_INT` through the pure plan and is tested for API 31 and 32.
- **Blur Only, API 31+**: Haze Blur is enabled by default on Android 12+ (API 31/32 included) and uses the explicit `fallbackColorEffect` surface tint if blur is unavailable. This mode has no refraction or lens.
- **Lightweight**: static material on every API; no capture/blur/API dependency.
- **Pre-API 31** (unreachable with minSdk 31, handled for completeness): Full and Blur Only resolve to `StaticSolidFallback` with `PreApi31Fallback`; Lightweight remains static.
- **`hazeState == null`** (reduce transparency / no backdrop): all modes resolve to `StaticSolidFallback` with `HazeUnavailable`: solid `fallbackColor` (`colors.surface` by default) plus the 0.5 dp hairline. This mirrors BitChord's reduce-dynamic-blur solid surface + edge fallback.
- **Glass renderer fallback colour**: Full/Legacy styles set Haze `fallbackColor(fallbackColor)` (default `colors.surface`), and the static/Blur Only fallback paths use the same caller `fallbackColor`; all routes therefore honour the same opaque fallback colour.

## 4. Shape clipping, source registration and shared helpers

- **Blur Only shape clipping (review fix)**: the `HazeBlurOnly` branch applies `Modifier.clip(shape)` before `hazeBlur(...)`, as Haze 2.3.0 documents for bounding Blur to a Compose shape, then draws the shaped tint and rim. This clips the blurred output to the caller's shape (for example a round control), adds no measurement/layout modifier, and keeps the same silhouette as Full (Haze Glass `shape`) and Lightweight (shaped background/rim/border). `detailFrostedBar` already clips to its shape before Haze Blur.
- **Shared Haze source registration (review fix)**: `Modifier.detailGlassSource(hazeState, zIndex = 0f, key = null)` wraps `Modifier.hazeSource(...)`; with a null state it returns the receiver unchanged (reduce-transparency path). `rememberDetailGlassState(reduceTransparency = false)` wraps `rememberHazeState()` and returns null when reduce transparency is on. Later Artist code can create the state and mark artwork as a Haze source without importing Haze, matching `design/02-implementation.md:9`; existing screens were not changed.
- **Frosted bars/menus**: `detailFrostedBar` uses `HazeMaterials.regular(containerColor = colors.surface).then { blurRadius(24.dp); fallbackColorEffect(surface) }` with `HazePerformanceMode.Fixed(0f)` and `HazeInput.Sources(hazeState, selection = selection)` (default `Behind`; pass `HazeSourceSelection.All` for the legacy all-sources menu case). With `hazeState == null` it paints the solid surface.
- **Artwork-foot dissolve**: `detailArtworkFootBlur` uses `hazeBlur(input = HazeInput.Content, style = HazeBlurStyle { blurRadius(48.dp); noiseFactor(0f); mask(Brush.verticalGradient(0.55f to Transparent, 0.85f to Black)); blurredEdgeTreatment(Rectangle) }, performanceMode = Fixed(0f))`. This replaces BitChord's duplicate-image Compose `.blur(48.dp)` with the Haze 2.3.0 own-content Blur path; the caller applies it to the duplicated artwork, so no Compose blur engine is added.
- **Rim/hairline**: `detailGlassRim` is a static no-capture highlight gradient + hairline; `detailGlassHairline` is the shared card hairline.

## 5. Compliance and verification

- Haze artifacts used are only the T002 set: `haze`, `haze-blur`, `haze-glass`, `haze-blur-materials` (all 2.3.0). No Gradle/version-catalogue changes; no new font; no Kyant0/backdrop; no Flutter; no modified/vendored Haze; no second blur engine.
- `HazeApiProbe.kt` was deleted; the new module compiles the same Haze APIs for real.
- Tests:
  - Targeted `DetailGlassConfigTest` 7/7, `DetailGlassRenderingTest` 1/1 and existing `LiquidGlassTest` 1/1 green.
  - `:androidApp:testDevDebugUnitTest --rerun` with host JNI flags: **170 suites / 1228 tests / 0 skipped / 0 failures / 0 errors**, BUILD SUCCESSFUL.
  - `:androidApp:testProdDebugUnitTest --rerun` with host JNI flags: **170 suites / 1228 tests / 0 skipped / 0 failures / 0 errors**, BUILD SUCCESSFUL.
  - `@Test` counts: **1228 unit / 383 device** (baseline 1227 unit / 383 device; +1 new source-registration test on top of the 7 existing new tests; no existing test changed, removed, disabled or weakened).
  - ktlint on `DetailGlassConfig.kt`, `DetailGlassRendering.kt`, `DetailGlassConfigTest.kt`, `DetailGlassRenderingTest.kt`: 0 findings.
  - `git diff --check`: clean; 0 staged files; no commit/push; no state-changing `workflow/cli.py` command.
- File hashes at verification:
  - `DetailGlassConfig.kt`: `15b41d4ade892a9ff953e41be81c6f81a69aa76f75fd4e8faa3e0c2bb438a392`
  - `DetailGlassRendering.kt`: `69270fd436d333699f9b1b620d394e86abcf9c01dedb01fd53e3912ae9824e50`
  - `DetailGlassConfigTest.kt`: `41171b7116eb20f8b0747c7da70666c1dea802368c35c0817ad365db5718b546`
  - `DetailGlassRenderingTest.kt`: `79308e320e37d6f999af64c2d58d3d5e6bb5fc48e1b3d67550a978dc27252d47`

Not run:
- Device/instrumentation tests and actual visual rendering of the three modes on API 31/32 vs API 33+ hardware (T006/T007).
- Frame-time/performance measurement and mode choice (T007).
- Release build, full lint, GitHub CI, and official `workflow/cli.py check` (Horus runs the check).
