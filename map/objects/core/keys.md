---
type: object
cluster: core
universe: live
status: verified
title: Keys
description: Central object of intent actions, preferences, mime types, filenames, page orders, and defaults.
entity: app/src/main/java/org/y20k/transistor/Keys.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# Keys

`Keys` is the single constants object shared across preferences, intents, MediaController commands, file names, MIME groups, page order, and Discover genres.

## Why this shape

The app has no dependency injection and many stringly typed boundaries: shared preference keys, custom session commands, local broadcasts, MIME arrays, and folder names. Keeping them in one object makes callers compile against named constants. Two values drift from the tree: `LOCATION_DEFAULT_STATION_IMAGE` names a drawable `ic_default_station_image_24dp` that does not exist (the resource is `ic_default_station_image_64dp`), and `WEB_BROWSER_USER_AGENT_REQUIRED` is intentionally empty.

## Shape

- Object starts at `app/src/main/java/org/y20k/transistor/Keys.kt:23`; application name, collection format version, timers, notification id and channel at `app/src/main/java/org/y20k/transistor/Keys.kt:25-44`.
- Action strings and extras at `app/src/main/java/org/y20k/transistor/Keys.kt:46-64`; custom MediaController commands at `app/src/main/java/org/y20k/transistor/Keys.kt:73-81`.
- Preference keys at `app/src/main/java/org/y20k/transistor/Keys.kt:83-126`; page constants and Discover genres at `app/src/main/java/org/y20k/transistor/Keys.kt:112-121`.
- MIME groups at `app/src/main/java/org/y20k/transistor/Keys.kt:180-200`; folders and file names at `app/src/main/java/org/y20k/transistor/Keys.kt:202-217`.
- Radio-browser hosts at `app/src/main/java/org/y20k/transistor/Keys.kt:220-222`; user agent builds from `BuildConfig.VERSION_NAME` at `app/src/main/java/org/y20k/transistor/Keys.kt:224-231`.
- Default station image URI at `app/src/main/java/org/y20k/transistor/Keys.kt:233-235`; default date and theme state strings at `app/src/main/java/org/y20k/transistor/Keys.kt:244-260`.

Citations: `app/src/main/java/org/y20k/transistor/Keys.kt:23-44`, `app/src/main/java/org/y20k/transistor/Keys.kt:112-126`, `app/src/main/java/org/y20k/transistor/Keys.kt:180-231`

## Connected to

- **owns:** constant names and default values used by nearly every class.
- **owned-by:** none; Kotlin object.
- **joins:** `PreferencesHelper`, `CollectionHelper`, `BasePlayerService`, `BaseMainActivity`, `MainFragment`, `RadioBrowserSearch`, `SettingsFragment`.
- **looks-like-but-is-not:** Android `R.id` resources are separate. `Keys.PAGE_*` order is mirrored by hand in `MainFragment` and string resources, not generated from XML.

## If you change this

- **Hits:** preference persistence compatibility, custom session command names, notification channel identity, collection file naming, playlist MIME detection, intent handling, and page order migration.
- **Does not hit:** resource XML definitions themselves, such as `locales_config.xml`, layouts, or drawables. Changing a string key here requires matching the resource or preference call sites.

## Surfaces

| Surface | Role |
|---|---|
| All app classes | Read constants |
| `PreferencesHelper` | Reads and writes shared preference keys |
| `BaseMainActivity` and `MainFragment` | Read page order, intents, dialog result types |
| `BasePlayerService` | Reads notification, session commands, timers |

## Outside consumers

- Installed app package `org.y20k.transistor` and debug `org.y20k.transistor.debug` inherit constants such as the default image URI and channel id at `app/src/main/java/org/y20k/transistor/Keys.kt:44` and `app/src/main/java/org/y20k/transistor/Keys.kt:234`.
- radio-browser.info hosts are referenced at `app/src/main/java/org/y20k/transistor/Keys.kt:221-222`.

## See

- Source: `app/src/main/java/org/y20k/transistor/Keys.kt`
