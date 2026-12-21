---
type: object
cluster: discover-search
universe: live
status: verified
title: FindStationDialog
description: Search dialog combining radio-browser keyword searches and direct stream URL checks.
entity: app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# FindStationDialog

`FindStationDialog` is the Add Station dialog that accepts keyword searches through radio-browser.info or direct URL or playlist input.

## Why this shape

Adding a station can start from a name or a stream URL. One dialog routes query text starting with `http` to `DirectInputCheck` and other non-empty text to `RadioBrowserSearch` keyword search, with a one-second debounce on live typing. Results go into `SearchResultAdapter`; tapping one selects a station and enables the Add button. The dialog uses an internal Handler for delayed queries and stops the Volley queue on cancel.

## Shape

- Class declaration and listener interfaces at `app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt:44-50`.
- Result callbacks map results to stations or show no results at `app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt:72-103`.
- `show` creates search and direct check, inflates dialog layout, binds views, sets add and cancel buttons, cancel listener, and query listener at `app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt:106-170`.
- Query setup configures result RecyclerView and keyboard hide on scroll at `app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt:174-190`.
- Submit input branches empty, direct URL, and keyword search at `app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt:194-210`.
- Live input debounces keyword query by 1000 ms and routes `htt` prefix to direct check at `app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt:214-230`.
- Add button enable, layout reset, no results, and progress indicator at `app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt:234-263`.
- Dialog layout at `app/src/main/res/layout/dialog_find_station.xml:9-58`.

Citations: `app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt:106-170`, `app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt:194-230`

## Connected to

- **owns:** query routing, debounce, dialog state, add selection.
- **owned-by:** `MainFragment.onAddNewButtonTapped` at `app/src/main/java/org/y20k/transistor/MainFragment.kt:256-259`.
- **joins:** `RadioBrowserSearch`, `DirectInputCheck`, `SearchResultAdapter`, `MainFragment`.
- **looks-like-but-is-not:** `AddStationDialog` selects among stations already parsed from an intent; it does not search. `Discover` page is a persistent tab, not a dialog.

## If you change this

- **Hits:** add-new flow from Saved Radios footer, direct URL validation display, keyword search debounce, and dialog cancel cleanup.
- **Does not hit:** collection save or content type detection after add; those happen in `MainFragment.onFindStationDialog`.

## Surfaces

| Surface | Role |
|---|---|
| User | Types name or URL, selects result, adds station |
| `RadioBrowserSearch` | Keyword search backend |
| `DirectInputCheck` | Direct URL and playlist parsing |
| `SearchResultAdapter` | Displays result list |

## See

- Source: `app/src/main/java/org/y20k/transistor/dialogs/FindStationDialog.kt`
- Doc: `app/src/main/res/layout/dialog_find_station.xml`
