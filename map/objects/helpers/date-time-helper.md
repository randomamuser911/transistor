---
type: object
cluster: helpers
universe: live
status: verified
title: DateTimeHelper
description: RFC 2822 date formatting and parsing plus millisecond to mm:ss display helper.
entity: app/src/main/java/org/y20k/transistor/helpers/DateTimeHelper.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# DateTimeHelper

`DateTimeHelper` formats and parses RFC 2822 date strings for preferences and converts sleep timer milliseconds into minutes and seconds.

## Why this shape

Collection modification dates are compared across broadcasts and stored in preferences as strings. A fixed English RFC 2822 pattern keeps those strings parseable regardless of device locale, with fallback patterns for older values missing seconds or zone. Sleep timer remaining time uses a simple mm:ss formatter. The class uses a shared `SimpleDateFormat` for the primary parser; callers run it on small values only.

## Shape

- Pattern and formatter fields at `app/src/main/java/org/y20k/transistor/helpers/DateTimeHelper.kt:33-34`.
- `convertFromRfc2822` parses primary pattern, falls back to alternative patterns, and returns default date on failure at `app/src/main/java/org/y20k/transistor/helpers/DateTimeHelper.kt:38-49`.
- `convertToRfc2822` formats date in English locale at `app/src/main/java/org/y20k/transistor/helpers/DateTimeHelper.kt:53-56`.
- `convertToMinutesAndSeconds` returns padded mm:ss and optional minus sign at `app/src/main/java/org/y20k/transistor/helpers/DateTimeHelper.kt:60-70`.
- Alternative parsing tries no-seconds pattern and no-zone pattern at `app/src/main/java/org/y20k/transistor/helpers/DateTimeHelper.kt:74-89`.
- Used by collection timestamp preferences at `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:97-108` and `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:133-144`; used for sleep timer display at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:349-358`.

Citations: `app/src/main/java/org/y20k/transistor/helpers/DateTimeHelper.kt:33-89`, `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:97-108`, `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:349-358`

## Connected to

- **owns:** RFC 2822 conversion and mm:ss formatting.
- **owned-by:** `PreferencesHelper`, `MainActivityLayoutHolder`.
- **joins:** `Keys.DEFAULT_DATE` and `Keys.DEFAULT_RFC2822_DATE`, sleep timer UI, collection date broadcasts.
- **looks-like-but-is-not:** Gson collection JSON uses pattern `M/d/yy hh:mm a` in `FileHelper`, not this helper. Station dates in JSON and preference dates use different formats.

## If you change this

- **Hits:** collection modification date comparison, last update timestamp, sleep timer remaining text, and parsing of older stored dates.
- **Does not hit:** Gson collection JSON date serialization. Do not change the primary pattern without accepting existing stored strings.

## Surfaces

| Surface | Role |
|---|---|
| `PreferencesHelper` | Formats and parses collection and update dates |
| `MainActivityLayoutHolder` | Formats sleep timer remaining time |
| `CollectionHelper` | Compares collection modification dates through parsed values |

## See

- Source: `app/src/main/java/org/y20k/transistor/helpers/DateTimeHelper.kt`
- Doc: `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt`
