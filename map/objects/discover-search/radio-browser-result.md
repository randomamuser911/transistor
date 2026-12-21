---
type: object
cluster: discover-search
universe: live
status: verified
title: RadioBrowserResult
description: Gson model of one radio-browser.info station row with conversion into Station.
entity: app/src/main/java/org/y20k/transistor/search/RadioBrowserResult.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# RadioBrowserResult

`RadioBrowserResult` is the parsed radio-browser.info station row and the conversion into a local `Station`.

## Why this shape

The API returns many fields, but Transistor needs identity, resolved stream URL, homepage, favicon, tags, votes, online check, codec, and bitrate. Gson maps the JSON array directly into this data class. `toStation()` sets the resolved URL as the stream, stores the original URL as the remote station location, starts content type as unsupported, and carries radio-browser UUIDs so later collection updates can match the station back to the directory. The file keeps a field reference comment documenting the API shape.

## Shape

- `data class RadioBrowserResult` at `app/src/main/java/org/y20k/transistor/search/RadioBrowserResult.kt:26-39`.
- Required exposed fields include change UUID, station UUID, name, url, resolved URL, homepage, favicon, codec, bitrate at `app/src/main/java/org/y20k/transistor/search/RadioBrowserResult.kt:26-39`.
- Optional fields default tags, country code, language, votes, and lastcheckok at `app/src/main/java/org/y20k/transistor/search/RadioBrowserResult.kt:33-37`.
- `toStation()` maps resolved URL to stream URI, favicon to remote image, url to remote station location, and radio-browser ids at `app/src/main/java/org/y20k/transistor/search/RadioBrowserResult.kt:42-61`.
- API field documentation is embedded in a trailing block comment at `app/src/main/java/org/y20k/transistor/search/RadioBrowserResult.kt:66-94`.
- Gson parsing uses `M/d/yy hh:mm a` at `app/src/main/java/org/y20k/transistor/search/RadioBrowserSearch.kt:125-130`; result filtering and add flow in `MainFragment` at `app/src/main/java/org/y20k/transistor/MainFragment.kt:462-488`.

Citations: `app/src/main/java/org/y20k/transistor/search/RadioBrowserResult.kt:26-61`, `app/src/main/java/org/y20k/transistor/search/RadioBrowserResult.kt:66-94`

## Connected to

- **owns:** radio-browser row fields and conversion to Station.
- **owned-by:** `RadioBrowserSearch` response parsing and `CollectionHelper.createRadioBrowserResult`.
- **joins:** `Station`, `RadioBrowserSearch`, `FindStationDialog`, `DiscoverAdapter`, `MainFragment`.
- **looks-like-but-is-not:** `Station` is the durable collection record; this is the remote API row. `Station.remoteStationLocation` retains the original `url`, not `url_resolved`.

## If you change this

- **Hits:** search and discover result parsing, station add conversion, refresh matching by radio-browser UUID, codec and bitrate display, and favicon download.
- **Does not hit:** station playback after save or collection schema except mapped fields. Adding required constructor fields requires defaults or Gson will fail on missing JSON properties.

## Surfaces

| Surface | Role |
|---|---|
| `RadioBrowserSearch` | Parses JSON array into results |
| `FindStationDialog` | Displays and converts selected result |
| `DiscoverAdapter` | Renders name, country, codec, bitrate, votes |
| `UpdateHelper` | Converts refresh result to Station |

## Outside consumers

- Field layout matches the radio-browser.info JSON API documented inline (`app/src/main/java/org/y20k/transistor/search/RadioBrowserResult.kt:66-94`).

## See

- Source: `app/src/main/java/org/y20k/transistor/search/RadioBrowserResult.kt`
- Doc: `app/src/main/java/org/y20k/transistor/search/RadioBrowserSearch.kt`
