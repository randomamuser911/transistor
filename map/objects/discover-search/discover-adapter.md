---
type: object
cluster: discover-search
universe: live
status: verified
title: DiscoverAdapter
description: RecyclerView adapter for Discover station rows with add-state icon and preview play-stop button.
entity: app/src/main/java/org/y20k/transistor/search/DiscoverAdapter.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# DiscoverAdapter

`DiscoverAdapter` renders radio-browser Discover results with a popularity meta line, added-state icon, row tap to add, and preview button to play or stop.

## Why this shape

Discover rows come from the network, not the collection, so they need their own adapter. The adapter tracks a set of radio-browser station UUIDs already saved so rows can show a check instead of an add icon, and one preview stream URI so only the active row shows a stop icon. Preview state is refreshed by the fragment from the activity's real playback state, preventing stale icons after stopping playback elsewhere.

## Shape

- Class declaration and listener interface at `app/src/main/java/org/y20k/transistor/search/DiscoverAdapter.kt:33-39`.
- Holds results, added UUID set, and preview stream URI at `app/src/main/java/org/y20k/transistor/search/DiscoverAdapter.kt:43-45`.
- Setters update results, added UUIDs, and preview URI with change notifications at `app/src/main/java/org/y20k/transistor/search/DiscoverAdapter.kt:49-67`.
- Inflates `element_discover_result` rows at `app/src/main/java/org/y20k/transistor/search/DiscoverAdapter.kt:71-80`.
- Binding builds meta from country, codec, bitrate, votes and chooses add or check icon at `app/src/main/java/org/y20k/transistor/search/DiscoverAdapter.kt:84-105`.
- Preview button selects stop or play icon and emits listener callbacks at `app/src/main/java/org/y20k/transistor/search/DiscoverAdapter.kt:106-115`.
- Row layout declares name, meta, preview button, add state icon at `app/src/main/res/layout/element_discover_result.xml:13-62`.
- Fragment wires result taps, preview taps, and added UUID refresh at `app/src/main/java/org/y20k/transistor/MainFragment.kt:453-502`.

Citations: `app/src/main/java/org/y20k/transistor/search/DiscoverAdapter.kt:33-115`, `app/src/main/java/org/y20k/transistor/MainFragment.kt:453-502`

## Connected to

- **owns:** Discover row rendering, add-state icon, preview icon state.
- **owned-by:** `MainFragment` Discover page.
- **joins:** `RadioBrowserResult`, `DiscoverAdapter.DiscoverAdapterListener`, `BaseMainActivity` preview controls.
- **looks-like-but-is-not:** `CollectionAdapter` owns saved station cards and edit mode; `SearchResultAdapter` renders dialog search results without preview buttons.

## If you change this

- **Hits:** Discover list rows, row tap add behavior, preview button icons, and meta text.
- **Does not hit:** collection storage or radio-browser request query. Added-state updates come from `MainFragment.updateDiscoverAddedUuids`.

## Surfaces

| Surface | Role |
|---|---|
| Discover page RecyclerView | Displays result rows |
| `MainFragment` | Supplies results, added UUIDs, preview URI |
| User | Taps row to add or preview button to play |

## See

- Source: `app/src/main/java/org/y20k/transistor/search/DiscoverAdapter.kt`
- Doc: `app/src/main/res/layout/element_discover_result.xml`
