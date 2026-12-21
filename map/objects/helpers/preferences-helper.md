---
type: object
cluster: helpers
universe: live
status: verified
title: PreferencesHelper
description: Static access layer over default SharedPreferences for player state, theme, tabs, downloads, equalizer, metadata, and statistics.
entity: app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# PreferencesHelper

`PreferencesHelper` is the typed read and write layer over the app's default shared preferences for small flags, player state snapshots, and JSON-encoded lists and maps.

## Why this shape

The app has no DI and many classes need the same preference singleton. `Transistor.onCreate` calls `initPreferences` once at process start. Each feature gets named load and save functions instead of raw key strings, with `Keys` holding key names. Collections stay out of preferences and use JSON files; preferences hold transient UI state, player position, metadata history, listening stats, equalizer bands, download ids, and radio-browser mirror address.

## Shape

- Initializes static `sharedPreferences` from default preferences at `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:34-40`.
- Radio-browser mirror address, debug log, update dates, collection size, active downloads at `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:46-160`.
- Player state load and save, current station position and id, metadata history at `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:163-230`.
- Listening statistics map with Gson and exception guard at `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:233-258`.
- Equalizer enabled and band levels at `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:261-299`.
- Station list tab save and one-time order migration at `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:302-330`; Discover genre at `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:333-344`.
- Listener registration, housekeeping flag, theme, edit flags, dynamic colors, transparency, buffer multiplier, mobile download at `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:347-452`.

Citations: `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:34-40`, `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:163-230`, `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:302-344`

## Connected to

- **owns:** all default shared preference keys and JSON values except collection and station files.
- **owned-by:** initialized by `Transistor.onCreate`, read by nearly every UI and helper class.
- **joins:** `Keys`, `PlayerState`, `MainFragment`, `BaseMainActivity`, `BasePlayerService`, `AppThemeHelper`, `SettingsFragment`.
- **looks-like-but-is-not:** `FileHelper` persists collection JSON and images. Preference changes trigger listeners in activity, service, and adapters rather than collection broadcasts.

## If you change this

- **Hits:** player position restoration, tab migration, Discover genre, theme, edit modes, buffer multiplier, equalizer state, statistics, download tracking, and metadata history.
- **Does not hit:** `collection.json` data or image files. Renaming or deleting a key breaks upgrades unless a migration reads the old value, as the tab order migration does.

## Surfaces

| Surface | Role |
|---|---|
| `BaseMainActivity` and `SettingsFragment` | Write preferences and listen for changes |
| `BasePlayerService` | Reads and writes playback, sleep, stats, and history |
| `MainFragment` and `MainActivityLayoutHolder` | Read tab, genre, metadata, and transparency values |
| `RadioBrowserSearch` | Reads and updates API mirror address |

## See

- Source: `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt`
- Doc: `app/src/main/java/org/y20k/transistor/Keys.kt`
