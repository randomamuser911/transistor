---
type: object
cluster: helpers
universe: live
status: verified
title: DownloadHelper
description: Android DownloadManager queue for station images and remote playlists, with completion processing.
entity: app/src/main/java/org/y20k/transistor/helpers/DownloadHelper.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# DownloadHelper

`DownloadHelper` enqueues station image and playlist downloads through Android `DownloadManager` and processes completed files into collection records or images.

## Why this shape

Station favicons and remote playlist files are ordinary HTTP downloads that should continue outside the activity. `DownloadManager` handles retries and notifications, while `DownloadHelper` stores active download ids in preferences, avoids duplicate queued URLs, and writes files under the external temp folder. When `DownloadFinishedReceiver` fires, `processDownload` decides by MIME type whether to add or update a playlist station or save an image keyed by remote image location. The `DownloadManager` URI is read through the content resolver and copied into station image files.

## Shape

- Fields hold collection, DownloadManager, active ids, and last collection date at `app/src/main/java/org/y20k/transistor/helpers/DownloadHelper.kt:49-52`.
- `downloadPlaylists`, `updateStationImage`, and `updateStationImages` enqueue playlist or image requests at `app/src/main/java/org/y20k/transistor/helpers/DownloadHelper.kt:56-94`.
- `processDownload` checks result URI, error toast, MIME branch, and active list removal at `app/src/main/java/org/y20k/transistor/helpers/DownloadHelper.kt:98-128`.
- Image saving matches by scheme-agnostic remote location and delegates scaling to `FileHelper` at `app/src/main/java/org/y20k/transistor/helpers/DownloadHelper.kt:132-149`.
- Lazy initialization clears temp folder, loads DownloadManager and active ids at `app/src/main/java/org/y20k/transistor/helpers/DownloadHelper.kt:153-168`.
- `enqueueDownload` validates HTTP, skips queued duplicates, sets network types, title, external temp destination, notification visibility, and User-Agent at `app/src/main/java/org/y20k/transistor/helpers/DownloadHelper.kt:172-196`.
- Playlist add and update branches detect stream content type at `app/src/main/java/org/y20k/transistor/helpers/DownloadHelper.kt:229-259`; active ids serialization and queries at `app/src/main/java/org/y20k/transistor/helpers/DownloadHelper.kt:262-368`.

## Connected to

- **owns:** DownloadManager enqueueing, download id tracking, completion dispatch, playlist add or update, image save.
- **owned-by:** `CollectionHelper.addStation` and `updateStation`, `UpdateHelper`, `MainFragment` image update.
- **joins:** `DownloadFinishedReceiver`, `DownloadManager`, `FileHelper`, `CollectionHelper`, `NetworkHelper`, `PreferencesHelper`.
- **looks-like-but-is-not:** `UpdateHelper` orchestrates radio-browser metadata refresh; it calls this object for playlists. `DownloadWorker` is a dormant WorkManager path.

## If you change this

- **Hits:** favicon downloads after station add, update all images, remote playlist station add or update, download progress preference, and temp file cleanup.
- **Does not hit:** audio stream playback or collection JSON internals. Changing remote location matching affects how image completions find their station.

## Surfaces

| Surface | Role |
|---|---|
| `DownloadFinishedReceiver` | Calls `processDownload` with download id |
| `CollectionHelper` and `UpdateHelper` | Enqueue station images and playlists |
| Android DownloadManager | Performs downloads and stores files in temp |
| `PreferencesHelper` | Tracks active download ids |

## Outside consumers

- Android DownloadManager service handles queued HTTP downloads and completion broadcast (`app/src/main/java/org/y20k/transistor/helpers/DownloadHelper.kt:161-195`, `app/src/main/AndroidManifest.xml:227-234`).
- Remote station hosts and favicon hosts receive requests with app User-Agent (`app/src/main/java/org/y20k/transistor/helpers/DownloadHelper.kt:183-191`).

## See

- Source: `app/src/main/java/org/y20k/transistor/helpers/DownloadHelper.kt`
- Doc: `app/src/main/java/org/y20k/transistor/helpers/UpdateHelper.kt`
