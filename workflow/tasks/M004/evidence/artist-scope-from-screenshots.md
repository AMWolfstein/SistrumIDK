# Artist screen scope from user screenshots (74174-74177.png, BitChord Artist screen)

The user wants this look, without online features or video.

## Keep (local data only)
- Full-bleed static artist artwork fading into the page; centered artist name.
- Action row: Shuffle, big Play, and a third circular button (star) only if Sistrum already has a matching local action (favorite); otherwise omit it, do not add a new feature.
- Back button (top left, circular glass).
- Featured card: newest local album ("Album - year / title / Recent Album").
- "Top songs": local tracks of the artist, rows with cover, title, subtitle, overflow menu (existing context actions, selection, favorites).
- "Albums" shelf with "Show all": local albums, large covers, title, "Album - year".
- "Singles & EPs" shelf with "Show all": only if local metadata can tell singles/EPs apart (decide in T006; else merge into Albums).
- "Featured on" (user decision): local tracks/albums where this artist appears as a featured or co-artist but the main (album) artist is someone else. Local data only; hidden when empty. T006 must check how Sistrum stores multi-artist credits (artistTrackIds, track artist lists) and exclude the artist's own releases from this shelf.
- "Fans might also like" (local version, proposed, user asked if feasible): artists from the local library, ranked first by shared tracks with this artist, then by shared genre if genre data is available (T006 must verify). Shows artist image (existing provider), name and local track count instead of online listener numbers. Computed in the presentation layer from state already loaded; no repository, schema or business-logic change. Hidden when empty. Needs user confirmation of the ranking before T006.
- Light and Dark mode.

## Remove (online or video)
- Top-right share and profile pill.
- Videos, Live performances, Playlists by artist, online-only "Fans might also like" numbers.
- About the artist text, More link, subscriber and monthly listener chips.

## Unchanged
- Bottom bar and mini player (existing Sistrum), not part of this milestone.
