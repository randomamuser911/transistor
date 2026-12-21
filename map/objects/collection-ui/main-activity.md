---
type: object
cluster: collection-ui
universe: live
status: verified
title: MainActivity and BaseMainActivity
description: Single activity host for player fragment, settings, controller connection, and playback controls.
entity: app/src/main/java/org/y20k/transistor/MainActivity.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# MainActivity and BaseMainActivity

`MainActivity` is a one-line subclass; `BaseMainActivity` hosts the navigation graph, connects the MediaController, and owns the mini player and sheet controls.

## Why this shape

One activity with two fragments keeps the player controller and full screen sheet alive across player and settings destinations. `BaseMainActivity` connects to `PlayerService` in `onStart` and releases in `onStop`, updates views from controller callbacks, and handles shortcuts and preview state. A single activity also simplifies edge-to-edge insets and back handling, where back closes the sheet before popping navigation.

## Shape

- `MainActivity` extends `BaseMainActivity` at `app/src/main/java/org/y20k/transistor/MainActivity.kt:20`.
- `BaseMainActivity` declaration at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:66`; create, housekeeping, layout holder, .nomedia, callbacks, controls at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:84-127`.
- Controller connects with session token to `PlayerService` at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:212-235`; released at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:218-221`.
- Play tap handles preview toggle, stop, loading cancel, and station play at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:287-320`; stop if playing at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:324-328`.
- Preview play, stop, and current preview URI at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:331-353`; random station at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:357-368`.
- Shortcut start intents handle last station, station UUID, and stream URI at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:411-440`.
- Player listener drives button animation, buffering, player visibility, and preview title at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:462-528`.
- Layout root includes navigation host, mini player, download indicator, and sheet at `app/src/main/res/layout/activity_main.xml:1-47`.

Citations: `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:84-127`, `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:287-353`, `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:462-528`

## Connected to

- **owns:** activity lifecycle, media controller, player state, preview state, sheet buttons, start intents, back handling.
- **owned-by:** manifest launcher and intent filters at `app/src/main/AndroidManifest.xml:37-209`.
- **joins:** `MainActivityLayoutHolder`, `MainFragment`, `SettingsFragment`, `PlayerService`, `PreferencesHelper`, `AppThemeHelper`.
- **looks-like-but-is-not:** `MainFragment` owns the station list and collection observer; the activity does not. `PlayerService` runs independently after the activity stops.

## If you change this

- **Hits:** controller connection timing, all play and preview button paths, sleep timer polling, shortcut launch behavior, back behavior, theme listener, and horizontal navigation transitions.
- **Does not hit:** collection JSON schema, discover search requests, or station card editing. Changing controller lifecycle affects playback UI after rotation or backgrounding.

## Surfaces

| Surface | Role |
|---|---|
| User | Controls playback, previews, sheet, and navigation |
| `PlayerService` | Connected by MediaController session token |
| `MainFragment` and `SettingsFragment` | Hosted in navigation container |
| `MainActivityLayoutHolder` | Holds all activity-level views |

## See

- Source: `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt`
- Doc: `app/src/main/res/layout/activity_main.xml`
