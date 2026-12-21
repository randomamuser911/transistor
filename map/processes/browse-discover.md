---
type: process
status: verified
title: Browse Discover and preview
description: Discover tab loads popular or genre stations, adds a result, or previews its stream without saving.
verified_at: 2026-12-21
verified_ref: fa6eaf00
consumes: [../objects/discover-search/discover-adapter.md, ../objects/discover-search/radio-browser-search.md, ../objects/collection-ui/main-fragment.md, ../objects/collection-ui/main-activity.md, ../objects/player/media-controller-ext.md, ../objects/player/player-service.md, ../objects/core/collection-helper.md]
produces: [../objects/core/station.md, ../objects/core/collection.md]
---

# browse-discover

The Discover page lists popular or genre-filtered radio-browser stations, lets a row be added to the collection, and plays an unsaved preview stream through the player service.

## Input → Movement → Output

Input is selecting the Discover page, choosing a genre chip, tapping a result row, or tapping a row preview button. Movement requests radio-browser by tag sorted by click count with hidden broken and limit 100, filters resolved online results, and renders rows. Output is a rendered Discover list, an added station or toast, or preview audio that is not saved and does not overwrite last played station position.

## Why this shape

Discover reuses the same radio-browser client with `SEARCH_TYPE_BY_TAG` while keeping its own adapter and preview state. Results are filtered client side for non-empty resolved URL and lastcheckok. Adding reuses the Find Station add path including content type detection and duplicate check. Preview playback sends a custom controller command with a single preview MediaItem whose media id is the stream URI, so the UI and service can distinguish previews from collection stations.

## Steps

1. `MainFragment.initializeViews` sets up tabs, registers page change callback, initializes Discover, and restores saved page at `app/src/main/java/org/y20k/transistor/MainFragment.kt:326-362`.
2. `initializeDiscover` creates `DiscoverAdapter`, builds one chip per `Keys.DISCOVER_GENRES`, saves selected genre, and reloads on check at `app/src/main/java/org/y20k/transistor/MainFragment.kt:417-439`.
3. `updateTabViews` loads Discover on first visibility of page zero at `app/src/main/java/org/y20k/transistor/MainFragment.kt:506-521`; `loadDiscoverResults` maps Popular to empty tag and requests tag search at `app/src/main/java/org/y20k/transistor/MainFragment.kt:443-450`.
4. `RadioBrowserSearch` builds tag search URL with click order, hidebroken, limit 100 at `app/src/main/java/org/y20k/transistor/search/RadioBrowserSearch.kt:78-83`.
5. `onRadioBrowserSearchResults` filters resolved and online rows and updates adapter and progress at `app/src/main/java/org/y20k/transistor/MainFragment.kt:462-470`; error shows retry text at `app/src/main/java/org/y20k/transistor/MainFragment.kt:474-478`.
6. `DiscoverAdapter` binds row text, add or check icon, preview play or stop icon, and listeners at `app/src/main/java/org/y20k/transistor/search/DiscoverAdapter.kt:84-115`.
7. Row tap skips duplicates, toasts, and calls Find Station add path at `app/src/main/java/org/y20k/transistor/MainFragment.kt:482-488`.
8. Preview tap toggles through activity at `app/src/main/java/org/y20k/transistor/MainFragment.kt:492-502`; activity sends `playStreamDirectly` at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:331-338`, and service handles `CMD_PLAY_STREAM` with preview item at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:507-518` and `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:378-398`.
9. Service listener skips position persistence for previews whose station position lookup returns minus one at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:851-858`.

## If you change this

- **Hits:** Discover tab loading, genre chips, row add and check state, preview play and stop, preview title in player views, and only collection station playback position persistence.
- **Does not hit:** saved collection sorting or listener stats keys for previews; preview stream URIs can appear as stats map keys. Changing result filter affects Discover only, not Find Station search.

## Surfaces

| Surface | Role |
|---|---|
| Discover page | Shows chips, results, progress, error |
| `MainFragment` | Loads results and routes add and preview |
| `BaseMainActivity` and `PlayerService` | Play and stop preview stream |
| `DiscoverAdapter` | Renders rows and emits taps |

## See

- Objects: [DiscoverAdapter](../objects/discover-search/discover-adapter.md), [RadioBrowserSearch](../objects/discover-search/radio-browser-search.md), [MainFragment](../objects/collection-ui/main-fragment.md), [PlayerService](../objects/player/player-service.md)
- Source: `app/src/main/java/org/y20k/transistor/MainFragment.kt`, `app/src/main/java/org/y20k/transistor/search/DiscoverAdapter.kt`
