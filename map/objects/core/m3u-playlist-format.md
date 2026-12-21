---
type: object
cluster: core
universe: live
status: verified
title: M3U and PLS playlist formats
description: Playlist parsing, M3U export, and local M3U mirror of the station collection.
entity: app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# M3U and PLS playlist formats

Playlist support covers reading M3U and PLS streams or files into stations and exporting the collection as M3U through local storage or SAF.

## Why this shape

Transistor imports playlist URLs and content URIs from browsers and files, and exports an M3U so other players can read the stream list. M3U and PLS parsers detect stream content types before creating stations, while a local `collection.m3u` mirror is refreshed whenever the collection changes. The format is name plus stream URL only, so image paths and radio-browser metadata stay only in JSON.

## Shape

- URL import detects content type and branches to M3U, PLS, or single stream at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:478-503`.
- Local content URI import reads M3U or PLS text at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:507-520`.
- M3U parser reads `#EXTINF` names and non-comment URLs, checking detected MIME type at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:524-553`.
- PLS parser matches `FileN` and adjacent `TitleN` lines at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:557-598`.
- `createM3uString` writes `#EXTM3U`, `#EXTINF` and stream lines at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:602-625`.
- `FileHelper.readStationPlaylist` reads M3U or PLS from an input stream at `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:259-281`; M3U export copying via FileProvider at `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:328-336` and `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:448-463`.

## Connected to

- **owns:** M3U and PLS parsing and M3U serialization.
- **owned-by:** intent import, `DownloadHelper` playlist downloads, `FileHelper` mirror and export, `SettingsFragment`.
- **joins:** `NetworkHelper.detectContentType`, `NetworkHelper.downloadPlaylist`, `Station`, `FileProvider`.
- **looks-like-but-is-not:** HLS `.m3u8` file extension matches the manifest filter, but the playlist parser treats `.m3u`/`.pls` MIME types; `MIME_TYPES_HLS` streams are single stations, not playlists.

## If you change this

- **Hits:** browser intent import, playlist downloads, local M3U mirror, M3U export, playlist refresh in `UpdateHelper`, and legacy v3 import.
- **Does not hit:** backup zip restore or station records written to JSON. Playlist export omits images and radio-browser IDs by design.

## Surfaces

| Surface | Role |
|---|---|
| Browser or file intent | Supplies playlist URL or content URI |
| `AddStationDialog` | Shows parsed stations for selection |
| `MainFragment` | Refreshes local `collection.m3u` after collection changes |
| Settings screen | Exports M3U to a SAF destination |

## Outside consumers

- Other players consume the exported M3U playlist file chosen through SAF (`app/src/main/java/org/y20k/transistor/SettingsFragment.kt:522-536`, `app/src/main/res/values/strings.xml:88-89`).
- The M3U mirror is shared through `FileProvider` authority `${applicationId}.provider` (`app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt:328-336`, `app/src/main/AndroidManifest.xml:247-255`).

## See

- Source: `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt`
- Doc: `app/src/main/java/org/y20k/transistor/helpers/FileHelper.kt`
