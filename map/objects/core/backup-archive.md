---
type: object
cluster: core
universe: live
status: verified
title: Backup archive
description: Zip backup and restore of the external app files folder through a SAF document URI.
entity: app/src/main/java/org/y20k/transistor/helpers/BackupHelper.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# Backup archive

The backup archive is a zip of the app's external files directory produced and restored by `BackupHelper` through a user-chosen SAF URI.

## Why this shape

Stations, images, and local playlists already live together under `getExternalFilesDir("")`, so zipping that tree captures collection JSON plus artwork without a second serialization format. Backup and restore use `ContentResolver` streams from the Storage Access Framework, so the user chooses a destination or source without broad storage permissions. Restore guards each entry against path traversal before writing and then broadcasts a collection change.

## Shape

- `backup` opens the destination URI output stream and recursively zips the external files directory at `app/src/main/java/org/y20k/transistor/helpers/BackupHelper.kt:43-57`.
- `zipFolder` writes relative entry paths, timestamps, and sizes at `app/src/main/java/org/y20k/transistor/helpers/BackupHelper.kt:61-97`.
- `restore` reads zip entries, creates folders and files, then broadcasts collection change at `app/src/main/java/org/y20k/transistor/helpers/BackupHelper.kt:101-150`.
- `getFile` rejects entries whose canonical path escapes the destination at `app/src/main/java/org/y20k/transistor/helpers/BackupHelper.kt:155-164`.
- Settings uses `ACTION_CREATE_DOCUMENT` for `transistor-backup.zip` and `ACTION_OPEN_DOCUMENT` for restore at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:540-552` and `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:605-618`.
- Restore replacement confirmation and direct restore branch at `app/src/main/java/org/y20k/transistor/MainFragment.kt:678-688` and `app/src/main/java/org/y20k/transistor/MainFragment.kt:298-305`.

Citations: `app/src/main/java/org/y20k/transistor/helpers/BackupHelper.kt:43-57`, `app/src/main/java/org/y20k/transistor/helpers/BackupHelper.kt:101-164`

## Connected to

- **owns:** zip layout, restore path check, collection broadcast after restore.
- **owned-by:** `SettingsFragment` backup and restore preferences, `MainFragment` restore confirmation.
- **joins:** `FileHelper`, `CollectionHelper`, `CollectionViewModel`, `BasePlayerService`, `YesNoDialog`.
- **looks-like-but-is-not:** M3U export writes only names and stream URLs, not images; `DataSource` or Android auto backup rules are separate system backup mechanisms.

## If you change this

- **Hits:** backup compatibility with existing archives, restored station and image files, collection reload, and restore prompts when a collection already exists.
- **Does not hit:** normal collection saves, `PlayerState`, or preference values. Preferences are not inside `getExternalFilesDir`, so they are not captured by this archive.

## Surfaces

| Surface | Role |
|---|---|
| Settings screen | Launches SAF create and open pickers |
| Keep or restore user choice | Selects archive file and confirms replacement |
| `MainFragment` | Reloads collection through broadcast after restore |
| External backup file | Portable zip of collection, images, and playlists |

## Outside consumers

- Android Storage Access Framework document providers supply destination and source URIs (`app/src/main/java/org/y20k/transistor/SettingsFragment.kt:522-552`, `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:604-618`).

## See

- Source: `app/src/main/java/org/y20k/transistor/helpers/BackupHelper.kt`
- Doc: `app/src/main/java/org/y20k/transistor/SettingsFragment.kt`
