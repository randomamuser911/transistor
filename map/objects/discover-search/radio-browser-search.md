---
type: object
cluster: discover-search
status: verified
title: RadioBrowserSearch
description: Volley client for radio-browser.info station lookup by keyword, UUID, and tag.
entity: app/src/main/java/org/y20k/transistor/search/RadioBrowserSearch.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
universe: live
---

# RadioBrowserSearch

`RadioBrowserSearch` is the Volley-based HTTP client that queries radio-browser.info for station search, update by UUID, and Discover tag listings.

## Why this shape

The app has no backend; radio-browser.info exposes a public station directory. A small client wraps JSON array requests with a custom User-Agent header and long retry policy, then parses rows with Gson into `RadioBrowserResult`. The client picks a random mirror from DNS on construction and saves it to preferences as fallback, while requests use the current in-memory host. Three search types map to three endpoint shapes: by UUID, by tag for Discover, and by name keyword for Find Station.

## Shape

- Listener interface reports results or error at `app/src/main/java/org/y20k/transistor/search/RadioBrowserSearch.kt:43-49`.
- Constructor loads saved API address and starts background mirror refresh at `app/src/main/java/org/y20k/transistor/search/RadioBrowserSearch.kt:62-66`.
- `searchStation` builds request URLs for UUID, tag, and keyword at `app/src/main/java/org/y20k/transistor/search/RadioBrowserSearch.kt:70-86`.
- Request sets User-Agent header and 30000 ms timeout with retry count 30000 at `app/src/main/java/org/y20k/transistor/search/RadioBrowserSearch.kt:89-113`.
- `stopSearchRequest` stops the queue at `app/src/main/java/org/y20k/transistor/search/RadioBrowserSearch.kt:117-121`; Gson parsing at `app/src/main/java/org/y20k/transistor/search/RadioBrowserSearch.kt:125-130`.
- API mirror update resolves `all.api.radio-browser.info` or fallback `de1.api.radio-browser.info` at `app/src/main/java/org/y20k/transistor/search/RadioBrowserSearch.kt:133-138` and `app/src/main/java/org/y20k/transistor/helpers/NetworkHelper.kt:164-177`.
- Response and error listeners at `app/src/main/java/org/y20k/transistor/search/RadioBrowserSearch.kt:142-152`.

## Connected to

- **owns:** request construction, Volley queue, mirror selection, listener callbacks.
- **owned-by:** `FindStationDialog`, `MainFragment` Discover page, `UpdateHelper`.
- **joins:** `RadioBrowserResult`, `NetworkHelper`, `PreferencesHelper`, `Keys`.
- **looks-like-but-is-not:** `DirectInputCheck` handles typed stream URLs without radio-browser. `NetworkHelper.detectContentType` is a separate HttpURLConnection probe, not directory search.

## If you change this

- **Hits:** Find Station search results, Discover feed loading, station refresh in `UpdateHelper`, server mirror preference, and request headers.
- **Does not hit:** station playback or local collection data. Discover filters online results in `MainFragment`, not in this client.

## Surfaces

| Surface | Role |
|---|---|
| `FindStationDialog` | Keyword searches and stop on cancel |
| `MainFragment` | Discover tag searches and error display |
| `UpdateHelper` | UUID lookup for station refresh |
| `PreferencesHelper` | Stores selected API mirror |

## Outside consumers

- radio-browser.info API endpoints on `all.api.radio-browser.info` and `de1.api.radio-browser.info` are called over HTTPS (`app/src/main/java/org/y20k/transistor/Keys.kt:220-222`, `app/src/main/java/org/y20k/transistor/search/RadioBrowserSearch.kt:78-85`).
- Android network stack supplies DNS and HTTPS connectivity (`app/src/main/AndroidManifest.xml:7-10`).

## See

- Source: `app/src/main/java/org/y20k/transistor/search/RadioBrowserSearch.kt`
- Doc: `app/src/main/java/org/y20k/transistor/search/RadioBrowserResult.kt`
