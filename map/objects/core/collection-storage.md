---
type: object
cluster: core
universe: live
status: verified
title: Collection storage
description: JSON persistence of the station collection in external app files via Gson.
entity: app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# Collection storage

Collection storage is the `collection/collection.json` file written and read by `FileHelper`, with `CollectionHelper` deciding when to save and broadcast.

## Why this shape

Transistor avoids a database: the whole collection is a Gson document in the app's external files directory. `@Expose` selects persisted fields and a fixed date pattern keeps JSON readable. `saveCollection` guards against overwriting a non-empty collection with an empty one unless the last station was just deleted, which protects against transient empty state during startup or restore.

## Shape

- File names: `collection.json`, `collection.m3u`, `transistor-backup.zip` at `app/src/main/java/org/y20k/transistor/Keys.kt:210-217`; folder `collection` at `app/src/main/java/org/y20k/transistor/Keys.kt:203`.
- `saveCollection` refuses to overwrite unless size is positive or stored collection size was 1, then writes JSON and saves modification date and size at `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:220-245`.
- `readCollection` returns a default empty collection when the file is blank and catches parse failures at `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:285-300`.
- Gson configuration exposes annotated fields and date format `M/d/yy hh:mm a` at `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:405-410`.
- `CollectionHelper.saveCollection` stamps `collection.modificationDate`, stores position, writes, and broadcasts at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:447-474`.
- `FileHelper.backupCollectionAsM3u` writes the companion playlist file at `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:369-375`.

## Connected to

- **owns:** `collection.json` serialization and guard rules.
- **owned-by:** `CollectionHelper` and `FileHelper`; no database or repository layer.
- **joins:** `Collection`, `Station`, `CollectionViewModel`, `BasePlayerService`, `BackupHelper`, `ImportHelper`.
- **looks-like-but-is-not:** `PreferencesHelper` stores small flags and JSON blobs such as metadata history and listening stats, not the station collection. `BackupHelper` zips the whole external files tree, not only JSON.

## If you change this

- **Hits:** app startup loading, every save and broadcast, collection backup archives, legacy import, and upgrade compatibility with existing installs.
- **Does not hit:** radio-browser network responses or `PlayerState` preferences. Do not change the Gson date pattern or remove `@Expose` without migrating stored files.

## Surfaces

| Surface | Role |
|---|---|
| `CollectionViewModel` | Reads JSON on IO and exposes LiveData |
| `BasePlayerService` | Reads JSON at creation and on collection broadcasts |
| `CollectionAdapter` | Saves edits through `CollectionHelper` |
| `BackupHelper` | Zips and restores the external files folder via SAF |

## Outside consumers

- Android storage SAF document pickers export M3U and backup/restore files outside the app sandbox (`app/src/main/java/org/y20k/transistor/SettingsFragment.kt:522-552`, `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:604-618`).
- Android auto backup includes the external app files domain (`app/src/main/res/xml/backup_rules.xml:1-5`, `app/src/main/AndroidManifest.xml:18-19`).

## See

- Source: `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt`
- Doc: `app/src/main/java/org/y20k/transistor/core/Collection.kt`
