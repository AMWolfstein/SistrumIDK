# M004 T002 - Haze 2.3.0 compatibility

Scope: verify Haze 2.3.0 against the current Sistrum toolchain, add only the artifacts required for the M004 Artist glass and blur work, prove the needed APIs resolve, and record Apache-2.0 obligations. No screen was changed; no Haze code was vendored or modified; no Kyant0/backdrop dependency or other blur/glass engine was added.

Baseline: branch `UI-upgrade`, HEAD `a692302` (`docs(planning): complete source audit [M004-T001]`). Evidence inputs read: `workflow/tasks/M004/PLAN.md`, `design/01-design.md`, `design/02-implementation.md`, and `evidence/T001-source-audit.md` sections 1.3, 1.5, 1.9, 5, 6 and 7.

## 1. Coordinates and dependency decision

Haze 2.3.0 is a modular release. The core artifact does not contain Glass or the material presets:

| Artifact | Module / package | Status in Sistrum | Reason |
|---|---|---|---|
| `dev.chrisbanes.haze:haze:2.3.0` | `haze-android` / `dev.chrisbanes.haze` | Already declared (`haze-core`) | `HazeState`, `hazeSource`, `HazeInput`, `HazeSampling` |
| `dev.chrisbanes.haze:haze-blur:2.3.0` | `haze-blur-android` / `dev.chrisbanes.haze.blur` | Already declared (`haze-blur`) | `hazeBlur`, `HazeBlurStyle`, `HazeColorEffect` |
| `dev.chrisbanes.haze:haze-glass:2.3.0` | `haze-glass-android` / `dev.chrisbanes.haze.glass` | **Added** (`haze-glass`) | Required for Liquid Glass: `hazeGlass`, `GlassStyle`, `GlassOptics`, `ContinuousRoundedCornerShape` are not in `haze` or `haze-blur` |
| `dev.chrisbanes.haze:haze-blur-materials:2.3.0` | `haze-blur-materials-android` / `dev.chrisbanes.haze.blur.materials` | **Added** (`haze-blur-materials`) | The audit's BitChord `artworkPageSurface` / frosted-bar mapping calls `HazeMaterials.regular(container)` (`FrostedTopBar.kt:486-513`). In 2.3.0 this preset lives in this artifact, not in core |
| `dev.chrisbanes.haze:haze-glass-material3:2.3.0` | `haze-glass-material3-android` | Not added | Only bridges `MaterialTheme.colorScheme.surface` into Glass; Sistrum supplies its own BitChord/Sistrum colors explicitly |
| `dev.chrisbanes.haze:haze-blur-material3:2.3.0` | `haze-blur-material3-android` | Not added | Same reason; `HazeBlurStyle` is configured with explicit colors |
| `dev.chrisbanes.haze:haze-utils:2.3.0` | `haze-utils-android` | Transitive only | Runtime/shader utilities, pulled by the other artifacts |
| `dev.chrisbanes.haze:haze-materials:*` | legacy 1.x artifact (latest 1.7.3) | Not used | No 2.3.0 release; the 2.x replacement is `haze-blur-materials` |

Note: `HazeMaterials.regular()` still exists in 2.3.0 and takes `containerColor: Color` (its default is `MaterialTheme.colorScheme.surface`). Its implementation uses `blurRadius(24.dp)` with a tint at alpha `0.73` for light containers and `0.80` for dark containers.

Edits made:
- `mobile/gradle/libs.versions.toml`: added `haze-blur-materials` and `haze-glass` aliases, both using the existing `haze = "2.3.0"` version reference (all Haze artifacts stay on one version).
- `mobile/androidApp/build.gradle.kts`: added `implementation(libs.haze.blur.materials)` and `implementation(libs.haze.glass)` beside the existing `haze.core` and `haze.blur` entries.
- `mobile/androidApp/src/main/kotlin/com/amwolfstein/sistrum/ui/components/HazeApiProbe.kt`: new compile-only probe, unused by any screen, intended to be removed or replaced by T004.

Resolved Gradle graph (`:androidApp:dependencies --configuration devDebugRuntimeClasspath`): `haze:2.3.0` → `haze-android:2.3.0`; `haze-blur:2.3.0` → `haze-blur-android:2.3.0`; `haze-blur-materials:2.3.0` → `haze-blur-materials-android:2.3.0`; `haze-glass:2.3.0` → `haze-glass-android:2.3.0`; `haze-utils:2.3.0` → `haze-utils-android:2.3.0`. No other Haze group artifacts resolved. All artifacts are on Maven Central under `dev.chrisbanes.haze`; Gradle metadata was read from the local cache and the 2.3.0 POM/AAR/sources were downloaded from Maven Central to verify API and metadata.

## 2. Toolchain and runtime compatibility

Haze 2.3.0 requirements (official changelog `2.3.0` and Platform docs; AAR metadata; POM):

| Requirement | Haze 2.3.0 | Sistrum today | Verdict |
|---|---|---|---|
| Android minSdk | 24 (AAR manifest, docs) | 31 | OK |
| Compile SDK | 37.1 or newer (AAR metadata `minCompileSdk=37`, `minCompileMinorSdk=1`; changelog) | 37.2 (`android-compileSdk=37`, `android-compileSdkMinor=2`) | OK |
| AGP | AAR metadata `minAndroidGradlePluginVersion=1.0.0`; project builds with | AGP 9.5.3 | OK |
| Gradle / JDK | Artifact metadata built with Gradle 9.9.4; project | Gradle 9.9.4, JDK 21.0.13.1, JVM target 21 | OK |
| Kotlin | POM dependency `kotlin-stdlib:2.4.21` (metadata compatible) | Kotlin 2.5.0, Compose compiler plugin 2.5.0 | OK |
| Compose | Built against Compose Multiplatform 1.13.0 (POM dependencies on `org.jetbrains.compose.*:1.13.0`) | Compose BOM `2026.12.00` resolves AndroidX Compose UI/foundation/animation `1.13.1`, Material 3 `1.5.0` | OK |
| Transitive AndroidX | `activity:1.13.0`, `core-ktx:1.19.1`, `collection:1.7.0`, `tracing-ktx:2.0.5`, `lifecycle:2.11.0` (POMs) | activity 1.13.0, core 1.20.0, lifecycle 2.11.1, Compose BOM graph | OK |
| Desugaring | `coreLibraryDesugaringEnabled=false` (AAR metadata) | none required | OK |

The project intentionally excludes `org.jetbrains.compose.*` and `org.jetbrains.androidx.*` wrapper groups in `androidApp/build.gradle.kts` and uses AndroidX Compose directly. Haze 2.3.0 lists those groups in its POM, but the exclusions leave the AndroidX Compose 1.13.1 classes on the classpath. `compileDevDebugKotlin` succeeded with `haze-glass` and `haze-blur-materials` added and the exclusions unchanged. No toolchain upgrade was needed.

Android runtime behaviour (official Platform docs and sources):
- Blur is enabled by default on Android 12+; the app's minSdk 31 is above Haze's 24.
- Glass full rendering needs `RuntimeShader` support, which Haze reports only on API 33+ (`isRuntimeShaderRenderEffectSupported()` is `Build.VERSION.SDK_INT >= 33`). On API 31 and 32 Haze automatically uses the fallback renderer: blur/tone are approximated on hardware, refraction and chromatic aberration are omitted. This matches BitChord, which only enables its lens on API 33+ (`LiquidGlass.kt:236-243`).
- Fallback rendering keeps tint, shape, alpha, rim and interaction lighting; `GlassAccessibilitySettings(reduceTransparency, increaseContrast, showBorders, reducedTransparencyFallbackColor)` can map Sistrum's reduce-transparency setting. Haze does not read platform accessibility settings automatically.

## 3. API inventory relevant to M004

### 3.1 Glass (`dev.chrisbanes.haze:haze-glass:2.3.0`, package `dev.chrisbanes.haze.glass`)

- `Modifier.hazeGlass(input: HazeInput, style: GlassStyle = GlassStyle, performanceMode: HazePerformanceMode? = null, expandLayerBounds: Boolean = true, interactionSource: InteractionSource? = null, interactionTransformTarget, interactionTransformPivot, interactionReducedMotionPolicy, memberTransition, groupKey)`.
- `Modifier.hazeGlassContainer(mergeDistance: Dp = 16.dp, scrollState: ScrollableState? = null, memberTransitionSpec, memberReducedMotionPolicy)`: merges nearby glass members into one shape; supports lazy-row scroll state, transitions and fallback hard-union clip.
- `GlassStyle` sealed interface: built-ins `GlassStyle.regular` and `GlassStyle.clear`; custom `GlassStyle { ... }`; `then { ... }` / infix `then`; `LocalGlassStyle`.
- `GlassStyleScope` writes: `shape(RoundedCornerShape)` (includes `CircleShape`) or `shape(ContinuousRoundedCornerShape)`; `optics(GlassOptics)` and `optics { copy(...) }`; `tint`, `backgroundColor`, `fallbackColor`, `alpha`, `edgeSoftness`, `lightPosition`, `specularIntensity`, `edgeShadow`, `rimHighlight(intensity, width, sides)`, `edgeOutline(color, width, topAndBottomStrength)`, `ambientResponse`, `chromaticAberrationStrength`, `chromaticAberrationMode`, `surfaceProfile`, `contrast`, `whitePoint`, `chromaMultiplier`, `contentNormalBlend`, `specularExponent`, `fresnelExponent`; interaction `hovered` / `focused` / `pressed` with `lightingIntensity`, `refractionMultiplier`, `whitePointDelta`, `scale`, `animate`, plus `interactionLightRadiusFraction` and `interactionPositionAnimationSpec`.
- `GlassOptics(refractionStrength, refractionHeightFraction, refractionDisplacement, depth: OpticalSizeValue<Float>, blurRadius: OpticalSizeValue<Dp>, progressive, refractionFoldStrength, refractionDetailIntensity, refractionProfile)`. Presets: `GlassOptics.regular` (`RefractionProfile.Edge(20.dp)`, displacement `48.dp`, responsive blur `20..25.dp`, responsive depth `0.65..1.0`); `GlassOptics.clear`.
- `OpticalSizeValue.Fixed(value)` / `OpticalSizeValue.Responsive(OpticalSizePoint(...), ...)`; `RefractionProfile.Surface` / `RefractionProfile.Edge(width)`; `SurfaceProfile.Circle` / `Squircle` / `Concave` / `Lip`; `ChromaticAberrationMode.Simple` / `Full`; `ContinuousRoundedCornerShape(size, smoothing = 1f)` with smoothing `0f..1f`.
- `GlassAccessibilitySettings`, `LocalGlassAccessibilitySettings`.
- Glass is stable in 2.3.0 (changelog `2.2.0`), no `@ExperimentalHazeApi` opt-in is needed for the public style/effect calls.

### 3.2 Blur (`dev.chrisbanes.haze:haze-blur:2.3.0`, package `dev.chrisbanes.haze.blur`)

- `Modifier.hazeBlur(input: HazeInput, style: HazeBlurStyle = HazeBlurStyle, performanceMode: HazePerformanceMode? = null, expandLayerBounds: Boolean = true)`.
- `HazeBlurStyle { ... }` writes: `blurEnabled(Boolean)`, `blurRadius(Dp)`, `noiseFactor(Float)`, `backgroundColor(Color)`, `colorEffects(List<HazeColorEffect>)`, `fallbackColorEffect(HazeColorEffect?)`, `alpha(Float)`, `mask(Brush?)`, `progressive(HazeProgressive?)`, `blurredEdgeTreatment(BlurredEdgeTreatment)`; `then`; `LocalHazeBlurStyle`; `HazeBlurDefaults`.
- `HazeColorEffect.tint(color, blendMode)` and `HazeColorEffect.colorFilter(filter, blendMode)`.
- Existing Sistrum `ui/components/LiquidGlass.kt` (`HazeInput.Sources`, `HazeBlurStyle { blurRadius; colorEffects }`, `HazeColorEffect.tint`, `HazePerformanceMode.Quality`) continues to compile unchanged against 2.3.0.

### 3.3 Materials (`dev.chrisbanes.haze:haze-blur-materials:2.3.0`, package `dev.chrisbanes.haze.blur.materials`)

- `HazeMaterials.ultraThin()`, `thin()`, `regular()`, `thick()`, `ultraThick()`, each `@Composable` with `containerColor: Color = MaterialTheme.colorScheme.surface`. `regular(containerColor)` uses `blurRadius(24.dp)` plus a tint at alpha `0.73` (light) / `0.80` (dark).
- `CupertinoMaterials.ultraThin/thin/regular/thick(containerColor)` and `FluentMaterials` acrylic/Mica presets are also in this artifact.

### 3.4 Core inputs and state (`dev.chrisbanes.haze:haze:2.3.0`)

- `HazeState`, `rememberHazeState()`, `Modifier.hazeSource(state, key?, zIndex?)`.
- `HazeInput.Sources(state, selection = HazeSourceSelection.Behind | All, retention = HazeSourceRetention.KeepLastFrame | ClearWhenUnavailable)`; `HazeInput.Backdrop(fallback: HazeInput.Sources?)` with `Backdrop(state: HazeState? = null)`; `HazeInput.Content` (own-content input).
- `HazeInput.Sources(state, selection = HazeSourceSelection.All)` is the 2.3.0 equivalent of BitChord's old `canDrawArea = { true }` for drawing all sources.
- `Modifier.hazeEffect(factory, input, style, sampling: HazeSampling = HazeSampling.Default, expandLayerBounds = true)` for custom typed effects only.

### 3.5 Input scale / sampling / performance

- `HazeInputScale` was removed in Haze 2.1.0 and does not exist in 2.3.0. There is no direct `inputScale = Fixed(0.33f)` or `Fixed(0.10f)` knob on built-in Blur/Glass.
- Built-in `hazeBlur`/`hazeGlass` take `performanceMode: HazePerformanceMode?`. `HazePerformanceMode` is `Default`/`Balanced` = `Fixed(0.5f)`, `Quality` = `Fixed(1f)`, `Performance` = `Fixed(0f)`, or `Fixed(qualityFraction)` in `0f..1f`; `Adaptive` is a deprecated alias for `Default`. Built-in input scale resolves as `sqrt(0.25 + 0.75 * qualityFraction)`: `Performance` = 0.5, `Balanced` = about 0.791, `Quality` = 1.0. The minimum built-in input scale is therefore 0.5 (0.25 of full pixels), not 0.33 or 0.10.
- `HazeSampling` is the generic contract for explicit custom `hazeEffect`: `Default` (= `Adaptive`), `FullResolution`, `Adaptive`, `Fixed(pixelFraction)` where `pixelFraction` is the fraction of total input pixels (dimension scale = `sqrt(pixelFraction)`), valid `0 < x <= 1`.
- These differences affect performance tuning only, not the ability to render glass or blur.

## 4. BitChord effects from the T001 audit: what Haze 2.3.0 can express

| BitChord effect (audit section / source) | Haze 2.3.0 expression | Verdict and limits |
|---|---|---|
| Full Liquid Glass backdrop (audit 1.9; `LiquidGlass.kt:214-265`): vibrancy 1.5, blur 8 dp, lens height/amount 0.5 of 48 dp, depth, chromatic aberration, highlight + shadow, theme tint `#FAFAFA`/`#121212` at alpha 0.4, edge hairline, continuous corners, reduce-blur fallback | `hazeGlass` + `GlassStyle` with `GlassOptics.regular.copy(blurRadius = OpticalSizeValue.Fixed(8.dp), refractionHeightFraction = 0.5f, refractionDisplacement = 48.dp, depth = OpticalSizeValue.Fixed(...))`, `chromaticAberrationStrength(...)`, `chromaMultiplier(1.5f)`, `tint(themeTint.copy(alpha = 0.4f))`, `specularIntensity`, `ambientResponse`, `edgeShadow`, `edgeOutline`/`rimHighlight`, `ContinuousRoundedCornerShape`, optional `pressed` interaction; `GlassAccessibilitySettings` for reduced transparency | **Expressible.** No Kyant0 shader/API is needed. Haze's rendering is its own, so pixel parity with Kyant0 is not promised. Full refraction/chromatic aberration runs on API 33+; API 31/32 falls back with approximated blur/tone. Exact 0.33 input scale is not selectable on built-in Glass (minimum 0.5). |
| Lightweight Liquid Glass (audit 1.9; `LiquidGlass.kt:143-171`): tint + directional highlight + hairline edge, no capture, no blur, no lens, no shadow | `GlassStyle` exposes `tint`, `specularIntensity`, `rimHighlight`, `edgeOutline`, `edgeShadow`, `alpha`, and zero optics/depth can be authored (`refractionStrength = 0f`, `blurRadius = Fixed(0.dp)`, `depth = Fixed(0f)`) | **Partially expressible with one caveat.** There is no standalone Haze rim/highlight modifier without an input, and `hazeGlass` is input-driven even with zero optics (it may still demand a capture). For a true no-capture mode, T004's shared renderer should draw the static tint/rim/border itself (a non-blur material, not a second blur engine) using the same mode parameters. Not a blocker for Liquid Glass or Blur. |
| Glass rim only / circular controls (audit 1.5; `LiquidGlass.kt:173-192`, `DetailScreen.kt:1788-1826`) | Same `GlassStyle` rim/outline/specular controls with `CircleShape`, or a static highlight/rim in the shared renderer | **Expressible**, with the same no-standalone-rim caveat as Lightweight. `GlassStyle.shape` accepts `RoundedCornerShape` including `CircleShape`. |
| Frosted top bars / menus (audit 6.2; `OptimizedHaze.kt:37-92`, `FrostedTopBar.kt:486-513`): blur 24 dp, fill/tint, noise 0, fallback tint, `HazeMaterials.regular(container)`, optional all-sources drawing | `hazeBlur` + `HazeBlurStyle { blurRadius(24.dp); noiseFactor(0f); colorEffects(listOf(HazeColorEffect.tint(...))); fallbackColorEffect(HazeColorEffect.tint(...)) }`; `HazeMaterials.regular(containerColor)` from `haze-blur-materials`; `HazeInput.Sources(state, selection = HazeSourceSelection.All)` when all sources are needed | **Expressible.** Legacy fixed input scales 0.33 and 0.10 have no exact equivalent on built-in Blur; use `HazePerformanceMode.Performance` (0.5) or another measured `Fixed(...)` / custom `hazeEffect` sampling. Fallback and tints map directly. |
| Background foot dissolve (audit 1.3; `DetailScreen.kt:1545-1609`): duplicate artwork, mask `0.55 transparent -> 0.85 black`, 48 dp blur, clamped/rectangle edge | `hazeBlur(input = HazeInput.Content, style = HazeBlurStyle { blurRadius(48.dp); mask(Brush.verticalGradient(0.55f to Color.Transparent, 0.85f to Color.Black)); blurredEdgeTreatment(BlurredEdgeTreatment.Rectangle) })` on the duplicate artwork, or on a second image layer with the same mask | **Expressible without Compose `.blur`.** `HazeInput.Content` handles own-content blur and `HazeBlurStyle.mask` accepts the gradient. Visual match to be verified on device in T007. |
| Lightweight stat chips (audit 1.5/6.2; `DetailScreen.kt:1829-1889`) | Same as Lightweight Liquid Glass | **Online-only and excluded** from Sistrum; shared lightweight material covers the reference if ever needed. |
| Offscreen `Clear` / `DstOut` shape cutouts (audit 6.2; `PlayCircle`, `ExplicitBadge`, `SongText.kt:147-199`) | Not a blur/glass effect; keep Compose canvas/path/`graphicsLayer` drawing primitives | **Not a Haze responsibility**; must not introduce a second blur engine. Audit already classifies these as vector/mask shape effects. |

No blocker was found: Haze 2.3.0 has both a Glass effect (`haze-glass`) and the Blur effect (`haze-blur`) plus Blur materials (`haze-blur-materials`), and all required toolchain versions are already met.

## 5. Apache-2.0 / NOTICE obligations

- All `dev.chrisbanes.haze:haze*:2.3.0` POMs declare `The Apache Software License, Version 2.0` with URL `http://www.apache.org/licenses/LICENSE-2.0.txt`, developer Chris Banes, project URL `https://github.com/chrisbanes/haze/`.
- The upstream `2.3.0` repository contains `LICENSE` (Apache License 2.0 full text) and **no `NOTICE` file** (checked the GitHub `2.3.0` tree recursively; only `LICENSE` matched notice/license names). The downloaded AARs and source jars contain no `NOTICE` or `LICENSE` under `META-INF/` either. Therefore Apache-2.0 section 4(d) (reproducing an upstream NOTICE file) is not triggered, because the work is not distributed with a NOTICE file.
- Source file headers carry `Copyright 2024/2025/2026, Christopher Banes and the Haze project contributors` and `SPDX-License-Identifier: Apache-2.0`; the README license block says `Copyright 2024 Chris Banes`.
- Sistrum must still preserve the copyright/license notices, include the Apache-2.0 license text with the distributed notices/assets, and add Haze attribution. Recommended attribution line: `Haze 2.3.0 (dev.chrisbanes.haze:haze, haze-blur, haze-blur-materials, haze-glass), Copyright 2024-2026 Christopher Banes and the Haze project contributors, Apache-2.0, https://github.com/chrisbanes/haze`.
- Current gap (also recorded in T001 audit 5.1/5.2): `NOTICES` and `mobile/androidApp/src/main/assets/licenses/NOTICES` have no Haze entry, and the app packaging excludes `/META-INF/{AL2.0,LGPL2.1}`. T002 did not edit notices because they are outside T002's file scope; add the Haze attribution to both notice copies and ensure the Apache-2.0 text is available under `assets/licenses/` with T004/T006's dependency-compliance update.
- No Haze source or resource was vendored or modified; only Maven coordinates are used.

## 6. Compile-time proof and changed files

`mobile/androidApp/src/main/kotlin/com/amwolfstein/sistrum/ui/components/HazeApiProbe.kt` is a small `internal @Composable` helper (unused by any screen, not called at runtime) that references and compiles against:
- Glass: `hazeGlass`, `hazeGlassContainer`, `GlassStyle`, `GlassOptics.regular.copy(...)`, `OpticalSizeValue.Fixed`, `ContinuousRoundedCornerShape`, interaction `pressed { ... }`, `rimHighlight`, `edgeOutline`, `fallbackColor`, `chromaticAberrationStrength`, `specularIntensity`, `ambientResponse`.
- Blur: `hazeBlur`, `HazeBlurStyle`, `HazeColorEffect.tint`, `fallbackColorEffect`.
- Materials: `HazeMaterials.regular(containerColor)`.
- Inputs/performance/sampling: `HazeInput.Sources`, `HazeInput.Backdrop`, `HazePerformanceMode.Fixed(0.5f)`, `HazePerformanceMode.Quality`, `HazeSampling.Fixed(0.33f)`.

`compileDevDebugKotlin` produced `HazeApiProbeKt.class` and bytecode references to `dev.chrisbanes.haze.glass.*`, `dev.chrisbanes.haze.blur.*`, `dev.chrisbanes.haze.blur.materials.HazeMaterials`, and `HazeSampling`. Keep or remove the probe as T004 sees fit; it is not wired into navigation or UI.

Changed files and SHA-256 at verification:
- `mobile/gradle/libs.versions.toml` - `7d1493e1b2acad5537f3bfe05756554558ca57e010430995233d81610a132268`
- `mobile/androidApp/build.gradle.kts` - `432d7d369df69933bcca0880a3b5ab26ec5339116ab2e30a252ac423b9caf06b`
- `mobile/androidApp/src/main/kotlin/com/amwolfstein/sistrum/ui/components/HazeApiProbe.kt` - `c3aac517f7bbc5bf6929e697a80cfa6edb2e63f019a145d90f545c9c1bdcdc7a`

## 7. Verification and not run

Run with the host JNI flags from the assignment:

- `./mobile/gradlew -p mobile :androidApp:compileDevDebugKotlin -PlyricsHostLibrary=build/host-jni/libsistrum_lyrics.so -PhostJniDir=build/host-jni --console=plain`: **BUILD SUCCESSFUL** (final incremental run after ktlint format, 4 s; initial build 2m 57s).
- `./mobile/gradlew -p mobile :androidApp:testDevDebugUnitTest --rerun -PlyricsHostLibrary=build/host-jni/libsistrum_lyrics.so -PhostJniDir=build/host-jni --console=plain`: **166 suites / 1203 tests / 0 skipped / 0 failures / 0 errors**, BUILD SUCCESSFUL.
- `./mobile/gradlew -p mobile :androidApp:testProdDebugUnitTest --rerun -PlyricsHostLibrary=build/host-jni/libsistrum_lyrics.so -PhostJniDir=build/host-jni --console=plain`: **166 suites / 1203 tests / 0 skipped / 0 failures / 0 errors**, BUILD SUCCESSFUL.
- `@Test` counts: **1203 unit / 383 device**, unchanged.
- `ktlint` on `HazeApiProbe.kt`: 0 findings after formatting.
- `git diff --check`: clean; 0 staged files; no commit/push; no state-changing `workflow/cli.py` command.

Not run:
- Device/instrumentation tests and real-device rendering of Glass/Blur on API 31/32 vs API 33+ hardware.
- Performance/frame-time measurement of the new artifacts.
- Release build, full lint, GitHub CI, and official `workflow/cli.py check` (Horus runs the official check).
- Visual screenshot comparison against BitChord/Mornye (T007 scope).

Blockers: none. Caveats for T004: exact `HazeInputScale` values (0.33/0.10) are gone and must be approximated with `HazePerformanceMode` or custom `HazeSampling`; no standalone no-capture rim/highlight API exists, so Lightweight and rim-only modes need either a static shared-renderer path or a zero-optics `hazeGlass` accepting capture cost; full Glass refraction/chromatic aberration requires API 33+ hardware and falls back on API 31/32.
