---
type: object
cluster: core
universe: live
status: verified
title: Transistor application
description: Application subclass that initializes preferences, dynamic colors, and night mode on process start.
entity: app/src/main/java/org/y20k/transistor/Transistor.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# Transistor application

`Transistor` is the `Application` subclass that boots shared preferences, applies dynamic colors, and selects the day or night theme before any activity exists.

## Why this shape

`PreferencesHelper` keeps one static `SharedPreferences` instance, so something must initialize it before screens read values. `Transistor.onCreate` does that once, then applies the stored theme through `AppCompatDelegate` and optional Material dynamic colors process wide. No dependency injection container exists; this is the only startup hook.

## Shape

- Class declaration at `app/src/main/java/org/y20k/transistor/Transistor.kt:27`; manifest registers it as `.Transistor` at `app/src/main/AndroidManifest.xml:16-17`.
- `onCreate` calls `initPreferences()` at `app/src/main/java/org/y20k/transistor/Transistor.kt:34-37`, then `AppThemeHelper.setupDynamicColors(this)` and `AppThemeHelper.setTheme(...)` at `app/src/main/java/org/y20k/transistor/Transistor.kt:40-43`.
- Theme changes after startup are applied by the activity preference listener at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:184-189` and settings listeners at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:129-164`.
- `onTerminate` only logs and is not called on real Android devices at `app/src/main/java/org/y20k/transistor/Transistor.kt:49-52`.

Citations: `app/src/main/java/org/y20k/transistor/Transistor.kt:27-44`, `app/src/main/AndroidManifest.xml:16-17`, `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:38-40`

## Connected to

- **owns:** one-time preference initialization and process-wide theme setup.
- **owned-by:** Android framework and the manifest `android:name` attribute.
- **joins:** `PreferencesHelper`, `AppThemeHelper`, `BaseMainActivity`, `SettingsFragment`.
- **looks-like-but-is-not:** `MainActivity` and `BaseMainActivity` host screens after this class runs; they do not initialize preferences.

## If you change this

- **Hits:** every screen that reads preferences, startup theme flash, dynamic color availability, and any code that assumes `PreferencesHelper` is initialized.
- **Does not hit:** `PlayerService` creation lifecycle or collection parsing, which read files in `BasePlayerService.onCreate`. Do not assume a change here reinitializes an already running playback service.

## Surfaces

| Surface | Role |
|---|---|
| Android process | Instantiates the application class on launch |
| `PreferencesHelper` | Reads and writes the initialized default preferences |
| `AppThemeHelper` | Applies dynamic colors and night mode from stored values |
| Settings screen | Triggers later theme and dynamic color changes |

## See

- Source: `app/src/main/java/org/y20k/transistor/Transistor.kt`
