---
type: object
cluster: core
universe: live
status: verified
title: Collection
description: List container of stations with format version and modification date.
entity: app/src/main/java/org/y20k/transistor/core/Collection.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# Collection

A `Collection` is the versioned list of `Station` records serialized to `collection.json` and observed by the UI and playback service.

## Why this shape

The whole station library is one small JSON document, so a single container with a format version, station list, and modification date replaces a database. The date drives cross-component refresh through a local broadcast and preference comparison, while `version` reserves a migration hook.

## Shape

- `@Keep @Parcelize data class Collection` at `app/src/main/java/org/y20k/transistor/core/Collection.kt:27-31`.
- Fields are `version` defaulting to `Keys.CURRENT_COLLECTION_CLASS_VERSION_NUMBER`, mutable `stations`, and `modificationDate` at `app/src/main/java/org/y20k/transistor/core/Collection.kt:29-31`.
- `deepCopy()` clones every station at `app/src/main/java/org/y20k/transistor/core/Collection.kt:46-52`.
- File name and folder are `collection.json` and `collection` at `app/src/main/java/org/y20k/transistor/Keys.kt:203` and `app/src/main/java/org/y20k/transistor/Keys.kt:210`.
- Reading and writing live in `FileHelper.readCollection` and `FileHelper.saveCollection` at `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:220-245` and `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:285-300`.

Citations: `app/src/main/java/org/y20k/transistor/core/Collection.kt:27-52`, `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:220-300`

## Connected to

- **owns:** ordered `stations` list and library modification time.
- **owned-by:** the on-disk `collection.json` document.
- **joins:** `Station`, `CollectionHelper`, `CollectionViewModel`, `CollectionAdapter`, `BackupHelper`, `BasePlayerService`.
- **looks-like-but-is-not:** `CollectionAdapter` is the RecyclerView adapter and `CollectionHelper` is the mutation utility; neither is the model. `CollectionViewModel` exposes a LiveData copy, not durable state.

## If you change this

- **Hits:** `collection.json` schema, backup restore, sorting, duplicate logic, collection broadcasts, list rendering, player queue initialization, and M3U export.
- **Does not hit:** preferences storage for player state, theme, equalizer, or listening stats. Also does not hit `RadioBrowserResult`, which converts into a Station only after the user adds it.

## Surfaces

| Surface | Role |
|---|---|
| `FileHelper` | Serializes and parses collection JSON |
| `CollectionHelper` | Mutates, sorts, saves, and broadcasts collections |
| `CollectionViewModel` | Loads collection into LiveData |
| `BasePlayerService` | Builds the player queue from the collection |
| `BackupHelper` | Backs up and restores the whole collection folder |

## See

- Source: `app/src/main/java/org/y20k/transistor/core/Collection.kt`
- Doc: `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt`
