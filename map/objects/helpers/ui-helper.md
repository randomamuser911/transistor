---
type: object
cluster: helpers
universe: live
status: verified
title: UiHelper
description: Shared UI helpers for density, palette colors, default artwork, adaptive square icons, keyboard, and swipe callbacks.
entity: app/src/main/java/org/y20k/transistor/helpers/UiHelper.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# UiHelper

`UiHelper` gathers shared UI utilities used by adapters, layout holders, shortcuts, and image saving, plus the two abstract swipe callbacks for station cards.

## Why this shape

Several screens need the same density conversion, Margins, keyboard hiding, default station artwork bytes, and palette extraction. Palette extraction overrides Glide to a small centered bitmap and returns vibrant or muted swatch color with a neutral fallback. Swipe callbacks enforce disabled movement on the add-new footer and draw colored backgrounds and icons for delete and star directions, with Material and appcompat attributes chosen deliberately.

## Shape

- Density scaling, margins in dp and percent at `app/src/main/java/org/y20k/transistor/helpers/UiHelper.kt:56-82`.
- `getMainColor` loads small bitmap with Glide, extracts Palette vibrant or muted color, fallback gray at `app/src/main/java/org/y20k/transistor/helpers/UiHelper.kt:86-124`.
- Snackbar, status bar height, keyboard hide at `app/src/main/java/org/y20k/transistor/helpers/UiHelper.kt:128-159`.
- Default station image as PNG byte array and square adaptive icon composition with transformation matrix at `app/src/main/java/org/y20k/transistor/helpers/UiHelper.kt:163-224`.
- Delete swipe callback uses Material `colorErrorContainer`, disables add-new footer, draws delete icon at `app/src/main/java/org/y20k/transistor/helpers/UiHelper.kt:232-293`.
- Star swipe callback uses appcompat `colorPrimary`, disables add-new footer, draws star icon at `app/src/main/java/org/y20k/transistor/helpers/UiHelper.kt:303-364`.
- Called for palette colors in `CollectionHelper` and `DownloadHelper` image save, default artwork in `CollectionHelper.buildMediaItem`, and square icons in `ShortcutHelper`.

Citations: `app/src/main/java/org/y20k/transistor/helpers/UiHelper.kt:56-124`, `app/src/main/java/org/y20k/transistor/helpers/UiHelper.kt:163-224`, `app/src/main/java/org/y20k/transistor/helpers/UiHelper.kt:232-364`

## Connected to

- **owns:** palette extraction, default artwork bytes, adaptive icon bitmap composition, swipe callback drawing, shared view helpers.
- **owned-by:** `CollectionHelper`, `DownloadHelper`, `ShortcutHelper`, `MainFragment`, `CollectionAdapter`, `BasePlayerService`.
- **joins:** `Keys`, `ImageHelper`, `Station.imageColor`, `MaterialColors`, `Palette`.
- **looks-like-but-is-not:** `ImageHelper` owns blur and sampling; `MainActivityLayoutHolder` owns sheet backdrop layering. Swipe callbacks are abstract classes whose `onSwiped` behavior is supplied by `MainFragment`.

## If you change this

- **Hits:** station image colors, default fallback artwork in player and notification, shortcut icons, card swipe drawing, sheet and list margins, and keyboard behavior.
- **Does not hit:** theme selection or color resource palettes. Do not switch the two MaterialColors attribute lookups between appcompat and Material without checking resource compilation.

## Surfaces

| Surface | Role |
|---|---|
| `CollectionHelper` and `DownloadHelper` | Extract image palette color |
| `BasePlayerService` and `CollectionHelper` | Generate default artwork bytes |
| `ShortcutHelper` | Builds square shortcut icons |
| `MainFragment` and `UiHelper` | Draw and handle station swipe callbacks |

## See

- Source: `app/src/main/java/org/y20k/transistor/helpers/UiHelper.kt`
- Doc: `app/src/main/java/org/y20k/transistor/helpers/ImageHelper.kt`
