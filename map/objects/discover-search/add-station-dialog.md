---
type: object
cluster: discover-search
universe: live
status: verified
title: AddStationDialog
description: Selection dialog for stations parsed from a browser link, shared text, or local playlist.
entity: app/src/main/java/org/y20k/transistor/dialogs/AddStationDialog.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# AddStationDialog

`AddStationDialog` presents stations parsed from an incoming URL or file intent so the user can pick one to add.

## Why this shape

Playlist URLs and files can contain multiple stations. Intent import parses them on IO and then shows this dialog rather than adding silently. It reuses `SearchResultAdapter`, disables Add until a row is chosen, and reports the selected station through `AddStationDialogListener` to `MainFragment`, which detects content type if needed and saves through `CollectionHelper`.

## Shape

- Class declaration and listener at `app/src/main/java/org/y20k/transistor/dialogs/AddStationDialog.kt:32-38`.
- Selection callback stores station and enables Add at `app/src/main/java/org/y20k/transistor/dialogs/AddStationDialog.kt:52-56`.
- `show` inflates `dialog_add_station`, configures RecyclerView, add and cancel buttons, and dialog at `app/src/main/java/org/y20k/transistor/dialogs/AddStationDialog.kt:60-96`.
- RecyclerView setup uses `SearchResultAdapter` with supplied station list at `app/src/main/java/org/y20k/transistor/dialogs/AddStationDialog.kt:100-110`.
- Add button enable helper at `app/src/main/java/org/y20k/transistor/dialogs/AddStationDialog.kt:114-116`.
- Layout declares result list at `app/src/main/res/layout/dialog_add_station.xml:9-21`.
- Shown by `MainFragment.addStationFromIntent` at `app/src/main/java/org/y20k/transistor/MainFragment.kt:620-627`; selection handled by `MainFragment.onAddStationDialog` at `app/src/main/java/org/y20k/transistor/MainFragment.kt:239-244`.

Citations: `app/src/main/java/org/y20k/transistor/dialogs/AddStationDialog.kt:32-116`, `app/src/main/java/org/y20k/transistor/MainFragment.kt:605-629`

## Connected to

- **owns:** parsed-station selection dialog UI.
- **owned-by:** `MainFragment.addStationFromIntent`.
- **joins:** `SearchResultAdapter`, `Station`, `CollectionHelper.addStation`.
- **looks-like-but-is-not:** `FindStationDialog` searches the network and direct URLs; this dialog never performs network search, though URL parsing already happened before opening.

## If you change this

- **Hits:** browser link, shared text, and local playlist import confirmation flow, plus dialog selection UI.
- **Does not hit:** keyword search or parsing logic, which live in `CollectionHelper` and `MainFragment`.

## Surfaces

| Surface | Role |
|---|---|
| `MainFragment` | Opens dialog with parsed station list |
| User | Selects a parsed station and confirms |
| `SearchResultAdapter` | Displays candidate rows |

## See

- Source: `app/src/main/java/org/y20k/transistor/dialogs/AddStationDialog.kt`
- Doc: `app/src/main/res/layout/dialog_add_station.xml`
