---
type: object
cluster: helpers
universe: leftover
status: verified
title: UpdateHelper
description: Refresh orchestrator for radio-browser stations and remote playlists, with no active UI trigger.
entity: app/src/main/java/org/y20k/transistor/helpers/UpdateHelper.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# UpdateHelper

`UpdateHelper` refreshes existing stations from radio-browser.info or remote playlist URLs, but its collection update preference is commented out so the path is currently dormant.

## Why this shape

Stations added from radio-browser carry a station UUID and can be refreshed by UUID; playlist stations carry a remote location and can be re-downloaded. `UpdateHelper` coordinates those two sources, detects new stream content types, calls `CollectionHelper.updateStation`, and reports old and new positions to the adapter. Current settings only expose Update Station Images; the Update Collection preference and its dialog branch are commented out, though `MainFragment` still accepts `ARG_UPDATE_COLLECTION` if passed.

## Shape

- Class implements radio-browser listener and declares `UpdateHelperListener` at `app/src/main/java/org/y20k/transistor/helpers/UpdateHelper.kt:34-48`.
- Result callback converts first result, detects content type, updates station, reports positions, and drains pending playlist locations at `app/src/main/java/org/y20k/transistor/helpers/UpdateHelper.kt:51-80`.
- `updateCollection` saves last update date, requests radio-browser stations by UUID, queues remote playlists, and downloads when only playlists exist at `app/src/main/java/org/y20k/transistor/helpers/UpdateHelper.kt:83-105`.
- `updateStation` refreshes one station by UUID or playlist at `app/src/main/java/org/y20k/transistor/helpers/UpdateHelper.kt:108-119`; radio-browser lookup at `app/src/main/java/org/y20k/transistor/helpers/UpdateHelper.kt:123-126`.
- `MainFragment` still constructs `UpdateHelper` when `ARG_UPDATE_COLLECTION` is true at `app/src/main/java/org/y20k/transistor/MainFragment.kt:663-673`.
- Settings Update Collection preference and category entry are commented out at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:195-204` and `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:325-329`.
- Adapter refresh callback handles filtered and unfiltered list updates at `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:258-272`.

Citations: `app/src/main/java/org/y20k/transistor/helpers/UpdateHelper.kt:51-126`, `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:195-204`

## Connected to

- **owns:** refresh orchestration across radio-browser and playlist station sources.
- **owned-by:** `MainFragment` navigation arguments; no active settings trigger.
- **joins:** `RadioBrowserSearch`, `DownloadHelper`, `CollectionHelper`, `NetworkHelper`, `CollectionAdapter`, `PreferencesHelper`.
- **looks-like-but-is-not:** `DownloadHelper.updateStationImages` refreshes artwork and is live; `UpdateHelper` refreshes station metadata and is dormant. Settings Update Station Images navigates with `ARG_UPDATE_IMAGES`, not update collection.

## If you change this

- **Hits:** radio-browser station refresh, playlist station refresh, last update timestamp, and adapter position updates if reactivated.
- **Does not hit:** live image refresh or settings update images flow. Do not assume settings exposes a collection update entry until the commented preference is restored.

## Surfaces

| Surface | Role |
|---|---|
| `MainFragment` | Accepts update argument and starts refresh |
| `RadioBrowserSearch` | Supplies refreshed station rows |
| `DownloadHelper` | Re-downloads remote playlists |
| `CollectionAdapter` | Updates item positions after refresh |
| Settings screen | Update preference currently commented out |

## See

- Source: `app/src/main/java/org/y20k/transistor/helpers/UpdateHelper.kt`
- Doc: `app/src/main/java/org/y20k/transistor/SettingsFragment.kt`
