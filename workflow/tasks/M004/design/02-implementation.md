# M004 implementation strategy

## Order
T001 audit (document, no code) -> T002 Haze check -> T003 tokens -> T004 renderer -> T005 components -> T006 Artist screen -> T007 validation and APK.

## Method
- T001 produces `02-source-audit.md` with file and line citations for every dimension (Mornye Dart source) and every visual component (BitChord Kotlin source). Later tasks read only that document, not the reference zips directly, except to cite.
- Tokens: one `ui/theme` set (colors, typography, shapes) and one dimensions object. Mornye Flutter logical pixels convert to dp, text to sp; proportional values (fractions of screen width/height) stay as fractions computed from window size, not fixed per device.
- Rendering: one Haze module owns hazeSource and hazeEffect usage; screens call it, never Haze directly. A mode enum (Full, Lightweight, BlurOnly) changes only effect parameters.
- Screen: new composables over the existing ArtistDetailsViewModel and repositories. Old Artist-only components are deleted only after a grep proves zero consumers.

## Test commands
Each task runs the baseline check (dev unit suite with host JNI). T006/T007 also run prod suite and a prod release build with `-x lintVitalAnalyzeProdRelease`.

## Not executable here
Device rendering and frame timing need a physical phone; they are reported as not executed unless the user provides results.
