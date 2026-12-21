---
type: process
status: verified
title: Search radio-browser
description: Find Station keyword query debounces to radio-browser.info, renders result rows, and adds a selected station.
verified_at: 2026-12-21
verified_ref: fa6eaf00
consumes: [../objects/discover-search/find-station-dialog.md, ../objects/discover-search/radio-browser-search.md, ../objects/discover-search/radio-browser-result.md, ../objects/discover-search/search-result-adapter.md, ../objects/collection-ui/main-fragment.md, ../objects/core/collection-helper.md]
produces: [../objects/core/station.md, ../objects/core/collection-storage.md]
---

# search-radio-browser

A keyword typed into Find Station becomes a debounced radio-browser.info query, results appear as selectable rows, and a chosen row is converted and saved as a station.

## Input → Movement → Output

Input is a non-URL query string typed or submitted in `FindStationDialog`. Movement debounces live typing, builds a radio-browser.info keyword search URL, parses the JSON array into `RadioBrowserResult` rows, converts selection to a `Station`, and adds it through the fragment. Output is a selected station row, then a saved collection entry with detected content type and queued artwork download.

## Why this shape

The directory is remote and can rate-limit, so live typing waits one second and only sends the latest query. A single client handles keyword search while another path in `MainFragment` handles Discover tags and `UpdateHelper` handles UUID refresh. Results are converted from API rows to station candidates in the dialog; content type detection is deferred until add so the UI thread stays free.

## Steps

1. `FindStationDialog.show` creates `RadioBrowserSearch` and binds query listeners at `app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt:106-155`.
2. Live query changes wait 1000 ms and send only if query is unchanged at `app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt:214-230`; submit sends keyword search or routes URLs at `app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt:194-210`.
3. `RadioBrowserSearch` selects the saved API host and updates mirror in background at `app/src/main/java/org/y20k/transistor/search/RadioBrowserSearch.kt:62-66`; keyword URL is built at `app/src/main/java/org/y20k/transistor/search/RadioBrowserSearch.kt:76-86`.
4. Volley request adds User-Agent and retry policy at `app/src/main/java/org/y20k/transistor/search/RadioBrowserSearch.kt:89-113`.
5. Response listener parses JSON array into `RadioBrowserResult` at `app/src/main/java/org/y20k/transistor/search/RadioBrowserSearch.kt:125-152`.
6. Dialog maps results to `Station`, loads `SearchResultAdapter`, or shows no results at `app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt:82-103`; tapping a result enables Add at `app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt:72-78`.
7. Add button calls fragment at `app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt:130-133`; fragment detects missing content type on IO and adds station at `app/src/main/java/org/y20k/transistor/MainFragment.kt:219-235`.
8. `RadioBrowserResult.toStation` maps API fields at `app/src/main/java/org/y20k/transistor/search/RadioBrowserResult.kt:42-61`; `CollectionHelper.addStation` saves and queues image at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:159-186`.

## If you change this

- **Hits:** Find Station search UI, debounce timing, radio-browser endpoint params and headers, result parsing, station add from search, and artwork queue.
- **Does not hit:** Discover tag feed or direct URL parsing. Cancel or outside click stops the Volley queue, so changing queue ownership affects dialog cleanup.

## Surfaces

| Surface | Role |
|---|---|
| User | Types query, waits for results, selects station |
| `FindStationDialog` | Debounces and routes query, displays results |
| `RadioBrowserSearch` | Calls radio-browser.info API |
| `SearchResultAdapter` | Lists results with codec and bitrate |
| `CollectionHelper` | Saves chosen station |

## See

- Objects: [FindStationDialog](../objects/discover-search/find-station-dialog.md), [RadioBrowserSearch](../objects/discover-search/radio-browser-search.md), [RadioBrowserResult](../objects/discover-search/radio-browser-result.md), [SearchResultAdapter](../objects/discover-search/search-result-adapter.md)
- Source: `app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt`, `app/src/main/java/org/y20k/transistor/search/RadioBrowserSearch.kt`
