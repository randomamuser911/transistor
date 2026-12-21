---
type: process
status: verified
title: Switch theme
description: Theme or dynamic color choice persists, applies AppCompat night mode or Material colors, and refreshes the activity.
verified_at: 2026-12-21
verified_ref: fa6eaf00
consumes: [../objects/helpers/app-theme-helper.md, ../objects/helpers/preferences-helper.md, ../objects/collection-ui/settings-screen.md, ../objects/collection-ui/main-activity.md, ../objects/core/transistor-app.md, ../objects/ops/resources-locales.md]
produces: [../objects/helpers/preferences-helper.md, ../objects/helpers/app-theme-helper.md]
---

# switch-theme

A theme or dynamic color selection in Settings persists, applies night mode or Material dynamic colors, and returns to the player screen with updated resources.

## Input → Movement → Output

Input is a theme list selection or dynamic colors switch change in Settings. Movement writes the preference, notifies registered preference listeners or recreates the activity, and calls `AppThemeHelper` to set `AppCompatDelegate` night mode or apply dynamic color overlays. Output is updated shared preference state, recreated or restyled screens, and navigation back to the player destination.

## Why this shape

Startup and runtime share one theme helper and one preference key. `SettingsFragment` theme listener navigates to the player destination after selection, while the activity preference listener applies night mode and lets AppCompat recreate views. Dynamic colors also require activity recreation because theme overlays are applied at activity creation. Base and night palettes live in resource XML, and the selected state is read again on process start by `Transistor`.

## Steps

1. `SettingsFragment` constructs the theme list with values follow system, light, dark and change listener at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:129-146`.
2. Dynamic colors switch is visible when supported, saves the preference, reapplies dynamic colors, recreates activity, and navigates to player at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:149-164`.
3. Preference change listener in `BaseMainActivity` reacts to theme selection by calling `AppThemeHelper.setTheme` at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:184-199`.
4. `AppThemeHelper.setTheme` maps dark, light, and follow-system states to `AppCompatDelegate.setDefaultNightMode` and logs at `app/src/main/java/org/y20k/transistor/helpers/AppThemeHelper.kt:40-69`.
5. `AppThemeHelper.setupDynamicColors` reads the preference, builds `DynamicColorsOptions`, sets theme overlay or fallback, and applies to activities at `app/src/main/java/org/y20k/transistor/helpers/AppThemeHelper.kt:90-108`.
6. `Transistor.onCreate` initializes preferences, applies dynamic colors, and sets stored theme on process start at `app/src/main/java/org/y20k/transistor/Transistor.kt:34-44`.
7. `PreferencesHelper` stores theme selection and dynamic colors flag at `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:374-376` and `app/src/main/java/org/y20k/transistor/helpers/PreferencesHelper.kt:406-416`.

## If you change this

- **Hits:** all screen colors and typography through theme attributes, light and dark resource selection, Material You availability, and activity recreation after dynamic colors.
- **Does not hit:** status bar inset layout or player behavior. Changing keys requires matching `Keys.STATE_THEME_*` values and theme resource variants.

## Surfaces

| Surface | Role |
|---|---|
| Settings screen | Changes stored theme and dynamic color preferences |
| `BaseMainActivity` | Applies theme changes from preference listener |
| `Transistor` | Applies initial theme at process start |
| `themes.xml` and color resources | Supply light, dark, and Material You rendering |

## See

- Objects: [AppThemeHelper](../objects/helpers/app-theme-helper.md), [PreferencesHelper](../objects/helpers/preferences-helper.md), [SettingsFragment](../objects/collection-ui/settings-screen.md), [Transistor application](../objects/core/transistor-app.md)
- Source: `app/src/main/java/org/y20k/transistor/helpers/AppThemeHelper.kt`, `app/src/main/java/org/y20k/transistor/SettingsFragment.kt`
