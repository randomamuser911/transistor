---
type: object
cluster: player
universe: live
status: verified
title: AudioHelper
description: ICY and MediaMetadata string extraction with length limit, plus unused duration helper.
entity: app/src/main/java/org/y20k/transistor/helpers/AudioHelper.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# AudioHelper

`AudioHelper` turns Media3 metadata objects into bounded now-playing strings; its audio duration helper has no current caller.

## Why this shape

Radio streams deliver ICY metadata or Media3 `MediaMetadata` titles rather than fixed-track durations. The service listener calls the `MediaMetadata` overload on metadata changes, strips empty values, and caps entries at 127 characters before storing history. The older `Metadata` overload handles ICY info and headers, and `getDuration` uses `MediaMetadataRetriever` but is not referenced by current app code.

## Shape

- Object declaration at `app/src/main/java/org/y20k/transistor/helpers/AudioHelper.kt:32`.
- `getDuration` reads duration metadata with retriever and catches errors at `app/src/main/java/org/y20k/transistor/helpers/AudioHelper.kt:39-50`; no caller exists in `app/src/main/java`.
- `getMetadataString(Metadata)` reads `IcyInfo`, logs `IcyHeaders`, and truncates to max length at `app/src/main/java/org/y20k/transistor/helpers/AudioHelper.kt:54-74`.
- `getMetadataString(MediaMetadata)` keeps only title, trims it, and truncates at `app/src/main/java/org/y20k/transistor/helpers/AudioHelper.kt:78-123`.
- Max entry length is `DEFAULT_MAX_LENGTH_OF_METADATA_ENTRY` at `app/src/main/java/org/y20k/transistor/Keys.kt:134`.
- Service listener calls `AudioHelper.getMetadataString(mediaMetadata)` at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:945-948`; `updateMetadata` decodes HTML, deduplicates, trims history, and saves at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:283-305`.

Citations: `app/src/main/java/org/y20k/transistor/helpers/AudioHelper.kt:32-123`, `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:945-948`

## Connected to

- **owns:** metadata string extraction and truncation.
- **owned-by:** `BasePlayerService.playerListener`.
- **joins:** `MediaMetadata`, `IcyInfo`, `IcyHeaders`, `Keys`, `PreferencesHelper` metadata history.
- **looks-like-but-is-not:** `NetworkHelper.detectContentType` detects stream MIME types; it does not extract now-playing text. The duration helper is unused.

## If you change this

- **Hits:** now playing text in mini player, sheet, and notification; metadata history entries; listening record length.
- **Does not hit:** ICY request headers, ExoPlayer stream loading, or station metadata fields such as codec and bitrate. Do not remove truncation unless UI and preferences limits are checked.

## Surfaces

| Surface | Role |
|---|---|
| `BasePlayerService` | Calls metadata string extraction |
| `MainActivityLayoutHolder` | Displays resulting metadata and history |
| Playback notification | Uses history title as notification content title |

## See

- Source: `app/src/main/java/org/y20k/transistor/helpers/AudioHelper.kt`
- Doc: `app/src/main/java/org/y20k/transistor/BasePlayerService.kt`
