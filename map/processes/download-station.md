---
type: process
status: verified
title: Download station assets
description: Station images and remote playlists download via DownloadManager and completion updates collection or image files.
verified_at: 2026-12-21
verified_ref: fa6eaf00
consumes: [../objects/helpers/download-helper.md, ../objects/helpers/download-finished-receiver.md, ../objects/core/collection-helper.md, ../objects/helpers/file-helper.md, ../objects/helpers/preferences-helper.md, ../objects/helpers/update-helper.md, ../objects/core/station.md, ../objects/core/collection-storage.md]
produces: [../objects/core/station.md, ../objects/core/collection-storage.md, ../objects/helpers/file-helper.md]
---

# download-station

An image or playlist download is enqueued through Android DownloadManager, completion arrives at the manifest receiver, and `DownloadHelper` saves artwork or adds or updates a station.

## Input → Movement → Output

Input is a station image URL from add or refresh, or a remote playlist URL from update flow, plus a DownloadManager completion broadcast. Movement clears temp files, enqueues downloads with app User-Agent and tracked ids, then on completion resolves local and remote locations and branches on MIME type. Output is scaled station image files and updated image color, or a new or updated playlist station saved to collection JSON, plus active download preference updates.

## Why this shape

DownloadManager survives activity lifecycle and handles HTTP retries and system notifications. Completion is asynchronous, so preferences remember active ids across processes and temp files live in the external temp folder. Image writes are keyed by scheme-agnostic remote location because HTTP and HTTPS URLs may differ only by protocol. `DownloadHelper.downloadPlaylists` is called from `UpdateHelper`, which is currently dormant in the UI, while favicon downloads start on every added station.

## Steps

1. `CollectionHelper.addStation` calls `DownloadHelper.updateStationImage` after save at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:178-183`; Settings Update Station Images calls `DownloadHelper.updateStationImages` at `app/src/main/java/org/y20k/transistor/MainFragment.kt:674-677`.
2. `DownloadHelper.initialize` clears temp folder, gets DownloadManager, and reloads active ids with stale cleanup at `app/src/main/java/org/y20k/transistor/helpers/DownloadHelper.kt:153-168` and `app/src/main/java/org/y20k/transistor/helpers/DownloadHelper.kt:276-292`.
3. `enqueueDownload` accepts HTTP URLs not already queued, builds request with network types, title, external temp destination, visible notification, and User-Agent, and stores id at `app/src/main/java/org/y20k/transistor/helpers/DownloadHelper.kt:172-196`.
4. Active ids serialize to preferences at `app/src/main/java/org/y20k/transistor/helpers/DownloadHelper.kt:262-273`, firing `PREF_ACTIVE_DOWNLOADS` for the progress indicator.
5. Android DownloadManager reports completion to `DownloadFinishedReceiver.onReceive` at `app/src/main/java/org/y20k/transistor/helpers/DownloadFinishedReceiver.kt:33-37`; manifest declares receiver at `app/src/main/AndroidManifest.xml:227-234`.
6. `processDownload` checks result URI, shows error toast and removes failed id, or gets MIME type and branches at `app/src/main/java/org/y20k/transistor/helpers/DownloadHelper.kt:98-128`.
7. Playlist branch creates station from downloaded file, detects stream content type, and adds or updates at `app/src/main/java/org/y20k/transistor/helpers/DownloadHelper.kt:229-259`.
8. Image branch matches station by remote image location, saves small and large images and color via `FileHelper` and `UiHelper`, then saves collection at `app/src/main/java/org/y20k/transistor/helpers/DownloadHelper.kt:132-149`.
9. Update flow enters this path through `UpdateHelper.updateCollection` downloading playlist locations at `app/src/main/java/org/y20k/transistor/helpers/UpdateHelper.kt:93-104`.

## If you change this

- **Hits:** favicon downloads after add, update all images, playlist download station add or update, active download indicator, station image files and color, and collection saves after download.
- **Does not hit:** audio stream buffering or playback headers in `BasePlayerService`. Do not assume playlist update entry is reachable from settings while UpdateHelper trigger stays commented out.

## Surfaces

| Surface | Role |
|---|---|
| `CollectionHelper` and fragment | Enqueue image downloads |
| `UpdateHelper` | Enqueues playlist downloads when active |
| Android DownloadManager | Downloads files and sends completion broadcast |
| `DownloadFinishedReceiver` | Forwards download id to `DownloadHelper` |
| `DownloadHelper` | Processes file into image or station data |

## See

- Objects: [DownloadHelper](../objects/helpers/download-helper.md), [DownloadFinishedReceiver](../objects/helpers/download-finished-receiver.md), [UpdateHelper](../objects/helpers/update-helper.md), [FileHelper](../objects/helpers/file-helper.md), [CollectionHelper](../objects/core/collection-helper.md)
- Source: `app/src/main/java/org/y20k/transistor/helpers/DownloadHelper.kt`, `app/src/main/java/org/y20k/transistor/helpers/DownloadFinishedReceiver.kt`
