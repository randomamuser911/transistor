---
type: object
cluster: core
universe: live
status: verified
title: Station
description: Parcelable radio station model serialized into the collection JSON.
entity: app/src/main/java/org/y20k/transistor/core/Station.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# Station

A `Station` is the Parcelable Gson-serialized radio station record holding identity, stream URLs, image paths, favorite state, and radio-browser metadata.

## Why this shape

The station record doubles as the on-disk JSON shape and the input for `MediaItem` construction. Fields are mutable `var` properties with `@Expose` so Gson writes one flat object per station and the UI can toggle `starred`, edit names, or set playback flags in place. `streamUris` is a list plus an index so legacy multi-stream stations remain readable, while `isValid()` gates adding new stations.

## Shape

- `@Keep @Parcelize data class Station` at `app/src/main/java/org/y20k/transistor/core/Station.kt:31-52`; exposed fields span `app/src/main/java/org/y20k/transistor/core/Station.kt:33-52`.
- `getStreamUri()` prefers `streamUris[stream]` and otherwise returns an empty string at `app/src/main/java/org/y20k/transistor/core/Station.kt:71-77`.
- `isValid()` requires uuid, name, a non-empty selected stream URI, a non-default modification date, and supported content type at `app/src/main/java/org/y20k/transistor/core/Station.kt:81-83`.
- `getMediaType()` maps content groups to Media3 MIME types at `app/src/main/java/org/y20k/transistor/core/Station.kt:87-97`; `deepCopy()` copies fields at `app/src/main/java/org/y20k/transistor/core/Station.kt:101-122`.
- Serialization uses Gson with `@Expose` and date pattern `M/d/yy hh:mm a` at `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:405-410`.

Citations: `app/src/main/java/org/y20k/transistor/core/Station.kt:31-122`, `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:405-410`

## Connected to

- **owns:** per-station stream list, image file paths, favorite flag, radio-browser identifiers, codec and bitrate.
- **owned-by:** `Collection.stations` at `app/src/main/java/org/y20k/transistor/core/Collection.kt:29-31`.
- **joins:** `CollectionHelper` builders and mutators, `CollectionAdapter` cards, `BasePlayerService` media queue, `RadioBrowserResult.toStation()`.
- **looks-like-but-is-not:** `RadioBrowserResult` is the raw API row, and `PlayerState` only tracks current position and playing flags.

## If you change this

- **Hits:** collection JSON compatibility in `collection.json`, backup archives, all collection sorting and duplicate checks, `MediaItem` metadata, notification text and artwork, adapter diffs, and settings export.
- **Does not hit:** `PlayerState` preferences or `PlayerService` session connection. Do not forget default values, because older collection JSON omits newer fields such as `codec` and `bitrate`.

## Surfaces

| Surface | Role |
|---|---|
| `FileHelper` | Writes and reads stations through Gson |
| `CollectionAdapter` | Renders and edits station cards |
| `CollectionHelper` | Builds MediaItems and sorts or updates stations |
| `BackupHelper` | Includes station JSON inside the zip backup |

## See

- Source: `app/src/main/java/org/y20k/transistor/core/Station.kt`
- Doc: `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt`
