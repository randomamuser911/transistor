---
type: object
cluster: collection-ui
universe: live
status: verified
title: MainFragment
description: Primary screen hosting three list pages, collection observation, intents, image picking, and dialogs.
entity: app/src/main/java/org/y20k/transistor/MainFragment.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# MainFragment

`MainFragment` is the start destination hosting the Discover, Favorites, and Saved Radios pages and wiring collection, search, dialog, and intent callbacks.

## Why this shape

One fragment owns the three pre-built pages and both station adapters so the pager, tabs, onboarding overlay, and collection observer stay synchronized. `CollectionViewModel` delivers library changes; the fragment updates onboarding, writes the local M3U mirror, and refreshes player views. Dialog and adapter callbacks return to this fragment, which delegates playback to the activity and persistence to `CollectionHelper`. Browser and share intents are handled on resume and cleared to prevent duplicate handling.

## Shape

- Declares listeners for find, add, adapter, yes-no, radio-browser, and discover at `app/src/main/java/org/y20k/transistor/MainFragment.kt:80-86`.
- `onCreate` sets back callback, transitions, view model, and two `CollectionAdapter` instances at `app/src/main/java/org/y20k/transistor/MainFragment.kt:108-133`.
- `initializeViews` binds adapters, swipe helpers, card swipe guard, pager, tabs, favorite empty browse button, discover, and last page at `app/src/main/java/org/y20k/transistor/MainFragment.kt:312-363`.
- Swipe helpers and card touch guard are at `app/src/main/java/org/y20k/transistor/MainFragment.kt:367-413`.
- Discover setup, loading, results filtering, add, and preview at `app/src/main/java/org/y20k/transistor/MainFragment.kt:417-502`; tab view updates at `app/src/main/java/org/y20k/transistor/MainFragment.kt:506-521`.
- Intent handling for view and send, including URL and content URIs, at `app/src/main/java/org/y20k/transistor/MainFragment.kt:551-629`.
- Collection observer updates onboarding, M3U backup, tab views, and player views at `app/src/main/java/org/y20k/transistor/MainFragment.kt:633-659`.
- Navigation arguments trigger collection update, image update, or restore at `app/src/main/java/org/y20k/transistor/MainFragment.kt:663-690`.

## Connected to

- **owns:** pager pages, tabs, discover state, collection observer, intent import entry, restore prompt.
- **owned-by:** navigation start destination at `app/src/main/res/navigation/nav_graph_main.xml:10-21`.
- **joins:** `CollectionViewModel`, `CollectionAdapter`, `DiscoverAdapter`, `FindStationDialog`, `AddStationDialog`, `BackupHelper`, `UpdateHelper`, `BaseMainActivity`.
- **looks-like-but-is-not:** `BaseMainActivity` owns the controller and playback buttons; `MainFragment` only forwards play taps and updates player views. `CollectionAdapter` owns item cards and edit mode.

## If you change this

- **Hits:** start screen behavior, all list callbacks, browser and share import, discover loading and preview row state, restore confirmation, image picker flow, and local M3U mirror generation.
- **Does not hit:** playback service internals or settings screen preferences. Changing intent handling requires checking manifest filters as well.

## Surfaces

| Surface | Role |
|---|---|
| User | Browses, edits, adds, stars, and deletes stations |
| `CollectionViewModel` | Emits collection updates |
| `CollectionAdapter` and `DiscoverAdapter` | Emit row and card callbacks |
| Browser, file shares, and shortcuts | Open the activity with intents |

## Outside consumers

- Manifest intent filters route browser M3U/PLS links, shared text, and files into this fragment (`app/src/main/AndroidManifest.xml:54-198`, `app/src/main/java/org/y20k/transistor/MainFragment.kt:551-601`).

## See

- Source: `app/src/main/java/org/y20k/transistor/MainFragment.kt`
- Doc: `app/src/main/res/layout/fragment_main.xml`
