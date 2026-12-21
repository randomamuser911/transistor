---
type: object
cluster: helpers
universe: live
status: verified
title: AppThemeHelper
description: Applies light, dark, or system night mode and optional Material dynamic colors.
entity: app/src/main/java/org/y20k/transistor/helpers/AppThemeHelper.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# AppThemeHelper

`AppThemeHelper` translates the stored theme selection into `AppCompatDelegate` night mode and applies Material dynamic color overlays when enabled.

## Why this shape

Theme state is one string preference shared by process startup and settings changes. `setTheme` maps three `Keys` states to `MODE_NIGHT_*` values and skips redundant calls. `setupDynamicColors` builds `DynamicColorsOptions` with an applied callback that restores the base `AppTheme` when dynamic colors are off, then asks Material to apply to activities if available. Base theme resources use `Theme.Material3Expressive.DayNight.NoActionBar` with generated color palettes and night overrides.

## Shape

- `setTheme` switches dark, light, follow-system modes and logs at `app/src/main/java/org/y20k/transistor/helpers/AppThemeHelper.kt:40-69`.
- `isDarkModeOn` reads configuration night mask at `app/src/main/java/org/y20k/transistor/helpers/AppThemeHelper.kt:73-76`.
- `getCurrentTheme` returns readable label for selected theme at `app/src/main/java/org/y20k/transistor/helpers/AppThemeHelper.kt:80-86`.
- `setupDynamicColors` applies callback, theme overlay, or fallback theme at `app/src/main/java/org/y20k/transistor/helpers/AppThemeHelper.kt:90-108`.
- Private status bar display methods at `app/src/main/java/org/y20k/transistor/helpers/AppThemeHelper.kt:112-122` are not called in current source.
- Startup call at `app/src/main/java/org/y20k/transistor/Transistor.kt:39-43`; preference listener call at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:186-188`; settings theme and dynamic color listeners at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:137-164`.
- Base dark-first palette in `app/src/main/res/values-night/colors.xml:5-20` and light palette at `app/src/main/res/values/colors.xml:8-20`; base theme at `app/src/main/res/values/themes.xml:12-65`.

Citations: `app/src/main/java/org/y20k/transistor/helpers/AppThemeHelper.kt:40-108`, `app/src/main/java/org/y20k/transistor/Transistor.kt:39-43`, `app/src/main/res/values/themes.xml:12-65`

## Connected to

- **owns:** night mode selection, readable current theme label, dynamic color application.
- **owned-by:** `Transistor` on startup, `BaseMainActivity` preference listener, `SettingsFragment`.
- **joins:** `PreferencesHelper`, `Keys`, `themes.xml`, `colors.xml`, `values-night`.
- **looks-like-but-is-not:** layout colors and drawables use theme attributes; editing a color resource is separate from changing the selection logic here.

## If you change this

- **Hits:** launch theme, settings theme summary, recreation after dynamic color toggle, and night and light palette rendering across every screen.
- **Does not hit:** status bar insets or edge-to-edge padding, which layout holders apply directly. Leave `android.builtInKotlin` and theme resource wiring intact when touching Material colors.

## Surfaces

| Surface | Role |
|---|---|
| `Transistor` | Applies theme and dynamic colors on process start |
| `SettingsFragment` | Changes selection and triggers activity recreation |
| `BaseMainActivity` | Applies theme changes from preference listener |
| User | Sees light, dark, or system and optional Material You colors |

## See

- Source: `app/src/main/java/org/y20k/transistor/helpers/AppThemeHelper.kt`
- Doc: `app/src/main/res/values/themes.xml`
