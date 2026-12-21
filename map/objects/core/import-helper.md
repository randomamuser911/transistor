---
type: object
cluster: core
universe: leftover
status: verified
title: ImportHelper
description: One-time legacy cleanup and dormant Transistor v3 collection conversion.
entity: app/src/main/java/org/y20k/transistor/helpers/ImportHelper.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# ImportHelper

`ImportHelper` holds housekeeping that strips old default station image URIs and a dormant converter for Transistor v3 `.m3u` station files.

## Why this shape

Upgrading from older Transistor versions left station images pointing at a bundled default resource and left v3 files in a legacy folder. `removeDefaultStationImageUris` runs once through the version-code housekeeping flag. `convertOldStations` still exists for v3 migration, but no caller invokes it in current source, so treat that path as leftover. The constant it checks for the old default image names `ic_default_station_image_24dp`, while the tree ships `ic_default_station_image_64dp`, so legacy URI cleanup can only match records written by older builds.

## Shape

- `removeDefaultStationImageUris` clears image and smallImage fields equal to `Keys.LOCATION_DEFAULT_STATION_IMAGE` and saves synchronously at `app/src/main/java/org/y20k/transistor/helpers/ImportHelper.kt:37-48`.
- Housekeeping is triggered on activity creation once at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:88-98`; existing users also get Edit Stations enabled.
- `convertOldStations` scans the legacy `Collection` folder for `.m3u` files, detects content types, imports PNG artwork, deletes the old folder, and saves a sorted collection at `app/src/main/java/org/y20k/transistor/helpers/ImportHelper.kt:53-104`.
- Import conditions require a non-empty folder without `collection.json` at `app/src/main/java/org/y20k/transistor/helpers/ImportHelper.kt:108-113`.
- No current caller invokes `convertOldStations`; search of `app/src/main/java` finds only its declaration at `app/src/main/java/org/y20k/transistor/helpers/ImportHelper.kt:53`.
- Old default image URI constant at `app/src/main/java/org/y20k/transistor/Keys.kt:233-235`.

Citations: `app/src/main/java/org/y20k/transistor/helpers/ImportHelper.kt:37-113`, `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:88-98`

## Connected to

- **owns:** one-time image URI cleanup and legacy v3 migration logic.
- **owned-by:** `BaseMainActivity` housekeeping for image cleanup; no live owner for legacy conversion.
- **joins:** `FileHelper`, `CollectionHelper`, `NetworkHelper`, `UiHelper`, `PreferencesHelper`.
- **looks-like-but-is-not:** `BackupHelper` restores zip archives; `DownloadHelper` handles downloaded playlist files. `ImportHelper` is upgrade history, not normal station import.

## If you change this

- **Hits:** first launch after update on existing installs, old collection image path cleanup, and any future reactivation of v3 migration.
- **Does not hit:** fresh installs beyond setting the housekeeping flag, current backup restore, or URL intent import. Do not assume legacy conversion runs during startup.

## Surfaces

| Surface | Role |
|---|---|
| `BaseMainActivity` | Runs image URI housekeeping once |
| Legacy external folder | Read only by dormant v3 converter |
| `PreferencesHelper` | Stores one-time housekeeping flag |

## See

- Source: `app/src/main/java/org/y20k/transistor/helpers/ImportHelper.kt`
- Doc: `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt`
