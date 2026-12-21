---
type: process
status: verified
title: Show player sheet
description: Mini player tap opens full screen sheet with blurred backdrop, gestures, transport, and overflow menu.
verified_at: 2026-12-21
verified_ref: fa6eaf00
consumes: [../objects/player/player-sheet.md, ../objects/collection-ui/main-activity-layout-holder.md, ../objects/collection-ui/player-sheet-gesture-frame-layout.md, ../objects/player/player-state.md, ../objects/helpers/image-helper.md, ../objects/collection-ui/main-activity.md, ../objects/player/equalizer-manager.md]
produces: [../objects/player/player-sheet.md]
---

# show-player-sheet

Tapping the mini player opens the full screen now playing sheet with volume sync, blurred station backdrop, drag-to-close and swipe station gestures, and overflow actions; back closes it before navigation.

## Input → Movement → Output

Input is a tap on the player card, artwork, name, or metadata, plus the current station, volume, and gesture events. Movement syncs the volume slider, translates and fades the sheet in, builds or reuses a blurred backdrop, and wires drag and fling callbacks to hide the sheet or seek stations. Output is a visible full screen sheet with updated station art and text, volume and sleep timer controls, menu actions, or a closed sheet that reveals the list.

## Why this shape

The sheet is an overlay in `activity_main.xml` owned by the activity rather than a dialog or fragment, so it survives fragment navigation and shares activity player state. The custom gesture root coordinates nested scrolling so the inner sheet content scrolls before drag closes. Backdrop blur is cached by station image timestamp and UUID because list refreshes call update views often. Back press first asks the holder to hide the sheet, preserving expected dismissal.

## Steps

1. `MainFragment` collection observer updates player views and shows player when collection has stations at `app/src/main/java/org/y20k/transistor/MainFragment.kt:650-657`.
2. `MainActivityLayoutHolder.setupPlayer` attaches sheet-open taps to card, image, name, and metadata at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:673-687`.
3. `showPlayerSheet` returns if visible, syncs volume slider, measures height, shows views, sets starting translation, and animates to zero at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:448-461`.
4. `updatePlayerViews` sets station name, Glide artwork, and calls `setPlayerSheetBackgroundColor` at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:222-246`.
5. Backdrop builds with sampled decode and box blur, caches by timestamp and UUID, or falls back to darkened color at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:270-307`.
6. `setupPlayerSheetGestures` binds gesture callbacks to drag, close, next, and previous listeners at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:691-713`; `PlayerSheetGestureFrameLayout` handles nested scroll and flings at `app/src/main/java/org/y20k/transistor/ui/PlayerSheetGestureFrameLayout.kt:78-186`.
7. Activity sets swipe listeners to seek next and previous media items at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:255-257`.
8. Back pressed callback hides visible sheet first at `app/src/main/java/org/y20k/transistor/BaseMainActivity.kt:110-119`; `hidePlayerSheet` slides out and hides sleep timer at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:464-486`.
9. Overflow menu opens equalizer, streaming link dialog, copy, or share at `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt:510-538`.

## If you change this

- **Hits:** opening and closing sheet animation, station artwork and blurred backdrop, swipe station switching, volume slider sync, metadata history controls, overflow menu actions, sleep timer display, and back behavior.
- **Does not hit:** playback notification or station list page layout. Do not alter blur without keeping mutable bitmap output and cache key handling.

## Surfaces

| Surface | Role |
|---|---|
| User | Opens sheet, drags, swipes, adjusts controls |
| `MainActivityLayoutHolder` | Opens, closes, and updates sheet views |
| `PlayerSheetGestureFrameLayout` | Detects drag and fling gestures |
| `BaseMainActivity` | Seeks stations and handles back press |
| `EqualizerManager` | Supplies equalizer dialog target |

## See

- Objects: [Player sheet](../objects/player/player-sheet.md), [MainActivityLayoutHolder](../objects/collection-ui/main-activity-layout-holder.md), [PlayerSheetGestureFrameLayout](../objects/collection-ui/player-sheet-gesture-frame-layout.md), [ImageHelper](../objects/helpers/image-helper.md)
- Source: `app/src/main/java/org/y20k/transistor/ui/MainActivityLayoutHolder.kt`, `app/src/main/java/org/y20k/transistor/ui/PlayerSheetGestureFrameLayout.kt`
