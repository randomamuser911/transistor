---
type: process
status: verified
title: Backup and restore collection
description: Settings zips or restores external app files through SAF and reloads the collection after replacement.
verified_at: 2026-12-21
verified_ref: fa6eaf00
consumes: [../objects/collection-ui/settings-screen.md, ../objects/core/backup-archive.md, ../objects/core/collection-storage.md, ../objects/collection-ui/collection-viewmodel.md, ../objects/helpers/file-helper.md, ../objects/collection-ui/main-fragment.md]
produces: [../objects/core/collection.md, ../objects/core/collection-storage.md, ../objects/core/station.md]
---

# backup-and-restore-collection

Settings creates a zip backup of the app external files folder or restores a chosen archive, then broadcasts a collection reload after confirmation.

## Input → Movement → Output

Input is the Backup Stations or Restore Stations preference tap, a SAF destination or source URI, and the current collection state. Movement zips the external files directory and recursively writes entries, or reads zip entries into that directory with path traversal guards and sends a collection change broadcast. Output is a portable zip file on device storage, or restored files and JSON plus a reloaded collection, player queue, and UI after the replacement confirmation.

## Why this shape

Zipping `getExternalFilesDir("")` captures `collection.json`, station images, and local playlists in one archive with no second format. SAF document URIs avoid broad storage permissions. Restore prompts before replacing an existing collection by navigating back to `MainFragment` with an argument, while an empty collection restores directly. Restore validates canonical paths before writing to block zip slip entries.

## Steps

1. `SettingsFragment` builds Backup Stations and Restore Stations preferences at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:216-234`.
2. Backup opens a create-document picker with `transistor-backup.zip` and MIME zip at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:540-552`; result calls `BackupHelper.backup` at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:467-477`.
3. `BackupHelper.backup` opens destination output stream, recursively zips external files folder at `app/src/main/java/org/y20k/transistor/helpers/BackupHelper.kt:43-57` and `app/src/main/java/org/y20k/transistor/helpers/BackupHelper.kt:61-97`.
4. Restore opens an open-document picker for zip MIME types at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:605-618`; result navigates to player destination with restore argument at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:481-493`.
5. `MainFragment.handleNavigationArguments` clears argument and shows replace confirmation when collection is non-empty, or restores directly when empty at `app/src/main/java/org/y20k/transistor/MainFragment.kt:678-688`.
6. Confirmation result calls `BackupHelper.restore` or does nothing at `app/src/main/java/org/y20k/transistor/MainFragment.kt:298-305`.
7. `BackupHelper.restore` reads each zip entry, creates folders or writes file bytes with path check, and broadcasts collection change at `app/src/main/java/org/y20k/transistor/helpers/BackupHelper.kt:101-150`; path guard at `app/src/main/java/org/y20k/transistor/helpers/BackupHelper.kt:155-164`.
8. `CollectionViewModel` receiver compares modification date and reloads collection JSON at `app/src/main/java/org/y20k/transistor/collection/CollectionViewModel.kt:70-99`; service receiver also reloads media items at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:980-991`.

## If you change this

- **Hits:** backup archive layout, restore replacement prompt, restored station images and JSON, collection and playback queue reload, and active playback state.
- **Does not hit:** preferences, theme, equalizer, or listening stats because they live in shared preferences rather than external files. Also does not include M3U export path.

## Surfaces

| Surface | Role |
|---|---|
| Settings screen | Starts backup and restore pickers |
| Android SAF providers | Supply output and input document URIs |
| `MainFragment` | Confirms replacement and reloads collection |
| `BackupHelper` | Zips and unzips files with path guard |
| `CollectionViewModel` and service | Receive collection change broadcast |

## See

- Objects: [SettingsFragment](../objects/collection-ui/settings-screen.md), [Backup archive](../objects/core/backup-archive.md), [Collection storage](../objects/core/collection-storage.md), [CollectionViewModel](../objects/collection-ui/collection-viewmodel.md)
- Source: `app/src/main/java/org/y20k/transistor/helpers/BackupHelper.kt`, `app/src/main/java/org/y20k/transistor/SettingsFragment.kt`
