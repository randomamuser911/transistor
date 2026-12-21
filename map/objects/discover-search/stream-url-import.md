---
type: object
cluster: discover-search
universe: live
status: verified
title: Stream URL and intent import
description: Manifest intent filters and MainFragment handlers that turn browser links, shared text, and playlist files into stations.
entity: app/src/main/AndroidManifest.xml
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# Stream URL and intent import
Stream URL import is the manifest intent surface plus `MainFragment` handling that parses incoming HTTP links, shared text, and local playlist URIs into candidate stations.

## Why this shape

Transistor has no built-in station directory browser in upstream design, so it reacts when a user opens an M3U, PLS, or HLS link in a browser, shares text containing a playlist URL, or sends a local playlist file. The manifest declares HTTP and HTTPS VIEW filters for playlist extensions and MIME types, content VIEW filters for local files, and SEND text/plain. The fragment handles intents on resume, clears the action to avoid duplicates, parses on IO, and opens `AddStationDialog` when stations are found.

## Shape

- Manifest permissions and application declarations at `app/src/main/AndroidManifest.xml:5-26`.
- HTTP and HTTPS VIEW filters for playlist extensions and MIME types at `app/src/main/AndroidManifest.xml:54-136`.
- Content URI VIEW filters for playlist and HLS MIME types at `app/src/main/AndroidManifest.xml:138-192`.
- SEND text/plain filter at `app/src/main/AndroidManifest.xml:194-198`.
- `MainFragment.handleStartIntent` routes VIEW and SEND at `app/src/main/java/org/y20k/transistor/MainFragment.kt:551-559`; SEND checks playlist extensions at `app/src/main/java/org/y20k/transistor/MainFragment.kt:563-589`.
- VIEW and shared add path parse URLs or content URIs on IO and show Add dialog at `app/src/main/java/org/y20k/transistor/MainFragment.kt:593-629`.
- `CollectionHelper.createStationsFromUrl` and content URI parser at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:478-520`.
- Content detection and playlist download at `app/src/main/java/org/y20k/transistor/helpers/NetworkHelper.kt:103-152`; MIME arrays at `app/src/main/java/org/y20k/transistor/Keys.kt:192-200`.

## Connected to

- **owns:** intent filter declarations, action clearing, URL vs content URI branching, Add dialog launch.
- **owned-by:** manifest and `MainFragment`.
- **joins:** `AddStationDialog`, `CollectionHelper`, `NetworkHelper`, `DirectInputCheck`.
- **looks-like-but-is-not:** `FindStationDialog` handles typed URLs only inside the dialog. Intent import is separate and requires an explicit intent from another app.

## If you change this

- **Hits:** browser and file-manager handoff, shared text import, current action clearing, and MIME or extension matching.
- **Does not hit:** in-app search or station playback. Adding a new extension to SEND checks also requires a manifest filter if browsers should route it.

## Surfaces

| Surface | Role |
|---|---|
| Browsers and other apps | Send VIEW or SEND intents |
| `MainFragment` | Handles intents and parses payload |
| `AddStationDialog` | Lets user select parsed station |
| `CollectionHelper` | Converts URL or content URI to stations |

## Outside consumers

- Android browser and file-provider intent dispatch lands on exported `MainActivity` (`app/src/main/AndroidManifest.xml:37-198`).
- Android network stack fetches remote playlists and probes content types (`app/src/main/java/org/y20k/transistor/helpers/NetworkHelper.kt:103-152`).

## See

- Source: `app/src/main/AndroidManifest.xml`
- Doc: `app/src/main/java/org/y20k/transistor/MainFragment.kt`
