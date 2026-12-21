---
type: object
cluster: discover-search
universe: live
status: verified
title: SearchResultAdapter
description: Shared RecyclerView adapter for search and parsed-station result dialogs.
entity: app/src/main/java/org/y20k/transistor/search/SearchResultAdapter.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# SearchResultAdapter

`SearchResultAdapter` lists candidate stations in Find Station and Add Station dialogs, showing name, codec, bitrate, and stream URL.

## Why this shape

Both dialogs need a selectable list of `Station` candidates. Reusing one adapter means search results and parsed intent stations share selection highlighting, stable ids, and callback behavior. Tapping a row marks it selected, updates marquee selection flags, and notifies the listener so the dialog can enable its Add button.

## Shape

- Class declaration and `SearchResultAdapterListener` at `app/src/main/java/org/y20k/transistor/search/SearchResultAdapter.kt:29-42`.
- Enables stable ids and creates `element_search_result` rows at `app/src/main/java/org/y20k/transistor/search/SearchResultAdapter.kt:45-60`.
- Row id is position and item count is result list size at `app/src/main/java/org/y20k/transistor/search/SearchResultAdapter.kt:64` and `app/src/main/java/org/y20k/transistor/search/SearchResultAdapter.kt:58-60`.
- Binding displays name with codec and bitrate and stream URI, marks selection, and installs click callback at `app/src/main/java/org/y20k/transistor/search/SearchResultAdapter.kt:68-89`.
- `resetSelection` clears selection and optionally clears adapter at `app/src/main/java/org/y20k/transistor/search/SearchResultAdapter.kt:93-102`.
- Row layout declares name and URL fields at `app/src/main/res/layout/element_search_result.xml:11-40`.
- Used by Find Station and Add Station dialogs at `app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt:175` and `app/src/main/java/org/y20k/transistor/dialogs/AddStationDialog.kt:101`.

Citations: `app/src/main/java/org/y20k/transistor/search/SearchResultAdapter.kt:29-102`, `app/src/main/res/layout/element_search_result.xml:11-40`

## Connected to

- **owns:** candidate row display, selected position highlight, result list replacement reset.
- **owned-by:** `FindStationDialog` and `AddStationDialog`.
- **joins:** `Station`, `RadioBrowserResult.toStation()` output, parsed playlist stations.
- **looks-like-but-is-not:** `DiscoverAdapter` renders directory rows with preview buttons; `CollectionAdapter` renders saved collection cards. This adapter never edits or saves.

## If you change this

- **Hits:** both station-selection dialogs, selection state reset, displayed codec and bitrate, and stream URL marquee behavior.
- **Does not hit:** collection data or dialog Add button ownership. Dialogs own the selected `Station` field and enablement logic.

## Surfaces

| Surface | Role |
|---|---|
| `FindStationDialog` | Displays radio-browser or URL results |
| `AddStationDialog` | Displays stations parsed from intents |
| User | Selects candidate row |

## See

- Source: `app/src/main/java/org/y20k/transistor/search/SearchResultAdapter.kt`
- Doc: `app/src/main/res/layout/element_search_result.xml`
