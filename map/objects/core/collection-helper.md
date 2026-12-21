---
type: object
cluster: core
universe: live
status: verified
title: CollectionHelper
description: Station CRUD, sorting, playlist parsing, MediaItem building, and collection broadcast utilities.
entity: app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# CollectionHelper

`CollectionHelper` is the central object for station collection mutations, playlist parsing, MediaItem construction, and local change broadcasts.

## Why this shape

Both the UI and the playback service need the same view of the collection without sharing a repository layer. Static functions mutate a passed `Collection`, save it through `FileHelper`, and broadcast the new modification date so `CollectionViewModel` and `BasePlayerService` reload. MediaItem builders also live here so the service queue and library browser agree on metadata and artwork.

## Shape

- New station checks compare stream URI or remote location at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:57-71`.
- `addStation` validates, rejects duplicates, sorts, saves, and triggers image download at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:159-186`.
- `updateStation` updates radio-browser or playlist-sourced stations while preserving manual names and images at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:109-155`.
- `saveCollection` stamps the modification date and optionally writes asynchronously before broadcasting at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:447-474`.
- `buildMediaItem` and `buildPreviewMediaItem` create collection stations and Discover previews at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:327-398`.
- `createStationsFromUrl` and playlist readers at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:478-598`; M3U string export at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:602-625`.
- Sorting puts starred stations first, then lowercase name at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:686-689`.

Citations: `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:57-71`, `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:159-186`, `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:447-474`

## Connected to

- **owns:** station add, update, delete-image helper, sort, MediaItem preview and collection builders, collection change broadcast.
- **owned-by:** callers in `MainFragment`, `CollectionAdapter`, `BasePlayerService`, `DownloadHelper`, `UpdateHelper`, `BackupHelper`.
- **joins:** `Collection`, `Station`, `FileHelper`, `DownloadHelper`, `NetworkHelper`, `UiHelper`.
- **looks-like-but-is-not:** `FileHelper` owns raw JSON and file IO; `CollectionHelper` owns collection semantics. `UpdateHelper` orchestrates remote refresh; it calls this object rather than replacing it.

## If you change this

- **Hits:** add and update flows, duplicate detection, sorting order, collection broadcasts, player queue contents, Discover previews, M3U export, image downloads, and settings maintenance.
- **Does not hit:** the playback engine itself or notification rendering, which live in `BasePlayerService`. Also does not hit the radio-browser HTTP client in `RadioBrowserSearch`.

## Surfaces

| Surface | Role |
|---|---|
| `MainFragment` and `CollectionAdapter` | Add, edit, star, delete, and wipe stations |
| `BasePlayerService` | Reads stations as MediaItems and previews |
| `DownloadHelper` | Persists playlist-sourced and image updates |
| `CollectionViewModel` | Reloads on the local collection broadcast |

## See

- Source: `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt`
- Doc: `app/src/main/java/org/y20k/transistor/core/Collection.kt`
