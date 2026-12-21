---
type: object
cluster: collection-ui
universe: live
status: verified
title: CollectionViewModel
description: AndroidViewModel exposing collection JSON as LiveData and reloading on collection broadcasts.
entity: app/src/main/java/org/y20k/transistor/collection/CollectionViewModel.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# CollectionViewModel

`CollectionViewModel` loads the collection from disk into `LiveData` and reloads it when a newer collection broadcast arrives.

## Why this shape

File storage has no change notifications, so `CollectionHelper` broadcasts modification dates through `LocalBroadcastManager`. The view model registers a receiver, compares broadcast dates with the loaded collection date, and re-reads JSON on IO before posting to the main thread. Both the fragment and adapters share the activity-scoped view model, giving one reload path for list UI.

## Shape

- Extends `AndroidViewModel` and exposes `MutableLiveData<Collection>` at `app/src/main/java/org/y20k/transistor/collection/CollectionViewModel.kt:40-47`.
- Stores last loaded modification date and receiver at `app/src/main/java/org/y20k/transistor/collection/CollectionViewModel.kt:48-49`.
- Initializer loads collection and registers receiver for `ACTION_COLLECTION_CHANGED` at `app/src/main/java/org/y20k/transistor/collection/CollectionViewModel.kt:53-59`; unregisters in `onCleared` at `app/src/main/java/org/y20k/transistor/collection/CollectionViewModel.kt:63-66`.
- Receiver compares incoming date and calls `loadCollection` at `app/src/main/java/org/y20k/transistor/collection/CollectionViewModel.kt:70-83`.
- `loadCollection` reads on IO through `FileHelper.readCollection`, updates date, and posts value on Main at `app/src/main/java/org/y20k/transistor/collection/CollectionViewModel.kt:87-99`.
- Broadcast sender at `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:629-635`.

Citations: `app/src/main/java/org/y20k/transistor/collection/CollectionViewModel.kt:40-99`, `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt:629-635`

## Connected to

- **owns:** loaded collection LiveData and modification date comparison.
- **owned-by:** `MainFragment` and both `CollectionAdapter` instances via `ViewModelProvider`.
- **joins:** `FileHelper.readCollection`, `CollectionHelper.sendCollectionBroadcast`, `MainFragment`, `CollectionAdapter`.
- **looks-like-but-is-not:** `Collection` is the model; `CollectionHelper` saves; this view model only reads and publishes snapshots. It does not hold pending edits.

## If you change this

- **Hits:** list refresh after add, edit, star, delete, restore, or download completion; background loading thread; and collection date comparisons.
- **Does not hit:** playback service collection reload, which has its own receiver in `BasePlayerService`. Also does not hit settings updates unless they broadcast collection change.

## Surfaces

| Surface | Role |
|---|---|
| `MainFragment` | Observes collection for player views and onboarding |
| `CollectionAdapter` | Observes collection for diff updates |
| `CollectionHelper` | Broadcasts modification dates |
| Shared preferences | Stores collection modification date read by helpers |

## See

- Source: `app/src/main/java/org/y20k/transistor/collection/CollectionViewModel.kt`
- Doc: `app/src/main/java/org/y20k/transistor/helpers/CollectionHelper.kt`
