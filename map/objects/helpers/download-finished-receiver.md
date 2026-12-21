---
type: object
cluster: helpers
universe: live
status: verified
title: DownloadFinishedReceiver
description: Broadcast receiver that forwards DOWNLOAD_COMPLETE ids to DownloadHelper.
entity: app/src/main/java/org/y20k/transistor/helpers/DownloadFinishedReceiver.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# DownloadFinishedReceiver

`DownloadFinishedReceiver` is the exported manifest receiver that receives `ACTION_DOWNLOAD_COMPLETE` and hands the download id to `DownloadHelper.processDownload`.

## Why this shape

Android DownloadManager notifies completion through a system broadcast. `DownloadFinishedReceiver` is the minimal bridge: onReceive reads `EXTRA_DOWNLOAD_ID` with a minus-one default and calls `DownloadHelper.processDownload`. It must be declared exported to receive the system broadcast, and the manifest intent filter is the only wiring.

## Shape

- Class extends `BroadcastReceiver` at `app/src/main/java/org/y20k/transistor/helpers/DownloadFinishedReceiver.kt:26`.
- `onReceive` extracts `DownloadManager.EXTRA_DOWNLOAD_ID` and calls `DownloadHelper.processDownload` at `app/src/main/java/org/y20k/transistor/helpers/DownloadFinishedReceiver.kt:34-37`.
- Manifest receiver declaration with exported true and `DOWNLOAD_COMPLETE` filter at `app/src/main/AndroidManifest.xml:227-234`.
- Completion handling branches and error toast at `app/src/main/java/org/y20k/transistor/helpers/DownloadHelper.kt:98-128`.
- No receiver code reads preferences or files directly.

Citations: `app/src/main/java/org/y20k/transistor/helpers/DownloadFinishedReceiver.kt:26-37`, `app/src/main/AndroidManifest.xml:227-234`

## Connected to

- **owns:** broadcast receiver entry point only.
- **owned-by:** manifest declaration and Android DownloadManager broadcast.
- **joins:** `DownloadHelper.processDownload`, `DownloadManager`.
- **looks-like-but-is-not:** `DownloadWorker` is a WorkManager worker, not a broadcast receiver. `MediaButtonReceiver` is a separate manifest receiver for media keys.

## If you change this

- **Hits:** completion processing for every image and playlist download, including active id cleanup.
- **Does not hit:** download enqueueing or collection storage. Removing or changing the manifest filter stops all DownloadManager completion handling.

## Surfaces

| Surface | Role |
|---|---|
| Android DownloadManager | Sends completion broadcast with download id |
| `DownloadHelper` | Processes completed file and updates collection or image |
| Manifest | Declares receiver and intent filter |

## Outside consumers

- Android system DownloadManager broadcasts `android.intent.action.DOWNLOAD_COMPLETE` to this exported receiver (`app/src/main/AndroidManifest.xml:227-234`).

## See

- Source: `app/src/main/java/org/y20k/transistor/helpers/DownloadFinishedReceiver.kt`
- Doc: `app/src/main/AndroidManifest.xml`
