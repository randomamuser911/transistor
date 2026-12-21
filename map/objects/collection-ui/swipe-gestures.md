---
type: object
cluster: collection-ui
universe: live
status: verified
title: Station swipe gestures
description: Swipe left to delete and swipe right to star on both station lists, with pager conflict guard.
entity: app/src/main/java/org/y20k/transistor/MainFragment.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# Station swipe gestures

Station swipe gestures attach delete-left and star-right `ItemTouchHelper` callbacks to both Saved Radios and Favorites lists and guard cards from pager interception.

## Why this shape

The two station lists share behavior: swipe left asks to remove, swipe right toggles favorite, and directional keys mirror the actions for keyboard or remote users. Callbacks resolve adapter positions to original collection positions because the Favorites list is filtered. A touch listener disallows parent ViewPager2 interception for drags starting on station cards, so card swipes win there while page swipes work elsewhere. Removing a station rebuilds display indices before notifying to avoid RecyclerView inconsistency crashes.

## Shape

- Delete swipe callback and star swipe callback draw colored backgrounds and icons at `app/src/main/java/org/y20k/transistor/helpers/UiHelper.kt:232-293` and `app/src/main/java/org/y20k/transistor/helpers/UiHelper.kt:303-364`.
- `MainFragment.attachSwipeHelpers` ignores `NO_POSITION`, remembers the swiped adapter, shows delete confirmation, or toggles star at `app/src/main/java/org/y20k/transistor/MainFragment.kt:367-390`.
- Card swipe guard disallows parent intercept on station cards at `app/src/main/java/org/y20k/transistor/MainFragment.kt:394-413`.
- Adapter position translation helpers at `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:126-156`; swipe reset state at `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:150-156`.
- Delete confirmation result removes station, stops playback if needed, or resets swipe at `app/src/main/java/org/y20k/transistor/MainFragment.kt:277-296`.
- Remove rebuilds indices and notifies at `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:513-531`; star toggles sort and saves at `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:543-565`.
- Directional key handling invokes the same star and delete paths at `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:406-420`.

Citations: `app/src/main/java/org/y20k/transistor/MainFragment.kt:367-413`, `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt:513-565`, `app/src/main/java/org/y20k/transistor/helpers/UiHelper.kt:232-364`

## Connected to

- **owns:** card swipe direction behavior, pager touch conflict guard, delete confirmation and swipe reset wiring.
- **owned-by:** `MainFragment`, attached to each `RecyclerView` in `initializeViews`.
- **joins:** `CollectionAdapter`, `UiHelper`, `YesNoDialog`, `BaseMainActivity.stopPlaybackIfPlaying`, `ViewPager2`.
- **looks-like-but-is-not:** sheet swipe gestures live in `PlayerSheetGestureFrameLayout`. Swipe gestures do not reorder items; the adapter handles sorting after star toggle.

## If you change this

- **Hits:** swipe-to-delete and swipe-to-star on both lists, keyboard delete and star actions, page swipe behavior over cards, and playback stop on deleting the active station.
- **Does not hit:** long-press edit mode or collection JSON schema. Avoid notifying adapter positions using collection indices when favorites filtering is active.

## Surfaces

| Surface | Role |
|---|---|
| User | Swipes or uses direction keys on station cards |
| `MainFragment` | Attaches helpers and handles confirmation |
| `CollectionAdapter` | Performs removal, star toggle, and index mapping |
| `ViewPager2` | Yields card drags to item touch helpers |

## See

- Source: `app/src/main/java/org/y20k/transistor/MainFragment.kt`
- Doc: `app/src/main/java/org/y20k/transistor/collection/CollectionAdapter.kt`
