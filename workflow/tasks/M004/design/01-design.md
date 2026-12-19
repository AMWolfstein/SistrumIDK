# M004 design: BitChord-based Artist screen

## Goal
Mission objective: replace the Sistrum UI with a BitChord-based UI, screen by screen, under this one Mission. This milestone covers the Artist screen and the shared components it needs. Work stops after the Artist milestone until the user approves.

## Branch
All work happens on `UI-upgrade` (created from clean `main` at `b351c16`, pushed with upstream). Nothing is merged into `main` without explicit approval.

## Reference roles
- BitChord: appearance (theme, colors, icons, typography, components, animation, effects).
- Mornye mobile online Artist screen under the Mornye theme: dimensions, proportions, spacing, positioning, layout. Values come from source, not screenshots.
- Haze 2.3.0: the only rendering system for liquid glass and blur.
- Sistrum: architecture, local library, ViewModels, navigation, business logic.
- Conflicts: BitChord wins on appearance, Mornye wins on dimensions and positioning.

## Constraints
- Do not touch: FFmpeg/audio engine, Room/schema, SQLite config, Lua/extensions, scanning/metadata, playback services, repository architecture, business logic, workflow.
- Do not redesign: Library, Home, Search, Album, Playlist, Loved Songs, Now Playing, Mini Player, Navigation Bar, Settings. The Library design stays unchanged for the whole upgrade.
- No online streaming, discography, concerts, animated artwork, video, Media3, new providers.
- No Kyant0/backdrop, no Mornye Flutter rendering, no second glass or blur engine, no vendored or modified Haze.
- Reference projects are read-only. Upstream licenses and attribution are preserved (NOTICES, README).
- Light and Dark mode follow the existing system-theme behavior. One theme implementation, no per-screen themes.
- Static artwork only. Existing Artist ViewModel, repositories and image provider are reused.

## Rendering modes (temporary, for device tests)
1. Full Liquid Glass. 2. Lightweight Liquid Glass. 3. Blur Only. One centralized renderer; modes change effect parameters only, never layout. The final mode is chosen after device testing.

## Performance
Target mid-range devices (Moto G75). Avoid extra recompositions, duplicated backdrop captures and full-screen layers. No performance claim without a measurement; anything not measurable is listed as not executed.

## Centralization
Design tokens, Mornye-derived dimensions (as dp/sp with relative, responsive calculation) and glass/blur live in shared files so later detail screens (Album, Playlist, Loved Songs, Genre, Composer) reuse them.
