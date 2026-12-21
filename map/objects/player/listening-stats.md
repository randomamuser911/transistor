---
type: object
cluster: player
universe: live
status: verified
title: Listening statistics
description: Per-station listening seconds accumulated in the service and shown in settings.
entity: app/src/main/java/org/y20k/transistor/BasePlayerService.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# Listening statistics

Listening statistics accumulate played seconds per station UUID in `BasePlayerService` and are persisted as a JSON map in shared preferences.

## Why this shape

Listening time must be tracked where playback state changes live, including across station transitions and service destruction. The service keeps a session start timestamp and station UUID, flushes every 60 seconds while playing, and flushes on pause, transition, and destroy. Settings reads the map, joins station names from the collection, sorts by duration, and offers reset.

## Shape

- Service fields hold session start and station UUID at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:118-120`; flush interval at `app/src/main/java/org/y20k/transistor/Keys.kt:135`.
- `startListeningStatsSession`, `flushListeningStatsSession`, and repeating runnable at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:321-356`.
- `onIsPlayingChanged` starts or flushes the session at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:861-866`; media item transition closes previous and starts new at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:936-943`.
- Service destroy flushes remaining time at `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:144-147`.
- Map load and save with Gson and exception guard at `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:233-258`.
- Settings dialog joins collection names, sorts, formats duration, and resets at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:557-601`.

Citations: `app/src/main/java/org/y20k/transistor/BasePlayerService.kt:321-356`, `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:557-601`

## Connected to

- **owns:** per-session timing, periodic flush, total seconds per station UUID.
- **owned-by:** `BasePlayerService`.
- **joins:** `PreferencesHelper`, `FileHelper.readCollection`, `SettingsFragment`.
- **looks-like-but-is-not:** `metadataHistory` stores now-playing strings; `Playback` progress is not a duration metric. Preview streams use their stream URI as media id, so preview time can appear under a URI key in the stats map.

## If you change this

- **Hits:** listening statistics totals and reset, periodic service work while playing, and preference JSON format.
- **Does not hit:** playback session commands or station metadata display. Do not assume stats are keyed only to collection stations, because preview media ids are stream URIs.

## Surfaces

| Surface | Role |
|---|---|
| `BasePlayerService` | Records and flushes listening seconds |
| `PreferencesHelper` | Persists map under listening stats preference |
| Settings screen | Displays totals and resets map |
| `FileHelper` | Supplies station names for statistics display |

## See

- Source: `app/src/main/java/org/y20k/transistor/BasePlayerService.kt`
- Doc: `app/src/main/java/org/y20k/transistor/SettingsFragment.kt`
