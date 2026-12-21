---
type: object
cluster: ops
universe: live
status: verified
title: Resources and locales
description: Layouts, drawables, strings, themes, and locale directories with filtered locale config.
entity: app/src/main/res/values/strings.xml
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# Resources and locales

Resources and locales are the `app/src/main/res` tree: 19 layouts, drawables, themes and colors, English strings, 47 locale string folders, and the filtered locale list synced with build config and manifest.

## Why this shape

The fork uses XML layouts and Material 3 expressive dark-first palettes with generated night colors. Runtime translations arrive from upstream and Weblate, so many locale folders exist, while `localeFilters` and `locales_config.xml` list 42 locales synced by hand and declared in the manifest. Some locale folders are excluded by the filter (`br`, `kab`, `pa`, `th`, `tok`, `zh-rTW`), and base `values/` supplies English without a `values-en` directory. Two layouts are unreferenced leftovers, and one Keys URI references a missing drawable name.

## Shape

- Base strings include settings, dialogs, notifications, tabs, Discover, onboarding, and shortcuts at `app/src/main/res/values/strings.xml:1-181`; tab labels at `app/src/main/res/values/strings.xml:152-158`.
- Base and night color palettes at `app/src/main/res/values/colors.xml:5-20` and `app/src/main/res/values-night/colors.xml:5-20`; themes at `app/src/main/res/values/themes.xml:12-93`; v35 and night variants at `app/src/main/res/values-v35/themes.xml:5-12` and `app/src/main/res/values-night/themes.xml:5-30`.
- Build filters list 42 locales at `app/build.gradle.kts:22-26`; locale config lists the same 42 at `app/src/main/res/xml/locales_config.xml:3-46`; manifest links it at `app/src/main/AndroidManifest.xml:24`.
- Locale folders include translations not in filters such as `values-br`, `values-kab`, `values-pa`, `values-th`, `values-tok`, `values-zh-rTW` under `app/src/main/res/`.
- Debug strings define English debug label at `app/src/debug/res/values/strings.xml:6-8`.
- Unused layouts `activity_main_cast_context_error.xml` and `dialog_rename_station.xml` have no code or layout references; leftover Cast string at `app/src/main/res/values/strings.xml:179-180`.
- Keys default image URI references `ic_default_station_image_24dp` while drawable is `ic_default_station_image_64dp` at `app/src/main/java/org/y20k/transistor/Keys.kt:233-235`.

## Connected to

- **owns:** all runtime UI strings, colors, themes, layouts, drawables, and locale selection filters.
- **owned-by:** Android resource merger and manifest locale config.
- **joins:** `AppThemeHelper`, `build-config`, `android-manifest`, `fdroid-metadata`, `settings-screen`.
- **looks-like-but-is-not:** `metadata/` holds F-Droid store assets, not runtime resources. `values.xml` overrides Media3 notification drawable names at `app/src/main/res/values/values.xml:3-5`.

## If you change this

- **Hits:** UI text and layout rendering, theme colors, tab labels, onboarding, localization, APK resources, and settings descriptions.
- **Does not hit:** logic in Kotlin classes except ID lookups. Adding a locale requires syncing `localeFilters`, `locales_config.xml`, and the `values-*` folder together.

## Surfaces

| Surface | Role |
|---|---|
| Android runtime | Resolves strings, layouts, drawables, themes by locale and night mode |
| Manifest locale config | Exposes per-app language choices |
| Weblate translations | Upstream translation source referenced by `CONTRIBUTE.md:5` |

## Outside consumers

- Weblate project `hosted.weblate.org/projects/transistor/strings/` manages translations (`CONTRIBUTE.md:5`).
- Android package resource tables embed these resources into installed APKs.

## See

- Source: `app/src/main/res/values/strings.xml`
- Doc: `app/src/main/res/xml/locales_config.xml`
