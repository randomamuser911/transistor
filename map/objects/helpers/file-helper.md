---
type: object
cluster: helpers
universe: live
status: verified
title: FileHelper
description: Shared file and content-URI utilities for images, playlists, logs, M3U sharing, and collection files.
entity: app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# FileHelper

`FileHelper` is the file utility object for content types, station image saving, playlist parsing, SAF content reads and copies, FileProvider URIs, logs, and collection JSON access.

## Why this shape

Most persistence in Transistor is plain files under `getExternalFilesDir`, with ContentResolver for user-selected SAF documents. `FileHelper` centralizes those operations so helpers and UI share folder path rules, image scaling writes, and content-type fallback by extension. Collection JSON save and read also live here; the storage format itself is documented by the collection storage card. Image scaling uses Glide with a timestamp signature and a default bitmap fallback, always writing JPEG quality 75.

## Shape

- Content type resolution via resolver with extension fallback for m3u, pls, png, jpg at `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:104-128`.
- Destination folder mapping for playlists, audio, images at `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:131-141`; folder clearing with keep count at `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:156-170`.
- Station image scaling and JPEG write with Glide and timestamp at `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:193-216`; image write helper at `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:541-551`.
- Collection JSON save and read at `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:220-245` and `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:285-300`; Gson setup at `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:405-410`.
- Playlist stream reader at `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:259-281`; local M3U mirror at `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:369-375`.
- FileProvider URI lookup and copy file at `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:328-336` and `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:379-401`.
- Nomedia creation and deletion at `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:414-436`; content URI text read capped at 255 lines at `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:487-506`.
- Free space check and debug log methods at `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:304-324`.

## Connected to

- **owns:** file path mapping, content type fallback, image scaling write, collection file IO, playlist stream read, SAF copy, nomedia, log.
- **owned-by:** `CollectionHelper`, `CollectionViewModel`, `BasePlayerService`, `BackupHelper`, `DownloadHelper`, `ImportHelper`, `SettingsFragment`.
- **joins:** `Keys`, `Collection`, `Station`, `Glide`, Android ContentResolver and FileProvider.
- **looks-like-but-is-not:** `BackupHelper` zips the whole folder; `collection-storage` describes the JSON contract. `FileHelper` is the shared file operation layer.

## If you change this

- **Hits:** collection load and save everywhere, every station image write and resize, playlist reading during download or legacy import, M3U export, restore, and nomedia behavior.
- **Does not hit:** preference persistence or network metadata parsing. Changing folder paths breaks existing installs unless old locations are read too.

## Surfaces

| Surface | Role |
|---|---|
| `CollectionHelper` and service | Save and read collection JSON |
| `DownloadHelper` and `ImportHelper` | Write station images and parse playlists |
| `SettingsFragment` | Exports M3U through FileProvider and SAF |
| Android content resolver | Reads and writes user document URIs |

## Outside consumers

- Android Storage Access Framework and FileProvider share collection M3U and read user-chosen backup or playlist documents (`app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:328-336`, `app/src/main/AndroidManifest.xml:247-255`).

## See

- Source: `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt`
- Doc: `app/src/main/java/org/y20k/transistor/core/Collection.kt`
