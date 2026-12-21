---
type: object
cluster: collection-ui
universe: live
status: verified
title: SettingsFragment
description: Preference screen for theme, playback behavior, maintenance, backup and restore, M3U export, editing flags, and statistics.
entity: app/src/main/java/org/y20k/transistor/SettingsFragment.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# SettingsFragment
`SettingsFragment` builds the preference screen programmatically and handles theme, dynamic colors, editing flags, maintenance actions, local network permission, backup, restore, M3U export, and listening statistics.

## Why this shape

Preferences are constructed in code so keys, icons, visibility, and listeners stay next to `Keys` constants and `PreferencesHelper` methods. Theme and dynamic color changes navigate back to the player destination after applying or recreating the activity. Maintenance actions use SAF document pickers rather than broad storage permissions. Restore either directly calls `BackupHelper.restore` when the library is empty or navigates to `MainFragment` with an argument so the user can confirm replacement. The screen also implements list drag callbacks used by the player transparency effect.

## Shape

- Extends `PreferenceFragmentCompat` and declares drag listener at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:74-89`.
- View creation sets transitions, toolbar, drag listener, and insets at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:93-110`.
- Builds theme, dynamic colors, transparency, tap anywhere, update images, M3U export, backup, restore, buffer, local streams, editing, listening stats, and version preferences at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:122-368`.
- Theme and dynamic color change listeners navigate to player destination at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:137-164`.
- Local network permission launcher, state check, summary, and app info link at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:415-444`.
- M3U save result copies via `FileHelper` at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:448-463`; backup result calls `BackupHelper.backup` at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:467-477`; restore picker navigates with argument at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:481-493`.
- Pickers create M3U, backup zip, and open restore at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:523-553` and `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:605-618`.
- Listening statistics dialog at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:557-601`; drag listener and insets at `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:622-658`.

## Connected to

- **owns:** preference screen construction, write-side preference keys, maintenance action launchers.
- **owned-by:** navigation graph settings destination at `app/src/main/res/navigation/nav_graph_main.xml:24-28`.
- **joins:** `PreferencesHelper`, `AppThemeHelper`, `BackupHelper`, `FileHelper`, `NetworkHelper`, `UpdateHelper` via navigation args.
- **looks-like-but-is-not:** `MainFragment` applies update and restore arguments; settings only starts them. Preferences are not part of `BackupHelper` zip.

## If you change this

- **Hits:** settings UI and stored preference changes, theme recreation, backup and restore entry, M3U export picker, local network permission flow, listening stats dialog, and app version copy.
- **Does not hit:** collection JSON or playback service directly. New preference keys must also be added in `Keys`, `PreferencesHelper`, and any listener.

## Surfaces

| Surface | Role |
|---|---|
| User | Changes preferences and starts maintenance actions |
| `PreferencesHelper` | Stores values read by app components |
| Android SAF pickers | Return backup, restore, and export URIs |
| Navigation controller | Returns to player or forwards restore argument |

## Outside consumers

- Android Storage Access Framework pickers create M3U and backup files and open restore archives (`app/src/main/java/org/y20k/transistor/SettingsFragment.kt:522-552`, `app/src/main/java/org/y20k/transistor/SettingsFragment.kt:604-618`).
- Android permission system handles `ACCESS_LOCAL_NETWORK` requests (`app/src/main/java/org/y20k/transistor/SettingsFragment.kt:415-437`).

## See

- Source: `app/src/main/java/org/y20k/transistor/SettingsFragment.kt`
- Doc: `app/src/main/res/navigation/nav_graph_main.xml`
