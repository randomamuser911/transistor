---
type: object
cluster: collection-ui
universe: live
status: verified
title: CollectionAdapter
description: RecyclerView adapter for station cards and add-new footer with favorites filtering and edit mode.
entity: app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# CollectionAdapter

`CollectionAdapter` renders station cards plus an add-new footer for the Saved Radios list and a starred-only filtered list for Favorites.

## Why this shape

Both list pages share one adapter class with a `favoritesOnly` filter and an internal `displayIndices` map from adapter positions back to collection positions. Keeping that map consistent before RecyclerView notifications prevents index mismatches during delete and reorder operations. The adapter observes the collection view model, edits names and stream URLs inline when enabled, exposes long-press edit mode, swipe and key deletion and starring, and inline home screen shortcuts.

## Shape

- Class declaration and listener interface at `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:71` and `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:89-95`.
- Favorites filter and display index mapping at `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:99-156`.
- Attaches to RecyclerView, observes view model, and registers preference listener at `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:160-175`.
- Creates add-new and station view holders at `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:178-254`.
- Edit views, stream content detection tag, save, home screen shortcut, and image change at `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:282-456`.
- Play, star, card tap, long press edit, directional key actions at `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:361-421`.
- Remove station rebuilds display indices before notify at `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:513-531`; star toggle at `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:543-565`; save edit at `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:569-602`.
- DiffUtil callback compares station fields and image sizes at `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:716-752`.

Citations: `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:99-156`, `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:513-602`, `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:716-752`

## Connected to

- **owns:** station card binding, display filtering, inline edit controls, item removal, star toggle, and diff updates.
- **owned-by:** `MainFragment`, which creates one adapter per station page.
- **joins:** `CollectionViewModel`, `CollectionHelper`, `Station`, `YesNoDialog`, `ShortcutHelper`, `UpdateHelper`.
- **looks-like-but-is-not:** `CollectionHelper` owns collection CRUD and sorting semantics; adapter persists through it. `DiscoverAdapter` renders remote search results and is unrelated.

## If you change this

- **Hits:** Saved Radios and Favorites lists, swipe-to-delete states, star sorting, inline edit save, card image loading, home screen shortcut entry, and collection diff animation.
- **Does not hit:** persisted JSON format directly, discover rows, or playback service. Always update `displayIndices` before notifying item changes, because adapter positions differ from collection indices on Favorites.

## Surfaces

| Surface | Role |
|---|---|
| RecyclerView pages | Displays station cards and footer |
| `MainFragment` | Supplies callbacks and dialogs |
| `CollectionViewModel` | Feeds new collection snapshots |
| `CollectionHelper` | Saves adapter mutations |

## See

- Source: `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt`
- Doc: `app/src/main/res/layout/card_station.xml`
