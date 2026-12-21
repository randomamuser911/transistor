---
type: object
cluster: collection-ui
universe: live
status: verified
title: MainFragmentLayoutHolder
description: Inflates the three pager pages, binds lists and discover views, onboarding overlay, and edge-to-edge padding.
entity: app/src/main/java/org/y20k/transistor/ui/MainFragmentLayoutHolder.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# MainFragmentLayoutHolder

`MainFragmentLayoutHolder` wraps `fragment_main.xml`, inflates the three page layouts once, holds list and discover view references, and applies edge-to-edge insets.

## Why this shape

`MainFragment` pre-builds pages for the static pager adapter, so a holder owns inflation and view lookup instead of ViewBinding. It exposes a drag listener interface consumed by `MainActivityLayoutHolder` to fade the mini player during list scrolling. The onboarding overlay is included in the fragment layout and toggled based on collection size and stored first-run state. Insets pad tabs and all three lists so the mini player does not cover the last row.

## Shape

- Declares `StationListDragListener` at `app/src/main/java/org/y20k/transistor/ui/MainFragmentLayoutHolder.kt:53-55`.
- Holds tabs, pager, three page views, discover views, favorites views, saved list, and managers at `app/src/main/java/org/y20k/transistor/ui/MainFragmentLayoutHolder.kt:60-83`.
- Inflates `element_discover` and two `page_station_list` pages and finds IDs at `app/src/main/java/org/y20k/transistor/ui/MainFragmentLayoutHolder.kt:86-121`.
- Adds scroll listeners on saved and favorites lists forwarding drag state at `app/src/main/java/org/y20k/transistor/ui/MainFragmentLayoutHolder.kt:123-131`.
- Onboarding toggles visible only when collection is empty and stored collection size is not positive at `app/src/main/java/org/y20k/transistor/ui/MainFragmentLayoutHolder.kt:144-152`.
- Edge-to-edge applies system bars and display cutout to tabs, all three lists, and onboarding margins at `app/src/main/java/org/y20k/transistor/ui/MainFragmentLayoutHolder.kt:156-193`.
- Custom layout manager supports predictive animations at `app/src/main/java/org/y20k/transistor/ui/MainFragmentLayoutHolder.kt:199-203`.

Citations: `app/src/main/java/org/y20k/transistor/ui/MainFragmentLayoutHolder.kt:60-135`, `app/src/main/java/org/y20k/transistor/ui/MainFragmentLayoutHolder.kt:144-193`

## Connected to

- **owns:** page inflation, list managers, onboarding visibility, insets for main fragment.
- **owned-by:** `MainFragment`, created in `onCreateView`.
- **joins:** `MainFragment`, `CollectionAdapter`, `DiscoverAdapter`, `MainActivityLayoutHolder`, `PreferencesHelper`.
- **looks-like-but-is-not:** `MainActivityLayoutHolder` holds the activity-level player card and sheet, not list pages. `CustomLayoutManager` is a predictive animation tweak, not separate state.

## If you change this

- **Hits:** pager page views, list padding and insets, onboarding overlay dimensions, tab padding, scroll-triggered player transparency, and layout lookups used by `MainFragment`.
- **Does not hit:** collection model or discover network calls. Changing layout IDs requires matching `fragment_main.xml`, `element_discover.xml`, and `page_station_list.xml`.

## Surfaces

| Surface | Role |
|---|---|
| `MainFragment` | Uses holder references for adapters and listeners |
| `MainActivityLayoutHolder` | Receives list drag state through listener |
| User | Sees tabs, lists, onboarding, and edge-to-edge layout |

## See

- Source: `app/src/main/java/org/y20k/transistor/ui/MainFragmentLayoutHolder.kt`
- Doc: `app/src/main/res/layout/fragment_main.xml`
