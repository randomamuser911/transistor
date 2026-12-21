---
type: process
status: verified
title: Add station from URL or playlist
description: Browser intent, direct URL, or playlist URL becomes a validated station saved to the collection and image queue.
verified_at: 2026-12-21
verified_ref: fa6eaf00
consumes: [../objects/discover-search/stream-url-import.md, ../objects/discover-search/add-station-dialog.md, ../objects/discover-search/direct-input-check.md, ../objects/discover-search/find-station-dialog.md, ../objects/core/collection-helper.md, ../objects/core/collection-storage.md, ../objects/helpers/download-helper.md, ../objects/core/m3u-playlist-format.md, ../objects/core/station.md]
produces: [../objects/core/station.md, ../objects/core/collection.md, ../objects/core/collection-storage.md, ../objects/core/m3u-playlist-format.md]
---

# add-station-from-url

A stream or playlist URL from a browser, share intent, or typed dialog input is parsed into station candidates, confirmed, validated, sorted, saved, and queued for image download.

## Input → Movement → Output

Input is an HTTP or content playlist URI, shared playlist text, or a typed direct URL in Find Station. Movement parses it on an IO coroutine into `Station` candidates, opens a selection dialog for intents, detects stream content type when not preset, and validates and saves the chosen station. Output is a new `collection.json` entry, a collection broadcast that refreshes lists and playback queue, a queued image download, and an updated local M3U mirror.

## Why this shape

Stations can arrive faster than one by one when a playlist is opened. Parsing first and showing a list lets the user choose, while `AddStationDialog` and `SearchResultAdapter` reuse selection UI. Validation and duplicate checks live in `CollectionHelper.addStation` so every entry path shares them. Saving happens synchronously before the image download starts, so list state is durable even if the favicon fails.

## Steps

1. Manifest VIEW and SEND filters route HTTP playlists, content files, and shared text to `MainActivity` at `app/src/main/AndroidManifest.xml:54-198`.
2. `MainFragment.handleStartIntent` dispatches VIEW and SEND on resume at `app/src/main/java/org/y20k/transistor/MainFragment.kt:551-559`; SEND validates playlist extension at `app/src/main/java/org/y20k/transistor/MainFragment.kt:563-589`.
3. `addStationFromIntent` clears action, parses HTTP URL or content URI on IO, and shows `AddStationDialog` or invalid toast at `app/src/main/java/org/y20k/transistor/MainFragment.kt:605-629`.
4. `CollectionHelper.createStationsFromUrl` detects M3U, PLS, or supported stream MIME and parses candidates at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:478-503`; content URI path at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:507-520`.
5. Direct URL input in `FindStationDialog` delegates to `DirectInputCheck` at `app/src/main/java/org/y20k/transistor/search/DirectInputCheck.kt:51-69`; results return through `onFindStationDialog` at `app/src/main/java/org/y20k/transistor/MainFragment.kt:219-235`.
6. `AddStationDialog` reports selected parsed station through `MainFragment.onAddStationDialog` at `app/src/main/java/org/y20k/transistor/dialogs/AddStationDialog.kt:75-79` and `app/src/main/java/org/y20k/transistor/MainFragment.kt:239-244`.
7. `CollectionHelper.addStation` checks validity and duplicates, appends, sorts, saves, and enqueues image download at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:159-186`; save broadcast at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:447-474`.
8. Collection observer refreshes onboarding, player views, and local M3U mirror at `app/src/main/java/org/y20k/transistor/MainFragment.kt:633-659`.

## If you change this

- **Hits:** browser and file import, direct URL add, playlist station parsing, duplicate detection, collection JSON, collection broadcasts, M3U export mirror, and image download enqueue.
- **Does not hit:** radio-browser keyword search or playback start. Do not skip content type detection before save or `Station.isValid()` rejects the station.

## Surfaces

| Surface | Role |
|---|---|
| Browser or sharing app | Sends URL, file, or text intent |
| `MainFragment` | Handles intent and direct selection callbacks |
| `AddStationDialog` and `FindStationDialog` | Confirm station selection |
| `CollectionHelper` | Validates, saves, and broadcasts |
| `DownloadHelper` | Queues favicon image download |

## See

- Objects: [Stream URL and intent import](../objects/discover-search/stream-url-import.md), [AddStationDialog](../objects/discover-search/add-station-dialog.md), [DirectInputCheck](../objects/discover-search/direct-input-check.md), [CollectionHelper](../objects/core/collection-helper.md), [Station](../objects/core/station.md)
- Source: `app/src/main/java/org/y20k/transistor/MainFragment.kt`, `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt`
