# UI upgrade: BitChord-based Artist screen

## Objective and requirements

Mission objective: replace the Sistrum UI with a BitChord-based UI. Current scope: the Artist screen and its required shared components only. The Artist screen combines BitChord appearance with Mornye dimensions, rendered with Haze 2.3.0, and keeps all Sistrum offline functionality. Work on branch `UI-upgrade` only. Stop after the Artist milestone and wait for user approval. The Mission stays open.

## Design references

- [Design](design/01-design.md)
- Reference projects (read-only): BitChord and Mornye zips under `/home/amwolfstein/OpenBot/Shared/Transfers/0ab17054-9010-440f-8a59-3d010920df72/`.

## Execution tasks

- [ ] T001 — Source audit and planning
  - Depends on: none.
  - Files: `workflow/tasks/M004/evidence/T001-source-audit.md` only.
  - Steps: audit BitChord's Artist screen and its direct and indirect visual dependencies; audit Mornye's mobile online Artist screen under the Mornye theme and extract real dimensions, proportions, spacing, responsive formulas and constraints from source; list reusable Sistrum components and ones to replace; map BitChord components to Sistrum architecture; record upstream licenses and attribution to preserve.
  - Tests: none (document). Reference projects unmodified.
  - Acceptance: every dimension cites a source file and line; no screenshot estimates; component map and license list complete.
- [ ] T002 — Haze compatibility
  - Depends on: T001.
  - Files: `mobile/gradle/libs.versions.toml`, `mobile/androidApp/build.gradle.kts` (only if needed), `workflow/tasks/M004/evidence/T002-haze.md`.
  - Steps: verify Haze 2.3.0 coordinates, glass and blur API and build requirements against the current toolchain; add only the required dependencies; verify compile. If an unrelated toolchain upgrade is required, stop and report the blocker.
  - Tests: build and both unit suites.
  - Acceptance: dependency set documented; app compiles with Haze glass and blur available.
- [ ] T003 — Theme and design tokens
  - Depends on: T001.
  - Files: new shared theme/token files under `ui/` (colors, typography, shapes, icons, Artist dimensions).
  - Steps: transfer only the BitChord theme elements the Artist screen needs; centralize Mornye Artist dimensions with relative, responsive calculation in dp/sp; support Light and Dark with the existing system-theme behavior.
  - Tests: unit tests for token and dimension calculations; both suites.
  - Acceptance: one theme, no per-screen copies, other screens unchanged.
- [ ] T004 — Centralized rendering
  - Depends on: T002, T003.
  - Files: one shared Haze rendering module under `ui/`.
  - Steps: implement shared Haze Glass and Blur; implement the three temporary modes (Full Liquid Glass, Lightweight Liquid Glass, Blur Only) with supported Haze APIs and identical layout; temporary selector for testing.
  - Tests: unit tests for mode parameters; both suites.
  - Acceptance: no rendering logic outside the shared module; layout identical across modes.
- [ ] T005 — Shared UI components
  - Depends on: T003, T004.
  - Files: shared component files under `ui/components`.
  - Steps: only components the Artist screen needs (glass buttons and controls, background and artwork effects, track rows, album cards, section headers, animations).
  - Tests: component tests where practical; both suites.
  - Acceptance: reusable and centralized; no component added that Artist does not use.
- [ ] T006 — Artist screen
  - Depends on: T005.
  - Files: `ui/screens/Artist*.kt`, the minimum navigation glue.
  - Steps: implement the new layout on the existing ArtistDetailsViewModel and repositories; keep playback, shuffle, favorites, ratings, selection, context actions, navigation, metadata and empty/loading/error states; replace the old Artist UI; remove superseded Artist-only components only after verifying zero remaining consumers.
  - Tests: existing Artist tests kept and updated for the new UI; both suites.
  - Acceptance: all existing Artist functionality works; no other screen changed.
- [ ] T007 — Validation and Artist milestone
  - Depends on: T006.
  - Files: `workflow/tasks/M004/evidence/`, installable APK.
  - Steps: verify look against BitChord, layout against Mornye, Light and Dark, all Artist functions; run workflow checks, builds, tests and independent review; test scrolling, rendering and the three modes where possible; build an installable APK; screenshots where possible; final report listing visual and dimensional differences, dependency changes, removed components, blockers.
  - Tests: both unit suites, release build.
  - Acceptance: report complete; anything not executed (device tests, performance measurement, lint) listed as not executed. Mission left open; stop for user approval.

## Final acceptance

- All tasks closed with independent review and pushed to `UI-upgrade`; nothing merged into `main`.
- No device measurement is claimed unless actually run.

## Decisions and evidence

- Mission M004 is the single Mission for the whole UI upgrade; it stays open after the Artist milestone.
- The source audit lives in `evidence/T001-source-audit.md` (design files are frozen after plan-ready); `design/02-implementation.md` calls it `02-source-audit.md`, same document.
- Haze 2.3.0 is already declared in `libs.versions.toml` (core and blur); T002 verifies glass support.
