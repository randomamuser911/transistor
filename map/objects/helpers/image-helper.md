---
type: object
cluster: helpers
universe: live
status: verified
title: ImageHelper
description: Downsampled bitmap decoding and fast box blur for player sheet backdrop.
entity: app/src/main/java/org/y20k/transistor/helpers/ImageHelper.kt
verified_at: 2026-12-21
verified_ref: fa6eaf00
---

# ImageHelper

`ImageHelper` decodes small station bitmaps and applies a fast box blur used as the full screen player backdrop.

## Why this shape

Blurring full resolution artwork would allocate large bitmaps and block the main thread. `decodeSampledBitmap` first reads bounds and computes a power-of-two sample size for a target width, then decodes a small bitmap. The blur runs horizontal and vertical box passes over an `IntArray` using sliding window sums. Decoded bitmaps are immutable, so `boxBlur` writes the result into a mutable copy; the project lessons record a crash when this was missed.

## Shape

- `decodeSampledBitmap` reads bounds, doubles sample size while width stays above target, and decodes at `app/src/main/java/org/y20k/transistor/helpers/ImageHelper.kt:32-48`.
- `boxBlur` copies pixels, runs horizontal and vertical passes, and allocates a mutable output when source is immutable at `app/src/main/java/org/y20k/transistor/helpers/ImageHelper.kt:52-65`.
- Horizontal box blur sliding window at `app/src/main/java/org/y20k/transistor/helpers/ImageHelper.kt:69-100`; vertical at `app/src/main/java/org/y20k/transistor/helpers/ImageHelper.kt:104-132`.
- Player sheet uses sampled decode with 48 width, radius 4, three passes, and caches backdrop by timestamp and station UUID at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:270-307`.
- Crash lesson about immutable decoded bitmaps at `tasks/lessons.md:10-11`.
- Default station image byte generation and square icon composition live in `UiHelper` rather than here at `app/src/main/java/org/y20k/transistor/helpers/UiHelper.kt:163-224`.

Citations: `app/src/main/java/org/y20k/transistor/helpers/ImageHelper.kt:32-132`, `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:270-307`

## Connected to

- **owns:** bitmap sampling and blur algorithm.
- **owned-by:** `MainActivityLayoutHolder.setPlayerSheetBackgroundColor`.
- **joins:** `BitmapFactory`, `Bitmap`, `MainActivityLayoutHolder`, `player_sheet.xml` backdrop.
- **looks-like-but-is-not:** `UiHelper.getMainColor` extracts palette color; `FileHelper.saveStationImage` scales and writes artwork. Neither blurs.

## If you change this

- **Hits:** player sheet blurred background rendering, memory use during station switches, and crash safety for immutable decoded bitmaps.
- **Does not hit:** station list thumbnails or notification large icon, which decode via Glide or BitmapFactory separately. Keep the mutable output copy in `boxBlur`.

## Surfaces

| Surface | Role |
|---|---|
| `MainActivityLayoutHolder` | Calls decode and blur to build sheet backdrop |
| `player_sheet.xml` | Displays blurred backdrop as background layer |

## See

- Source: `app/src/main/java/org/y20k/transistor/helpers/ImageHelper.kt`
- Doc: `tasks/lessons.md`
