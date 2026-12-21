---
type: process
status: verified
title: Swipe between tabs
description: Horizontal tab or pager interaction switches Discover, Favorites, and Saved Radios and persists the page.
verified_at: 2026-12-21
verified_ref: fa6eaf00
consumes: [../objects/collection-ui/station-pages.md, ../objects/collection-ui/main-fragment.md, ../objects/collection-ui/main-fragment-layout-holder.md, ../objects/helpers/preferences-helper.md, ../objects/discover-search/discover-adapter.md, ../objects/collection-ui/collection-adapter.md, ../objects/core/keys.md]
produces: [../objects/collection-ui/station-pages.md, ../objects/helpers/preferences-helper.md]
---

# swipe-between-tabs

A user taps a tab, swipes the pager, or taps the empty favorites browse button; the ViewPager2 selects a page, tabs sync, UI state updates, and the page index is saved.

## Input → Movement → Output

Input is a tab tap, horizontal pager swipe outside station cards, initial fragment start, or favorites empty button tap. Movement maps position to Discover, Favorites, or Saved Radios, updates tab text and selected page preference, refreshes tab visibility and empty state, and loads Discover on first view. Output is the selected page, updated tab underline and empty state, persisted page index, and Discover result load when needed.

## Why this shape

The fork reordered pages to Discover, Favorites, Saved Radios and replaced fragment-based pages with pre-built views inside a static pager adapter. Keeping all three pages alive with offscreen limit two preserves scroll and adapter state. A one-time preference migration remaps old saved indexes so updates do not land on the wrong page. Card swipe gestures take priority through a parent disallow-intercept touch listener, so page swipes only start outside station cards.

## Steps

1. `MainFragment.initializeViews` binds both adapters and attaches swipe helpers and card swipe guards at `app/src/main/java/org/y20k/transistor/MainFragment.kt:312-324`.
2. Pager adapter is set with offscreen page limit two, `TabLayoutMediator` binds labels and icons, and page change callback saves the page at `app/src/main/java/org/y20k/transistor/MainFragment.kt:326-349`.
3. Favorites empty browse button sets current item to Saved Radios at `app/src/main/java/org/y20k/transistor/MainFragment.kt:351-354`.
4. Page constants map Discover zero, Favorites one, Saved two at `app/src/main/java/org/y20k/transistor/Keys.kt:112-121`; `StationPagesAdapter` returns pre-built page views for types at `app/src/main/java/org/y20k/transistor/MainFragment.kt:696-722`.
5. `MainFragmentLayoutHolder` inflates Discover and two station list pages once and binds views at `app/src/main/java/org/y20k/transistor/ui/MainFragmentLayoutHolder.kt:63-121`.
6. Initial page loads through `PreferencesHelper.loadStationListTab`, which migrates old tab order once, and coerces range at `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:302-330` and `app/src/main/java/org/y20k/transistor/MainFragment.kt:359-362`.
7. Card swipe guard disallows pager interception on station cards and releases on up or cancel at `app/src/main/java/org/y20k/transistor/MainFragment.kt:394-413`.
8. `updateTabViews` hides tabs when collection empty, shows favorites empty state, refreshes preview icon, and loads Discover on page zero at `app/src/main/java/org/y20k/transistor/MainFragment.kt:506-521`.

## If you change this

- **Hits:** start page after update, tab and page synchronization, Discover first load, favorites empty browse action, card versus page swipe priority, and saved page preference.
- **Does not hit:** collection contents or radio-browser queries except Discover load triggered on page zero. Reordering pages again requires another preference migration.

## Surfaces

| Surface | Role |
|---|---|
| User | Taps tabs, swipes pages, taps empty browse button |
| `ViewPager2` and `TabLayout` | Display and switch three pages |
| `MainFragment` | Binds mediator and updates page-dependent views |
| `PreferencesHelper` | Persists page and migrates old order |

## See

- Objects: [Station pages and tabs](../objects/collection-ui/station-pages.md), [MainFragment](../objects/collection-ui/main-fragment.md), [MainFragmentLayoutHolder](../objects/collection-ui/main-fragment-layout-holder.md), [PreferencesHelper](../objects/helpers/preferences-helper.md)
- Source: `app/src/main/java/org/y20k/transistor/MainFragment.kt`, `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt`
