---
type: object
cluster: helpers
universe: live
status: verified
title: NetworkHelper
description: Connectivity checks, content type probing, playlist download, and radio-browser mirror selection.
entity: app/src/main/java/org/y20k/transistor/helpers/NetworkHelper.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# NetworkHelper

`NetworkHelper` provides connectivity type checks, HTTP content type probing, small playlist downloads, and radio-browser mirror resolution.

## Why this shape

Station import must know whether a URL is a stream, M3U playlist, or PLS playlist before creating a station, and HTTP servers often return `application/octet-stream` or generic types. `detectContentType` opens an HttpURLConnection with the app User-Agent, parses header type and charset, follows up to five redirects, and falls back to extension from Content-Disposition when type is octet-stream. Playlist download caps lines and length to avoid huge malicious files. Radio-browser host selection resolves the all hosts name and falls back to a default mirror.

## Shape

- Connectivity checks for wifi, cellular, VPN, and active network at `app/src/main/java/org/y20k/transistor/helpers/NetworkHelper.kt:47-99`.
- `ContentType` data class at `app/src/main/java/org/y20k/transistor/helpers/NetworkHelper.kt:43`.
- `detectContentType` parses header, handles octet-stream with Content-Disposition, disconnects at `app/src/main/java/org/y20k/transistor/helpers/NetworkHelper.kt:103-135`.
- `downloadPlaylist` adds app User-Agent, takes up to 100 lines, and trims each line to 2000 characters at `app/src/main/java/org/y20k/transistor/helpers/NetworkHelper.kt:139-152`.
- `getRadioBrowserServer` picks a random resolved address, falls back to default, saves preference at `app/src/main/java/org/y20k/transistor/helpers/NetworkHelper.kt:164-177`.
- `createConnection` sets User-Agent, optional browser User-Agent list, checks status, follows up to five redirects at `app/src/main/java/org/y20k/transistor/helpers/NetworkHelper.kt:181-219`.
- `WEB_BROWSER_USER_AGENT_REQUIRED` is empty on purpose at `app/src/main/java/org/y20k/transistor/Keys.kt:227-231`.

## Connected to

- **owns:** HTTP content probing, bounded playlist fetch, connectivity checks, radio-browser mirror DNS lookup.
- **owned-by:** `CollectionHelper`, `CollectionAdapter` stream edit validation, `MainFragment` add detection, `UpdateHelper`, `RadioBrowserSearch`, `SettingsFragment`.
- **joins:** `FileHelper.getContentTypeFromExtension`, `Keys`, `PreferencesHelper`, Android ConnectivityManager.
- **looks-like-but-is-not:** `RadioBrowserSearch` uses Volley for directory APIs; `DownloadHelper` uses DownloadManager for files. `NetworkHelper` uses direct HttpURLConnection and URL connections.

## If you change this

- **Hits:** station add content type detection, direct URL and playlist import, edited stream URL save button validation, radio-browser mirror rotation, and network precondition checks.
- **Does not hit:** audio stream playback headers, which are configured in `BasePlayerService.customMediaSourceFactory`. Also does not hit DownloadManager queue rules.

## Surfaces

| Surface | Role |
|---|---|
| `CollectionHelper` and dialogs | Call content probing and playlist download |
| `RadioBrowserSearch` | Gets mirror address |
| `MainFragment` and `UpdateHelper` | Detect content type for added or refreshed stations |
| Android ConnectivityManager | Reports active transport |

## Outside consumers

- Remote HTTP and HTTPS servers receive content probes and playlist downloads with app User-Agent (`app/src/main/java/org/y20k/transistor/helpers/NetworkHelper.kt:103-152`).
- Android DNS resolves `all.api.radio-browser.info` for mirror selection (`app/src/main/java/org/y20k/transistor/helpers/NetworkHelper.kt:164-177`).

## See

- Source: `app/src/main/java/org/y20k/transistor/helpers/NetworkHelper.kt`
- Doc: `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt`
