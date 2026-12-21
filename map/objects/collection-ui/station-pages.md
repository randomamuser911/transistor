---
type: object
cluster: collection-ui
universe: live
status: verified
title: Station pages and tabs
description: ViewPager2 with Discover, Favorites, and Saved Radios pages, tab labels, saved page, and tab order migration.
entity: app/src/main/java/org/y20k/transistor/MainFragment.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# Station pages and tabs

The main screen is a three-page `ViewPager2` synchronized with a `TabLayout`: Discover, Favorites, and Saved Radios.

## Why this shape

Tabs with horizontal swipe give one-tap access to discovery, favorites, and the full list while keeping one fragment and one collection observer. Pages are inflated once in `MainFragmentLayoutHolder` and handed to a static inner adapter, with offscreen limit two so all pages stay alive. The page index persists in preferences with a one-time migration from the old order where stations were 0 and discover was 2. Station cards claim horizontal drags via a touch guard so card swipe gestures beat the pager.

## Shape

- Page constants and Discover genres at `app/src/main/java/org/y20k/transistor/Keys.kt:112-121`.
- `MainFragmentLayoutHolder` inflates discover, favorites, and saved pages once and binds shared list layouts at `app/src/main/java/org/y20k/transistor/ui/MainFragmentLayoutHolder.kt:63-121`.
- Pager adapter returns the three pre-built page views and reports item count three at `app/src/main/java/org/y20k/transistor/MainFragment.kt:696-722`.
- `initializeViews` sets pager adapter, offscreen limit, tab mediator, saved page preference, and page change callback at `app/src/main/java/org/y20k/transistor/MainFragment.kt:326-362`.
- Page order migration is one-time at `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:310-330`.
- Tab visibility and favorites empty state update at `app/src/main/java/org/y20k/transistor/MainFragment.kt:506-521`; favorites empty layout at `app/src/main/res/layout/element_favorites_empty.xml:1-57`.
- Layout XML declares the tab layout and ViewPager2 at `app/src/main/res/layout/fragment_main.xml:10-59`; shared list page at `app/src/main/res/layout/page_station_list.xml:1-25`.
- "Saved Radios" English label and old key name at `app/src/main/res/values/strings.xml:152-158`.

Citations: `app/src/main/java/org/y20k/transistor/MainFragment.kt:326-362`, `app/src/main/java/org/y20k/transistor/ui/MainFragmentLayoutHolder.kt:63-121`, `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:310-330`

## Connected to

- **owns:** page order, tab labels and icons, saved page index, pager-to-tab synchronization, favorites empty state.
- **owned-by:** `MainFragment`; pages are inflated by `MainFragmentLayoutHolder`.
- **joins:** `CollectionAdapter`, `DiscoverAdapter`, `PreferencesHelper`, `Keys`, `MainActivityLayoutHolder`.
- **looks-like-but-is-not:** `StationPagesAdapter` is an inner helper for static views, not a data adapter. `tab_station_list` is still the resource key for Saved Radios.

## If you change this

- **Hits:** start page after update, swiping between lists, tab labels and icons, favorites empty state, and card swipe priority.
- **Does not hit:** collection data or discover requests. Changing page order requires migrating `PREF_STATION_LIST_TAB` again, otherwise existing users land on the wrong page.

## Surfaces

| Surface | Role |
|---|---|
| User | Switches tabs or swipes pages |
| `MainFragment` | Binds tabs, pager, and page callbacks |
| `MainFragmentLayoutHolder` | Holds the three inflated page views |
| `PreferencesHelper` | Persists selected page and performs migration |

## See

- Source: `app/src/main/java/org/y20k/transistor/MainFragment.kt`
- Doc: `app/src/main/res/layout/fragment_main.xml`
