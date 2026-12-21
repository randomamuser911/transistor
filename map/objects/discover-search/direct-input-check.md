---
type: object
cluster: discover-search
universe: live
status: verified
title: DirectInputCheck
description: Validates a typed stream or playlist URL and returns parsed stations on the main thread.
entity: app/src/main/java/org/y20k/transistor/search/DirectInputCheck.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# DirectInputCheck

`DirectInputCheck` validates direct URL input in the Find Station dialog, parses playlists or stream addresses on IO, and reports stations back on the main thread.

## Why this shape

Direct URL input can be a single stream or an M3U or PLS playlist. The check uses Android `URLUtil.isValidUrl`, then calls `CollectionHelper.createStationsFromUrl` on a coroutine IO dispatcher because content type detection and playlist download perform network calls. It remembers the last checked address to avoid adding the same single stream twice on consecutive keystrokes. Empty results show the invalid station toast through the caller path.

## Shape

- Class declaration and listener interface at `app/src/main/java/org/y20k/transistor/search/DirectInputCheck.kt:33-39`.
- Tracks `lastCheckedAddress` at `app/src/main/java/org/y20k/transistor/search/DirectInputCheck.kt:46-47`.
- `checkStationAddress` requires a valid URL, launches IO parse, updates last checked address, and returns list or toast on main at `app/src/main/java/org/y20k/transistor/search/DirectInputCheck.kt:51-69`.
- URL branch calls `CollectionHelper.createStationsFromUrl(query, lastCheckedAddress)` at `app/src/main/java/org/y20k/transistor/search/DirectInputCheck.kt:56`.
- Parsing accepts M3U, PLS, or supported stream content types at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:478-503`.
- Dialog routes `http` and `htt` input to the check at `app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt:201-203` and `app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt:216-218`.

Citations: `app/src/main/java/org/y20k/transistor/search/DirectInputCheck.kt:33-69`, `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:478-503`

## Connected to

- **owns:** URL validity check, background parse launch, last checked address memory.
- **owned-by:** `FindStationDialog`.
- **joins:** `CollectionHelper.createStationsFromUrl`, `NetworkHelper.detectContentType`, `AddStationDialog` indirectly via search result list.
- **looks-like-but-is-not:** `RadioBrowserSearch` searches the directory by keyword or UUID. `NetworkHelper.detectContentType` is only one step used by parsing.

## If you change this

- **Hits:** direct URL input in Find Station, playlist URL expansion, and invalid station feedback.
- **Does not hit:** keyword search or collection save. This class returns `Station` objects; the dialog still requires the user to tap Add.

## Surfaces

| Surface | Role |
|---|---|
| `FindStationDialog` | Passes typed query and receives station list |
| `CollectionHelper` | Parses URL into station list |
| Android toast | Shows invalid station message from parsing path |

## See

- Source: `app/src/main/java/org/y20k/transistor/search/DirectInputCheck.kt`
- Doc: `app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt`
